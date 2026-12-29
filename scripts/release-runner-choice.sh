#!/bin/sh
# Where a release run builds its macOS arm64 jobs (issue #774).
#
#   scripts/release-runner-choice.sh <event> <tag> <run-id> \
#       [requested] [fallback-for-tag]
#
# GitHub's hosted runners are the default and stay the default. The
# release-fallback runner is used only when the run was explicitly
# started that way, and the two kinds of run say so differently:
#
#  - A rehearsal (any event but a tag push) says so with its
#    macos_arm64_runner input: the literal word "fallback".
#  - A tag push has no inputs, so a publishing run says so with the
#    repository variable RELEASE_MACOS_ARM64_FALLBACK, which must NAME
#    THE TAG being released. Empty, or left over from another release,
#    means hosted - a stale variable can never carry a fallback into
#    the next release. A rehearsal's input does not reach a tag push,
#    and the variable does not reach a rehearsal.
#
# Prints the runner label on standard output: empty for hosted, or
# "release-fallback-<run-id>" - this run's own label, which no
# standing workflow and no other run can match. Anything it does not
# recognise is hosted; an unusable argument is a usage error, never a
# silent fallback.
#
#   0  decided (the label, or an empty line for hosted)
#  64  usage
set -eu
event="${1:-}"
tag="${2:-}"
run_id="${3:-}"
requested="${4:-}"
fallback_for_tag="${5:-}"
if [ -z "$event" ] || [ -z "$tag" ] || [ -z "$run_id" ]; then
    echo "usage: $0 <event> <tag> <run-id> [requested] [fallback-for-tag]" >&2
    exit 64
fi
case "$run_id" in
    *[!0-9]*)
        echo "$0: the run id must be a number, not '$run_id'" >&2
        exit 64
        ;;
esac

choice=hosted
if [ "$event" = push ]; then
    if [ -n "$fallback_for_tag" ] && [ "$fallback_for_tag" = "$tag" ]; then
        choice=fallback
    fi
elif [ "$requested" = fallback ]; then
    choice=fallback
fi

if [ "$choice" = fallback ]; then
    echo "release-fallback-$run_id"
else
    echo ""
fi
