# JUranometria 7.3.0 handover — the folder table

Sprint 64 covers the second feature on the Observing Library road (#750).
The design (#757, ruled T-1 to T-9) and the implementation (#758) landed
together in PR #760 as `2bd6838e`. This handover (#759) is for the proposed
7.3.0 release.

## What shipped

*Table…* on the Bookmarks tab opens a window for the selected folder, the
library root included. It lists every bookmark in that folder and the
folders inside it, one to a row, newest saved time first, with the folder's
fields as columns.

Choosing a row shows the bookmark's details and never moves the chart.
*Open* opens the bookmark, and *Open* followed by a link field's name hands
that link to the browser. A heading sorts: digit runs are read as numbers,
empty cells stay last in both directions, and the time sorts on the full
saved instant although it is shown to the minute. *Columns…* shows and hides
every column but Title, offers the fields that only a folder inside this one
defines, and restores the first view. *Copy Row* and *Copy Table* give
tab-separated text of the shown columns in the shown order. The table
follows the library as it changes and keeps the chosen bookmark.

The table only reads. What is arranged in it lasts until the application
quits. The rulings in the owner's words, and what was built against each,
are in the [design record](../decisions/folder-table.md).

Not in this sprint, as ruled: editing in the table, exporting the table to
a file, remembered table settings, sorting by a computed total, and
secondary-object bookmarks.

## Compatibility with 7.2.0 libraries

The library format is unchanged: no new format version, and nothing new is
written. A library used with this version is still one 7.2.0 writes and
reads, and the rules of 7.2.0 for version 1 and version 2 libraries, export
and restore stand as they were.

The record for this is the packaged journey, which opens the table over a
library with fields and checks that the document is byte for byte what it
was. The owner ticked the same thing by hand in step 8 of the checklist
("nothing in it changed merely by using the table"). The published 7.2.0
application was not run by hand on a library after the table had been used
on it; that rests on the unchanged format.

## Hands-on observations and verdict

**PASS**, the owner, 2026-12-23, macOS 27.2.1 on Apple silicon. The
[hands-on record](../manual-tests/758-folder-table.md) gives the scope.

- Steps 1 to 10 hold 37 boxes, all ticked by the owner. No observation text
  was written for them.
- One failure was found by hand, on the first candidate `334c4749` on
  2026-12-21: with *Edit Folder* open, leaving the application and coming
  back by a click on the table put the table in front of the dialog that
  blocked it, and nothing answered until the table was dragged aside. No
  exception and no deadlock were involved. The fix is in `3d212d2d`: the
  table stands outside blocking dialogs, and its *Open* brings an open
  dialog forward instead of moving the chart.
- Step 11 covers that fix with six boxes. Three are ticked on the owner's
  word ("Yes, step 11 worked"). Three are unticked, because the record does
  not show that they were tried by hand.
- The record does not say which box was observed on which of the two
  candidates.
- *Open Image link* opened the browser (step 4). Intel macOS, Windows and
  Linux were not tested by hand.
- The owner's words: "All tested, all good", and of the first candidate,
  "extremely pleased with the table work".

## The Norwegian wording review

The owner, who reads the language, ticked both boxes of step 9 with the
interface in Norwegian: the folder table's words, and the field words from
7.2.0 that were left unreviewed there. No word was noted for change, so
`nb-NO.properties` is as built. The five phrases the checklist singled out
as least certain drew no comment.

The generated sheet `bookmarks-strings.md` still says on its face that the
words for folder fields (#752) and the folder table (#758) are "not yet
reviewed". That sentence was not changed in this sprint. It is the first
remaining question below.

## Qualification

Local qualification used Temurin 21.0.12.1+1 on head `ba61e040`, on a plan
approved by the owner. Gates 1, 2, 5, 6 and 7 passed there: the suite found
2,857 tests, passed 2,812, failed none and aborted 45 on keyboard focus;
interface evidence was 9 of 9; packaged acceptance printed `folder table OK`
and `bookmark fields OK`; the archive built twice; no provenance row moved.
Gates 3 and 4 are the canonical and portable evidence contracts recorded on
the same clean head in the pre-flight.

Two stops are on the record:

- **A first run of the plan stopped at gate 1 with eight failures.** Five
  tests in `StartupFailureTest`, two in `StartupFailureCompositionTest` and
  one in `PreferenceUpgradeTest` expect the English launch-failure message
  and got the Norwegian one, because the application had been switched to
  Norwegian on this machine for step 9 and those tests read the stored
  language. The change touches none of that code. The owner set the
  language back and authorized one more run, which passed. The dependence
  is older than this sprint and is filed as #761.
- **One CI job got no runner on the first attempt.** `image (macos-15,
  macos-arm64)` was never acquired by a hosted runner, ran no step and left
  no log; `smoke-cross-architecture` was skipped with it. The owner
  authorized one rerun of that job only. It passed, and the smoke job then
  ran and passed. Nothing else was rerun.

The landing `2bd6838e` has the qualified base `7faafd6c` and the accepted
head `ba61e040` as parents, and its tree `008a2db6` is the tree of CI's
trial merge `fb1be8a2` (`verify-merge-identity.sh`, 4 of 4 proven). See
[PR #760](https://github.com/Aha43/JUranometria/pull/760) for the
qualification table and [#758](https://github.com/Aha43/JUranometria/issues/758)
for the landing record.

## What the automated record holds

- One new test class, `FolderTableTest`, with 14 tests: rows and order,
  columns and the menu, same-named fields, the library root, sorting with
  blanks last both ways, selection opening nothing, link and *Open* as
  separate acts, kept values, copying, following the library, session
  settings and restoring, and the table beside a blocking dialog. It opens
  no window.
- A packaged journey, `folderTableJourney()`, in every native image,
  printing `folder table OK`. It also checks that the library document is
  unchanged.
- Evidence that moved: `bookmarks-strings.md` with three new surfaces in
  both languages (the folder window with fields, the bookmark window with
  fields, the table) and the *Columns…* menu; the Bookmarks tab picture in
  both languages, for the new button; one line of
  `control-explanations/measurements.md`; the test-evidence report; one row
  of the language ledger's manual review.
- The order of the windows around a blocking dialog is held by hand only,
  in step 11. The tests hold the setting and the yielding.
- [CHANGELOG.md](../../CHANGELOG.md) carries the reader's account under
  *Unreleased*, and the README names the table. VERSION is still 7.2.0.

## Remaining questions

1. **The sheet still says the Norwegian words are unreviewed.** The owner's
   review is recorded in the checklist. Saying so on the sheet means
   changing its generator and regenerating it, which moves evidence and the
   jar and so needs a gate plan of its own. Whether to do that before
   7.3.0, or to let the checklist stand as the record, is the owner's.
2. **Three boxes of step 11 are unticked.** A click on the Controller with
   a dialog open, a saved field name followed by the table's heading, and
   *Open* with no dialog. The last is the same act as a box the owner
   ticked in step 3.
3. **Hand testing is on one platform.** Apple silicon macOS. CI builds and
   smoke-tests all four images, but nobody uses the table by hand there.
4. **#761 is open.** Until it is fixed, a local gate 1 passes only while
   the interface language stored on the machine is English.
5. **#757 is still open.** Its rulings are recorded and its design landed
   with #758; closing it is the owner's.
6. **An exception inside the JDK appeared once in the application log**
   (`JTableHeader` accessibility, `getLocationOnScreen`), provoked by an
   accessibility inspection script during the investigation of the hidden
   dialog, not by ordinary use. It is noted on #758 and nothing was
   changed for it.
7. **#745 stays open** for the root cause of the Homebrew JDK crash. It
   did not touch this sprint: every run here used Temurin 21.0.12.1+1.

## The later secondary-object sprint

It stays under road #750 and gets its own planning checkpoint. It is not
designed and not filed as an issue.

**One level of secondary-object bookmarks under an observation.** They
share the parent's observation context and image and name their own target.

What this sprint leaves ready: the table takes its rows from one place
(`FolderRows`) and its columns from the field rule *Edit* uses, so a new
kind of row has one place to enter. What it leaves open, on top of the
questions 7.2.0 recorded (whether a secondary bookmark inherits the
parent's field values or holds its own, and a format version 3): whether a
secondary bookmark is a row of its own in the table or is shown with its
parent, and how it sorts beside it.

The other things ruled out of this sprint (editing in the table, table
export, remembered settings, a computed total) are not planned on the road
and would be new proposals.

## Handover gate proposal and release boundary

Run gate 1 (full suite) and gate 7 (tree and provenance) on the eventual
handover commit using Temurin 21.0.12.1+1, with the stored interface
language checked to be English first (#761). The handover adds this review
document and nothing else. Gates 2 to 6 and the site build have no changed
inputs from it. The feature's integrated qualification is recorded on
PR #760.

After handover acceptance and approval of the gate plan, qualify the
handover, open its PR, run CI once and stop for a pinned merge. The version
bump and release PR, rehearsal, local annotated tag, tag push and public
verification remain separate release decisions.
