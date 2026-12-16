# Folder-defined bookmark fields

**Issue #753, Sprint 63 - Observing Library: folder-defined fields
(proposed 7.2.0), road #750.** Ruled (section 9) and built as #752.

A folder may define fields, each with a name and a type. A bookmark in
that folder may hold a value for each: always text, always optional. It
builds on `docs/decisions/bookmarks.md`, whose rules stand.

The behaviour below is held by `BookmarkFieldsTest` and
`BookmarkFieldsEditorTest`. The pictures are of the built dialogs.

## 1. The imaging example

`Imaging` defines **Image link** (Link), **Exposure** (Text) and
**Filter** (Text). `December 2026` is a folder inside it and defines
nothing. The bookmark *Crescent Nebula* is in `December 2026`:

```text
Bookmarks
├─ M 33                          no fields
└─ Imaging                       Image link · Exposure · Filter
   └─ December 2026              uses Imaging's fields
      └─ Crescent Nebula         https://example.org/images/ngc-6888.jpg
                                 180 × 120 s
                                 Hα + OIII
```

The whole library is `bookmark-fields/library.json`; the same library
after *Filter* is removed is `bookmark-fields/library-filter-removed.json`.

## 2. What is stored

```text
folder    + "fields"?: [ { "id", "name", "type": "text" | "link" } ]   user order
bookmark  + "values"?: [ { "id": <field id>, "value": text } ]
```

- **A field has its own random id.** A value refers to the id, never to
  the name, so a rename touches one string in the folder.
- **The folder is the only holder of the name and type** while the
  bookmark is under it.
- **A value whose field has gone out of reach** carries the last name and
  type with it: `{ "id", "name", "type", "value" }`. Without them it would
  be text with no label. The service adds them in the same write that
  takes the field away, and drops them again when the field returns.
- **Empty means absent.** A blank value is not written, and neither member
  is written when there is nothing in it.

One rule in the service does this after every edit, so no individual
operation can forget it.

## 3. What happens to entered values

| action | result |
|---|---|
| rename *Exposure* to *Integration* | the bookmark record is unchanged; the new name shows |
| move the bookmark out of `Imaging` | all three values stay, carrying their names and types |
| move it back | the document is byte for byte what it was |
| move `December 2026` out, and back | the same, for every bookmark inside |
| remove the field *Filter* | *Hα + OIII* stays, labelled *Filter* |
| bring *Filter* back | the document is byte for byte what it was |
| delete `Imaging`, keeping its contents | all values stay, carrying their names and types |
| delete `Imaging` with its contents | they go, as today, only on the explicit choice |
| change a type, Text to Link or back | the text is unchanged; only *Open Link* comes or goes |

Two limits:

- **Nothing is matched by name.** A new *Filter* is a new field and does
  not pick up old values. *Bring Back* (section 5) returns the old one. In
  the same way, two separate folders that each define *Exposure* have two
  different fields. Defining it once on a shared parent avoids that.
- **A record needing attention is never rewritten**, so a value inside one
  cannot be given its label if its field is later removed.

## 4. Nested folders

A bookmark's fields are those of every folder above it, outermost first.
A subfolder adds to them. This is also what a later table over a folder's
whole subtree needs: one column per field.

- The top level, *Bookmarks*, defines none.
- A name may appear once in a folder's own list. If a parent and a child
  use the same name, both show, each under its folder's name, and each
  keeps its own value. Where a name stands alone, in *Details* and for
  assistive technology, the folder is added: *Filter (Imaging)*. Two
  folders of the same title are told apart by their whole path.

## 5. The editor

**Ordinary bookmarks do not change.** Add Bookmark... still opens on
*Bookmarks*, which has no fields, with the same focus and the same Enter.
With no fields in reach, the dialog is pixel-identical to 7.1.0's, also
when the library has fields elsewhere.

Choosing a folder with fields shows them above the note. None is required.
The window grows to fit them, and the section scrolls if there are many.

![Add Bookmark in the Imaging folder](bookmark-fields/2-add-imaging.png)

Changing the folder while typing loses nothing: what was typed moves to
the kept group, and back if the first folder is chosen again.

**Kept values** appear in their own group, only when there are some. They
can be read, copied and removed one by one; nothing else removes them.

