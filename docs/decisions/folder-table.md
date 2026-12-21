# The folder table (#757, built in #758)

**Status:** ruled by the owner on 2026-12-20
([#757](https://github.com/Aha43/JUranometria/issues/757#issuecomment-7888786634));
built in [#758](https://github.com/Aha43/JUranometria/issues/758). Road
[#750](https://github.com/Aha43/JUranometria/issues/750), Sprint 64,
proposed 7.3.0.

A folder's bookmarks can be read as a table: one row for each bookmark in
the folder and the folders inside it, with the folder's fields as columns.
The table reads the library and writes nothing; the library's format is
unchanged, so a library used with the table opens in 7.2.0 as before.

## 1. Rulings

| | ruled | in the owner's words |
|---|---|---|
| T-1, T-2 | *Table…* is a button on the Bookmarks tab, for the selected folder; with *Bookmarks* itself selected it is the whole library. | "Put Table… on the Bookmarks tab for the selected folder, including the library root." |
| T-3, T-4 | *Time is* (Observation or Event) is its own column. The table shows the time to the minute; *Details* shows the recorded time in full; sorting uses the saved instant. | "Keep Time is as a separate column. Show time to the minute in the table and the full recorded time in Details. Sort on the full saved instant." |
| T-5 | Field values sort as text in which runs of digits are compared as numbers. Rows with nothing in the column are last in either direction. Rows that compare equal keep the table's first order. | "Use natural text sorting for field values, comparing digit runs numerically. Keep blanks last in both directions and use a consistent order for ties." |
| T-6 | A link is opened by an *Open {field}* button for the chosen row. *Open* (the bookmark, on the chart) is a separate action. Choosing a row moves nothing. | "Offer Open {field} for the selected row. Keep Open Bookmark a separate action so browsing rows never moves the chart." |
| T-7 | *Copy Row* and *Copy Table* copy the shown columns in the order shown, tab-separated. *Copy Table* includes the headings and follows the current sort. | "Copy the visible columns in their displayed order as tab-separated text. Copy Table includes the headers and follows the current row sort." |
| T-8 | The table follows the library. The chosen bookmark stays chosen, by identity, while it is still under the folder. | "Refresh when the library changes. Preserve the selected bookmark by identity while it remains in the subtree." |
| T-9 | *Title* is always shown. Other columns can be hidden or shown for the session; *Show the First Columns Again* restores them. | "Keep Title visible. Let the other columns be shown or hidden for the session, with a restore-defaults action." |
| | Fields defined only in a folder inside the opened one are offered in *Columns…*; values kept for a removed field are in *Details*. | "Keep subfolder-only fields available through Columns… and retained values in Details." |

On T-5 the owner added that *Exposure* written as plain numbers sorts 20,
60, 90, 180, 240, that `42 × 120 s` is text with numeric parts, and that
"computing and sorting by total exposure would be a separate feature." No
total is computed.

Accepted as assumed, without a ruling of their own: the table is a window
of its own; the first order is newest saved time first with untimed
bookmarks last; the first columns are Title, Time (UTC), Time is, Folder,
Main object and the fields a bookmark directly in the opened folder can
have, inherited ones included; two fields of one name are separate columns
labelled with their folders; table settings last for the session only.

Not in this sprint: editing in the table, exporting the table to a file,
remembered table settings, sorting by a computed total, and
secondary-object bookmarks (still on road #750).

## 2. As built

The window, photographed from the application's own classes in both
languages, is surface 7 of
[bookmarks-strings.md](../studies/interface-language/bookmarks-strings.md),
with every word it says and the *Columns…* menu listed beneath it.

![The folder table](../studies/interface-language/bookmarks-en-7-table.png)

- **Rows** (`FolderRows`): the bookmarks of the folder's subtree, newest
  saved time first, untimed last, otherwise in the library's order. That
  order is also what ties fall back to under any sort.
- **Columns:** the five of the table itself, then the fields in reach of
  the opened folder (`FolderFields.in`, the rule *Edit* uses), then, only
  when ticked in *Columns…*, the fields of folders inside it, each listed
  under its folder. A line under the table says how many such fields are
  not shown. A column is headed *Name (Folder)* only while another shown
  column has the same name.
- **Folder** is the path below the opened folder, and empty for a bookmark
  directly in it. The proposal drew a dash there; an empty cell is used so
  that it sorts last like every other empty cell.
- **Sorting** (`NaturalOrder`): digits as numbers, letters without regard
  to case, and one fixed order for texts that differ only in case or
  leading zeros. The Time column sorts on the instant, so two bookmarks in
  the same minute are still in order.
- **Details** is the text of the Bookmarks tab's *Details* for the chosen
  bookmark, from the same code, so kept values appear as *Also kept* and
  the time is in full.
- **Open** and Enter open the chosen bookmark on the chart and report in
  the table's own message line. *Open {field}* buttons appear for each
  link of the chosen row that holds a web address, by the 7.2.0 rule.
- **Copying:** tabs and line breaks inside a value become spaces, so a
  row is always one line.
- **Session settings:** shown columns and the sort are kept per folder
  while the application runs, in memory only. Column widths and a dragged
  column order are not kept.
- **A folder that goes away:** the open table says the folder is no longer
  in the library and empties; it does not close itself.
- **Blocking dialogs:** the table is never blocked by one (*Edit Folder*,
  *Edit Bookmark*, a question). Found by hand on the first candidate: with
  *Edit Folder* open, leaving the application and coming back by a click
  on the table put the table in front of the dialog that blocked it, and
  nothing answered until the table was dragged aside. macOS raises a
  blocked window on such a click and tells the application nothing, so the
  order cannot be put right afterwards. The table only reads, so it stays
  in use and follows what the dialog saves. Its one act on the chart
  yields: while a blocking dialog is open, *Open* brings that dialog
  forward and leaves the chart alone. *Open {field}* and copying still
  work. The order of the windows is checked by hand, in step 11 of
  the hands-on checklist; the tests hold the setting and the yielding.

Held by `FolderTableTest` (rows and order, columns and the menu, same-named
fields, the library root, sorting with blanks last both ways, selection
opening nothing, link and Open as separate acts, kept values, copying,
following the library, session settings and restoring, staying in use
beside a blocking dialog and leaving the chart alone then) and by the packaged
journey *folder table OK* in `PackagedAcceptanceMain`, which also checks
that the library document is byte for byte unchanged.

## 3. The study the rulings were made on

The pictures below are the mock-up from the #757 checkpoint, drawn by a
throwaway program over the 7.2.0 library classes. They are kept as the
record of what was ruled on; where they differ from section 2, section 2
is what was built.

### The example

An imaging library. *Imaging* defines **Image link**, **Exposure** and
**Filter**. Inside it, *December 2026* defines its own **Filter** and
**Seeing**, and *Mosaics* defines **Panel**. Eight bookmarks: six
observations, one event (an occultation), one with no time, and one that
still keeps a value for a removed field (*Mount*).

### The table, as assumed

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

### Fields defined only in a subfolder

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

### Sorting from the header

![Sorted by Exposure](folder-table/5-sorted-by-exposure.png)

A click on a header sorts by that column; again reverses. **A finding:**
field values are text, so a plain sort is alphabetical. *Exposure* above
runs 180, 20, 240, 60, 90 — correct as text, useless to a reader — and
rows without a value come first. Ruled by T-5.

### Opened from a subfolder

![Opened from December 2026](folder-table/6-opened-from-december.png)

The inherited fields of *Imaging* are there with the folder's own, and the
two *Filter* fields are told apart from the start.

### Retained values

![A kept value in the details](folder-table/7-kept-value-in-details.png)

A value kept for a removed field is not a column. It is in the row's
details as *Also kept*, as on the Bookmarks tab.
