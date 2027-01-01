# Bookmark integration: a local API and an MCP adapter (#783)

**Status:** the direction is ruled by the owner on 2026-12-30 (§1,
recorded on [#783](https://github.com/Aha43/JUranometria/issues/783)).
The retry and concurrency details in §5 to §8 were approved by the owner
on 2026-12-30. **Built in #781; §17 says where the build differs from
what is written here.** It awaits the owner's hands-on acceptance and is
not qualified or released. Sprint 66, following road
[#750](https://github.com/Aha43/JUranometria/issues/750); the build is
[#781](https://github.com/Aha43/JUranometria/issues/781).

Every statement about the application below was read from main
`5d91e73960fbbd62b7ced5a9d909f241c1edd44a` (7.5.0). Numbers marked
*measured* were taken on that tree's classes. Where the MCP specification's
or a platform's behaviour matters and was not checked, it says so.

## 1. Rulings

The owner approved the direction with two requirements before
implementation: **a stale edit must be caught before saving,** and
**retries must stay safe after a restart, including when the owner has
moved or deleted an entry.** A lock and a fresh read protect the file
during a write; the service must also know which version of an entry the
editor or the adapter started from.

1. **Shared library.** The application and its local MCP adapter may share
   a library through the same service. Both take the same lock, re-read
   under it, validate and save atomically. Restore and recovery are part
   of the write-path review. Older builds do not take part in this
   protocol and must be closed before integration is enabled on that
   library; this is to be stated plainly.
2. **Reading.** Task-scoped by default. For the rest of the library, only
   the minimum folder and bookmark information needed for navigation.
   Notes, saved places and field values are private by default. Any
   broader reading is an explicit opt-in, with the explanation that data
   returned to Claude can enter the conversation.
3. **Opt-in.** An explicit local opt-in, off by default, in addition to
   the configuration in Claude. The owner is shown where to disable it.
   The adapter honours the setting with the application closed.
4. **Planned targets** stay untimed, with constraints such as "after
   21:00" in the note. A saved event time is used when the user actually
   supplies one.
5. **The format.** API writes that would raise the library format are
   refused in this sprint. The owner makes that change through the
   application's existing warning and confirmation.
6. **Lookup.** Solar System lookup is left for later. Exact catalogue
   matches have priority and uncertain matches are explicit. "Jupiter"
   must never silently become the Ghost of Jupiter.
7. **Stale edits, now.** When the owner saves a dialog whose entry changed
   after it was opened, the owner is told and the draft is preserved so
   the current entry can be reviewed. An integration retry preserves the
   owner's corrections.

Also ruled: the adapter stays local and on standard input and output;
Windows launcher support is marked unverified until tested.

## 2. What is asked

Give Claude a way to create bookmarks from captures and from observing
plans, and give the owner's other projects a reusable interface to the
library: a small API around the existing library service, a local MCP
adapter on top of it, the operations independent of MCP. No HTTP and no
network access.

The folder is the preview: one uniquely named review folder per task,
reused for corrections and retries without duplicate entries. Claude may
read the library for context and write inside its task folder. The owner
reviews in the folder table and moves, renames or removes entries with the
controls that exist. Automated deletion is out of scope.

## 3. What the library does today

The service (`juranometria.bookmark`) is free of Swing and is already
driven headless by packaged acceptance. It has stable identities: a random
UUID for every folder, bookmark, object and field, kept across edits, moves
and reloads. What stands in the way of a second program:

- **The application reads the file once, at start, and never again.** No
  reload, no file watch, no modification-time check.
- **Every edit rewrites the whole file from memory**
  (`DocumentBookmarkLibrary.write`): a temporary file, a backup of the
  document on disk, an atomic move. It does not compare the document on
  disk with what it holds. Two writers are last-writer-wins, and an entry
  written by another program while the application runs is overwritten by
  the application's next edit, never having been shown.
- **The temporary file has one fixed name,** `bookmarks.json.part`, and
  `open` deletes it. A second program opening the folder can break a write
  in progress.
- **Nothing is locked.** Two copies of the application already have these
  hazards.
- **An update replaces the whole entry** with what the caller sends, and
  nothing says which version the caller read.
- **There is no batch.** Each operation is one full write.
- **`add` always makes a new identity.** A retry adds a duplicate.
- **Restore and recovery decide from memory.** `restoreFrom` checks the
  state the process holds, and `recoverFromBackup` acts on a backup offer
  made when the library was opened; neither looks again at what is on
  disk before replacing it.
- **The service limits no caller.**

And what helps:

- **Both views already refresh from the service.** The Bookmarks tab and
  the folder table subscribe with `onChange` and rebuild, keeping selection
  and expansion by identity.
- **The folder table is keyed by the folder's identity,** so it follows a
  rename or a move, and says so when its folder is gone.
- **The format needs no change.**

## 4. The shape

```
Claude  --stdio-->  MCP adapter  -->  bookmark operations  -->  library service  -->  bookmarks.json
                    (transport)       (task folder, limits,     (lock, re-read,           ^
                                       retry rules)              entry versions,           |
                                                                 validation, atomic write) |
                                              the application  -->  library service  ------+
```

The adapter is a second program of the same distribution that opens the
same library folder through the same service. It is started by Claude,
speaks over its own standard input and output, and opens no connection.
The application notices a change on disk within about a second and
reloads, and its two views refresh by the listeners they already have.

Not proposed: the application as the only writer, with the adapter talking
to it. That needs a channel between two processes, which is a socket of
some kind; `OfflinePromiseTest` forbids every socket type in shipped
classes on purpose, and the closed application would still have to be
answered by writing the file.

## 5. The service's write path

All inside `juranometria.bookmark`. Nothing outside it sees a path, a JSON
value or a file, as now.

### One protocol for every write

Every operation that changes the library, from either program, is the same
five steps:

1. **Lock.** Take `bookmarks.lock` beside the document, exclusively, through
   `FileChannel.lock`. Waiting is bounded (proposed: five seconds); past it
   the operation fails with words and nothing is changed. The operating
   system releases the lock if its holder dies.
2. **Re-read.** Read the document on disk. If its bytes are not the bytes
   this process last read or wrote, adopt what is there. If it is now
   newer than this build understands, or unreadable, the operation is
   refused, and the state says why.
3. **Check and apply.** Check what the caller started from (below), then
   validate and apply the change to the state just read.
4. **Save.** Write a temporary file of the process's own name, force it,
   back up the document on disk, move atomically.
5. **Unlock, then announce** to listeners.

While holding the lock a process is the only writer, so any
`bookmarks.json.part*` it finds is a dead writer's and is removed there,
and nowhere else. `open` no longer deletes anything.

No revision number is added to the file. "The bytes I last saw" are held
in memory.

### Which version the caller started from

An **entry version** is a checksum of one entry's own content as the
document writes it: for a bookmark, everything but the objects inside it;
for an object, itself; for a folder, its title and its fields but not its
children. It is computed, never stored in the library, so the format is
untouched and two processes compute the same value from the same file.

Every update names the version it started from:

```java
void update(String bookmarkId, Draft draft, String expected) throws IOException;
// likewise updateAndMove, updateFolder, updateObject
```

In step 3, if the entry's version on disk is not `expected`, the service
throws `StaleEdit`, carrying the entry as it now is, and **writes
nothing**. The existing methods without `expected` go: there is no way
left to replace an entry without saying what was read.

Moves, removals and additions name their target by identity and carry no
version; if the thing they name has gone they are refused with the words
used today.

### The batch

One operation applies several changes and saves once: all of them or
none, one announcement. Each change in a batch carries its own `expected`
where it is an update. A batch may give the identity of an entry it adds
(§7). **A batch that changes nothing writes nothing,** so a retry that
finds everything as it should be does not touch the file.

### Restore, recovery and export

- **`restoreFrom`** takes the lock and re-reads first. It refuses if the
  document on disk is now newer than this build. The copy it keeps under a
  dated name is of the document as just read, so nothing another writer
  saved is lost unrecorded.
- **`recoverFromBackup`** takes the lock and re-reads first. If the
  document now reads as usable, somebody recovered it already: nothing is
  replaced, and the usable library is adopted. Otherwise it reads the
  backup again and refuses if it is no longer the one the offer described
  (counts and time written), showing the new offer.
- **`exportTo`** re-reads under the lock, then writes what is on disk, so
  an export holds what the adapter wrote a moment before.
- **`refresh()`**, new, for the application: re-read under the lock,
  announce only if something changed.
- The adapter can do none of the first three.

### What does not take part

**A build before this one (7.5.0 and earlier) neither locks nor re-reads.**
Run beside the adapter or beside a newer application, it can overwrite
what they wrote, and nothing can detect it. It must be closed before
integration is switched on for a library; the switch says so (§9).

**A library folder on a synchronised or network drive:** file locks there
are not to be relied on. Out of scope; #688 is about that.

## 6. The application

**Noticing.** A timer asks the file system once a second for the
document's modification time and size and calls `refresh()` when either
moved; the same on a window becoming active. The tab and the table refresh
through their existing listeners. A file watch was considered: on macOS
Java's watch service polls every two seconds or slower by itself.

**A stale edit in a dialog.** The bookmark, object and folder dialogs note
the entry's version when they open and send it when they save. On
`StaleEdit` the dialog stays open with everything the owner typed, and
says:

> This bookmark was changed after you opened it.
> **Show current**  ·  **Save mine anyway**  ·  **Cancel**

*Show current* opens the entry as it now is beside the dialog, read-only;
the draft is not touched. *Save mine anyway* saves the draft against the
current version: a deliberate replacement, not a silent one. If the entry
or its folder has gone, the save is refused with today's words and the
draft stays. The folder dialog needs this most: it replaces the whole list
of fields.

These are the sprint's only new interface texts, in English and Norwegian.

## 7. The operations

A new package beside the service (proposed
`juranometria.bookmark.integration`) with no knowledge of MCP or JSON:
records in, records out. The owner's other projects call it in-process, or
through the adapter.

| Operation | Does | Writes |
|---|---|---|
| `status` | integration on or off, whether the library is usable, its format version, counts, the application version | no |
| `read` | navigation for the whole tree, detail inside a task folder (§9) | no |
| `lookup` | an exact catalogue name to the atlas's identity and position | no |
| `tasks` | the review folders this interface made, and where they are now | no |
| `open_task` | makes a review folder for a task, or finds the one it made | at most one |
| `put` | creates or updates entries inside that folder, by the caller's keys | at most one |

There is no delete, no move out of the folder, no restore, no export, no
recovery, and in this sprint no way to define fields (ruling 5; `put` may
fill fields the folder already has).

### The boundary

Checked in step 3, on the tree as just read: every target of a `put` lies
inside the task folder's subtree. The boundary is the folder's identity,
not its name or its place.

### Refusals that are rules, not errors

- **The format.** A `put` that would make the library a higher version is
  refused whole, saying which item and how the owner does it in the
  application. An object inside an observation is accepted only in a
  library already at version 3; a field value only for a field that
  exists.
- **Validation the service leaves to callers today:** titles trimmed and
  not blank; a field width that is not one of the atlas's seventeen is
  moved to the next one up and the result says so; a whole-sky view only
  with a time and a place; no more than eight folder levels inside a task;
  at most 200 items a call.
- **Subjects.** A subject is a kind and an identity that the atlas has,
  exactly. A name is not accepted in a `put`; `lookup` is how a name
  becomes an identity. Solar System bodies are refused in this version and
  said to be.

### Lookup

`lookup` answers one of three ways, and never anything else:

| Answer | When |
|---|---|
| `exact` | the query, ignoring case and spaces, is a designation the atlas holds for exactly one thing: `M 33`, `NGC 598`, `Vega`, `α Lyr` |
| `uncertain` | no designation matches, but the query occurs in some names; each candidate is listed with the name it matched in, and none is chosen |
| `none` | nothing; or the query names a Solar System body, with that as the reason |

*Measured:* the search is ready in 263 ms and answers in 4 to 86 ms. Asked
for "Jupiter", today's search returns NGC 3242, the Ghost of Jupiter.
Under this rule "Jupiter" is `none`, reason: Solar System bodies are not
looked up in this version. "Ghost of Jupiter" is `uncertain` with one
candidate, since it is a descriptive name and not a designation. Claude
may not turn `uncertain` into a subject without asking the owner.

## 8. Retries, restarts and the owner's changes

### Where each piece of knowledge lives

| Knowledge | Lives in | Survives an adapter restart because |
|---|---|---|
| The task | the review folder's own identity, in the library file | it is the library |
| A task's key (the caller's name for it) | the integration file | it is on disk |
| An item's entry | an identity **derived** from the task's identity and the item's key | it is recomputed, not remembered |
| That an entry was moved out | the library: the identity exists, outside the task folder | it is the library |
| That an entry was edited by the owner | the integration file: the version last written for that key, compared with the entry's version now | it is on disk |
| That an entry was deleted by the owner | the integration file says it was written; the library does not have it | it is on disk |
| Integration on or off, and how much may be read | the integration file | it is on disk |

**The adapter holds nothing in memory that matters.** Every call reads the
integration file and the library under the lock and decides from them. A
restart is not an event.

### The integration file

`bookmarks-integration.json`, beside `bookmarks.json`, the interface's own
and not part of the bookmark format:

```json
{ "format": "juranometria-bookmark-integration", "version": 1,
  "enabled": true, "reading": "task",
  "tasks": {
    "5f0c…": { "key": "captures/2026-12-29", "title": "Captures 2026-12-29",
               "made": "2026-12-30T10:14:02Z",
               "items": {
                 "2026-12-29/M33": { "id": "9a41…", "wrote": "c1d7…", "call": 3 },
                 "2026-12-29/M31": { "id": "77b0…", "wrote": "40ae…", "call": 3 } } } },
  "pending": null }
```

`wrote` is the entry version the interface last saved for that key: a
checksum, not content. Nothing personal is in this file.

It is read and written only under the library's lock, by the same atomic
move.

### One `put`, step by step

Under the lock, after the re-read:

1. For each item, derive the identity from the task and the key, and look
   at the library and at the integration file:

| In the integration file | In the library | Result | Written |
|---|---|---|---|
| not written | absent | `created` | yes |
| written, version `w` | inside the task folder, version `w` | `updated`, or `unchanged` if the item is the same | yes / no |
| written, version `w` | inside the task folder, another version | `yours`: the owner edited it; kept | no |
| any | present, outside the task folder | `accepted`: the owner moved it out; left alone | no |
| written | absent | `removed`: the owner deleted it; not made again | no |
| not written | inside the task folder | `yours`: it is there and the interface has no record of writing it | no |

2. If any item is to be written: save the integration file with
   `"pending"` naming this call's keys and the versions they will have;
   save the library, each update carrying `expected` = `wrote`, so an
   edit the owner makes at that very moment is still caught by the
   service; save the integration file again with those versions as
   `wrote` and `pending` cleared.
3. If nothing is to be written, nothing is saved, not even the
   integration file.

`yours` and `removed` can be overridden per item (`"replace": true`,
`"make_again": true`), which the tool's description tells Claude to do
only after the owner says so.

### A call that died halfway

The library save is one atomic move, so a call's entries are all there or
none are. What a dead call can leave is `pending`. The next call, under
the lock and before anything else, settles it:

- an entry of the pending call is in the library with the version
  `pending` named: the call did save. All its keys are marked written;
  any that are now absent were deleted by the owner since, and are
  `removed`.
- none of them is there with that version: either the call never saved,
  or it saved and the owner has since changed or deleted every one of its
  entries. These cannot be told apart. The keys are marked **interrupted**
  and are neither made nor replaced; the result says so, and Claude asks.

So the rule under doubt is the owner's: **nothing is made again and
nothing is overwritten unless the interface can show it is its own.** The
cost is a question to the owner after a crash, in the rare case.

### Export, restore and the integration file

- **Export** does not include the integration file. An exported library is
  a library.
- **Restore** replaces the library and leaves the integration file. What a
  later retry then finds:

| The restored library | A retry of the same import |
|---|---|
| has the review folder and its entries, as the interface left them | `unchanged` |
| has them, as they were at an earlier time, or as the owner edited them | `yours` for each that differs; nothing overwritten |
| has the review folder but not some entries | `removed` for those; not made again without the owner's word |
| does not have the review folder | the task is over; Claude is told and asks before a new one |

  A restore never causes a duplicate, because identities are derived, and
  never causes an overwrite, because versions are compared.
- **Recovery from the backup** is the same as a restore to the previous
  save.
- **The integration file lost,** or a library copied to another machine
  without it: integration is off, which is the default. Switched on, there
  are no tasks; entries already in the library are never touched, since
  the interface has no record of writing them.

### The acceptance case

*An import, then a manual edit, a move and a deletion, then an adapter
restart, then the same import again.*

1. Claude opens the task `captures/2026-12-29` and puts M 33, M 31 and
   M 81. Three `created`. The integration file holds their three versions.
2. In the application the owner corrects M 33's time, drags M 31 into
   *Galaxies*, and deletes M 81.
3. The adapter is killed and started again. It remembers nothing.
4. Claude sends the same three items to the same task key.
   - `open_task` finds the task by its key in the integration file and
     the folder by its identity in the library.
   - M 33: there, inside, its version is not the one written. `yours`.
   - M 31: there, outside the folder. `accepted`.
   - M 81: written, and absent. `removed`.
5. Nothing is saved. `bookmarks.json` is byte for byte what the owner left;
   its modification time has not moved.

Claude reports three results and changes nothing. The same holds if the
owner renamed or moved the review folder in step 2, and if the application
was closed throughout.

## 9. The local access boundary

- **Transport:** the adapter's own standard input and output. It listens on
  nothing and connects to nothing; `OfflinePromiseTest` stays as it is and
  scans the adapter's classes with every other.
- **The switch.** Integration is **off** until the owner turns it on in
  the application: *Bookmarks ▸ Library ▸ Integration…*. The dialog says
  what turning it on allows, that every older JUranometria must be closed
  first because it does not take part in the locking, lists the review
  folders made so far, and is where it is turned off again. The setting is
  `enabled` in the integration file, so the adapter reads it with the
  application closed. While it is off, `status` says so and where to turn
  it on, and every other operation is refused.
- **What the switch is not.** It is the owner's control, not a defence: a
  program that can start the adapter can also edit a file in the owner's
  folder. The adapter adds no access a local program does not already
  have to `bookmarks.json`.
- **Reading, by default (`"reading": "task"`):**

| Where | Returned |
|---|---|
| inside a review folder | everything about its entries, since Claude wrote them or was asked to work on them |
| everywhere else | folders: identity, title, number of entries. Bookmarks: identity, title, and whether it is an observation, a timed bookmark or untimed. |
| never, by default | notes, places, field values, times, views and subjects outside a review folder |

- **Broader reading** is a second switch in the same dialog, off by
  default, with this said beside it: *What Claude reads from your library
  becomes part of your conversation with Claude, which is not on this
  computer.* With it on, `read` returns notes, places and field values for
  the whole library.
- **Writing:** inside a review folder the interface made. No deletion, no
  restore, no export, no change of format.
- **The owner's other projects** call the operations in-process and are
  bound by the same switch and the same task-folder rule.

## 10. The adapter

A main class in the distribution (proposed `juranometria.mcp`), started by
Claude as a child process. JSON-RPC over standard input and output, one
message a line, written with the hand-written `Json` the format already
uses, which needs a one-line writer. No library is added. It implements
`initialize`, `tools/list` and `tools/call`. The current revision of the
MCP specification is to be read when #781 starts; this study did not check
it.

**Packaging.** A third launcher beside the smoke and acceptance ones,
`juranometria-mcp`, headless, added by `scripts/build-app-image.sh`; the
portable archive gets a small script running the same main class.

```json
{ "mcpServers": { "juranometria": {
    "command": "/Applications/JUranometria.app/Contents/MacOS/juranometria-mcp" } } }
```

**Windows: unverified.** A jpackage launcher there has standard input and
output only if built as a console program. Whether the extra-launcher
property for that works in this build is not known and is not claimed
until tested.

**The tools** are the six operations: `library_status`, `library_read`,
`atlas_lookup`, `task_list`, `task_open`, `task_put`. The adapter
translates and does nothing else: no rule lives in it.

## 11. Two walks through

Capture parsing belongs to the client: Claude reads file names and sidecar
files with its own tools and brings the adapter facts, not files.

### Captures into observations

The owner says: *"Make bookmarks for last night's captures in
`~/Astro/2026-12-29`."* Claude lists the folder and reads the sidecars:
forty frames of M 33 and twelve of M 31, each with a start time, an
exposure and a filter, and a site latitude and longitude in the M 33
sidecars only.

```
library_status  {}
  -> { "integration": "on", "reading": "task", "state": "available", "format": 3,
       "bookmarks": 214, "folders": 19, "application": "7.6.0" }

atlas_lookup    { "query": "M 33" }
  -> { "answer": "exact",
       "match": { "label": "M 33", "kind": "deep-sky", "id": "NGC 598", "ra": 23.4620, "dec": 30.6602 } }

task_open       { "key": "captures/2026-12-29", "title": "Captures 2026-12-29" }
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
not an observation and cannot hold objects, which the result says.
Anything else unknown, a missing filter or an unreadable exposure, is left
out of the note and not asked about.

One entry per target per session is Claude's grouping; the tool's
description says so and the operations do not enforce it.

A wide frame holding M 31, M 32 and M 110 is one observation with two
objects inside it, **in a library already at version 3**:

```
    { "key": "2026-12-29/M31/M32", "kind": "object", "in": "2026-12-29/M31",
      "title": "M 32", "subject": { "kind": "deep-sky", "id": "NGC 221" },
      "view": { "ra": 10.6743, "dec": 40.8653, "field": 0.5 } }
```

In a library at version 1 or 2 that item is refused: *an object inside an
observation would make this library version 3; add the first one in
JUranometria, which asks you first.* Claude then offers M 32 and M 110 as
entries of their own.

Later the owner says *"The M 33 time is wrong, it was 20:42."* Claude sends
the same key with the new time. Untouched by the owner, it is `updated`.
Already corrected in the application, it is `yours`, nothing changes, and
Claude says so.

### An observing plan into folders and targets

```
task_open  { "key": "plan/january-galaxies", "title": "Plan · January galaxies" }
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

Planned targets are untimed: "after 21:00" is a constraint and goes in the
note. Had the owner said *"the occultation is at 22:14:30 UTC on the 8th"*,
that target carries `"time": "2027-01-08T22:14:30Z"` as an event time.
Items are stored in the order sent, which is the order the tree shows; the
table sorts by time and puts untimed entries last, as it does for the
owner's own.

When the owner drops M 82 and adds NGC 2403, Claude sends the new target.
M 82 is deleted by nobody but the owner, with the application's own
control; Claude says it is still there.

When the plan is good, the owner drags the night folders into the
permanent library. From then they are `accepted`, and nothing Claude sends
reaches them. A new target for a night that was moved out is refused: its
folder is no longer the task's.

## 12. The cases asked about

| Case | What happens |
|---|---|
| **The application is closed** | The adapter works alone through the service. The application reads the result when it next starts. |
| **The application is open** | The adapter writes under the lock. Within about a second the application re-reads, and the tab and any open folder table refresh, keeping selection and expansion. |
| **The owner edits while Claude writes** | Whichever is second re-reads under the lock first. A different entry: both stand. The same entry: Claude's write is `yours` and changes nothing; the owner's dialog, if it was the later one, says the entry changed and keeps the draft. |
| **A stale write** | The file: cannot happen, every write starts from disk. An entry: caught by its version before saving, from either program. |
| **A retry, the same call twice, or after a restart** | The same keys are the same entries. `unchanged`, and no save. |
| **The adapter dies mid-call** | All of the call is in the library or none; the next call settles which, and asks if it cannot tell (§8). |
| **The review folder renamed or moved** | The task carries on, under the owner's name and place. |
| **The review folder deleted** | The task is over; Claude is told, and asks before making another. |
| **A restore or a recovery** | Under the same lock. The integration file is left; a retry then never duplicates and never overwrites (§8). |
| **The library is newer or unreadable** | Reads say which; every write is refused with the application's words. |
| **Integration is off** | `status` says so and where to turn it on. Everything else is refused. |
| **An older build is running too** | It does not take part. It must be closed; nothing can detect that it is not. |

## 13. Format, export, restore

- **The format is unchanged.** No new member is written. There is no "made
  by Claude" mark in the file: the review folder is the mark, and it goes
  when the owner moves the entries out.
- **The version** of a library is never raised by the API (ruling 5).
  `writtenBy` is the application's version, as now.
- **Export and restore** are §5 and §8.

## 14. What this costs the guards

- `OfflinePromiseTest`: no change, and the adapter is inside its scan.
- The six-module runtime: no change; nothing new is imported.
- `ToolingBoundaryTest`: the adapter is application code and uses no
  tooling.
- The interface-language ledger: the adapter's words to Claude are English
  and are not interface text. New interface text is the stale-edit notice
  and the Integration dialog, in English and Norwegian.

## 15. Open for the owner's review

The direction is ruled. These details of §5 to §8 are proposals:

1. **Entry versions** as a computed checksum, with every update required
   to name the one it started from, and the old unversioned updates
   removed from the service.
2. **Derived identities** for the entries of a task, from the task's
   identity and the caller's key.
3. **The integration file** beside the library: the switch, the reading
   level, and for each task its key and the versions last written. Left
   alone by export and by restore.
4. **Under doubt, the owner's:** an interrupted call that cannot be shown
   to have saved makes nothing again; Claude asks.
5. **`yours`, `accepted`, `removed`** as results, with `yours` and
   `removed` overridable per item only on the owner's word.
6. **The stale-edit notice:** *Show current*, *Save mine anyway*,
   *Cancel*, the draft kept.
7. **Restore and recovery** re-reading under the lock, recovery refusing
   when the backup is no longer the one offered.
8. **The lock's wait** of five seconds and the once-a-second check.
9. **Not taken up:** defining fields through the API (refused with the
   format), Solar System bodies, a file watch, Windows.

## 16. For #781, once reviewed

The service's lock, re-read, entry versions, batch and `refresh()`, with
tests for two writers and for stale edits, which do not exist today;
restore, recovery and export under the lock; the operations with their
boundary, retry and reading rules and the integration file; the adapter
and its launcher; the application's timer, the stale-edit notice and the
Integration dialog; the hands-on checklist under `docs/manual-tests`,
with the acceptance case of §8 as written, and capture metadata, a plan,
review in the table, moving entries into the permanent library, editing
while Claude writes, export and restore.

## 17. As built (#781)

Built as written above, with these differences and additions.

**The protocol revision.** The current MCP specification, read on
2026-12-30, is revision `2026-07-28`, which has no opening handshake:
every request carries its version, and `server/discover` describes the
server. Earlier revisions open with `initialize`. The adapter answers
both: a request for `initialize` selects the earlier behaviour for the
life of the process (it answers `2025-11-25`, `2025-06-18`,
`2025-03-26` or `2024-11-05`, whichever was asked, else the newest), and
otherwise each request must name `2026-07-28`. The specification's pages
on `ping` and on batches for the new revision were not found; `ping` is
answered with an empty result, and a batch is refused as an invalid
request. No client has been run against it except this project's own
tests and a shell pipe; the hands-on checklist is the first real one.

**Two more results.** Beside *created*, *updated*, *unchanged*, *yours*,
*accepted* and *removed*, an item can be *interrupted* (it belongs to a
call that died before it could be shown to have saved: it is neither
made nor replaced until the owner says) and *orphaned* (the folder or
observation it was to go in is no longer in the review folder).

**Exact lookups.** An answer is exact when the query, without spacing
and case, is the atlas's identity or one of the designations in its
label: `M 33`, `NGC 598`, `Sirius`, and `Messier 33` as `M 33`. A
descriptive name such as *Andromeda Galaxy* or *Jupiter's Ghost* is
found but uncertain. The names of the Sun, the Moon, the planets and
the larger moons, in English and Norwegian, are never looked up.

**The stale-edit notice** is a question with three answers: *Show
Current*, *Save Mine Anyway* and *Back to My Draft*. *Show Current*
describes the entry as it now is (title, folder, time, place, note, the
number of field values) and returns to the question; it does not open
a second editor. *Save Mine Anyway* replaces the entry that was shown,
and asks again if it changed once more in the meantime. An entry that
was deleted meanwhile is reported as not saved, with the draft kept.

**Status with the integration off** does not look at the library at
all, and reports it as *not read*.

**Keys are read back.** Found in the owner's hands-on test with a real
client: a session started later could not address what an earlier one
wrote, because no tool returned the item keys, and it recovered one by
working out how identities are derived. `library_read` now returns the
key of every entry a task wrote that is still in its review folder. An
entry moved out has none, and neither has anything the owner made.

**Replacing is of a version that was read.** Decided by the owner on
2026-12-31, after a real client replaced an edit and said so afterwards.
Where §8 speaks of the owner's word overriding *yours*, the word alone
is no longer enough for the operations: a caller that means to replace
an edit of the owner's must hand back the entry's version as
`library_read` gave it (`replace_version`). If the entry has changed
again since, it stays *yours* and nothing is written; a bare
`replace: true` is refused. So an edit the caller has not seen cannot be
overwritten, whatever the call says.
`BookmarkOperationsTest.anEditTheCallerHasNotSeenIsNeverReplaced` holds
it. Making again what the owner deleted is still a plain flag: there is
no edit to lose.

**Seen, not asked twice.** Decided by the owner on 2027-01-01, after
retesting with a real client: asked to rename a folder whose title the
owner had edited, it was held back, read the entry, replaced the title
and then said what had been replaced, without a second question. The
owner accepted that: the guarantee is that an edit is never replaced
unseen, and a request that names the change is the owner's word for it.
The adapter's texts say so - replace only when the owner asked for the
change, and tell them what of theirs was replaced. The adapter cannot
make a client ask; a replacement that waits in the application for the
owner's acceptance is a follow-up (#785), not part of #781.

**Limits.** A call takes at most 200 items; folders inside a review
folder go at most 8 deep; a task key is at most 200 characters and an
item key 300.

**Not built here:** HTTP or any network transport, Solar System
subjects, defining fields, deleting, moving out of a review folder,
restore or export through the operations. The Windows launcher is built
with a console and is unverified.
