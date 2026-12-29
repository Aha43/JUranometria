#!/bin/sh
# Installs the pinned Temurin JDK on a release-fallback runner (issue
# #774) and refuses it unless the archive's SHA-256 is the one
# scripts/jdk-pins.env records.
#
# A GitHub-hosted job gets its JDK from actions/setup-java, which
# compares no checksum. The fallback runner is a machine the project
# brings itself, so what it installs is held to recorded bytes: the
# archive is downloaded to a temporary name, hashed, and unpacked only
# when the hash is the pinned one.
#
# Usage: scripts/provision-temurin.sh <directory>
#
# Prints the JDK home on the last line of standard output. Inside
# GitHub Actions it also gives later steps JAVA_HOME, puts the JDK's
# bin first on the PATH - scripts/build-app-image.sh calls jpackage,
# jlink and jdeps bare - and exports the verified digest as
# JURANOMETRIA_JDK_ARCHIVE_SHA256 for build-info.txt.
#
#   0  the pinned archive verified and is unpacked
#   2  usage, or a platform this script holds no pin for
#   3  the archive is not the pinned bytes; nothing was unpacked
set -eu
here=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
. "$here/jdk-pins.env"

dest=${1:-}
[ -n "$dest" ] || { echo "usage: $0 <directory>" >&2; exit 2; }

case "$(uname -s) $(uname -m)" in
    "Darwin arm64")
        url=$TEMURIN_MACOS_AARCH64_URL
        want=$TEMURIN_MACOS_AARCH64_SHA256
        ;;
    *)
        echo "provision-temurin: no pinned archive for $(uname -s) $(uname -m);" \
             "the fallback exists for macOS arm64 only" >&2
        exit 2
        ;;
esac

sha256() {
    if command -v sha256sum >/dev/null 2>&1; then
        sha256sum "$1" | cut -d' ' -f1
    else
        shasum -a 256 "$1" | cut -d' ' -f1
    fi
}

mkdir -p "$dest"
archive="$dest/temurin.tar.gz"
rm -f "$archive.download"
# JURANOMETRIA_JDK_ARCHIVE names an archive already on the machine;
# it is held to the same digest as a download.
if [ -n "${JURANOMETRIA_JDK_ARCHIVE:-}" ]; then
    cp "$JURANOMETRIA_JDK_ARCHIVE" "$archive.download"
else
    curl -fsSL "$url" -o "$archive.download"
fi
got=$(sha256 "$archive.download")
if [ "$got" != "$want" ]; then
    rm -f "$archive.download"
    echo "provision-temurin: refused - the archive's SHA-256 is $got," \
         "not the pinned $want" >&2
    exit 3
fi
mv "$archive.download" "$archive"

rm -rf "$dest/jdk"
mkdir -p "$dest/jdk"
tar -xzf "$archive" -C "$dest/jdk" --strip-components 1
home="$dest/jdk/Contents/Home"
[ -x "$home/bin/java" ] || {
    echo "provision-temurin: no java under $home" >&2; exit 3; }

if [ -n "${GITHUB_ENV:-}" ]; then
    {
        echo "JAVA_HOME=$home"
        echo "JURANOMETRIA_JDK_ARCHIVE_SHA256=$got"
    } >> "$GITHUB_ENV"
    echo "$home/bin" >> "$GITHUB_PATH"
fi
if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then
    {
        echo "### Fallback runner JDK"
        echo '```'
        echo "Temurin $TEMURIN_BUILD"
        echo "archive sha256 (verified): $got"
        echo '```'
    } >> "$GITHUB_STEP_SUMMARY"
fi
echo "Temurin $TEMURIN_BUILD verified ($got)" >&2
echo "$home"
