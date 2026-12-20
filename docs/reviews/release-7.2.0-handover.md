# JUranometria 7.2.0 handover — folder-defined bookmark fields

Sprint 63 covers the first feature on the Observing Library road (#750).
The design (#753) and implementation (#752) landed together in PR #754 as
`2edd1e9e`. This handover (#751) is for the proposed 7.2.0 release.

## What shipped

Bookmark folders can define optional Text and Link fields, such as Exposure,
Filter and Image link. A bookmark owns its string values. It inherits fields
from its ancestor folders, and the editor identifies the source folder when
names coincide. Stable field identities preserve values across renames.
Moving a bookmark or removing a folder field keeps its value visible in the
bookmark's *Also kept* group, with the field's last name. Returning to the original folder or using
*Bring Back* can reconnect the value. Ordinary bookmark creation stays quick,
and opening a saved chart continues to use the existing bookmark view.

The folder table and one-level secondary-object bookmarks remain later
sprints under #750. The library service remains the boundary for storage and
the atlas supplies chart context.

## Compatibility, export and restore

Existing v1 libraries continue to load. The first saved field definition or
value upgrades the library to v2, which remains its format even after all
fields are removed. Export and restore preserve definitions, saved values
and retained values. A v1 export restores as v1.

The published 7.1.0 app refused the v2 test library and left it intact.
To return to 7.1.0, keep an export made before the first field, move the v2
`bookmarks.json` aside, then restore that v1 export. The upgrade warning and
downgrade procedure are described in the
[design record](../decisions/bookmark-fields.md).

## Acceptance and qualification

The owner accepted the candidate on 19 December 2026 and confirmed that
*Open Link* opened the browser on Apple silicon macOS. The
[hands-on record](../manual-tests/752-bookmark-fields.md) gives the scope.
The exact button and invalid-address case were unrecorded. The Norwegian
wording still needs review, and hands-on coverage remains open on Intel macOS,
Windows and Linux. The 7.1.0 refusal was checked separately from owner testing.

Gate 3 stopped on `33f1f831` because the control-explanations report still
listed the old *Details* and *Edit…* wording. Regeneration updated those two
lines at `7e81a779`. Qualification used Temurin 21.0.12.1+1: gate 2 carried
forward from `33f1f831`, the canonical and portable contracts passed on
clean `7e81a779`, and gates 1, 5, 6 and 7 passed there. The local suite
reported 2,831 passes and 12 focus aborts. Packaged acceptance printed
`bookmark fields OK`; the archive built twice and provenance stayed stable.

CI passed on the pinned head. The landing's parents match the qualified base
`7e009b74` and accepted head `7e81a779`. Its tree matches CI's trial merge
`362d8460`. See [PR #754](https://github.com/Aha43/JUranometria/pull/754)
for the qualification table and retained stop record.

## What the automated record holds

- Two new test classes, `BookmarkFieldsTest` (the service, the format and
  export/restore) and `BookmarkFieldsEditorTest` (the bookmark window, the
  folder window, *Details* and link opening behind a seam that opens nothing).
- A packaged journey, `bookmarkFieldsJourney()`, in every native image. It
  proves format 1 until the first field, then 2; values read back; values kept
  with their labels when the folder goes; and a restore byte for byte. It
  opens no link: the packaged run is headless.
- Evidence that moved: `bookmarks-strings.md` and two lines of
  `control-explanations/measurements.md`. The eight bookmark pictures did not
  move, and the ordinary *Add Bookmark…* window is pixel-identical to 7.1.0
  in both languages and both themes.
- [CHANGELOG.md](../../CHANGELOG.md) carries the reader's account under
  *Unreleased*, the downgrade behaviour included. VERSION is still 7.1.0.

## Remaining questions

1. **The Norwegian words for fields are unreviewed.** `bookmarks-strings.md`
   says so on its face. The sheet shows only the four photographed surfaces;
   the words of the *Fields* section and the folder window are in
   `nb-NO.properties` under "Folder fields for bookmarks (#752)" and in the
   pictures of the design record. A review before 7.2.0 would move that
   sheet again, and with it a gate plan of its own.
2. **Link opening is confirmed on one platform.** Apple silicon macOS, by
   the owner. Intel macOS, Windows and Linux are untested by hand; CI builds
   and smoke-tests all four images but presses no link.
3. **The step-by-step checklist was not filled in.** The verdict is the
   owner's judgement after using the candidate. The invalid-address case and
   the hand run of 7.1.0 on a version 2 library rest on the automated record.
4. **#753 is still open.** Its rulings are recorded and its design landed
   with #752; closing it is the owner's.
5. **The format change is one-way for a library.** It is stated in the
   window that adds the first field and in the changelog. Whether the release
   notes need more than the changelog paragraph is a release decision.
6. **#745 stays open** for the root cause of the Homebrew JDK crash. It did
   not touch this sprint: every run here used Temurin 21.0.12.1+1.

## The two later library sprints

Both stay under road #750 and each gets its own planning checkpoint. Neither
is designed or filed as an issue yet.

- **A table opened from a folder.** It flattens the folder's subtree, sorts
  by time and shows field values as columns. What this sprint leaves ready:
  a field has a stable identity, so a column survives a rename; fields of the
  same name stay distinct; and kept values carry their last name and type.
  What it leaves open: how same-named fields from different folders share or
  split a column, and whether kept values appear.
- **One level of secondary-object bookmarks under an observation.** They
  share the parent's observation context and image and name their own target.
  What it leaves open: whether a secondary bookmark inherits the parent's
  field values or holds its own, and what the format needs. A further format
  step would be a version 3, which this version already refuses cleanly as
  "newer".

## Handover gate proposal and release boundary

Run gate 1 (full suite) and gate 7 (tree and provenance) on the eventual
handover commit using Temurin 21.0.12.1+1. The handover adds a review document.
Gates 2–6 and the site build have no changed inputs from that document.
The feature's integrated qualification is recorded on PR #754.

After handover acceptance and approval of the gate plan, qualify the handover,
open its PR, run CI once and stop for a pinned merge. The version bump and
release PR, rehearsal, local annotated tag, tag push and public verification
remain separate release decisions.
