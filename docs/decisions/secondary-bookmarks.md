# Secondary-object bookmarks (#765, built in #766)

**Status:** ruled by the owner on 2026-12-25 (recorded on
[#765](https://github.com/Aha43/JUranometria/issues/765)); built in
[#766](https://github.com/Aha43/JUranometria/issues/766). Road
[#750](https://github.com/Aha43/JUranometria/issues/750), Sprint 65.

**Accepted by hand** on 2026-12-26: the owner's verdict on the packaged
candidate `ff49734c` is PASS on macOS, Apple silicon, recorded in
[766-secondary-bookmarks.md](../manual-tests/766-secondary-bookmarks.md).
The behaviour as tested stands, including the three points where the build
differs from the study's drawings: the place of *In observation*, the box
for the chart's place, and what opening an object without a target selects.

One frame, several things in it worth finding again. An observation - a
bookmark with an observation time and a place - can hold **objects**: each
has its own title, view, note and field values, and optionally the object it
is. An object has no time and no place; it is read at its observation's.

## 1. Rulings

| | ruled | in the owner's words |
|---|---|---|
| S-1 | Only a bookmark with an observation time **and a saved place** holds objects. It keeps both while it holds any. | "require a saved place as well as an observation time before adding the first object. A child should reopen at the observation's actual time and place." |
| S-2 | The target is optional. | "Keep the optional target so a saved view can mark something outside the atlas catalogue." |
| S-3 | An object keeps its own view, the chart's when it is added. | accepted as proposed |
| S-4 | A field the object has no text for shows the observation's. An object cannot say "empty here". | accepted as proposed |
| S-5 | The folder table keeps one row per observation. A session-only *Show objects* option gives the objects rows of their own, with the *In observation* column. | "keep the existing folder table as the default, with one row per observation. Add a session-only "Show objects" option. When enabled, show the object rows and the "In observation" column." |
| S-6 | In the default time sort an observation's objects are directly beneath it, in their stored order. | "In the default time sort, put each observation's objects directly beneath it in their stored order. Show what happens when the reader sorts another column." |
| S-7 | One level. Objects follow their observation. Deleting an observation says that it and its N objects are deleted together. No moving an object to another observation. | "Keep the one-level limit. For parent deletion, explicitly say that the observation and its N objects will be deleted together." |
| S-8 | An object opens at the observation's time and place, in its own view, with only its target selected. Edits of the observation's time, place or image link are seen when its objects open. | "Check that editing the parent's time, place or image link is reflected when opening its objects." |
| S-9 | Format version 3, from the first object, kept after the last is removed. | "upgrade to v3 with the first object and retain v3 after the last object is removed. Verify that the published 7.2.0 app refuses the v3 library and leaves it untouched. Record the 7.3.0 result separately once that build can be tested. Check export and restore, and document how to go back using a pre-upgrade export." |
| S-10 | The interface word is *Object*. | accepted as proposed |

On S-9 the owner added: "It follows the folder-fields decision: an older
JUranometria should clearly refuse a library it can't fully represent. The
published builds should prove that refusal and file preservation before we
claim them."

Not in this sprint: more than one level, an image stored or shown by the
atlas, moving an object between observations or out into a folder, editing
in the table, table export.

## 2. As built

**The model.** `Node.Bookmark` gains `objects`, a list of `ObservedObject`
(id, title, view, optional target, optional note, values) in the reader's
order. A bookmark that holds objects must have an observation time and a
place; the record refuses to exist otherwise, so no edit can leave objects
without them. `ObservedObject.opening(observation)` is the object as the
chart opens it and the table lists it: the observation's time and place, the
object's own view, its target as the one subject and main object, and the
values it shows. Nothing of the observation is copied into the object, so an
edit of the observation is seen by its objects at once.

**On the Bookmarks tab.** An observation that holds objects opens in the
tree like a folder and keeps its bookmark icon and its ◷. *Add Object…* is
enabled for a chosen bookmark with an observation time and a place, and says
why not otherwise. *Open*, *Edit…*, *Delete…* and the two arrows act on a
chosen object: the arrows move it among the objects of its own observation.
An object's details name its observation and mark every line taken from it:
the time, the place, and each field the object has no text of its own for.
*Open {field}* under an object opens the observation's link where the object
has none of its own.

**Opening an object.** The chart goes to the observation's time and place
and the object's view. An object with a target has that target selected, and
nothing else. An object without one, marked by its view alone, leaves the
chart's selection as it was, as a bookmark without a main object does; the
owner accepted this as tested.

**Add Object… and Edit.** The observation, its time and its place are stated
and cannot be changed. *Object* offers the objects selected on the chart,
the lead first, and *None: marked by its view alone*. The title is proposed
from the chosen object and never replaces one the reader typed. The view is
the chart's on adding; on editing the saved view stays unless *Use the
current view instead* is ticked. A field left empty shows the observation's
text in grey and stores nothing. When the library is still format 1 or 2 the
dialog says, before the first object is saved, that the library can then no
longer be opened by JUranometria 7.3 or earlier.

**Editing the observation.** While it holds objects, *Include chart time*,
*Observation time* and *Include place* are ticked and held, with the reason.
The instant can be corrected. One box was added so that the place can be
corrected too, which the editor had no way to do for any bookmark: *Use the
chart's place instead*, offered only for an observation that holds objects.

**Deleting.** An object: *Delete the object {title} from the observation
{title}?* An observation that holds objects: *Delete the observation {title}
and the N objects bookmarked in it? They are deleted together.*, confirmed
with *Delete the observation and its objects*.

**In the folder table.** As in 7.3.0 until *Show objects* is ticked, beside
*Columns…*. Ticked, each object is a row beneath its observation and *In
observation* is the second column, after *Title* (drawn first in the study;
*Title* stays first because it is the one column that cannot be hidden). An
object's row shows the observation's time, the object's target under *Main
object*, and for each field the text the details show. The heading counts
both: *3 bookmarks and 2 objects inside observations*. Sorted by another
column, an object is a row among the others and *In observation* says where
it belongs; rows that compare equal keep the first order, so with the time
sorted either way an observation is still followed by its own objects. The
choice lasts for the session, with the folder's other table choices.

## 3. The format, older versions and the way back

A bookmark gains one optional member, `objects`:

```json
"objects": [
  { "id": "…", "title": "The little galaxy",
    "view": { "ra": 250.08, "dec": 36.83, "field": 1 },
    "target": { "kind": "deep-sky", "id": "NGC 6207" },
    "note": "Edge-on, easy",
    "values": [ { "id": "…", "value": "spindle" } ] } ]
```

An object has no `time` and no `place`. Its `id` is one of the library's
ids. `target`, `note` and `values` are written only when present.

A library becomes **version 3** in the change that first adds an object and
stays version 3 after the last one is removed. A library that has never held
an object is written exactly as before, byte for byte. In a version 1 or 2
document `objects` is an unknown member, as it always was: the bookmark is
kept exactly and shown as needing attention. A version 3 bookmark whose
objects could not be shown - no observation time, or no place - is kept
whole in the same way.

**Older versions.** Measured on 2026-12-25 with the published 7.2.0 for
macOS arm64 (the release's own zip, its checksum verified) and a version 3
library written by this build: an observation with two objects, in a folder
with fields.

- 7.2.0 reports the library as written by a newer version, shows none of it
  and accepts no change to it. Restoring from a version 3 export is refused
  with "the file was written by a newer JUranometria (bookmark format
  version 3)".
- The file is left untouched: the same bytes after 7.2.0's own library code
  opened it and was asked to change it, and after the published application
  ran on that folder and was stopped. Nothing was added to the folder.
- The same 7.2.0 opens the same library without objects, in version 2, and
  changes it as before.

Not looked at in that measurement: the words on 7.2.0's Bookmarks tab; the
hands-on checklist has a step for them. **7.3.0 is not measured**: no
published 7.3.0 build exists yet. Its result is recorded here separately
once one can be tested.

**The way back.** Export the library (*Library ▸ Export Bookmarks…*) before
adding the first object; the dialog's notice is the moment to do it. That
file is the library in its earlier format. *Library ▸ Restore from File…*
with it puts the library back as it was, version included, and keeps the
version 3 library beside it as `bookmarks-before-restore-….json`. Objects
added after the export are not in it. An export made after the first object
is version 3 and is refused by an older JUranometria like the library
itself.

## 4. The study the rulings were made on

The pictures below are the mock-up the rulings were made on, drawn by a
throwaway program before anything was built. Where a ruling differs from
what is drawn, section 1 and section 2 are what was built: the table shows
objects only with *Show objects* ticked, and *In observation* is the second
column.

### The example

*Imaging* defines **Image link**, **Exposure** and **Filter**. Inside it,
*Galaxy season 2027* defines **Notes on object**. Two wide-field
observations hold objects: *Markarian's Chain, wide field* holds three and
*Leo Triplet* holds two. Three ordinary bookmarks stand beside them: an
observation, an event and one with no time.

### What a secondary object is

One frame, several things in it worth finding again. The observation is
the bookmark there is today: the frame's view, time, place, image link and
exposure. A secondary object is a bookmark **inside** that observation for
one thing in the frame.

| | The observation | A secondary object |
|---|---|---|
| title | its own | its own |
| target | subjects, one primary | **one object, required** |
| view | its own | its own: the chart when it was added |
| note | its own | its own |
| time, place | its own | **the observation's, never stored** |
| field values | its own | its own where entered, otherwise the observation's |

What it adds over one more subject on the observation: a title, a note, a
view that frames it, field values that can differ, and a row of its own in
the folder table. A reader who only wants the object selected when the
observation opens still adds a subject, as today.

One level: a secondary object holds nothing under it.

### On the Bookmarks tab

An observation with objects opens in the tree like a folder. It keeps its
bookmark icon and its ◷.

![An observation chosen](secondary-bookmarks/1-tab-observation-chosen.png)

- **Add Object…** is enabled when an observation is chosen. Its details
  gain one line with the count.
- *Open*, *Edit…* and *Delete* act on the chosen entry as they do now.
  ↑ and ↓ reorder an object among the objects of its observation.

![An object chosen](secondary-bookmarks/2-tab-object-chosen.png)

The details of an object say which observation it is in, and mark every
line it takes from the observation: the time, the place, and each field
it has no value of its own for. Here *Image link*, *Exposure* and *Filter*
are the observation's and *Notes on object* is its own. *Open Image link*
opens the observation's image.

**Moving and deleting.** The objects go where the observation goes. Moving
the observation to another folder moves them with it; the field rule of
7.2.0 then applies to each of them as it does to the observation (a value
whose field is out of reach is kept with its last name). Deleting an
observation that holds objects asks first and names the count. An object
is not moved to another observation or out into a folder in this sprint.

**The observation's time.** *Add Object…* is offered only for a bookmark
whose time is an observation. If the reader later edits such a bookmark so
that it no longer has an observation time, the edit is refused while it
holds objects, with the reason. See S-1.

### Adding an object

With the observation open on the chart, the reader selects the object,
frames it, chooses the observation on the tab and presses *Add Object…*.

![Add Object](secondary-bookmarks/3-add-object.png)

- The observation, its time and its place are shown and cannot be changed
  here.
- **Object** is the chart's selection. With nothing selected, *Add* is
  disabled with the reason. See S-2 for an object the atlas does not hold.
- **View** is the chart as it stands.
- **Fields** are the ones in reach of the observation. An empty field
  shows the observation's value in grey and stores nothing.

### Opening an object

*Open* sets the chart to the observation's time and place, shows the
object's own view and selects its target. Nothing else of the observation
is selected. If the target is no longer known to the atlas, the opener
says so as it does for any subject today.

### In the folder table

Each object is a row of its own.

![The table with objects](secondary-bookmarks/4-table-rows.png)

- **In observation** is a new first column, empty for an ordinary
  bookmark and naming the observation for an object. It can be hidden like
  the others.
- **Time** is the observation's. In the default order an observation is
  followed by its objects, in their order on the tab.
- **Main object** is the object's target.
- **Fields** show the value the details show: the object's own, otherwise
  the observation's. The table does not mark which; the details do.
- The heading counts both kinds.

![Sorted by Main object](secondary-bookmarks/5-table-sorted-by-main-object.png)

Sorted by any column, objects sort as rows among the others, and *In
observation* still says where each belongs. This is the case for rows of
their own: a reader can find every frame that holds M 87 by one click on
*Main object*.

*Open* on an object's row opens the object. *Copy Row* and *Copy Table*
copy what is shown, the new column included.

