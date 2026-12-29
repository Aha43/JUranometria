#!/usr/bin/env bash
# Starts the macOS arm64 release-fallback runners for ONE release run
# (issue #774), on the Apple silicon Mac this is run from.
#
#   scripts/release-fallback-runner.sh check
#   scripts/release-fallback-runner.sh selftest
#   scripts/release-fallback-runner.sh <run-id>
#
# GitHub's hosted macOS arm64 runners are the default for every run.
# A release run that was explicitly started with the fallback
# (scripts/release-runner-choice.sh) queues its two macOS arm64 jobs
# for a label of its own, release-fallback-<run-id>, and they wait
# there until this script serves them. For each such job it:
#
#   1. clones a FRESH virtual machine from the pinned guest image -
#      no host folder is shared with it, the clipboard and audio are
#      not shared, and its network cannot reach the host or the local
#      network (Softnet with every private range blocked, checked from
#      inside each guest before it is given anything);
#   2. asks GitHub for a single-job (just-in-time) runner
#      registration carrying the run's label, and hands only that to
#      the guest - the host's own GitHub credential never enters it;
#   3. starts the pinned, checksum-verified GitHub runner in the
#      guest's logged-in desktop session, where it takes one job and
#      exits;
#   4. deletes the virtual machine, and the registration if GitHub
#      still holds it.
#
# Nothing here can publish. The jobs it serves hold read access only;
# publication stays in release.yml's own job on a GitHub-hosted
# runner.
#
# `check` reads the machine and the repository and changes nothing.
# `selftest` clones, boots and deletes one virtual machine and talks
# to GitHub about nothing: it shows the guest has a desktop session
# and installs the pinned JDK and runner there.
#
# It REFUSES to register a runner unless all of this holds:
#   - the run is this repository's release workflow, started by a
#     workflow_dispatch or a tag push, by the repository's owner,
#     from this repository, and is not finished;
#   - the repository requires approval for ALL external contributors
#     before a fork's pull request may run anything;
#   - no other self-hosted runner is registered on the repository;
#   - no other run has a job waiting for this run's label.
#
# After each runner exits it asks GitHub which job that runner ran,
# and fails unless it was exactly one job, of this run, and one of the
# two macOS arm64 jobs the fallback exists for.
#
# What it does not and cannot prevent is recorded in
# docs/development.md ("The macOS arm64 fallback runner").
#
# Environment:
#   FALLBACK_NET=softnet|nat   softnet (default) keeps the guest off
#                              the host and the local network; nat is
#                              an explicit, recorded weakening.
#   FALLBACK_RECORD_DIR        where the record is written (default
#                              build/fallback-runner/<run-id>).
#   FALLBACK_JOB_MINUTES       how long one job may hold a virtual
#                              machine before it is stopped (45).
#
#   0  every fallback job of the run was served
#   2  usage
#   3  a precondition does not hold; nothing was registered
#   4  a virtual machine or a runner failed
set -u
here=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
root=$(dirname "$here")
. "$here/fallback-runner.env"
. "$here/jdk-pins.env"

net=${FALLBACK_NET:-softnet}
private_ranges=10.0.0.0/8,172.16.0.0/12,192.168.0.0/16,169.254.0.0/16,100.64.0.0/10
job_minutes=${FALLBACK_JOB_MINUTES:-45}
mode=${1:-}
[ -n "$mode" ] || {
    echo "usage: $0 check | selftest | <run-id>" >&2; exit 2; }

say() { printf '%s %s\n' "$(date -u +%FT%TZ)" "$*"; }
refuse() { say "REFUSED: $*" >&2; exit 3; }

