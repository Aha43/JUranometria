# Sprint 66 handover — Bookmark Integration

Sprint 66 follows the Observing Library road (#750). The design (#783,
seven rulings) and the implementation (#781) landed together in PR #784 as
`7ade19b2`. This handover (#782) names no release: VERSION is 7.5.0, which
is published, and the feature sits under *Unreleased*. Which version
carries it, and when, is a release decision.

## What shipped

A local way for an assistant on this computer to prepare bookmarks for the
owner to review. Three layers, each usable without the one above it:

- **The library service is safe for two programs.** The application and
  the adapter take the same lock, read the document again under it, check
  and save atomically. An edit carries the version of the entry it started
  from, so a stale edit is refused, not overwritten. Restore, recovery and
  export go through the same path.
- **Bookmark operations** (`juranometria.bookmark.integration`),
  independent of any transport: status, read, lookup, list tasks, open a
  task, put.
- **A local MCP adapter** (`juranometria.mcp`, launcher
  `juranometria-mcp`): the six operations as six tools over standard input
  and output. No socket, no network.

In the application: *Bookmarks ▸ Library ▸ Integration…*, the owner's
switch with the reading level; a notice when the entry behind an open
dialog has changed (*Show Current · Save Mine Anyway · Back to My Draft*),
with the draft kept; and the library looks at its document once a second,
so what the adapter saves appears without a restart.

The rulings in the owner's words, and what was built against each, are in
the [design record](../decisions/bookmark-integration.md); §17 lists where
the build differs from the study.

Not in this sprint, as ruled: HTTP or any network transport, Solar System
subjects, defining fields, deleting or moving entries out through the
operations, and any write that would raise the library's format.

## The contract, as approved and built

**Off by default, and the owner's to turn on.** The switch is local, lives
beside the library in `bookmarks-integration.json`, and the adapter honours
it with the application closed. While it is off, every tool but the status
refuses, and the status does not read the library.

**Reading is task-scoped by default.** A client reads the review folders
its tasks made. Notes, saved places and field values elsewhere stay
private unless the owner chooses the broader level, and the dialog says
that what is returned to the assistant can enter the conversation. Outside
review folders a task-scoped read still returns each bookmark's kind
(*observation*, *timed*, *untimed*) with its title.

**Writing happens only inside a review folder** that `task_open` made. The
owner reviews it in JUranometria and moves entries into the library there.
The operations never delete.

**A retry leaves the owner's changes alone.** An entry's identity is
derived from its task and the caller's key, and the version last written
for each key is kept in the integration file. Repeating a task, after a
restart as before one, reports what the owner edited (*yours*), moved out
(*accepted*) or deleted (*removed*) and leaves it as the owner has it.

**Keys are read back.** `library_read` returns the key and version of each
entry a task wrote that is still in its review folder, so a later session
can address it without guessing.

**An edit is never replaced unseen.** Replacing an entry the owner edited
takes the version a read gave (`replace_version`). An entry changed since
is left as it is, and a bare `replace` is refused. The adapter does not
make a client ask first: the owner accepted, on 2027-01-01, that a request
naming the change is the owner's word for it. A replacement that waits in
the application for acceptance is proposed in #785.

**Names resolve exactly or not at all.** `atlas_lookup` gives an identity
only for an exact answer; otherwise the client is to ask. Solar System
names are refused as subjects: "Jupiter" never becomes the Ghost of
Jupiter.

**Planned targets carry no time.** Constraints such as "after 21:00" go in
the note.

**The protocol.** The adapter answers the 2026-07-28 revision of MCP and
the earlier `initialize` handshake. Standard output carries protocol
messages only.

**Limits.** A call takes at most 200 items; folders inside a review folder
go at most 8 deep; a task key is at most 200 characters and an item key
300.

## Workflows demonstrated

All with a real Claude Code session against the packaged adapter, by the
owner, on a disposable library:

- **Captures into observations.** A list of captures became three
  bookmarks in a review folder, each with its subject, time and view.
- **An observing plan into folders and targets.** Two nights as folders,
  targets inside, untimed, with constraints in the notes.
- **Review as a table.** Both review folders opened in the folder table.
- **Edit, move, delete, then the same request again after a restart of
  the client.** Nothing was written; the three changes were reported and
  preserved.
- **An uncertain name.** "Pinwheel" was asked about, and M 101 chosen by
  the owner.
- **Renaming an entry from a later session**, through the keys a read
  returns, with four adapter calls and no shell.
- **Replacing an edit the owner asked to have changed**, twice: the write
  was held back, the entry read, the edit replaced, and the owner told
  what of theirs was replaced.

## Compatibility

**The library format did not change.** The operations refuse a write that
would raise it. A library is written in the version it had.

**A new file beside the library**, `bookmarks-integration.json`, holds the
switch, the reading level and each task's record. It is not part of an
export. A library restored from an export keeps working; what that means
for tasks recorded against the replaced library is in the design record
(§8, *Export, restore and the integration file*).

**Builds before this one do not take part in the protocol.** 7.5.0 and
earlier neither lock nor read again. Run beside the adapter or beside a
newer application, such a build can overwrite what they wrote, and nothing
can detect it. It must be closed before integration is switched on for a
library; the switch says so. This is stated, not measured: no published
older build was run beside the adapter.

**A library on a synchronised or network drive** is out of scope; file
locks there are not to be relied on (#688).

**The launcher on each platform.** The image build starts the packaged
`juranometria-mcp` and requires its handshake, its six tools and a status
of off. In CI on the landed head `0aea360d` that check printed `bookmark
adapter OK` in all four image jobs: macOS arm64, macOS x64, Linux x64 and
Windows x64. So the Windows launcher, built with a console, answered over
standard input and output on GitHub's Windows runner. No client has been
connected to it on Windows, macOS x64 or Linux, by hand or otherwise; the
design record and the packaging note still call Windows unverified, and
this handover does not change them.

**The portable archive** carries `juranometria-mcp` as a script. Its
presence in the archive is checked by name. No gate runs it.

## Hands-on observations and verdict

**PASS**, the owner, 2026-12-31, macOS on Apple silicon: "PASS, accepted
on the coder's scripted runs for the rest". The
[hands-on record](../manual-tests/781-bookmark-integration.md) gives every
step.

- **Observed by the owner with a real client:** steps 1, 2, 3, 5 and 7 in
  full, and two of the six boxes of step 9.
- **Accepted on the coder's scripted runs, boxes left unticked:** steps 4,
  6, 8, 10, 11 and 12 and the other four boxes of step 9. Those runs used
  scripted adapter calls and the application through screen control.
- **The verdict predates two changes.** After it, on the owner's
  decisions, replacing an edit came to require the version read
  (`6f2461ed`), and the adapter's texts were reworded to say what the
  owner accepted (`9edc6237`). The owner retested the replace rule with a
  real client on each, on 2027-01-01, and accepted the result. Step 6 and
  the replacement in step 9 were not repeated as written.
- **Found in hands-on testing and fixed:** the Integration dialog cut off
  its last two texts; the line after a stale edit was cut off; no tool
  returned item keys, so a restarted client worked one out with shell
  scripts; a client could replace an edit it had not read.
- **Found and accepted by the owner:** asked to add Jupiter, the client
  added a bookmark with no subject at a position it estimated itself, and
  said so.
- **Seen and not explained:** macOS showed a "Data Access Blocked" message
  during one session. It was attributed, without verification, to the
  client searching `~/Library/Application Support`.
- Intel macOS, Windows and Linux were not tested by hand.

## The Norwegian wording

Forty Norwegian texts are new in this sprint. **None has been reviewed.**

## Qualification

Local qualification used Temurin 21.0.12.1+1 in a separate clean checkout,
on plans approved by the owner. The full plan (gates 1, 2, 5, 6, 7 and the
site build, with 3 and 4 held by recorded contract runs) passed on three
heads in turn: `b8b3ef91`, `2f574e31` and `9edc6237`. After `9edc6237` the
branch changed in two documentation files only, and on the owner's
decision gates 1 and 7 were run on each later head with the rest carried
forward.

| Result | Head | Outcome |
|---|---|---|
| Gate 1, full suite | `0aea360d` | 2,961 found, 2,949 passed, 0 failed, 12 aborted |
| Gate 7, tree and provenance | `0aea360d` | tree unchanged, no provenance row moved |
| Gate 2, interface evidence | `9edc6237` | OK |
| Gates 3–4, evidence contracts | `9edc6237` | recorded contract runs clean |
| Gate 5, packaged acceptance | `9edc6237` | OK, with `bookmark adapter OK` |
| Gate 6, portable archive | `9edc6237` | built twice and verified |
| Site build | `9edc6237` | 24 pages assembled and checked |

Gate 1 on `9edc6237` was 2,961 found, 2,912 passed, 0 failed, 49 aborted.
The gate accepted the aborted tests as explained on every head; they were
not listed one by one in this sprint's records.

**CI was not a single clean round.** What happened, in order:

- On `2f574e31` and on `ce7b01c0` one macOS arm64 job each was cancelled
  unstarted for want of a hosted runner, and was then served by the
  fallback runner on the owner's selection (#778). Both passed.
- CI on `ce7b01c0` was green on a trial merge onto `main` at `5d91e739`.
  Before the merge `main` moved to `02f33248` (#786). The pull request was
  closed and reopened to get runs on the new base; those runs recorded the
  old trial merge again, so that round qualified nothing, and the fallback
  script refused to serve it for that reason. The coder first reported
  that round as being on the new base, from the pull request's merge
  commit and not from the runs' own records, and corrected it when the
  refusal showed otherwise.
- In that discarded round `display` failed once, in
  `SprintTwentyThreeJourneyTest.theWholeInstrumentAfterAllSixCorrections`.
  The same test passed in that round's `test` job and in both jobs on the
  final head. The failure was not investigated.
- `main` was merged into the branch, giving `0aea360d`. CI ran once on it
  and every required job was green on hosted runners, on trial merge
  `538bdbb4`. Nothing was rerun on that head.

The landing `7ade19b2` has the qualified base `02f33248` and the accepted
head `0aea360d` as parents, and its tree `fcfccc1b` is the tree of CI's
trial merge `538bdbb4` (`verify-merge-identity.sh`, 4 of 4 proven). The
post-merge `test` and `pages` runs on `main` passed. See
[PR #784](https://github.com/Aha43/JUranometria/pull/784) for the
qualification table.

The automated Codex review did not run; it is switched off.

## What the automated record holds

- Four new test classes with 49 tests. `SharedLibraryTest` (15) holds the
  service: a change starts from the document as it is, a stale edit is
  caught before it is saved, two writers and the lock, and restore, export
  and recovery beside another program. `BookmarkOperationsTest` (21) holds the
  operations, with the owner's acceptance case first, an interrupted write
  between saving the library and saving the integration file, keys read
  back by a later session, and an unseen edit never replaced.
  `McpServerTest` (6) holds the adapter: both protocol revisions, an
  import through the tools and its retry after a restart, a refusal in
  words, and that Jupiter is no nebula.
  `SharedLibraryUiTest` (7) holds the stale-edit notice and the
  Integration dialog in both languages.
- The interruption is simulated. No test kills a real process.
- The image build's launcher check, in every native image, printing
  `bookmark adapter OK`.
- Eight existing test classes were adjusted, seven for the service and
  one for the language ledger's bound.
- Records that moved: fourteen rows of the language ledger and its bound;
  the packaging note in `docs/development.md`;
  [CHANGELOG.md](../../CHANGELOG.md) under *Unreleased*. No picture, sheet
  or provenance row moved.
- Held by hand only: everything a real client does with the tools. The
  tests hold what the adapter answers, not what an assistant then says to
  the owner.

## Remaining questions

1. **Which release carries this.** Main holds the published 7.5.0 and,
   after it, this feature under *Unreleased*. The sprint's issues name
   7.6.0; deciding it is the owner's.
2. **Asking before replacing is not enforced.** Accepted for this sprint;
   #785 proposes a replacement that waits in the application. It has no
   milestone.
3. **The launcher has had no client on Windows, macOS x64 or Linux.** It
   answers the build's check there. The records still say Windows is
   unverified.
4. **Older builds beside the adapter are unmeasured.** The rule that they
   must be closed is stated in the switch and the records, not tested.
5. **No real process kill.** The interrupted write is simulated.
6. **The portable script is not run by any gate.**
7. **The tool schema does not mark a view as required.** In the owner's
   first session a `task_put` without views was refused whole. Noted, not
   changed.
8. **A subject-less Solar System bookmark at an estimated position** is
   what "add Jupiter" gives. Accepted by the owner; Solar System lookup is
   left for later by ruling.
9. **One unexplained `display` failure** in a discarded CI round, in a
   journey test this sprint did not touch.
10. **The "Data Access Blocked" message** is unexplained.
11. **Cosmetic, left:** the notice's buttons are laid out right to left on
    macOS, and *The Entry As It Is Now* carries a warning sign although it
    only informs.
12. **The Norwegian words are unreviewed.** Forty texts.
13. **Hand testing is on one platform.** Apple silicon macOS.
14. **#783 is still open.** Its rulings are recorded and its design landed
    with #781; closing it is the owner's.
15. **The owner's test setup is still in place:** a Claude Code entry
    `juranometria-test` pointing at a build folder on the owner's Mac, and
    disposable libraries there. They are outside the repository.

## Handover gate proposal and release boundary

Run gate 1 (full suite) and gate 7 (tree and provenance) on the eventual
handover commit using Temurin 21.0.12.1+1. The handover adds this review
document and nothing else. Gates 2 to 6 and the site build have no changed
inputs from it. The feature's integrated qualification is recorded on
PR #784 and above.

After handover acceptance and approval of the gate plan, qualify the
handover, open its PR, run CI once and stop for a pinned merge. Any version
change, release PR, rehearsal, tag and publication remain separate release
decisions.
