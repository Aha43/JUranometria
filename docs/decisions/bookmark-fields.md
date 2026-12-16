# Folder-defined bookmark fields

**Issue #753, Sprint 63 - Observing Library: folder-defined fields
(proposed 7.2.0), road #750.** A proposal, stopped for the owner's
rulings (section 9). No application code has changed.

A folder may define fields, each with a name and a type. A bookmark in
that folder may hold a value for each: always text, always optional. It
builds on `docs/decisions/bookmarks.md`, whose rules stand.

Two kinds of evidence are used below. *7.1.0* is the released bookmark
service, unchanged. *Prototype* is a throwaway copy of the service and the
editor, kept with the run records (`runs/study-753`) and not proposed for
merging. The pictures are the real dialog with a mocked section; their
buttons do nothing.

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

| action | result (prototype) |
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
  use the same name, both show, each under its folder's name.

## 5. The editor

**Ordinary bookmarks do not change.** Add Bookmark... still opens on
*Bookmarks*, which has no fields, with the same focus and the same Enter.
With no fields in reach, the prototype's dialog is pixel-identical to
7.1.0's, also when the library has fields elsewhere.

Choosing a folder with fields shows them above the note. None is required.
The content grows from 443 to 551 points for three fields.

![Add Bookmark in the Imaging folder](bookmark-fields/2-add-imaging.png)

Changing the folder while typing is to lose nothing: what was typed moves
to the kept group (proposed; the mock-up does not do this).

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

Opening a bookmark on the chart ignores fields entirely.

## 6. Links

- *Open Link* hands an `http` or `https` address to the system's browser,
  only when pressed. The atlas itself fetches nothing and shows no preview.
- Any other text is kept as typed, with *Open Link* disabled and the
  reason in its explanation. Saving is never refused.
- Java reports that it can open the browser on this Mac. Windows, Linux
  and the packaged images are not yet checked; where it cannot, the button
  is disabled and the address can be copied.

## 7. Existing libraries, export and restore

- **An existing library loads as it is.** Read and written by the
  prototype, the committed 7.1.0 example library comes back byte for byte.
  There is no migration step.
- **Export holds everything**: fields, values and kept values. Export, then
  restore, gives the identical document.
- **A field type from a later version** is shown as text and written back
  unchanged, so a future type cannot lock a folder.

**An older JUranometria is the hard part.** 7.1.0 refuses to interpret a
record with a member it does not know. Measured on 7.1.0:

| | still version 1 | version 2 |
|---|---|---|
| ordinary bookmarks outside | usable | the whole library is closed |
| a folder with fields | one *record needing attention*; **everything inside it is out of reach** | closed |
| a bookmark with values outside such a folder | a record needing attention | closed |
| after an unrelated edit in 7.1.0 | the new records survive exactly | no edit is possible |
| deleting | 7.1.0 can delete that one record, folder contents included, without saying how much it holds | not possible |
| restoring such an export in 7.1.0 | works, with the same limits | refused |

Returning to 7.2.0 makes everything usable again in both cases.
Version 1 is the precedent (the whole-sky bookmark, R-11 on #686) and is
recommended. Version 2 is safer against deletion in an old copy but
closes every bookmark there, related or not. The release notes should say
which, either way.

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

## 9. Rulings asked for

| | question | recommended |
|---|---|---|
| **F-1** | identity and storage | an id per field; values refer to it and carry a name and type only when out of reach |
| **F-2** | nested folders | fields are inherited from every folder above; none at the top level |
| **F-3** | kept values | shown in their own group, removed only one by one; *Bring Back* in the folder editor |
| **F-4** | same-named fields in separate folders | never matched by name; left for later if it proves a nuisance |
| **F-5** | links | `http` and `https` only, opened in the browser on request; local image files left out |
| **F-6** | document version | stays 1, with the limits in an older atlas stated in the release notes |
| **F-7** | the editor | as pictured; *New Folder...* stays a single name |
| **F-8** | the word | *Fields* |

**Delivery.** This record travels on #752's branch, so the design and the
build are qualified once, as one pull request. #752 builds the service
first, then the editor, then the packaged candidate with a checklist in
`docs/manual-tests`, and stops for acceptance. The folder table and
secondary-object bookmarks stay in later sprints.