# ---------------------------------------------------------------- host
preflight_host() {
    ok=0
    [ "$(uname -s) $(uname -m)" = "Darwin arm64" ] || {
        say "not an Apple silicon Mac: $(uname -s) $(uname -m)"; ok=1; }
    for tool in tart gh shasum; do
        command -v "$tool" >/dev/null 2>&1 || {
            say "missing tool: $tool"; ok=1; }
    done
    case "$net" in
        softnet)
            softnet=$(command -v softnet 2>/dev/null || true)
            if [ -z "$softnet" ]; then
                say "missing tool: softnet (installed with tart)"; ok=1
            else
                # tart runs softnet as root through its set-user-ID
                # bit; without it tart would stop to ask for a password.
                real=$(python3 -c 'import os,sys;print(os.path.realpath(sys.argv[1]))' "$softnet" 2>/dev/null || echo "$softnet")
                if [ ! -u "$real" ]; then
                    say "softnet is not set up to run as root: $real"
                    say "  once, by hand: sudo chown root '$real' && sudo chmod u+s '$real'"
                    ok=1
                fi
            fi
            ;;
        nat)
            say "NOTE: FALLBACK_NET=nat - the guest can reach this Mac and the local network"
            ;;
        *) say "FALLBACK_NET must be softnet or nat, not '$net'"; ok=1 ;;
    esac
    if command -v tart >/dev/null 2>&1; then
        say "tart $(tart --version 2>/dev/null | head -1)"
        if ! tart list 2>/dev/null | grep -q "$FALLBACK_VM_IMAGE" \
                && ! tart list 2>/dev/null | grep -q "${FALLBACK_VM_IMAGE%:*}"; then
            say "guest image not pulled yet: $FALLBACK_VM_IMAGE"
            say "  once, by hand: tart pull $FALLBACK_VM_IMAGE"
            ok=1
        fi
        running=$(tart list 2>/dev/null | awk '$NF == "running"' | wc -l | tr -d ' ')
        [ "$running" = 0 ] || say "NOTE: $running virtual machine(s) already running; macOS allows two"
    fi
    return $ok
}

# ---------------------------------------------------------- repository
repo=""
preflight_repo() {
    ok=0
    repo=$(cd "$root" && gh repo view --json nameWithOwner -q .nameWithOwner 2>/dev/null || true)
    [ -n "$repo" ] || { say "gh cannot see this repository (signed in?)"; return 1; }
    say "repository $repo"
    policy=$(gh api "repos/$repo/actions/permissions/fork-pr-contributor-approval" \
        --jq .approval_policy 2>/dev/null || echo unknown)
    if [ "$policy" != all_external_contributors ]; then
        say "fork approval is '$policy', not all_external_contributors"; ok=1
    else
        say "fork approval: all external contributors"
    fi
    runners=$(gh api "repos/$repo/actions/runners" --jq .total_count 2>/dev/null || echo unknown)
    if [ "$runners" != 0 ]; then
        say "the repository has '$runners' self-hosted runner(s) registered; expected 0"; ok=1
    else
        say "no self-hosted runner is registered"
    fi
    return $ok
}

# ------------------------------------------------------------- a guest
vm=""
runner_id=""
tart_pid=""
cleanup() {
    if [ -n "$vm" ]; then
        tart stop "$vm" --timeout 20 >/dev/null 2>&1 || true
        [ -z "$tart_pid" ] || wait "$tart_pid" 2>/dev/null || true
        tart delete "$vm" >/dev/null 2>&1 && say "deleted virtual machine $vm"
        vm=""; tart_pid=""
    fi
    if [ -n "$runner_id" ] && [ -n "$repo" ]; then
        # GitHub removes a just-in-time runner itself once it has run
        # its job, but not at once: asked straight afterwards it may
        # still hold the record, and one that never ran stays for a
        # day. Either way it is removed here, and said plainly.
        if gh api -X DELETE "repos/$repo/actions/runners/$runner_id" >/dev/null 2>&1; then
            say "removed runner registration $runner_id"
        fi
        runner_id=""
    fi
}
trap 'cleanup; exit 4' INT TERM
trap cleanup EXIT

