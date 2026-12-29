#!/bin/sh
# May a pull request's macOS arm64 check be served by the fallback
# runner? (issue #778)
#
#   scripts/pr-fallback-eligible.sh key=value ...
#
# The rule, apart from the facts. scripts/release-fallback-runner.sh
# gathers the facts from GitHub and from git objects and asks this
# before it registers each single-job runner; ReleaseFallbackRunnerTest
# asks it over every case. A fact that is missing is a refusal: the
# answer is "eligible" only when everything is stated and agrees.
#
# The fallback serves only a pull request FROM THIS REPOSITORY, OPENED
# BY ITS OWNER, at the one head commit the owner named in the
# repository variable PR_MACOS_ARM64_FALLBACK, and only a run that
# qualifies the trial merge of that head into the base the pull
# request has now.
#
#   repo            this repository, owner/name
#   owner           its owner
#   pr.state        open
#   pr.cross        false - the head is not in a fork
#   pr.head_repo    = repo
#   pr.author       = owner
#   pr.head         the pull request's head commit
#   pr.base         the pull request's base commit now
#   pr.number       its number
#   selector        PR_MACOS_ARM64_FALLBACK, = pr.head
#   run.path        .github/workflows/app-image.yml or dist.yml
#   run.event       pull_request
#   run.head        = pr.head
#   run.head_repo   = repo
#   run.actor       = owner
#   run.trigger     = owner
#   run.status      not completed
#   run.prs         the pull request numbers the run belongs to; pr.number among them
#   trial.test, trial.app-image, trial.dist
#                   the trial merge each workflow's run recorded; all the same
#   trial.parents   "<base> <head>" of that commit, = "pr.base pr.head"
#
#   0  eligible
#   3  refused; every reason on standard error
#  64  usage, or a fact stated twice
set -eu
facts=""
get() {
    printf '%s\n' "$facts" | sed -n "s/^$1=//p" | head -1
}
for pair in "$@"; do
    case "$pair" in
        *=*)
            # A fact stated twice is a caller's mistake, never a
            # choice between the two.
            if [ -n "$(printf '%s\n' "$facts" | grep -F -- "${pair%%=*}=" | grep -- "^${pair%%=*}=" || true)" ]; then
                echo "$0: ${pair%%=*} is stated twice" >&2; exit 64
            fi
            facts="$facts
$pair" ;;
        *) echo "usage: $0 key=value ..." >&2; exit 64 ;;
    esac
done
[ $# -gt 0 ] || { echo "usage: $0 key=value ..." >&2; exit 64; }

no=0
refuse() { echo "refused: $*" >&2; no=1; }
# Every fact but the selector and the run's pull requests must be
# stated; those two may be empty, and are refused below as what they are.
for key in repo owner pr.state pr.cross pr.head_repo pr.author pr.head pr.base pr.number \
        run.path run.event run.head run.head_repo run.actor run.trigger run.status \
        trial.test trial.app-image trial.dist trial.parents; do
    [ -n "$(get "$key")" ] || refuse "$key is not known"
done
[ $no = 0 ] || exit 3

repo=$(get repo); owner=$(get owner)
state=$(get pr.state); cross=$(get pr.cross); head_repo=$(get pr.head_repo)
author=$(get pr.author); head=$(get pr.head); base=$(get pr.base); number=$(get pr.number)
selector=$(get selector)
path=$(get run.path); event=$(get run.event); run_head=$(get run.head)
run_repo=$(get run.head_repo); actor=$(get run.actor); trigger=$(get run.trigger)
status=$(get run.status); prs=$(get run.prs)
t_test=$(get trial.test); t_image=$(get trial.app-image); t_dist=$(get trial.dist)
parents=$(get trial.parents)

case "$head" in
    *[!0-9a-f]*|"") refuse "pr.head is not a full commit id" ;;
    *) [ ${#head} -eq 40 ] || refuse "pr.head is not a full commit id" ;;
esac

[ "$state" = open ] || refuse "the pull request is $state, not open"
[ "$cross" = false ] || refuse "the pull request's head is in a fork"
[ "$head_repo" = "$repo" ] || refuse "the pull request's head is in $head_repo, not $repo"
[ "$author" = "$owner" ] || refuse "the pull request was opened by $author, not by $owner"
if [ -z "$selector" ]; then
    refuse "PR_MACOS_ARM64_FALLBACK is not set: the owner has not opted this commit in"
elif [ "$selector" != "$head" ]; then
    refuse "PR_MACOS_ARM64_FALLBACK names $selector, not this pull request's head $head"
fi

case "$path" in
    .github/workflows/app-image.yml|.github/workflows/dist.yml) ;;
    *) refuse "the run is $path, which has no fallback job" ;;
esac
[ "$event" = pull_request ] || refuse "the run was started by '$event', not by the pull request"
[ "$run_head" = "$head" ] || refuse "the run is for $run_head, not the pull request's head $head"
[ "$run_repo" = "$repo" ] || refuse "the run's head is in $run_repo, not $repo"
[ "$actor" = "$owner" ] || refuse "the run's actor is $actor, not $owner"
[ "$trigger" = "$owner" ] || refuse "the run was triggered by $trigger, not $owner"
[ "$status" != completed ] || refuse "the run is already finished"
found=0
for n in $prs; do
    [ "$n" = "$number" ] && found=1
done
[ $found = 1 ] || refuse "the run does not belong to pull request $number (it names: ${prs:-none})"

if [ "$t_test" != "$t_image" ] || [ "$t_test" != "$t_dist" ]; then
    refuse "the three workflows did not qualify the same trial merge (test $t_test, app-image $t_image, dist $t_dist)"
fi
if [ "$parents" != "$base $head" ]; then
    refuse "the trial merge joins '$parents', not the pull request's base and head '$base $head'"
fi

[ $no = 0 ] || exit 3
echo eligible
