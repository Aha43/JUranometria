# Secondary-object bookmarks — proposal for the owner's rulings (#765)

**Status:** proposal, not ruled. Road [#750](https://github.com/Aha43/JUranometria/issues/750), Sprint 65.
Study only: no production code changed. The pictures are a mock-up, drawn
by a throwaway program. The folders, the fields, the observations and the
inherited fields come from the real `Library`, `Node` and `FolderFields`
classes of main `9c1776c6`. A bookmark cannot hold anything under it in
that model, so the secondary objects are the mock program's own record,
held beside the library. Every window, word and button is a proposal.

The owner gave no starting assumptions for this sprint. Each section says
what is proposed and section 9 lists the rulings asked, with the options.

## 1. What the model holds today

- **A bookmark is a leaf.** Only a folder has children.
- **A bookmark already holds several subjects**, one of them the primary.
  Opening it selects them. A subject is an identity and nothing else: it
  has no title, no note, no view and no field values of its own.
- **There is no image in the model.** An image is the value of a Link
  field (`http` or `https`) that a folder defines.
- **The time belongs to the bookmark**, with its purpose: an observation
  or an event. So does the place.
- **The format is version 1, or version 2 once a library holds a field.**
  An older JUranometria refuses a newer version whole and leaves it
  untouched; inside a version it reads, a record with a member it does not
  know is kept exactly and shown as needing attention.

## 2. The example

*Imaging* defines **Image link**, **Exposure** and **Filter**. Inside it,
*Galaxy season 2027* defines **Notes on object**. Two wide-field
observations hold objects: *Markarian's Chain, wide field* holds three and
*Leo Triplet* holds two. Three ordinary bookmarks stand beside them: an
observation, an event and one with no time.

## 3. What a secondary object is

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

## 4. On the Bookmarks tab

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

## 5. Adding an object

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

## 6. Opening an object

*Open* sets the chart to the observation's time and place, shows the
object's own view and selects its target. Nothing else of the observation
is selected. If the target is no longer known to the atlas, the opener
says so as it does for any subject today.

## 7. In the folder table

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

## 8. The format, and older versions

Proposed stored form: an observation gains one optional member,
`objects`, a list in the reader's order.

```json
{ "type": "bookmark", "id": "…", "title": "Markarian's Chain, wide field",
  "view": { "ra": 186.5, "dec": 13, "field": 4 },
  "subjects": [ { "kind": "deep-sky", "id": "NGC 4406" } ],
  "primary": { "kind": "deep-sky", "id": "NGC 4406" },
  "time": { "instant": "2027-03-09T22:14:00Z", "purpose": "observation" },
  "place": { "latitude": 59.913, "longitude": 10.752 },
  "values": [ { "field": "…", "value": "https://example.org/images/markarian-wide.jpg" } ],
  "objects": [
    { "id": "…", "title": "The Eyes",
      "view": { "ra": 186.94, "dec": 13.01, "field": 0.5 },
      "target": { "kind": "deep-sky", "id": "NGC 4438" },
      "note": "Tidal tail just visible to the north.",
      "values": [ { "field": "…", "value": "faint outer arms, needs more time" } ] } ] }
```

(The spelling of `place` and `values` above is illustrative; the build
uses what version 2 writes.) An object has no `time` and no `place`.

Two ways to carry it, and they differ in what 7.2.0 and 7.3.0 do:

- **A. Version 3.** A library becomes version 3 in the write that first
  adds an object, as a library became version 2 with its first field
  (F-6). A library without objects stays what it is, byte for byte. An
  older JUranometria then refuses the whole library and leaves it
  untouched: nothing can be opened there until the newer version is
  installed.
- **B. An optional member in version 2**, as the whole-sky view was an
  optional member in version 1. An older JUranometria keeps the library
  usable; each observation that holds objects is kept exactly and shown as
  needing attention, and cannot be opened there. Every other bookmark
  works. A library with objects but no fields would have to become
  version 2 for this.

Neither loses anything. Not measured yet: both statements rest on reading
the 7.3.0 code, not on running a published version against such a file.
The build would measure the chosen one with the published 7.2.0.

Export holds the objects; export then restore gives the identical
document.

## 9. Rulings asked

- **S-1 Which bookmarks may hold objects.** (a) Only one whose time is an
  observation; the time cannot then be removed or made an event while it
  holds objects. (b) Any bookmark. Recommended: (a). It is what the road
  says, and "the observation's time and place" always means something.
- **S-2 The target.** (a) Required, and one the atlas knows: the chart's
  selection. (b) Optional: an object the atlas does not hold is saved by
  its view alone, and the table's *Main object* is empty for it.
  Recommended: (b). A faint galaxy in a deep frame is exactly what a
  reader will want to mark, and the atlas will not always hold it.
- **S-3 The view.** Each object keeps its own view, taken from the chart
  when it is added (as drawn), or has none and opens in the observation's
  view with the target selected. Recommended: its own.
- **S-4 Field values.** (a) The observation's value shows through where
  the object has none, as drawn. (b) An object has only its own values.
  (c) An object has none and always shows the observation's. Recommended:
  (a). The image link is then shared without copying it, and an object can
  still point at its own crop. One consequence to accept: an object cannot
  say "empty here" for a field the observation has filled.
- **S-5 The table.** (a) A row for each object, with *In observation*, as
  drawn. (b) Objects only in the observation's details, the table as it is
  in 7.3.0. (c) As (a), with a tick in *Columns…* to leave objects out.
  Recommended: (a).
- **S-6 The default order in the table.** An observation, then its objects
  in the order of the tab, then the next row by time. Recommended as
  drawn.
- **S-7 Moving, copying and deleting.** Objects follow their observation;
  deleting asks and names the count; no moving of an object between
  observations and no turning it into an ordinary bookmark in this sprint.
  Recommended.
- **S-8 Opening.** The observation's time and place, the object's view,
  the object's target selected and nothing else. Recommended.
- **S-9 The format.** A (version 3) or B (an optional member in
  version 2). Recommended: A. It follows F-6, and it does not leave an
  older atlas showing a reader's best observations as records needing
  attention. B is the gentler one for a reader who runs two versions.
- **S-10 The word.** *Object* in the interface (*Add Object…*, *Objects
  bookmarked in this observation*, *In observation*); "secondary-object
  bookmark" stays a word of the road and the records. Recommended. The
  Norwegian words come with the build's candidate, for review at the
  hands-on checkpoint as in Sprint 64.

Not in this sprint: more than one level, an image stored or shown by the
atlas, moving an object between observations, editing in the table, table
export.