start_guest() {
    vm=$1
    say "cloning $FALLBACK_VM_IMAGE as $vm"
    tart clone "$FALLBACK_VM_IMAGE" "$vm" || return 1
    # Softnet alone is not enough: measured on 2026-12-28, a guest
    # under plain --net-softnet could not reach the host's own LAN
    # address or the router, but did reach the host's services
    # through the virtual machine bridge's gateway address. So every
    # private and link-local range is blocked outright, which takes
    # the bridge gateway - and with it the guest's name server - out
    # of reach; the guest is given public name servers instead.
    netflag=""
    [ "$net" = softnet ] && netflag="--net-softnet-block=$private_ranges"
    # No --dir: no host folder exists in the guest.
    # shellcheck disable=SC2086
    tart run --no-graphics --no-clipboard --no-audio $netflag "$vm" \
        >"$record/$vm.tart.log" 2>&1 &
    tart_pid=$!
    # The guest agent starts when the image's user is logged in to
    # the desktop, so an answer from it is the desktop being ready.
    tries=0
    until tart exec "$vm" true >/dev/null 2>&1; do
        tries=$((tries + 1))
        [ $tries -lt 60 ] || { say "the guest never answered"; return 1; }
        kill -0 "$tart_pid" 2>/dev/null || { say "the virtual machine stopped"; return 1; }
        sleep 5
    done
    if [ "$net" = softnet ]; then
        tart exec -i "$vm" bash -s <<'GUEST' >/dev/null 2>&1
sudo networksetup -listallnetworkservices | tail -n +2 | while IFS= read -r svc; do
    sudo networksetup -setdnsservers "${svc#\*}" 1.1.1.1 9.9.9.9
done
GUEST
        sleep 3
        # Shown, not assumed, for every guest: the host's side of the
        # bridge does not answer, and GitHub does.
        probe=$(tart exec -i "$vm" bash -s <<'GUEST' 2>/dev/null
gw=$(/sbin/route -n get default | awk '/gateway/{print $2}')
host=closed
for port in 53 22 445 5000 7000; do
    nc -z -G 3 "$gw" "$port" >/dev/null 2>&1 && host="open:$port"
done
out=$(curl -fsS -m 15 -o /dev/null -w '%{http_code}' https://github.com/ 2>/dev/null || echo none)
echo "gateway $gw host-side $host github $out"
GUEST
)
        echo "isolation: $probe" >> "$record/$vm.txt"
        case "$probe" in
            *"host-side closed github 200") say "guest network: host and local network out of reach, GitHub reachable" ;;
            *) say "the guest's network is not isolated as required: $probe"; return 1 ;;
        esac
    fi
    # The jobs launch the application's windows: no desktop session,
    # no point going further.
    tart exec "$vm" pgrep -x Dock >/dev/null 2>&1 || {
        say "the guest has no desktop session (no Dock)"; return 1; }
    {
        echo "guest: $(tart exec "$vm" sw_vers -productVersion 2>/dev/null) $(tart exec "$vm" uname -m 2>/dev/null)"
        echo "guest shared folders: $(tart exec "$vm" sh -c 'ls "/Volumes/My Shared Files" 2>/dev/null | wc -l' | tr -d ' ') entries"
    } >> "$record/$vm.txt"
    say "guest $vm is up with a desktop session"
}

# The pinned runner, fetched and verified inside the guest: the copy
# the image ships is whatever was current when the image was built.
install_runner() {
    tart exec -i "$1" bash -s -- "$FALLBACK_RUNNER_URL" "$FALLBACK_RUNNER_SHA256" <<'GUEST'
set -eu
url=$1; want=$2
rm -rf "$HOME/fallback-runner"; mkdir -p "$HOME/fallback-runner"; cd "$HOME/fallback-runner"
curl -fsSL "$url" -o runner.tar.gz
got=$(shasum -a 256 runner.tar.gz | cut -d' ' -f1)
[ "$got" = "$want" ] || { echo "runner archive is $got, not the pinned $want" >&2; exit 3; }
tar xzf runner.tar.gz
echo "runner verified: $got"
GUEST
}

# ------------------------------------------------------------- modes
case "$mode" in
check)
    record=$(mktemp -d)
    a=0; preflight_host || a=1
    b=0; preflight_repo || b=1
    if [ $a = 0 ] && [ $b = 0 ]; then
        say "check: ready"; exit 0
    fi
    say "check: NOT ready"; exit 3
    ;;
selftest)
    record=${FALLBACK_RECORD_DIR:-"$root/build/fallback-runner/selftest"}
    mkdir -p "$record"
    preflight_host || refuse "this Mac is not ready (see above)"
    start_guest "jur-fallback-selftest-$$" || exit 4
    install_runner "$vm" || { say "the runner did not install"; exit 4; }
    # The JDK the jobs will install, by the script the jobs will run.
    tart exec -i "$vm" bash -s -- "$TEMURIN_MACOS_AARCH64_URL" "$TEMURIN_MACOS_AARCH64_SHA256" <<'GUEST' || { say "the JDK did not verify in the guest"; exit 4; }
