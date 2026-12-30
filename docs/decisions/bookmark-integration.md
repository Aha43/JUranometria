# Bookmark integration: a local API and an MCP adapter (#783)

**Status:** a study and a proposal. Nothing here is ruled and nothing is
built. Sprint 66, following road
[#750](https://github.com/Aha43/JUranometria/issues/750); the build is
[#781](https://github.com/Aha43/JUranometria/issues/781).

Every statement about the application below was read from main
`5d91e73960fbbd62b7ced5a9d909f241c1edd44a` (7.5.0). Two numbers were
measured on that tree's classes and are marked so. Where GitHub's or the
MCP specification's behaviour matters and was not checked, it says so.

## 1. What is asked

Give Claude a way to create bookmarks from captures and from observing
plans, and give the owner's other projects a reusable interface to the
library. A small API around the existing library service, a local MCP
adapter on top of it, the operations independent of MCP. No HTTP and no
network access.

The folder is the preview: one uniquely named review folder per task,
reused for corrections and retries without duplicate entries. Claude may
read the library for context and write inside its task folder. The owner
reviews in the folder table and moves, renames or removes entries with the
controls that exist. Automated deletion is out of scope.

## 2. What the library does today

The service (`juranometria.bookmark`) is free of Swing and is already
driven headless by packaged acceptance. It has stable identities: a random
UUID for every folder, bookmark, object and field, kept across edits, moves
and reloads. What stands in the way of a second program is this:

- **The application reads the file once, at start, and never again.**
  There is no reload, no file watch, no modification-time check
  (`DocumentBookmarkLibrary.open`, called once from `JUranometriaMain`).
- **Every edit rewrites the whole file from memory**
  (`DocumentBookmarkLibrary.write`): a temporary file, a backup of the
  document on disk, an atomic move. It does not compare the document on
  disk with what it holds. So two writers are last-writer-wins, and an
  entry written by another program while the application runs is
  overwritten by the application's next edit, never having been shown.
- **The temporary file has one fixed name,** `bookmarks.json.part`, and
  `open` deletes it. A second program opening the folder can break a write
  in progress.
- **Nothing is locked.** Two copies of the application already have these
  hazards; nobody has met them because nobody runs two.
- **There is no batch.** Each operation is one full write and one
  announcement to listeners.
- **`add` always makes a new identity.** A retry adds a duplicate.
- **The service limits no caller.** Whoever holds it can edit, delete,
  restore or export anything.

And what helps:

- **Both views already refresh from the service.** The Bookmarks tab and
  the folder table subscribe with `onChange` and rebuild, keeping the
  selection and the expanded folders by identity. A service that set a new
  state and announced it would refresh both with no change to either.
- **The folder table is keyed by the folder's identity,** so it follows a
  rename or a move, and says so when its folder is gone.
- **The format needs no change.** Everything this sprint stores is already
  expressible: folders, bookmarks with or without a time and a place,
  objects inside an observation, folder-defined fields.

One rule on record needs the owner's ruling before anything is built.
`docs/decisions/bookmarks.md` §10 says the file is "read and written only
by the application", and that notes and places are personal: "any later
exposure would be a ruling of its own."

## 3. The proposal in one paragraph

Make the service safe for two processes, then put a small, limited API on
it, then a thin MCP adapter on that. The adapter is a second program in the
same distribution that opens the same library folder through the same
service. It speaks to Claude over its standard input and output and opens
no connection. The application notices a change on disk within about a
second and reloads, and its two views refresh by the listeners they already
have. The file format, export and restore are untouched.

```
Claude  --stdio-->  MCP adapter  -->  bookmark operations  -->  library service  -->  bookmarks.json
                    (transport)       (task folder, limits)     (validation, lock,        ^
                                                                 reload, atomic write)    |
                                              the application  -->  library service  -----+
```

The alternative considered and not proposed is the application as the only
writer, with the adapter talking to the running application. It needs a
channel between two processes, which on every platform is a socket of some
kind; `OfflinePromiseTest` forbids every socket type in shipped classes, on
purpose. It also leaves the closed application unanswered, since the
adapter would then have to write the file itself anyway.

## 4. The service: three additions

All inside `juranometria.bookmark`; nothing outside it sees a path, a JSON
value or a file, as now.

**A lock.** A file `bookmarks.lock` beside the document, locked exclusively
through `FileChannel.lock` for the length of one read-change-write. It is
held for milliseconds and released by the operating system if its holder
dies. Waiting is bounded (proposed: five seconds), after which the edit
fails with words and nothing is changed. A file lock is not on the offline
test's list and needs no new module.

**Read before every write.** Under the lock, the service reads the document
on disk. If its bytes are not the bytes this process last read or wrote, it
adopts what is there and announces it; then it applies the edit to that
state and writes. Edits already name what they change by identity, so they
apply to the fresh state as they are; if the thing they name has gone, the
edit is refused with the words the application already uses. A stale write
cannot happen by construction, from either program. The temporary file gets
a name of the writing process's own, and `open` no longer deletes another
writer's.

**A batch.** One operation that applies several edits and writes once, with
one announcement: all of them or none. The single operations of today
become batches of one. The batch may be given the identity for a new entry,
which is what makes a retry safe (§6).

Plus one method for the application: `refresh()`, which re-reads under the
lock and announces only if something changed.

**No revision number is added to the file.** "What I last saw" is the bytes
themselves, compared in memory. That keeps the format, and every older
version's reading of it, exactly as they are.

## 5. The application: noticing

A timer asks the file system once a second for the document's modification
time and size, and calls `refresh()` when either moved; the same on a
window becoming active. That is one `stat` a second while the application
runs. The tab and the table then refresh through their existing listeners:
entries Claude wrote appear in an open folder table without the owner doing
anything.

A file watch was considered. On macOS Java's watch service polls every two
seconds or slower by itself, so it would be less prompt than the timer and
no cheaper.

**An edit dialog that is open while the library changes** holds what it
showed and saves all of it. Proposed for this sprint: on save, if the entry
changed since the dialog opened, the dialog says so and offers to keep the
owner's version or look at the new one, instead of silently replacing it.
If the entry or its folder has gone, the save is refused with today's
words. This is the one piece of new interface text in the sprint.

## 6. The operations

A new package beside the service (proposed name
`juranometria.bookmark.integration`), with no knowledge of MCP or JSON:
records in, records out. This is what the owner's other projects would
call, in-process from Java, or through the adapter.

| Operation | Does | Writes |
|---|---|---|
| `status` | whether the library is usable, its format version, counts, the application version | no |
| `read` | the tree, or one folder's subtree: identities, titles, kinds, subjects, times, views, field names | no |
| `lookup` | turns a name into the atlas's identity and position ("M 33" is `NGC 598` at 23.4620°, +30.6602°) | no |
| `tasks` | the review folders this interface made, and where they are now | no |
| `open_task` | makes a review folder for a task, or finds the one it made before | one |
| `put` | creates or updates entries inside that folder, by the caller's own keys | one per call |
| `set_fields` | defines the review folder's fields (an image link, an exposure) | one |

There is no delete, no move out of the folder, no restore, no export and no
recovery.

**The write boundary is checked at write time.** Under the lock, after the
read, every target of a `put` must lie inside the task folder's subtree as
the tree then is. Anything else is refused. The boundary is the folder's
identity, not its name or its place, so:

- **renamed by the owner**: the task carries on; the name is the owner's and
  is never put back;
- **moved by the owner**: the task carries on, wherever the folder is;
- **an entry moved out by the owner**: it has left the task. A later `put`
  for it reports *accepted by you* and changes nothing;
- **the folder deleted by the owner**: the task is over. `put` reports it
  and makes nothing; a new folder is a new `open_task`, which Claude asks
  about first.

**Retries.** Each item in a `put` carries a key the caller chooses and
keeps the same: a capture's file name, a target's place in a plan. The
identity of a new entry is derived from the task folder's identity and that
key, so the same item sent twice names the same entry. There is nothing to
lose track of, and a crash between two steps cannot leave a duplicate.

**The owner's corrections win.** Beside the library, the interface keeps a
small file of what it last wrote for each key (a checksum, not the
content). On a later `put`:

| The entry now | Result | Changed |
|---|---|---|
| as the interface left it | `updated`, or `unchanged` | yes / no |
| edited by the owner | `yours`: kept as the owner has it | no |
| moved out of the folder | `accepted`: left alone | no |
| deleted by the owner | `removed`: not made again | no |
| never made | `created` | yes |

`yours` and `removed` can be overridden per item, which Claude does only
after asking. If the small file is lost, the worst that happens is safe: an
entry that exists is treated as the owner's, and one that does not is made.

**Validation is the service's,** and the operations add what the service
leaves to its callers today: titles trimmed and not blank; a field width
that is not one of the atlas's seventeen is moved to the next one up and
the result says so; a whole-sky view only with a time and a place; folders
inside a task no more than eight deep (the reader stops at a depth the
service does not check when writing); at most 200 items a call.

**The format is never raised quietly.** The first folder field makes a
library version 2 and the first object inside an observation makes it
version 3, for good, and an older application then refuses it. The
application warns before either. So do the operations: an item that would
raise the version is refused unless the call says the owner agreed to that
version.

## 7. The adapter

A main class in the distribution (proposed `juranometria.mcp`), started by
Claude as a child process. JSON-RPC over standard input and output, one
message a line, written with the hand-written `Json` the format already
uses (it needs a one-line writer). No library is added. It implements the
protocol's `initialize`, `tools/list` and `tools/call`, and nothing else.
The current revision of the MCP specification is to be read when #781
starts; this study did not check it.

**Packaging.** A third launcher beside the smoke and acceptance ones,
`juranometria-mcp`, headless, added by `scripts/build-app-image.sh`; the
portable archive gets a small script that runs the same main class.
Claude is pointed at it once:

```json
{ "mcpServers": { "juranometria": {
    "command": "/Applications/JUranometria.app/Contents/MacOS/juranometria-mcp" } } }
```

On Windows a jpackage launcher needs to be built as a console program to
have standard input and output; whether the extra-launcher property for
that works here is to be shown in #781, not assumed.

**The tools** are the seven operations, named `library_status`,
`library_read`, `atlas_lookup`, `task_list`, `task_open`, `task_put`,
`task_set_fields`. The adapter translates and does nothing else: no rule
lives in it.

## 8. Two walks through

Capture parsing belongs to the client: Claude reads file names and sidecar
files with its own tools and brings the adapter facts, not files.

### Captures into observations

The owner says: *"Make bookmarks for last night's captures in
`~/Astro/2026-12-29`."* Claude lists the folder and reads the sidecars. It
finds forty frames of M 33 and twelve of M 31, each with a start time, an
exposure and a filter, and a site latitude and longitude in the M 33
sidecars only.

```
library_status  {}
  -> { "state": "available", "format": 3, "bookmarks": 214, "folders": 19, "application": "7.6.0" }

atlas_lookup    { "query": "M 33" }
  -> [ { "label": "M 33", "kind": "deep-sky", "id": "NGC 598", "ra": 23.4620, "dec": 30.6602 } ]

task_open       { "title": "Captures 2026-12-29" }
  -> { "task": "5f0c…", "folder": "Captures 2026-12-29 · review", "made": true }

task_put        { "task": "5f0c…", "items": [
    { "key": "2026-12-29/M33", "kind": "observation", "title": "M 33",
      "subject": { "kind": "deep-sky", "id": "NGC 598" },
      "view": { "ra": 23.4620, "dec": 30.6602, "field": 1.7 },
      "time": "2026-12-29T19:42:10Z",
      "place": { "latitude": 59.91, "longitude": 10.75 },
      "note": "40 × 120 s, L. Frames M33_0001 to M33_0040." } ] }
  -> [ { "key": "2026-12-29/M33", "result": "created", "id": "9a41…",
         "notes": [ "field 1.7° stored as 2°" ] } ]
```

For M 31 the sidecars carry no site. An observation needs a time and a
place, so this matters, and Claude asks once: *"The M 31 frames have no
site. Same place as M 33, or leave the place out?"* With "leave it out",
the entry is stored with its time and no place: a timed bookmark that is
not an observation and cannot hold objects, which the result says. Anything
else unknown, a missing filter or an unreadable exposure, is left out of
the note and not asked about.

One entry per target per session is Claude's grouping, and the proposal is
that the tool's description says so; the operations do not enforce it.

A wide frame holding M 31, M 32 and M 110 becomes one observation with two
objects inside it:

```
    { "key": "2026-12-29/M31/M32", "kind": "object", "in": "2026-12-29/M31",
      "title": "M 32", "subject": { "kind": "deep-sky", "id": "NGC 221" },
      "view": { "ra": 10.6743, "dec": 40.8653, "field": 0.5 } }
```

Later the owner says *"The M 33 time is wrong, it was 20:42."* Claude sends
the same key with the new time. If the owner has not touched the entry, it
is `updated`. If the owner already corrected it in the application, the
result is `yours` and nothing changes, and Claude says so.

### An observing plan into folders and targets

The owner and Claude talk through two nights in January. Claude then:

```
task_open  { "title": "Plan · January galaxies" }
  -> { "task": "c27e…", "folder": "Plan · January galaxies · review", "made": true }

task_put   { "task": "c27e…", "items": [
    { "key": "night-1", "kind": "folder", "title": "Night 1 · 8 January" },
    { "key": "night-1/m81", "kind": "bookmark", "in": "night-1", "title": "M 81",
      "subject": { "kind": "deep-sky", "id": "NGC 3031" },
      "view": { "ra": 148.8882, "dec": 69.0653, "field": 2 },
      "note": "After 21:00. With M 82 in the same field." },
    { "key": "night-1/m82", "kind": "bookmark", "in": "night-1", "title": "M 82", … },
    { "key": "night-2", "kind": "folder", "title": "Night 2 · 9 January" }, … ] }
```

Planned targets are untimed: a plan's "after 21:00" is advice and goes in
the note, not an instant the chart would be set to. Items are stored in the
order sent, which is the order the tree shows; the table sorts by time and
puts untimed entries last, as it does for the owner's own.

When the owner drops M 82 and adds NGC 2403, Claude sends the new target.
M 82 is not deleted by anybody but the owner, with the application's own
control; Claude says that it is still there.

When the plan is good, the owner drags the night folders into the permanent
library. From then they are `accepted`, and nothing Claude sends reaches
them.

## 9. The cases asked about

| Case | What happens |
|---|---|
| **The application is closed** | The adapter works alone through the service. The application reads the result when it next starts, as it reads any library. |
| **The application is open** | The adapter writes under the lock. Within about a second the application re-reads, and the tab and any open folder table refresh, keeping selection and expansion. |
| **The owner edits while Claude writes** | Whichever comes second reads the other's result under the lock first, so neither is lost. If both changed the same entry, the owner's version stands (§6), and an open edit dialog says the entry changed (§5). |
| **A stale write** | Cannot happen: every write, from either program, starts from the document on disk. |
| **A retry, or the same call twice** | The same keys name the same entries. `unchanged` if nothing differs. |
| **The adapter dies mid-call** | A call is one atomic file move. Either all of it is there or none; the lock is released by the operating system. |
| **The review folder renamed** | The task carries on under the owner's name. |
| **The review folder moved** | The task carries on where it is. |
| **The review folder deleted** | The task is over; Claude is told, and asks before making another. |
| **A restore** | Replaces the whole library, review folders included, as it always has. Tasks whose folders are gone are over. |
| **The library is newer or unreadable** | Reads say which; every write is refused with the application's words. |
| **A second copy of the application** | Becomes safe too, as a side effect. |

## 10. The local access boundary

- **Transport:** the adapter's own standard input and output, and nothing
  else. It listens on nothing and connects to nothing; `OfflinePromiseTest`
  stays as it is and covers the adapter's classes with every other.
- **Who can call it:** a program the owner configured to start it, running
  as the owner. It has no authentication of its own, and needs none that
  the owner's files do not already have: a program that can start it can
  read `bookmarks.json` directly.
- **What it can read:** the whole library.
- **What it can write:** inside a review folder it made. No deletion, no
  restore, no export, no change of format without the owner's word.
- **What must be said plainly.** The adapter is local; Claude is not. What
  `library_read` returns becomes part of a conversation with a model that
  runs on Anthropic's servers. Titles and subjects are atlas facts. **Notes
  and places are personal,** as `bookmarks.md` §10 says. Proposed: `read`
  returns titles, kinds, subjects, times, views and field names; notes,
  places and field values are returned only for entries inside the task's
  own folder, which Claude wrote or was asked to work on, unless the owner
  switches fuller reading on in the application.
- **The owner's other projects** call the operations in-process and are
  bound by the same task-folder rule unless they are built otherwise. That
  is their design, not this sprint's.

## 11. Format, export, restore

- **The format is unchanged.** No new member is written; a member the
  reader does not know would turn its record into one "needing attention".
  There is no "made by Claude" mark in the file: the review folder is the
  mark, and it goes when the owner moves the entries out.
- **Versions** rise only by content, as now, and never without the owner's
  word (§6). `writtenBy` is the application's version, as now.
- **Export** writes what the application holds. With `refresh()` it holds
  what is on disk, so entries Claude wrote are in an export made a second
  later. Proposed: export refreshes first, under the lock.
- **Restore** is as it is: inspect, confirm, keep the replaced document
  under a dated name, replace.
- **The small file of checksums** is the interface's own, beside the
  library, not part of the format, not exported and not restored. Losing it
  is safe (§6).
- **An older application** (7.5.0 or before) neither locks nor reloads. Run
  beside the adapter, it can still overwrite what the adapter wrote. The
  adapter cannot detect it. This is stated in the documentation, not
  solved.
- **A library folder on a synchronised or network drive:** file locks there
  are not to be relied on. Out of scope here; #688 is about that.

## 12. What this costs the guards

- `OfflinePromiseTest`: no change, and the adapter is inside its scan.
- The six-module runtime: no change; nothing new is imported.
- `ToolingBoundaryTest`: the adapter is application code and uses no
  tooling.
- The interface-language ledger: the adapter's words to Claude are
  English and are not interface text; the one new piece of interface text
  is the dialog's notice (§5), in English and Norwegian.

## 13. Tradeoffs for the owner's ruling

1. **Two programs on one file, made safe by a lock and a re-read,** against
   the application as the only writer. Proposed: the lock.
2. **Exposure.** A ruling against `bookmarks.md` §10: a second program of
   the same distribution reads and writes the file, and a local client can
   read the library.
3. **What reading returns** to a model that is not local: notes, places and
   field values only inside the task folder by default (§10), or
   everything.
4. **Noticing by a once-a-second check,** against a file watch, against a
   reload the owner asks for.
5. **Identity by the caller's key,** with a small file of checksums beside
   the library, against writing the key into a visible field.
6. **The owner's edit wins on a retry** (`yours`), overridable per item
   after asking.
7. **A deleted entry is not made again** (`removed`), overridable the same
   way.
8. **Planned targets are untimed,** the planned hour in the note; or an
   event time when the owner fixed one.
9. **Raising the format needs the owner's word** in the call.
10. **Where the review folder goes and what it is called:** at the top of
    the library, the task's title and " · review", made unique with a
    number if the name is taken.
11. **The dialog's notice** when an entry changed under it: in this sprint,
    or later.
12. **Is the configuration in Claude the owner's consent,** or does the
    application also need a switch that is off until turned on?
13. **`atlas_lookup` in the first version.** It answers in a quarter of a
    second (measured: 263 ms to be ready, then 4 to 86 ms a query). It does
    not find Solar System bodies: "Jupiter" returns the Ghost of Jupiter
    nebula (measured). A planet has no fixed place, so a planet as a
    planned target needs a time to have a view. Proposed: bodies are out of
    the first version, and said to be.
14. **Platforms for the hands-on:** macOS on Apple silicon, as before, with
    the Windows console launcher shown by CI or left out.

## 14. For #781, if ruled as proposed

The service's lock, re-read, batch and `refresh()` with tests for two
writers, which do not exist today; the operations with their boundary and
retry rules; the adapter and its launcher; the application's timer and the
dialog's notice; the hands-on checklist under `docs/manual-tests`: capture
metadata, a plan, a retry without duplicates, review in the table, moving
entries into the permanent library, editing while Claude writes, export and
restore.
