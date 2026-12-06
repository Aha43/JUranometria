#!/bin/sh
# Does a macOS application image still carry a valid signature seal
# after it has been archived and extracted? (issue #735, from #737's
# finding F-2)
#
#   scripts/verify-archived-seal.sh <image.zip>
#
# The seal is made over the image as jpackage leaves it, in which the
# bundled runtime's legal notices are symbolic links. An archive that
# stores those links as copies of their targets extracts to a bundle
# whose seal no longer matches: 7.0.0 was published that way. This
# checks the published form - the zip, extracted the way a reader
# extracts it - not the image the zip was made from.
#
# The claim is narrow. A valid seal is not a notarization, and says
# nothing of what Gatekeeper does with a quarantined download (#282).
#
#   0  the extracted application verifies and its links are links
#  64  usage
#  69  a tool this needs (unzip, codesign) is not installed
#   8  the archive holds no application, no symbolic link survived,
#      or the seal does not verify
set -eu

zip_file="${1:-}"
if [ -z "$zip_file" ] || [ ! -f "$zip_file" ]; then
    echo "usage: $0 <image.zip>" >&2
    exit 64
fi
for tool in unzip codesign; do
    if ! command -v "$tool" >/dev/null 2>&1; then
        echo "verify-archived-seal: this needs $tool, which is not installed" >&2
        exit 69
    fi
done

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
target="$work/with space"
mkdir -p "$target"
unzip -q "$zip_file" -d "$target"

app=$(find "$target" -maxdepth 1 -name '*.app' -type d | head -1)
if [ -z "$app" ]; then
    echo "verify-archived-seal: $zip_file holds no .app at its top level" >&2
    exit 8
fi

links=$(find "$app" -type l | wc -l | tr -d ' ')
if [ "$links" -eq 0 ]; then
    echo "verify-archived-seal: no symbolic link survived the archive;" >&2
    echo "  the signed image has them, so they were stored as copies" >&2
    exit 8
fi

if ! codesign --verify --deep --strict "$app" 2> "$work/codesign.txt"; then
    echo "verify-archived-seal: the extracted application's seal is invalid:" >&2
    head -20 "$work/codesign.txt" >&2
    exit 8
fi
echo "archived seal OK: $(basename "$app") verifies after extraction, $links symbolic links kept"