set -eu
cd "$(mktemp -d)"
curl -fsSL "$1" -o jdk.tar.gz
got=$(shasum -a 256 jdk.tar.gz | cut -d' ' -f1)
[ "$got" = "$2" ] || { echo "JDK archive is $got, not the pinned $2" >&2; exit 3; }
mkdir jdk && tar -xzf jdk.tar.gz -C jdk --strip-components 1
jdk/Contents/Home/bin/java -version 2>&1 | head -1
# A window, from the session the runner would run in.
cat > W.java <<'J'
public class W { public static void main(String[] a) throws Exception {
  javax.swing.JFrame f = new javax.swing.JFrame("selftest"); f.setSize(200, 100);
  f.setVisible(true); Thread.sleep(2000);
  System.out.println("window showing: " + f.isShowing()); f.dispose(); } }
J
jdk/Contents/Home/bin/java W.java
GUEST
    say "selftest: the guest booted, has a desktop, verified the runner and the JDK, and opened a window"
    exit 0
    ;;
*[!0-9]*)
    echo "usage: $0 check | selftest | <run-id>" >&2; exit 2
    ;;
esac

run_id=$mode
label="release-fallback-$run_id"
record=${FALLBACK_RECORD_DIR:-"$root/build/fallback-runner/$run_id"}
mkdir -p "$record"
exec > >(tee -a "$record/log.txt") 2>&1

preflight_host || refuse "this Mac is not ready (see above)"
preflight_repo || refuse "the repository is not ready (see above)"