![Editing after Filter was removed from the folder](bookmark-fields/4-edit-filter-removed.png)

**Edit... on a folder** gains the list of fields. *New Folder...* stays a
single name. Removing a field asks nothing, since no value is lost; a line
says how many bookmarks still keep one and offers *Bring Back*. Name,
place and fields are saved in one write.

![A folder's fields](bookmark-fields/6-folder-fields.png)

**The Bookmarks tab** lists the values with the other details, and gives
each usable link a button.

![Details of an imaging bookmark](bookmark-fields/7-tab-details.png)

![Two fields of one name, from two folders](bookmark-fields/8-same-name.png)

Opening a bookmark on the chart ignores fields entirely.

## 6. Links

- *Open Link* hands an `http` or `https` address to the system's browser,
  only when pressed. The atlas itself fetches nothing and shows no preview.
- Any other text is kept as typed, with *Open Link* disabled and the
  reason in its explanation. Saving is never refused.
- Where a system does not let the atlas open a browser, the button is
  disabled and the address can be copied. The packaged acceptance run
  has no display and cannot ask. On this Mac the packaged application's
  runtime offers the browser; what was tried by hand, and where, is
  recorded in `docs/manual-tests/752-bookmark-fields.md`.

## 7. Existing libraries, export and restore

**Ruled on F-6: a library without fields stays version 1, byte for byte.**
It becomes version 2 when it first holds a field or a value, in the same
write, and stays version 2 from then on, also if every field is later
removed. There is no separate migration step.

- **An existing library loads as it is.** The committed 7.1.0 example
  comes back byte for byte, and edits that involve no field leave it at
  version 1.
- **The first field changes no bookmark.** Every record already there is
  written as it was, and the version 1 document becomes the backup,
  `bookmarks.json.bak`, until the next change.
- **Export holds everything**: fields, values and kept values. Export, then
  restore, gives the identical document. Restoring a version 1 export
  gives a version 1 library.
- **A field type from a later version** is shown as text and written back
  unchanged, so a future type cannot lock a folder.
- **In a version 1 document, `fields` and `values` stay unknown members**,
  as they are to 7.1.0.

**An older JUranometria refuses a version 2 library and leaves it
untouched.** Measured with the published 7.1.0: the Bookmarks tab says the
bookmarks were saved by a newer JUranometria and cannot be shown or
changed there; adding, deleting, exporting, restoring and recovering are
all refused; no file's contents or time changes. It also refuses to
restore a version 2 export.

Going back for good therefore needs an export made *before* the first
field. 7.1.0 will not restore even that over the newer library, so
`bookmarks.json` must first be moved aside by hand. The folder editor
says so in short when the first field is added, and the release notes say
it in full.

The alternative, additions within version 1, was measured and not
chosen: 7.1.0 would have shown a folder with fields as one record needing
attention, hidden everything inside it, and could have deleted it whole.

## 8. Words

| English | Norsk bokmål (for review) |
|---|---|
| Fields from Imaging | Felt fra Imaging |
| Also kept with this bookmark | Også beholdt med dette bokmerket |
| Text · Link | Tekst · Lenke |
| Open Link | Åpne lenke |
| Add Field · Bring Back | Legg til felt · Hent tilbake |

The editor already says *field 2°* for the width of the view. *Fields
from Imaging* is near it on the same page, and is the one wording worth a
look; *Details from Imaging* is the alternative.

## 9. Rulings

Ruled by the owner on 2026-12-16.

| | question | ruling |
|---|---|---|
| **F-1** | identity and storage | an id per field; values refer to it and carry a name and type only when out of reach |
| **F-2** | nested folders | fields are inherited from every folder above; none at the top level |
| **F-3** | kept values | shown in their own group, removed only one by one; *Bring Back* in the folder editor |
| **F-4** | same-named fields | never matched by name; their source folders are shown, and their identities and values stay separate |
| **F-5** | links | `http` and `https` only, opened in the browser on request; local image files left out |
| **F-6** | document version | version 1 until the first field or value, then version 2 (amended; section 7) |
| **F-7** | the editor | as pictured; *New Folder...* stays a single name |
| **F-8** | the word | *Fields* |

The design and the build travel on one branch and are qualified once. The
folder table and secondary-object bookmarks stay in later sprints.
