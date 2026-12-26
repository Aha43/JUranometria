# Sprint 65 handover — objects inside an observation

Sprint 65 covers the third feature on the Observing Library road (#750).
The design (#765, ruled S-1 to S-10) and the implementation (#766) landed
together in PR #768 as `3092ab15`. This handover (#767) names no release:
VERSION is 7.3.0, which is merged and not published, and which version
carries this feature is a release decision.

## What shipped

A bookmark that keeps an observation time and a place is an observation,
and it can hold **objects**: things in its frame worth finding again.
*Add Object…* on the Bookmarks tab bookmarks one inside the chosen
observation, with a title, view and note of its own, and optionally the
object it is. One marked by its view alone can be something the atlas does
not hold.

An object has no time and no place. It opens at its observation's, in its
own view, with its own target selected; one without a target leaves the
chart's selection as it was. A correction of the observation's time, place
or image link is seen by every object in it. While a bookmark holds
objects it keeps its observation time and its place, and its editor says
why.

A folder's fields apply to an object too. A field left empty stores nothing
and shows the observation's text, and the details mark each line that is
the observation's. The observation opens in the tree like a folder, the two
arrows order its objects, and deleting it says how many objects are deleted
with it.

In the folder table the default is unchanged: one row for each bookmark.
*Show objects* gives each object a row beneath its observation and adds an
*In observation* column. It lasts for the session.

The rulings in the owner's words, and what was built against each, are in
the [design record](../decisions/secondary-bookmarks.md). Three points
differ from the study's drawings and were accepted with the candidate:

- *In observation* is the second column, after *Title*, because *Title* is
  the one column that cannot be hidden.
- The observation's editor gained *Use the chart's place instead*, offered
  only when it holds objects. Without it a held place could not be
  corrected.
- An object without a target leaves the selection alone when opened.

Not in this sprint, as ruled: more than one level, and an object with a
time or place of its own.

## Compatibility with earlier libraries

**The format changed.** The first object makes the library format version
3, and it stays 3 after the last object is removed. A library without
objects is written exactly as before, in version 1 or 2; a test and the
packaged journey hold that.

**An earlier JUranometria refuses a version 3 library.** This was measured
on 2026-12-25 with the published 7.2.0 for macOS arm64, taken from the
release's own zip with its checksum verified:

- It reports the library as written by a newer version, shows none of it
  and accepts no change.
- It refuses to restore from a version 3 export.
- The file is byte-identical afterwards, both after 7.2.0's library code
  opened it and after the published application ran on its folder, and
  nothing was added to the folder.

The measurement's record is kept outside the repository, at
`~/juranometria-runs/runs/measure-766-7.2.0` on the owner's Mac.

**7.3.0 is not measured.** No published 7.3.0 build exists. It reads the
format with the same code as 7.2.0, so the same refusal is expected, but
that is an expectation and not a result. The interface's warning before
the first object says "JUranometria 7.3 or earlier", ahead of that
measurement. Nobody looked at the words 7.2.0 shows on its Bookmarks tab
for such a library; the checklist offered that as an optional step and no
observation was reported.

**The way back** is an export made before the first object: *Library ▸
Export Bookmarks…* first, *Restore from File…* later. The restore returns
the earlier format and keeps the replaced library beside it. The packaged
journey checks the restore byte for byte.

## Hands-on observations and verdict

**PASS**, the owner, 2026-12-26, macOS on Apple silicon, on the packaged
candidate `ff49734c`. The
[hands-on record](../manual-tests/766-secondary-bookmarks.md) gives the
scope.

- The verdict was given in the working session and recorded on the owner's
  instruction. The owner did not fill in the checklist box by box.
- Two checks carry an observation of their own and are ticked: *Add
  Object…* is disabled on a bookmark with a time and no place ("makes
  sense because that bookmark has no saved place"), and the warning before
  the first object, which the owner checked in a disposable library of
  their own, not the prepared test library.
- Every other step, 3 to 12 and the rest of 1 and 2, is marked *no
  individual observation reported*, with its boxes unticked. Those steps
  rest on the overall verdict: "The secondary-object workflow worked well."
- Not reported: whether *Open Image link* opened the browser, the look at
  the published 7.2.0, and the Norwegian wording.
- The macOS version and machine were not reported. Intel macOS, Windows and
  Linux were not tested by hand.
- After the acceptance the source gained two hooks for the photographer,
  new photographer surfaces and a packaged journey. Nothing the application
  does changed between `ff49734c` and the landed head `ed3cbc6c`.

## The Norwegian wording

Sixty-one Norwegian texts are new in this sprint. **None has been
reviewed.** The checklist lists each beside its English, and the generated
sheet `bookmarks-strings.md` says on its face that the words for objects
inside an observation are not reviewed.

## Qualification

Local qualification used Temurin 21.0.12.1+1 on head `ed3cbc6c`, on a plan
approved by the owner. Gates 1, 2, 5, 6 and 7 passed at the first attempt:
the suite found 2,870 tests, passed 2,858, failed none and aborted 12, none
of them unexplained; interface evidence was 9 of 9; packaged acceptance
printed `observed objects OK`, `folder table OK` and `bookmark fields OK`;
the archive built and verified; no provenance row moved. Gates 3 and 4 are
the canonical and portable evidence contracts recorded on the same clean
head in the pre-flight.

CI ran once on `ed3cbc6c` and every required job was green on the first
attempt. Nothing was rerun, locally or in CI. The automated Codex review
did not run; its workflow was skipped.

The landing `3092ab15` has the qualified base `9c1776c6` and the accepted
head `ed3cbc6c` as parents, and its tree `4dc74fe0` is the tree of CI's
trial merge `84b93c75` (`verify-merge-identity.sh`, 4 of 4 proven). See
[PR #768](https://github.com/Aha43/JUranometria/pull/768) for the
qualification table and
[#766](https://github.com/Aha43/JUranometria/issues/766) for the landing
record.

## What the automated record holds

- Two new test classes with 13 tests. `ObservedObjectsTest` (7) holds the
  model, the library operations and the document: who may hold objects,
  what an object reads from its observation, version 3 from the first
  object and after the last, a library without objects unchanged, export
  and restore, and a damaged object that leaves its bookmark kept exactly. `ObservedObjectsUiTest` (6) holds
  the tab, the dialog, the editor's lock and the table's rows. Neither
  opens a window.
- Four existing test classes used "version 3" as their example of a newer
  format and now use 99; six tests in them had failed on the new format.
- A packaged journey, `observedObjectsJourney()`, in every native image,
  printing `observed objects OK`: no object without a place, the format
  steps, an object read back after a restart at its observation's time and
  place, a corrected time seen by the object, a table row only when asked,
  and the earlier export restored.
- Evidence that moved: the Bookmarks tab and the folder table pictures in
  both languages; five new surfaces in each language (the tab on an
  object, Add Object, Edit Object, the observation's editor, the table
  showing objects); `bookmarks-strings.md`; one line of
  `control-explanations/measurements.md`; the test-evidence report and its
  hand-off count; two rows of the language ledger; fourteen provenance
  rows.
- Held by hand only: that the chart really shows an opened object's view
  and selection, and that the browser opens. The tests hold what is handed
  to the chart and to the link opener.
- [CHANGELOG.md](../../CHANGELOG.md) carries the reader's account under
  *Unreleased*, and the README names *Add Object…*.

## Remaining questions

1. **Which release carries this.** Main now holds 7.3.0's merged release
   commit `9c1776c6` and, after it, this feature under *Unreleased* with
   VERSION still 7.3.0. The 7.3.0 publication hold is in force. Whether
   7.3.0 is published from `9c1776c6` as merged, or the next release takes
   both, is the owner's. The interface's warning names "7.3 or earlier", so
   it assumes objects first ship after 7.3.
2. **7.3.0 against a version 3 library is unmeasured.** It can be measured
   only once a published 7.3.0 exists; the design record keeps a place for
   the result.
3. **The Norwegian words are unreviewed.** Sixty-one texts.
4. **The hands-on record is an overall verdict.** Most boxes are unticked,
   and *Open Image link* under an object was not reported as tried.
5. **Hand testing is on one platform.** Apple silicon macOS. CI builds and
   smoke-tests all four images, but nobody adds an object by hand there.
6. **A flaw older than this sprint was seen and left alone.** The English
   text for a whole-sky bookmark view doubles its apostrophe, so the reader
   sees two. It is not filed.
7. **#761 is open.** Until it is fixed, a local gate 1 passes only while
   the interface language stored on the machine is English.
8. **#765 is still open.** Its rulings are recorded and its design landed
   with #766; closing it is the owner's.
9. **#745 stays open** for the root cause of the Homebrew JDK crash. It did
   not touch this sprint: every run here used Temurin 21.0.12.1+1.

## Is road #750's scope delivered?

The road names three things, and all three have landed:

| The road's words | Landed |
|---|---|
| Folder-defined fields | 7.2.0, published 2026-12-20 (#752) |
| A table opened from a folder, flattening its subtree with time sorting and property columns | #758, in the merged and unpublished 7.3.0 |
| One level of secondary-object bookmarks under an observation, sharing the parent observation context and image while identifying their own target | #766, on main, unreleased |

The road's other terms are kept: bookmark creation is as quick as it was,
storage stays behind the library service, and the format is documented
with its versions. Two of the three features are not yet in a published
release. Things ruled out along the way (editing in the table, table
export, remembered table settings, a computed total, deeper nesting) are
not on the road and would be new proposals.

Whether that is the scope delivered, and whether to close #750 now or
after the features are published, is the owner's decision.

## Handover gate proposal and release boundary

Run gate 1 (full suite) and gate 7 (tree and provenance) on the eventual
handover commit using Temurin 21.0.12.1+1, with the stored interface
language checked to be English first (#761). The handover adds this review
document and nothing else. Gates 2 to 6 and the site build have no changed
inputs from it. The feature's integrated qualification is recorded on
PR #768.

After handover acceptance and approval of the gate plan, qualify the
handover, open its PR, run CI once and stop for a pinned merge. Any version
change, release PR, rehearsal, tag and publication remain separate release
decisions, and the 7.3.0 publication hold is not touched by this handover.