owner=${repo%%/*}
facts=$(gh api "repos/$repo/actions/runs/$run_id" --jq \
    '[.path, .event, .actor.login, .triggering_actor.login, .head_repository.full_name, .status, .head_sha, (.run_attempt|tostring)] | @tsv' \
    2>/dev/null) || refuse "no run $run_id in $repo"
IFS=$'\t' read -r path event actor trigger head_repo status head_sha attempt <<<"$facts"
say "run $run_id: $path, $event, by $actor/$trigger, from $head_repo, $status, $head_sha, attempt $attempt"
[ "$path" = ".github/workflows/release.yml" ] || refuse "run $run_id is $path, not the release workflow"
case "$event" in workflow_dispatch|push) ;; *) refuse "run $run_id was started by '$event'" ;; esac
[ "$actor" = "$owner" ] && [ "$trigger" = "$owner" ] || refuse "run $run_id was not started by $owner"
[ "$head_repo" = "$repo" ] || refuse "run $run_id is from $head_repo"
[ "$status" != completed ] || refuse "run $run_id is already finished"

{
    echo "run: $run_id attempt $attempt ($event) $head_sha"
    echo "label: $label"
    echo "network: $net"
    echo "tart: $(tart --version 2>/dev/null | head -1)"
    echo "guest image: $FALLBACK_VM_IMAGE"
    echo "runner: $FALLBACK_RUNNER_VERSION sha256 $FALLBACK_RUNNER_SHA256"
    echo "host: macOS $(sw_vers -productVersion) $(uname -m)"
} > "$record/record.txt"

# Jobs of this run that are waiting for this run's label.
waiting() {
    gh api "repos/$repo/actions/runs/$run_id/jobs?per_page=100" --jq \
        ".jobs[] | select(.status == \"queued\") | select(.labels | index(\"$label\")) | .name" 2>/dev/null
}
unfinished() {
    gh api "repos/$repo/actions/runs/$run_id" --jq '.status' 2>/dev/null
}

# Any OTHER run with a job waiting for this run's label is somebody
# trying to take the machine: only this run's own jobs may wait for it.
strangers() {
    for state in queued in_progress waiting pending requested action_required; do
        gh api "repos/$repo/actions/runs?status=$state&per_page=100" \
            --jq ".workflow_runs[] | select(.id != $run_id) | .id" 2>/dev/null
    done | sort -u | while read -r other; do
        gh api "repos/$repo/actions/runs/$other/jobs?per_page=100" --jq \
            ".jobs[] | select(.status != \"completed\") | select(.labels | index(\"$label\")) | \"run $other: \(.name)\"" 2>/dev/null
    done
}

# Which job did the single-job runner named $1 actually run? It must
# be exactly one job, of THIS run, and one of the two the fallback
# exists for. Anything else is reported as what it is.
picked_up() {
    mine=$(gh api "repos/$repo/actions/runs/$run_id/jobs?per_page=100" --jq \
        ".jobs[] | select(.runner_name == \"$1\") | \"\(.id)\t\(.name)\t\(.conclusion)\t\(.labels | index(\"$label\") != null)\"" 2>/dev/null)
    count=$(printf '%s' "$mine" | grep -c . || true)
    if [ "$count" != 1 ]; then
        say "ALERT: runner $1 ran $count job(s) of run $run_id, not exactly one"
        echo "ALERT: $1 ran $count job(s) of run $run_id" >> "$record/record.txt"
        return 1
    fi
    name=$(printf '%s' "$mine" | cut -f2)
    # The intended job is one that asked for this run's label by
    # name - not one that merely asked for a label the runner has.
    if [ "$(printf '%s' "$mine" | cut -f4)" != true ]; then
        say "ALERT: runner $1 ran '$name', which did not ask for $label"
        echo "ALERT: $1 ran '$name', which did not ask for $label" >> "$record/record.txt"
        return 1
    fi
    case "$name" in
        *"image ("*|*"verify ("*) ;;
        *)
            say "ALERT: runner $1 ran '$name', which is not a fallback job"
            echo "ALERT: $1 ran '$name'" >> "$record/record.txt"
            return 1
            ;;
    esac
    say "runner $1 ran: $name ($(printf '%s' "$mine" | cut -f3), job $(printf '%s' "$mine" | cut -f1))"
    echo "picked up: $1 -> job $(printf '%s' "$mine" | cut -f1) '$name' $(printf '%s' "$mine" | cut -f3)" >> "$record/record.txt"
}

served=0
idle=0
misrouted=0
while :; do
    [ "$(unfinished)" != completed ] || break
    next=$(waiting | head -1)
    if [ -z "$next" ]; then
        idle=$((idle + 1))
        # Forty minutes with nothing waiting for the label: the run
        # did not choose the fallback, or its jobs are done.
        [ $idle -lt 80 ] || break
        sleep 30
        continue
    fi
    idle=0
    others=$(strangers)
    if [ -n "$others" ]; then
        say "another run is waiting for $label:"; printf '%s\n' "$others"
        printf 'REFUSED, another run waits for the label:\n%s\n' "$others" >> "$record/record.txt"
        refuse "no runner is registered while another run asks for this run's label"
    fi
    served=$((served + 1))
    say "job waiting: $next"
    start_guest "jur-fallback-$run_id-$served" || exit 4
    install_runner "$vm" || { say "the runner did not install"; exit 4; }

    reply=$(gh api -X POST "repos/$repo/actions/runners/generate-jitconfig" \
        -f name="$vm" -F runner_group_id=1 -f work_folder=_work \
        -f "labels[]=self-hosted" -f "labels[]=macOS" -f "labels[]=ARM64" \
        -f "labels[]=$label" \
        --jq '[(.runner.id|tostring), .encoded_jit_config] | @tsv') \
        || { say "GitHub refused the single-job registration"; exit 4; }
    runner_id=${reply%%$'\t'*}
    jit=${reply#*$'\t'}
    say "single-job runner $vm registered (id $runner_id) for $label"
    echo "served: $next -> $vm (runner id $runner_id) $(date -u +%FT%TZ)" >> "$record/record.txt"

    # Only the single-job registration enters the guest, on standard
    # input. The runner takes one job and exits.
    printf '%s' "$jit" | tart exec -i "$vm" bash -c \
        'cd "$HOME/fallback-runner" && ./run.sh --jitconfig "$(cat)"' \
        >"$record/$vm.runner.log" 2>&1 &
    runner_pid=$!
    jit=""
    waited=0
    while kill -0 "$runner_pid" 2>/dev/null; do
        sleep 15
        waited=$((waited + 15))
        if [ $waited -ge $((job_minutes * 60)) ]; then
            say "the job held $vm for $job_minutes minutes; stopping it"
            kill "$runner_pid" 2>/dev/null || true
            break
        fi
    done
    wait "$runner_pid" 2>/dev/null
    say "runner in $vm exited ($?)"
    ran=$vm
    cleanup
    picked_up "$ran" || misrouted=$((misrouted + 1))
done

say "served $served fallback job(s) for run $run_id; the run is $(unfinished)"
left=$(gh api "repos/$repo/actions/runners" --jq .total_count 2>/dev/null || echo unknown)
say "self-hosted runners still registered: $left"
echo "finished: $(date -u +%FT%TZ), served $served, runners left $left" >> "$record/record.txt"
[ "$left" = 0 ] || exit 4
[ "$misrouted" = 0 ] || { say "$misrouted runner(s) did not run the intended job"; exit 4; }
exit 0
