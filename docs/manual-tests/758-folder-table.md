# Hands-on test — #758 The folder table

**Status:** PASS  
**Tester:** Arne Halvorsen (owner)  
**Date:** 2026-12-23 (testing on 2026-12-20, 2026-12-21 and 2026-12-23)  
**Issue:** [#758](https://github.com/Aha43/JUranometria/issues/758), road [#750](https://github.com/Aha43/JUranometria/issues/750); design and rulings in [folder-table.md](../decisions/folder-table.md)  
**Build under test:** unqualified candidate, branch `feature/758-folder-table`, commit `3d212d2d` (later commits change this checklist only). It replaces the first candidate, `334c4749`, on which the hidden dialog of step 11 was found by hand on 2026-12-21; steps 1 to 10 are otherwise unchanged by that fix. On the Mac: `~/juranometria-runs/j757/build/app-image/JUranometria.app`. Its *About* shows 7.2.0, because the version is not raised before the release.

**Use a test library, not your own.** The command below keeps the test's bookmarks in a folder of their own, `~/juranometria-table-test`, which starts with a small imaging library made for this test. Your real bookmarks are not read or changed.

```bash
JAVA_TOOL_OPTIONS="-Djuranometria.bookmarks.dir=$HOME/juranometria-table-test" ~/juranometria-runs/j757/build/app-image/JUranometria.app/Contents/MacOS/JUranometria
```

**The test library.** *Imaging* defines **Image link**, **Exposure** and **Filter**. Inside it, *December 2026* defines its own **Filter** and **Seeing**, and *Mosaics* defines **Panel**. Eight bookmarks under *Imaging*: six observations, one event, one with no time, and one (*Andromeda, wide*) that keeps a value for a removed field, *Mount*. One more bookmark, *Elsewhere*, is outside *Imaging*.

Tick a box only after observing the expected behaviour. Write what you saw under **Observation**, including anything unexpected, with a screenshot for a failed check. Do not troubleshoot during the test. A step you skip stays unticked; say so at the end.

## Platforms tested

Fill in one row for each platform actually used; leave the others as *not tested*.

| platform | version and machine | steps done | *Open Image link* opened the browser |
|---|---|---|---|
| macOS, Apple silicon | macOS 27.2.1, Apple M5 (Mac17,2) | 1 to 10 ticked by the owner; 11 by the owner's word, see there | yes (step 4 ticked by the owner) |
| macOS, Intel | not tested | | |
| Windows | not tested | | |
| Linux | not tested | | |

## 1. Opening the table

- [x] On the Bookmarks tab with nothing selected, or with a bookmark selected, *Table…* is disabled.
- [x] Select *Imaging* and press *Table…*: a window *Bookmarks in Imaging* opens with eight rows.
- [x] The Controller and the chart can still be used while the table is open.
- [x] Select *Bookmarks* at the top of the tree and press *Table…*: a second window lists nine rows, and its *Folder* column shows paths such as *Imaging ▸ December 2026*. Close it.

**Observation:**


## 2. The first view

- [x] The columns are Title, Time (UTC), Time is, Folder, Main object, Image link, Exposure, Filter.
- [x] The rows run from the newest time to the oldest, and *Heart, to frame*, which has no time, is last.
- [x] *Time is* says Observation or Event; *Pleiades, occultation* is the Event.
- [x] Times are shown to the minute.
- [x] Under the table a line says that three more fields are defined in folders inside this one.

**Observation:**


## 3. Rows do not move the chart

- [x] Click several rows, and move with the arrow keys: *Details* changes with the row, and the chart does not move.
- [x] *Details* for *Triangulum, tests* shows its time with seconds.
- [x] *Details* for *Andromeda, wide* shows *Mount* under *Also kept*; *Mount* is not a column.
- [x] *Open* (or Enter) on a row opens that bookmark on the chart, and the table says what happened. The table stays open.

**Observation:**


## 4. Links

- [x] On *Crescent, first light*, a button *Open Image link* is under the details. Nothing opened when you chose the row.
- [x] Pressing it opens the address in your browser. The chart does not move.
- [x] On a row with no image link there is no such button.

**Observation:**


## 5. Sorting

- [x] Click *Exposure*: the order is 20, 42 × 120 s, 60, 90, 180 × 120 s, 240 (each placed by its first number, not by a total), and the two rows with no exposure are last.
- [x] Click *Exposure* again: the order of the values turns, and the rows with no exposure are still last.
- [x] Click *Time (UTC)* until the newest is first: *Triangulum, tests* (18:40:50) is above *Crescent, first light* (18:40:10), though both show 18:40.
- [x] Click *Title* and *Folder*: they sort as you would expect.

**Observation:**


## 6. Columns

- [x] *Columns…* lists the table's own columns, then *Fields of Imaging*, then the fields of *December 2026* and of *Mosaics* under their folders, unticked. *Title* is not in the list.
- [x] Tick *Filter* under *December 2026*: there are now two columns, *Filter (Imaging)* and *Filter (December 2026)*, with different texts on *Crescent, first light*.
- [x] Tick *Panel* and *Seeing*: they appear; the line under the table about more fields is gone. The table scrolls sideways if it must.
- [x] Untick *Main object*: the column goes.
- [x] Drag a column heading to another place: the column moves.
- [x] Close the table and open it again for *Imaging*: your columns and your sort are as you left them (a dragged column is back in its own place).
- [x] *Columns… → Show the First Columns Again*: the first view is back, newest first.

**Observation:**


## 7. Copying

- [x] Choose a row, *Copy Row*, and paste into a text editor or a spreadsheet: one line, the shown columns in the order shown.
- [x] Sort by *Exposure*, hide a column, then *Copy Table* and paste into a spreadsheet: the headings and all rows arrive in columns, in the order and with the columns the table shows.

**Observation:**


## 8. The table follows the library

Keep the *Imaging* table open with *Crescent, first light* chosen.

- [x] On the Bookmarks tab, *Edit…* that bookmark and change its title: the row changes at once and is still the chosen row.
- [x] Add a bookmark to *December 2026*: a row appears.
- [x] Delete the bookmark you added: its row goes.
- [x] Open the table for *December 2026* instead: it shows that folder's bookmarks, with *Image link*, *Exposure*, both *Filter* columns and *Seeing* from the start.
- [x] Quit and start again with the same command: the library is as you left it, and nothing in it changed merely by using the table.

**Observation:**


## 9. Norwegian wording

The Norwegian words below have **not** been reviewed. Every one of them is listed, beside the English, in [bookmarks-strings.md](../studies/interface-language/bookmarks-strings.md) under *Norsk bokmål*: surface 5 (*Edit Folder, with its fields*), surface 6 (*Edit Bookmark, in a folder with fields*), surface 7 (*The folder table*) and *The table's Columns menu*. Set the interface to Norwegian to see them in place.

- [x] The folder table's words (surface 7 and the Columns menu) read naturally. Note any you would change, with the word you want.
- [x] The field words from 7.2.0 (surfaces 5 and 6, and *Details*) read naturally. Note any you would change.

Words I was least sure of, for a yes or a better word: *Tiden gjelder* (for *Time is*), *Hovedobjekt* (*Main object*), *Vis de første kolonnene igjen* (*Show the First Columns Again*), *Felt i {mappe}, inne i denne mappen*, *Kopier rad* / *Kopier tabell*.

**Wording to change:**


## 10. The dark theme

- [x] The table, its details and the *Columns…* menu are readable in the dark theme, with nothing clipped.

**Observation:**


## 11. A dialog while the table is open

On the first candidate, *Edit Folder* could end up hidden behind the table, and nothing answered until the table was dragged aside. Keep the *Imaging* table open, placed so that it covers the middle of the Controller.

- [x] On the Bookmarks tab, select *Imaging* and press *Edit…*: *Edit Folder* opens in front of the table.
- [x] Switch to another application, then come back by clicking on a row of the table: the table comes forward and still answers (rows can be chosen, a heading sorts, the window can be moved or closed).
- [x] With *Edit Folder* still open, choose a row and press *Open* in the table: *Edit Folder* comes forward and the chart does not move.
- [ ] Click on the Controller: *Edit Folder* comes forward.
- [ ] Change a field name in *Edit Folder* and save: the table's heading follows.
- [ ] With no dialog open, *Open* in the table opens the bookmark on the chart as before.

**Observation:** Recorded by Claude on the owner's instruction, 2026-12-23. The file the owner saved was an older copy without this step, so the boxes here were not ticked by hand. Asked whether the step had been tried on the new build, described to them as "open the table, press *Edit…*, switch to another app, come back by clicking a table row, then press *Open* in the table", the owner answered: "Yes, step 11 worked, record PASS and commit". The three boxes that description covers are ticked on that word. The other three are left unticked, because the record does not show that they were tried.


## Not tested in this record

List here anything above that was skipped, and why.

- Step 11, last three boxes (a click on the Controller, a saved field name followed by the table, *Open* with no dialog): not recorded as tried by hand. The last is the same act as the last box of step 3, which the owner ticked. All three were seen in Claude's own run of the fixed classes on 2026-12-22, recorded on [#758](https://github.com/Aha43/JUranometria/issues/758#issuecomment-7930218653); that run is not a hands-on observation.
- The ticks of steps 1 to 10 were saved in one sitting on 2026-12-23 from a copy of this file that still named the first candidate. The owner tested the first candidate `334c4749` on 2026-12-20 and 2026-12-21 and the second, `3d212d2d`, on 2026-12-23; which box was observed on which is not recorded. The fix between them touches only how the table window stands to blocking dialogs and what *Open* does while one is open.
- No **Observation** was written for steps 1 to 10.
- Step 9: both boxes are ticked and no word is noted for change, so no Norwegian wording is changed.
- Windows, Linux and macOS on Intel: not tested.


## Verdict

Replace `DRAFT` below and at the top with exactly one of `PASS`, `FAIL` or `INCOMPLETE`.

**PASS**

**Overall observation:** The owner, in the session on 2026-12-23, after the last round: "All tested, all good." On 2026-12-21, of the first candidate: "extremely pleased with the table work". The one failure found by hand, *Edit Folder* hidden behind the table on 2026-12-21, is fixed in `3d212d2d` and is step 11.
