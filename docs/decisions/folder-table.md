# The folder table — proposal for the owner's rulings (#757)

**Status:** proposal, not ruled. Road [#750](https://github.com/Aha43/JUranometria/issues/750), Sprint 64, proposed 7.3.0.
Study only: no production code changed. The pictures are a mock-up, drawn
by a throwaway program over the real `Library`, `Node` and `FolderFields`
classes of 7.2.0, so the rows, the inherited fields and the labels of
same-named fields are what the library service gives today. The window
itself, its words and its buttons are proposals.

## 1. The example

An imaging library. *Imaging* defines **Image link**, **Exposure** and
**Filter**. Inside it, *December 2026* defines its own **Filter** and
**Seeing**, and *Mosaics* defines **Panel**. Eight bookmarks: six
observations, one event (an occultation), one with no time, and one that
still keeps a value for a removed field (*Mount*).

## 2. The table, as assumed

Opened from the selected folder, in a window of its own: one row per
bookmark in the folder and every folder inside it.

![The table opened from Imaging](folder-table/1-imaging-default.png)

- **Order.** Newest saved time first; the bookmark without a time is last.
- **Time is.** *Observation* or *Event*, in a column of its own beside the
  time, so it can be read down the column and sorted.
- **Folder.** The path below the opened folder; a dash for a bookmark
  directly in it.
- **Fields.** The fields a bookmark directly in the opened folder has:
  its own and the ones it inherits (picture 6 shows inheritance).

Choosing a row shows its details and moves nothing. *Open* opens the
bookmark, as *Open* does on the Bookmarks tab.

![A row chosen](folder-table/2-row-chosen.png)

The details are the same text as on the Bookmarks tab, so everything a
bookmark holds is reachable from the table, including values for fields
the default columns do not show (here *Filter (December 2026)* and
*Seeing*).

## 3. Fields defined only in a subfolder

The default view does not show them, and says so in one line under the
table: *3 more fields are defined in folders inside this one.* *Columns…*
lists them under the folder that defines them, unticked:

![The Columns menu](folder-table/3-columns-menu.png)

Ticked, they become columns at the right. Two fields of the same name are
then labelled with their folders, by the same rule as the editor; they are
separate columns because they are separate fields.

![Two subfolder fields added](folder-table/4-subfolder-fields-added.png)

Measured on the mock-up (13-inch display, 1512 points wide): the default
eight columns need 1,094 points with the link column held to 200; with two
subfolder fields added, 1,381. Beyond that the table scrolls sideways. A
long address is cut with an ellipsis in its cell and is whole in the
details.

## 4. Sorting from the header

![Sorted by Exposure](folder-table/5-sorted-by-exposure.png)

A click on a header sorts by that column; again reverses. **A finding:**
field values are text, so a plain sort is alphabetical. *Exposure* above
runs 180, 20, 240, 60, 90 — correct as text, useless to a reader — and
rows without a value come first. See T-5.

## 5. Opened from a subfolder

![Opened from December 2026](folder-table/6-opened-from-december.png)

The inherited fields of *Imaging* are there with the folder's own, and the
two *Filter* fields are told apart from the start.

## 6. Retained values

![A kept value in the details](folder-table/7-kept-value-in-details.png)

A value kept for a removed field is not a column. It is in the row's
details as *Also kept*, as on the Bookmarks tab.

## 7. What it needs from the code

- **Format:** none. The table reads the library; with session-only
  settings it writes nothing, so 7.2.0 libraries open unchanged and 7.2.0
  opens a library used with the table.
- **Service:** nothing new to store. One read-only question — the rows of
  a folder's subtree with their folder paths — belongs beside
  `FolderFields`.
- **Interface:** one action on the Bookmarks tab for a selected folder; a
  dialog in the manner of the solar-system tables; the row/Open rule of
  *On This Page* (choosing never moves the chart).
- **Evidence:** a new photographed surface and new words in both
  languages; the Bookmarks tab's sheet moves with the new action.

## 8. Rulings asked

- **T-1 Where the action sits.** A fourth button on the Bookmarks tab
  (*Table…*, enabled for a folder), or an item in the *Library* menu?
  Recommended: a button, since it acts on the selected folder.
- **T-2 The top folder.** May the table be opened for *Bookmarks* itself,
  the whole library? Recommended: yes.
- **T-3 "Time is".** A column of its own (as drawn), or a word after the
  time in one column? Recommended: its own column.
- **T-4 Seconds.** The table shows minutes; the details show the saved
  time in full. Recommended: as drawn.
- **T-5 Sorting text that holds numbers.** Plain alphabetical, or a sort
  that reads runs of digits as numbers (20 before 180) with empty cells
  last in either direction? Recommended: the second.
- **T-6 Link actions.** (a) only through the chosen row: an *Open {field}*
  button per link, as drawn; (b) also a click on the cell. Recommended:
  (a) — a click that selects and a click that opens a browser should not
  be the same click.
- **T-7 Copying.** (a) none in the first version; (b) *Copy Row* and
  *Copy Table* as tab-separated text with the shown columns, as drawn.
  Recommended: (b); it is small, and it is the first step toward the
  export that is deferred.
- **T-8 The table and a changing library.** If a bookmark is edited on the
  tab while the table is open, the table follows at once. Recommended.
- **T-9 The first columns.** *Title* always shown; the others can be
  hidden for the session; *Show the First Columns Again* restores the
  default. Recommended as drawn.

Not in this sprint: editing in the table, exporting the table, remembered
table settings, and secondary-object bookmarks.
