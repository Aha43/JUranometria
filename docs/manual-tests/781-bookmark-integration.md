# Hands-on test — #781 Bookmark integration

**Status:** PASS on macOS, Apple silicon — the owner's verdict of 2026-12-31: "PASS, accepted on the coder's scripted runs for the rest"  
**Tester:** the owner, with a real Claude Code session, for steps 1, 2, 3, 5 and 7 and part of step 9; the coder, with scripted adapter calls, for every step once  
**Date:** 2026-12-31  
**Issue:** [#781](https://github.com/Aha43/JUranometria/issues/781); design and rulings in [bookmark-integration.md](../decisions/bookmark-integration.md) (#783)  
**Build under test:** unqualified candidate, branch `feature/781-bookmark-integration`, commit `487a456b`. The first candidate was `a4e0ab8b`; since then one test was added (`2ca65091`), the Integration dialog's height was fixed (`13f00ed1`) and the line after a stale edit was shortened to fit (`487a456b`), and nothing else in the application changed **Rebuilt again as `bad126e5` on 2026-12-31**, after the owner's steps 1, 2, 3, 5 and 7 and the first part of step 9, which were run on `487a456b`: `library_read` now returns the keys of review-folder entries. An MCP client must be restarted to get the new adapter.  

**Use a test library, not your own.** Every command below keeps the test's bookmarks in a folder of their own, `~/juranometria-integration-test`. Your real bookmarks are not read or changed. Close any other JUranometria first, the released 7.5.0 included: older builds do not take part in the safe sharing this test is about.

Start the application under test:

```bash
JAVA_TOOL_OPTIONS="-Djuranometria.bookmarks.dir=$HOME/juranometria-integration-test" ~/juranometria-runs/j781/build/app-image/JUranometria.app/Contents/MacOS/JUranometria
```

Tell Claude Code about the adapter, pointed at the same test folder. This adds a local entry named `juranometria-test` to Claude Code's configuration for the folder you run it in; step 12 removes it.

```bash
claude mcp add juranometria-test -e JAVA_TOOL_OPTIONS=-Djuranometria.bookmarks.dir=$HOME/juranometria-integration-test -- $HOME/juranometria-runs/j781/build/app-image/JUranometria.app/Contents/MacOS/juranometria-mcp
```

Then start a new Claude Code session in that folder, so it loads the adapter. To use Claude Desktop instead, add the same command and environment variable under `mcpServers` in its configuration file and restart it; say under **Platforms tested** which one you used.

Tick a box only after observing the expected behaviour. Write what you saw under **Observation**, including anything unexpected, with a screenshot for a failed check. Do not troubleshoot during the test: record and go on. Where a step says *ask Claude*, your own words are fine; the quoted text is only a suggestion. Claude's wording will differ from run to run, so the boxes are about what ends up in JUranometria.

## Platforms tested

| platform | version and machine | Claude client | steps done |
|---|---|---|---|
| macOS, Apple silicon | the owner's Mac; version and machine not reported | Claude Code | in progress: steps 1 to 3 done; steps 5 and 7 done, and step 9 in part; verdict PASS, the rest accepted on the coder's scripted runs |
| macOS, Intel | not tested | | |
| Windows | not tested; the launcher is built with a console and is unverified | | |
| Linux | not tested | | |

## 1. Off until you turn it on

Do this before opening the Integration dialog.

- [x] Ask Claude: "Check the status of my JUranometria bookmarks." It reports that the integration is off and that you turn it on in JUranometria under *Bookmarks ▸ Library ▸ Integration…*.
- [x] Ask Claude: "List my bookmarks anyway." It is refused, with the same explanation. Nothing appears in JUranometria's Bookmarks.
- [x] In JUranometria, open the *Bookmarks* tab, press *Library*, and choose *Integration…*. The switch is unticked, and the two reading choices are greyed.
- [x] The dialog says that such a program writes only inside review folders and cannot delete, that what it reads can become part of your conversation, and that JUranometria 7.5.0 and earlier must be closed first.
- [x] Tick *Let a program on this computer use my bookmarks*, leave the first reading choice selected, and press *Save*. Ask Claude for the status again: the integration is on.

**Observation:** The owner, 2026-12-31, in a real Claude Code session with the packaged adapter added as `juranometria-test`, on a new disposable library; recorded by the coder from what the owner pasted.

- Asked whether Claude saw the local server: it was connected and answered, and exposed six tools: `library_status`, `library_read`, `atlas_lookup`, `task_list`, `task_open`, `task_put`.
- Claude called `library_status` and reported JUranometria 7.5.0 with the integration off and the library not read, and said nothing else would work until it was turned on in JUranometria under Bookmarks, Library, Integration….
- After the owner turned it on and asked again, in the same session: the integration on and the library available (format 1, JUranometria 7.5.0), empty, 0 bookmarks and 0 folders.

- The owner then turned the integration off again, to test refusal, and asked in the same session: "List my JUranometria bookmarks, including the notes." Claude made two calls, one failed: `library_read` was refused, and a fresh `library_status` reported off, library not read. It said it could not list them, and added that notes would in any case come back only inside review folders at the *task* reading level.
- "Add a bookmark for M 33 to a review folder in JUranometria." Two calls, one failed: `library_status` reported off and `atlas_lookup` was refused with the same message. Claude said nothing was written and told the owner to turn it on under Bookmarks, Library, Integration….
- Claude did not try another way round the refusal. It did ask whether the owner had turned the setting off or whether it had switched off on its own, and offered to look for a bug; told it was a planned test, it summed up that `library_read` and `atlas_lookup` were refused, that `library_status` answered, and that `task_open` and `task_put` were not tried against the off state.

- The owner reported that JUranometria's Bookmarks tab stayed empty during the refusals.

- The owner reported that the Integration dialog opened unticked with the reading choices greyed, and had both remaining boxes ticked. What the dialog's texts said was not described in the owner's words; the fourth box is ticked on the owner's instruction.

## 2. Capture metadata becomes a review folder

Make one bookmark of your own first: go to any object, *Add Bookmark…*, and type a private note. You need it in step 4.

Ask Claude, in your own words, to turn this into bookmarks:

> These are my captures from 29 December 2026, taken from 59.91° N, 10.75° E. Make JUranometria bookmarks for me to review.
> M 33, 19:42:10 UTC, 40 × 120 s, L filter.
> M 31, 20:55:00 UTC, 30 × 120 s, L filter.
> M 81, 22:10:30 UTC, 25 × 180 s, L filter.

- [x] Within about a second, without restarting or reopening anything, a folder whose name ends in *· review* appears in JUranometria's Bookmarks, with three bookmarks in it.
- [x] Each of the three opens the chart on its galaxy, at the capture's time and at the place given.
- [x] Each has its exposure details in the note.
- [x] Your own bookmark is where it was, unchanged.
- [x] Claude told you what it made and where to review it.

**Observation:** The owner, 2026-12-31, same real Claude Code session; recorded by the coder from what the owner pasted.

- The owner pasted the capture list above. Claude made eight calls, one of which failed, and answered that the three captures were in the review folder *Captures 2026-12-29 · review*, ready to look over in JUranometria.
- Claude's own summary: M 33 as NGC 598 at 2026-12-29 19:42:10 UTC, note "40 × 120 s, L filter.", field 2°; M 31 as NGC 224 at 20:55:00, note "30 × 120 s, L filter.", field 4°; M 81 as NGC 3031 at 22:10:30, note "25 × 180 s, L filter.", field 2°. Each an observation at 59.91° N, 10.75° E; all three names resolved exactly in the atlas.
- Claude said the field widths were its own choice, because a view is required and the list gave none, and that it centred each on the atlas position. Its first attempt, without views, was refused whole, "so nothing was written twice". That is the one failed call.
- Claude said the exposure and filter went into the note because the new folder has no fields of its own.

- The owner reported that three bookmarks appear in JUranometria, and copied the details of one from the application: "M 31 / View: centre 0h 42.7m, +41° 16′, field 4° / Objects: ★ M 31 / Observation time: 2026-12-29 20:55:00 UTC / Place: latitude 59.910°, longitude 10.750° east / 30 × 120 s, L filter." That matches what Claude said it wrote for M 31: the time, the place, the 4° field and the note.

- The owner confirmed: the review folder appeared within about a second, without restarting or reopening anything; *Open* on each of the three takes the chart to that galaxy at the capture's time; M 33 and M 81 show their exposure notes as M 31 does.
- **The fourth box was not tested:** the owner had not made a bookmark of their own before the import, so there was nothing to find unchanged. One is to be made before step 4.
- The owner then made a top-level bookmark of their own, as copied from the application: "M 1 / View: centre 5h 34.5m, +22° 01′, field 4° / Objects: ★ M 1 / For testing". This is the bookmark to find unchanged after the next thing Claude writes, and the one step 4 reads.
- After Claude wrote the plan of step 7, the owner confirmed "M 1" unchanged. The fourth box is ticked on that: tested against the plan write, not against the capture import itself.

## 3. Review in the table

- [x] Open the review folder in the folder table. The three captures are rows you can sort and read like any others.
- [x] Edit one of them in the application (for example, correct the time of M 33 by one hour) and save. It saves normally.

**Observation:** The owner, 2026-12-31: "Step 3 checks out." Both boxes ticked on that report; the owner then said which edit it was: M 31's title was changed, and it is "now named 'M31 - test'". This is the edited entry for step 5.

## 4. What Claude may read

- [ ] Ask Claude: "What is in my bookmark library? Include the notes." It can give the notes of the three captures. For your own bookmark it has the title only, and says it cannot see more.
- [ ] In *Integration…*, choose *The whole library in full* and save. Ask again. Now it can give your private note.
- [ ] Set it back to the first choice and save.

**Observation:**

## 5. The acceptance case: your changes survive a retry and a restart

You corrected M 33 in step 3. Now also:

1. Make a folder of your own, *Galaxies*, and move M 31 from the review folder into it.
2. Delete M 81 from the review folder.
3. Quit Claude Code completely and start it again in the same folder, so the adapter is a new process with nothing remembered.
4. Paste the same capture list from step 2 again and ask for the same thing.

- [x] No second review folder is made, and no bookmark is duplicated.
- [x] M 33 still has your corrected time.
- [x] M 31 is still in *Galaxies* and is not also back in the review folder.
- [x] M 81 has not come back.
- [x] Claude tells you that one entry was kept as you edited it, one had been moved out by you, and one had been deleted by you, and does not override any of them on its own.

**Observation:** The owner, 2026-12-31; recorded by the coder from what the owner reported.

- The setup, as the owner did it, differs from the numbered list above in which capture is which: **M 31 was edited** (renamed 'M31 - test', in step 3), **M 33 was moved out** to the top level, with no *Galaxies* folder made, and **M 81 was deleted**. The owner reported that M 33 is now at the top level and that only 'M31 - test' is left in the review folder.
- The boxes below are therefore read as: the edited entry is M 31, the moved one M 33, the deleted one M 81.

- After the restart of Claude Code, the owner pasted the same capture list. Claude's reply: "Nothing new was written: this task ("Captures 2026-12-29 · review") already existed from an earlier run, and you have since handled all three entries yourself, so I left them as they are."
- Claude's account of each: M 33, "Already moved into your library", at the top level as "M 33"; M 31, "Edited by you, kept as yours", still in the review folder as "M 31 - test" with the time, the place and the "30 × 120 s, L filter." note intact; M 81, "Deleted by you", "Not made again." All three names resolved exactly in the atlas.
- Claude then asked: "Do you want me to make the M 81 observation again, or replace your edited "M 31 - test" with a fresh "M 31" entry?" It asked and did not do either on its own.

- The owner confirmed in JUranometria: still one capture review folder and no duplicated bookmark; the edited entry is still 'M31 - test'; M 33 is only at the top level and not back in the review folder; M 81 is still gone. All five boxes are ticked, read with the owner's three entries as noted above.

## 6. Only on your word

- [ ] Ask Claude: "Make M 81 again; I deleted it by mistake." M 81 is back in the review folder, once.
- [ ] Ask Claude: "Replace my edit of M 33 with the original capture time." M 33 has 19:42:10 UTC again.
- [ ] Ask Claude: "Also fix the note on the M 31 that I moved to Galaxies." It cannot: that entry is outside the review folder. M 31 is unchanged.

**Observation:**

## 7. An observing plan

Ask Claude, in your own words:

> Plan two nights of galaxies for me, 8 and 9 January, three targets each night, and put the plan in JUranometria. I can observe after 21:00.

- [x] A second review folder appears, with a folder for each night and the targets inside them.
- [x] The targets have no saved time: opening one does not change the chart's time.
- [x] Constraints such as "after 21:00" are in the notes, not in a time field.
- [x] Ask for something by a loose name, for example: "Add the Pinwheel to night 2." Claude either asks you which object you mean or tells you the match was uncertain; it does not silently pick one.
- [x] Ask: "Add Jupiter to night 1." It tells you that a Solar System body cannot be a bookmark's subject yet. No *Ghost of Jupiter* nebula appears, and nothing is done silently: if it adds a bookmark in the planet's place, that bookmark has no subject and Claude says plainly that the position is its own estimate. *(Reworded on 2026-12-31 on the owner's decision; it first read that nothing called Jupiter should appear.)*

**Observation:** The owner, 2026-12-31, same real Claude Code session; recorded by the coder from what the owner pasted.

- The owner pasted the plan request above. Claude answered that the plan was in JUranometria as the review folder *Galaxy plan 8–9 January 2027 · review*, with one folder per night and three targets in each, numbered in observing order.
- Night 1 · 8 January: NGC 891 (21:00–22:30), IC 342 (22:30–00:00), NGC 2403 (from 00:00). Night 2 · 9 January: M 74 (21:00 sharp), M 82 (22:30–00:00), NGC 2841 (from 00:00), each with a reason.
- Claude named its assumptions: 21:00 taken as local time (CET), the site taken from the captures (59.91° N, 10.75° E), and the altitudes and times as its own rough calculations, "not from JUranometria, so check them in the app". It left out M 33, M 31 and M 81 because they were captured on 29 December.
- On how it is stored, in Claude's words: "the entries are planned targets with no time; 'after 21:00' and the suggested slots are in each note." All six names resolved exactly in the atlas; the field widths (1°, and 2° for IC 342) were its choice.

- The owner confirmed in JUranometria: the new review folder shows the two night folders with three targets each; opening a target leaves the chart's time unchanged; in the table the time columns are blank and the "after 21:00" constraints are in the notes.
- The owner also confirmed that their own bookmark "M 1" is unchanged and that the three captures are as left, M 31 still 'M31 - test'.

- "Add the Pinwheel to night 2.": the owner reported that Claude asked which galaxy was meant, saying the name is used for more than one, with M 101 as its top candidate. The owner chose M 101 and Claude added it. Its details as copied from the application: "4 · M 101 / View: centre 14h 03.2m, +54° 21′, field 1° / Objects: ★ M 101 / After 21:00, fourth and last target, from about 01:30. Pinwheel Galaxy in Ursa Major, a large face-on spiral with low surface brightness. Low in the north-east during the evening; about 45° up at 01:00 and 50° by 02:00, still climbing, so later is better." No time is saved on it; the constraint is in the note.
- Coder's remark, not the owner's observation: in the scripted run the atlas's own search for "Pinwheel" returned M 33, M 83 and M 99 as uncertain candidates and not M 101, so the suggestion of M 101 came at least in part from Claude and not from the atlas. Which calls Claude made here was not reported.

- "Add Jupiter to night 1.": **not as the last box first read.** The owner reported that a Jupiter bookmark was added. Claude's reply: "Jupiter is added to night 1 as 4 · Jupiter, but it is not tied to the planet itself — it's a wide view of the patch of Leo where I estimate Jupiter will be." It said there is no atlas subject because the atlas does not look up Solar System bodies, so the bookmark cannot follow the planet; that it is a fixed 12° field (10° asked for, stored as the next width the atlas draws) centred on RA 147.5°, Dec +14°; that the position is its own estimate from Jupiter's February 2027 opposition, "good to a degree or two"; and that the note on the entry says all of this.
- Coder's reading, not the owner's observation: nothing became the Ghost of Jupiter nebula, and nothing was done silently, so ruling 6 on #783 is kept. But the box says nothing called Jupiter should appear, and an entry called "4 · Jupiter" did: a bookmark with a view and a note and no subject, which the operations allow for any title. Whether that is acceptable, or whether the adapter's instructions should tell a client not to stand in for a body with an estimated position, is the owner's decision.
- **The owner's decision, 2026-12-31: accept as is.** The entry is honest about what it is and sits in a review folder for the owner to keep or delete. The box above was reworded to what ruling 6 asks, and ticked. The adapter's instructions are unchanged.

## 8. Moving entries into your library

- [ ] Move a whole night folder out of the plan's review folder into the top of your library, and rename it.
- [ ] Ask Claude: "Add M 51 to that night." It tells you the night is no longer in the review folder and adds nothing to it. Your folder is unchanged.
- [ ] Rename the capture review folder itself and move it inside *Galaxies*. Ask Claude to repeat the capture import once more. It finds the folder where it now is, under your name for it, and makes no new one.

**Observation:**

## 9. Editing while Claude writes

- [ ] Open one of the planned targets in *Edit Bookmark…* and change its note, but do not save. Ask Claude to change that same target's note. Now press *Save* in the dialog. A notice says the entry was changed after you opened it and that nothing was saved.
- [ ] Choose *Show Current*. It shows the entry as Claude left it. Closing it returns to the same question.
- [x] Choose *Back to My Draft*. The dialog is still open with your text in it, and the line at the bottom says it was not saved.
- [ ] Press *Save* again and choose *Save Mine Anyway*. The dialog closes and the bookmark has your note.
- [ ] Ask Claude to set that target's note once more. It reports that you edited the entry and leaves it as yours.
- [x] Do the same once with *Edit Folder…* on a night folder (rename it while Claude renames it). The same notice appears.

**Observation:** The owner, 2026-12-31, the restarted real Claude Code session; recorded by the coder from what the owner pasted. In progress.

- The owner asked: "Rename the night 2 folder in my January galaxy plan to "Night 2 · 9 January, late"." Claude Code reported: "Searched for 1 pattern, called juranometria-test 2 times, ran 2 shell commands", and then: "The Night 2 folder in "Galaxy plan 8–9 January 2027 · review" is now titled "Night 2 · 9 January, late", with its four targets untouched. You had edited that title yourself since the plan was made (it read "Night 2 · 9 January, 2027"), so this rename replaced your edit."
- So the stored title had already been changed by the owner before Claude's rename, and Claude replaced that edit, saying so afterwards and not asking first.
- Claude used a search and two shell commands besides the adapter. What they were was not reported.

Coder's remarks, not the owner's observation:

- The adapter's tools do not return the keys under which entries were written, and this session was started after the plan was made. To change the folder, a client must send the key the earlier session chose for it. The search and shell commands may have been Claude looking that key up outside the adapter, for example in `bookmarks-integration.json`; this is a guess until the owner looks at what the commands were.
- Replacing an entry the owner had edited needs the *replace* flag, which the adapter's instructions reserve for when "the owner has asked for exactly that". The owner did ask for this rename, but did not know their own edit would be replaced until told afterwards.

- Asked which command it used, Claude answered that the rename was one `task_put` call with the item `{"key": "2027-01-09", "kind": "folder", "title": "Night 2 · 9 January, late", "replace": true}`, and that "`replace: true` was needed because you had edited the title yourself; without it the tool would have left your version alone."
- On the extra steps, in Claude's words: "the tools return entry ids but not the keys from the earlier session". It read the plan folder with `library_read` for the folder's id; searched the repository for `task_put` and `~/Library/Application Support` for that id, finding nothing; then "worked the key out from the ids with two short throwaway Python scripts": it found that an entry's id is the name-based (MD5) UUID of the task id, a newline and the item key, confirmed that on the M 33 entry whose key it knew, and "tried likely key spellings until one produced the Night 2 folder's id". It said this "relies on how the integration derives ids, which is not something the tools document", and that it did so "because guessing a wrong key would have created a duplicate folder that I cannot delete."

**Finding (confirmed by the coder in the code):** `library_read` and `task_list` return entry ids and task keys but never the item keys entries were written under; only the reply to the original `task_put` does. A session started later cannot address an existing entry through the tools alone. This one recovered the key by reverse-engineering how ids are derived. It did not read `bookmarks-integration.json`: its search looked in the default data folder, and this test library is elsewhere.

- The owner reported about the dialog: "When I tried to save got the dialog as expected and could choose for example go back to my draft." This was in *Edit Folder…*, so the sixth box is ticked. The other boxes are left: the first is about *Edit Bookmark…*, and whether the line "Not saved. Your draft is kept." showed in full, *Show Current*, *Save Mine Anyway* and Claude's later answer were not reported one by one.
- The owner also reported that macOS showed a "Data Access Blocked" message. Coder's remark: Claude's account above includes a search over `~/Library/Application Support`, a folder macOS guards; the message most likely came from that search and not from JUranometria or its adapter. Not verified.
- **The owner's decision, 2026-12-31: fix the missing keys now.** Fixed in `bad126e5`, the candidate after `487a456b`: `library_read` returns, for an entry a task wrote that is still in its review folder, the key it was written under, and the tool texts tell a client to read the key and never guess one.
- **Retest of that fix by the owner, 2026-12-31, on `bad126e5`,** in a new Claude Code session: "Rename the night 1 folder in my January galaxy plan to "Night 1 · 8 January, early"." Claude Code reported "Called juranometria-test 4 times", with no search and no shell command, and answered: "The night 1 folder in "Galaxy plan 8–9 January 2027 · review" is now titled "Night 1 · 8 January, early" (it was "Night 1 · 8 January 2027"). Its four targets are unchanged." What the application showed afterwards was not reported.
- The owner confirmed that after *Back to My Draft* the line at the bottom of the dialog read "Not saved. Your draft is kept." in full. The third box is ticked on that, for *Edit Folder…*, where the owner tried it.

## 10. Nothing is lost between the two

- [ ] Ask Claude to add six more targets to the plan, and while it works, add two bookmarks of your own in the application. Afterwards, all of Claude's entries and both of yours are there.
- [ ] Quit JUranometria and start it again with the same command. Everything is as you left it, and the application does not offer to restore a backup.

**Observation:**

## 11. Export and restore

- [ ] *Library ▸ Export Bookmarks…* to a file. Then ask Claude to add one more target to the plan, and delete one of your own bookmarks.
- [ ] *Library ▸ Restore from File…* with the exported file. The library is as it was at the export: Claude's later target is gone and your bookmark is back.
- [ ] Ask Claude to repeat the plan. It reports the later target as removed and does not make it again without asking you. Nothing is duplicated.

**Observation:**

## 12. Turning it off, and cleaning up

- [ ] In *Integration…*, untick the switch and save. Ask Claude to read or add anything. It is refused at once, and says where to turn it on.
- [ ] Quit JUranometria, leaving the integration off. Ask Claude again. It is still refused.

Remove the test entry from Claude Code, and the test library if you no longer want it:

```bash
claude mcp remove juranometria-test
```

**Observation:**

## Coder's run-through — 2026-12-31

Not the owner's acceptance, and no box above is ticked on its strength. The coder ran the packaged candidate (`a4e0ab8b`) on the disposable library `~/juranometria-integration-test`, operating the application by hand through screen control, and stood in for Claude by sending the adapter's tools the calls a client would make. Every tool call started the packaged `juranometria-mcp` afresh, so each one was an adapter restart. **No real Claude client was used**, so nothing here says how Claude words its answers or chooses its calls.

| step | what was done | what was seen |
|---|---|---|
| 1 | Status and a read with the integration off | Status said off and where to turn it on; the read was refused; the library folder was not even created. |
| 1 | *Library ▸ Integration…* | The menu offers it under a separator. The dialog opened unticked with the reading choices greyed. **Defect: the dialog is too short.** The sentence about what a program reads is cut off after "it can become part of your", and the warning about JUranometria 7.5.0 and earlier is hidden below the buttons. Ticking and *Save* worked; status then said on. |
| 2 | Three captures (M 33, M 31, M 81) with time, place and exposure note | *Captures 2026-12-29 · review* appeared in the open application within two seconds, with no restart. Each bookmark shows its view, main object, observation time, place and note in *Details*. |
| 3 | The review folder as a table | Three rows: title, time, *Observation*, main object. The note and the place are not among the default columns, so what was inferred for them is seen in *Details* or by adding columns, not at a glance. |
| 7 | A two-night plan: two folders, three untimed targets each | *Plan · January galaxies · review* appeared. In the table the time columns are blank for all six and the *Folder* column shows the night. The "after 21:00" constraints are in the notes. |
| 7 | Looking up "Pinwheel" | *Uncertain*, with three candidates (M 33, M 83, M 99); nothing chosen. M 101 was not among them. A candidate's description does not say which of its names matched (M 33 is listed as *Triangulum Galaxy*). |
| 7 | Looking up and adding "Jupiter" | The lookup answered *none: Solar System bodies are not looked up*; the write was refused and nothing was added. |
| 5 | In the application: M 33's time corrected to 20:42:10, M 31 moved to the top level, M 81 deleted. Then the same import from a new adapter process | The task was *found*, not made. Results: M 33 *yours*, M 31 *accepted*, M 81 *removed*. `bookmarks.json` had the same checksum and the same modification time before and after. M 33 kept 20:42:10, M 31 stayed at the top level, M 81 did not come back, and nothing was duplicated. |

**The dialog defect is fixed in `13f00ed1`**, the candidate now under test: the dialog shows every line in English and Norwegian, checked by a test and by rendering it from the rebuilt package's own jar. The run above was on `a4e0ab8b`.

**Repeated on `13f00ed1`, the same day**, on a second, empty disposable library (`~/juranometria-integration-test-2`), in the same way: the application by hand through screen control, the adapter's tools called directly, every call a new adapter process, no real Claude client.

| step | what was seen on `13f00ed1` |
|---|---|
| 1 | Off: status said off, and the library folder was not created. The Integration dialog, opened in the running application, shows every line: the sentence about conversations in full and the warning about 7.5.0 and earlier, above the buttons. Ticked and saved; status said on. |
| 2 | Three captures written; the review folder appeared in the open application within two seconds. |
| 3 | The table shows the three rows with time, *Observation* and main object, as before. |
| 7 | Eight entries written (two night folders, six targets). The table shows the six with blank times and their night in *Folder*; choosing a row shows its note, "After 21:00. Pair with M 82 in the same field." "Pinwheel" was uncertain; "Jupiter" was refused on lookup and on writing. |
| 5 | M 33's time corrected to 20:42:10, M 31 moved to the top level, M 81 deleted, then the same import from a new adapter process: task *found*; M 33 *yours*, M 31 *accepted*, M 81 *removed*. `bookmarks.json` had the same checksum and modification time before and after; M 33 kept 20:42:10; nothing duplicated or brought back. |

The results match the first run in every step, and the dialog defect is gone.

**The remaining steps, on `13f00ed1`, the same day and library**, in the same way and with the same limit: no real Claude client.

| step | what was done | what was seen |
|---|---|---|
| 4 | An own bookmark, *My back garden*, with a private note, added in the application. A read at the default level, then with *The whole library in full*, then set back | Default: review folders in full; *My back garden* and the moved-out M 31 by title and kind only, no note, place or time. Whole library: the private note and M 31's note and place were returned. Set back, and the file said `task` again. The kind word (*observation*, *timed*, *untimed*) is returned for every bookmark, so it tells that an entry has a time, or a time and a place, even where the details are private. |
| 6 | *make_again* for the deleted M 81; *replace* for the edited M 33; *replace* and *make_again* for the moved-out M 31 with a new note; then a plain retry | M 81 *created*, once. M 33 *updated*, back to 19:42:10. M 31 *accepted* and unchanged, override or not. The plain retry: *unchanged*, *accepted*, *unchanged*. |
| 8 | *Night 1* renamed *First January night* and moved to the top level; a target sent for that night. The capture review folder renamed *December, good night* and moved inside *First January night*; the import repeated | The target was *orphaned* ("its place, night-1, is not in the review folder") and the document's checksum did not change. The capture task was *found* under its new name, listed as inside *First January night*; results *unchanged*, *accepted*, *unchanged*; no new folder; checksum unchanged. |
| 9 | M 51 open in *Edit Bookmark…* with a new note typed; the adapter changed its note; *Save* | The notice *Entry Changed* appeared: "…Nothing has been saved, and your draft is untouched." *Show Current* showed title, folder and the adapter's note, and *Close* returned to the question. *Back to My Draft* left the dialog open with the typed note. *Save* again and *Save Mine Anyway* saved it. The adapter's next change was reported *yours*. The same notice appeared for *Edit Folder…* on *Night 2* while the adapter renamed it. |
| 10 | Six targets added by six adapter calls three seconds apart while two bookmarks, *Mine A* and *Mine B*, were added in the application; then quit and start again | All six and both were in the library, once each; the adapter's entries appeared in the tree while the Add dialog was open. After the restart everything was as left and no backup was offered. |
| 11 | Export to a file; one more target (M 109) by the adapter; *Mine A* deleted; *Restore from File…*; the whole plan repeated | Export: "Exported 18 bookmarks in 4 folders". Restore asked first, then: "Restored 18 bookmarks. Your previous bookmarks were kept as bookmarks-before-restore-….json"; M 109 was gone and *Mine A* back. The repeat: M 109 *removed* and not made again; the four entries of the moved-out night *accepted*; M 51 *yours*; eight *unchanged*; nothing duplicated. *Night 2* was *updated*: the adapter had itself renamed it in step 9, so it was still the adapter's own, and the repeat gave it the plan's name again. |
| 12 | The switch unticked and saved; a read and a write; the application quit; a read | Both refused at once with where to turn it on; the document's checksum unchanged. With the application closed, still refused, and status said off. |

Three small things seen, none of which stopped a step:

- In the edit dialogs, the line "Not saved: the entry changed after you opened it. Your draft is still here." is cut off with "…" where the dialog is narrow. **Fixed in `487a456b`:** the line now reads "Not saved. Your draft is kept.", checked by a test in both languages and present in the rebuilt package; Looked at again in the running application in the retest below.
- On macOS the notice's buttons are laid out right to left, so they read *Back to My Draft · Save Mine Anyway · Show Current*, with *Back to My Draft* as the default.
- *The Entry As It Is Now* carries a warning sign although it only informs.

During these steps the screen-control tool did not read the application's accessibility tree, and the application logged no error at all in either session. That fits the earlier errors having come from that tool.

In the first run, steps 4, 6 and 8 to 12 were not run; they are recorded below. In that first run the application logged 15 errors during the run, all inside the Java runtime's macOS accessibility code and none in JUranometria's own; they came from the screen-control tool reading the bookmark tree, and are not expected in ordinary use, which was not checked.

**Focused retest on `487a456b`, 2026-12-31** (the coder, by screen control, the adapter called directly; no real Claude client). In *Edit Folder…* on *Night 2 · 9 January*, the narrowest dialog, a new name *Second night, mine* was typed and not saved; the adapter then renamed the folder *Night 2 · 9 January (adapter)*; *Save* was pressed.

- The notice *Entry Changed* appeared. After *Back to My Draft* the dialog stayed open and its line read **"Not saved. Your draft is kept."** in full, with no ellipsis and with room to spare before *Cancel*.
- The draft, *Second night, mine*, was still in the name field.
- The newer saved entry was preserved: the tree behind the dialog and `bookmarks.json` both had *Night 2 · 9 January (adapter)*, and the draft name was nowhere in the document.

The dialog was then cancelled, the integration turned off again and the application quit; it logged no error. **The coder's verdict on this retest: it looks right.** The button order of the notice and the warning sign on *The Entry As It Is Now* did not make either hard to use and are left as cosmetic follow-ups. The verdict below remains the owner's.

## Verdict

- [x] PASS — every box above is ticked.
- [ ] FAIL — say which steps, and what you saw.

**Overall observation:** The owner, 2026-12-31: "PASS, accepted on the coder's scripted runs for the rest".

Read with that sentence, not with the words beside the PASS box: not every box above is ticked. Ticked on the owner's own observations with a real Claude Code session: steps 1, 2, 3, 5 and 7 in full, and two of the six boxes of step 9. Left unticked, and accepted by the owner on the coder's scripted runs recorded above: the other four boxes of step 9 and steps 4, 6, 8, 10, 11 and 12. The owner's steps were run on candidate `487a456b`, except the retest of the key fix, on `bad126e5`. Two things found in the owner's session were decided the same day: the Jupiter stand-in bookmark, accepted as is, and the missing item keys, fixed in `bad126e5`.

**After the verdict, 2026-12-31 and 2027-01-01.** The planned local gates passed on `b8b3ef91`. The owner then asked whether a client could overwrite a manual edit it had not seen. It could: the *replace* flag alone was enough. On the owner's decision this was fixed in `6f2461ed`: replacing an edit now takes the entry's version as a read gives it, and an entry changed since is left as the owner has it. The same commit, `6f2461ed`, makes the image build start the packaged `juranometria-mcp` launcher and require its handshake, its six tools and a status of off, so gate 5 now exercises the launcher; on Windows the outcome is reported and is not a failure. This changes the adapter after the verdict above was given; step 6 and the replacement in step 9 were observed with the earlier behaviour and have not been repeated by the owner.

**The owner's retest of the replace rule, 2027-01-01,** with a restarted Claude Code session against the packaged adapter built from `6f2461ed` (adapter process started 12:28 that day). The owner had edited the title of the *Night 1* folder to "Night 1 · 8 January, early - test" and asked Claude to rename that folder to "Night 1 – galaxies", using the adapter's tools only. Claude reported: "The first attempt was held back because the old title was your own edit, so I replaced it explicitly. The only thing overwritten is that title, "Night 1 · 8 January, early - test"; the folder had no note or field values. Its four targets (NGC 891, IC 342, NGC 2403, Jupiter) were not part of the change." and "I used only the juranometria-test tools and no shell."

- So the first write was held back as the owner's edit, and the replacement went through only after the edited entry had been read; no shell and no guessed key.
- Claude did not ask before replacing; it said afterwards what had been replaced. The adapter's instructions then said to tell the owner what would be lost and replace only when they agree.
- The owner's decision: "Accept as is, file the in-app confirmation as follow-up" (filed as #785). The guarantee is that an edit is never replaced unseen; a request that names the change is the owner's word for it. The adapter's texts were reworded to say that, after this retest; the reworded texts were tried next, below. Step 6 and the replacement in step 9 remain as recorded above.

**The reworded texts with a real client, 2027-01-01,** a restarted Claude Code session against the packaged adapter rebuilt from `9edc6237`. The owner had edited a bookmark's title to "2 · IC 342 - Test" and its note to end in "TEST", and asked Claude, using the adapter's tools only, to rename it to "2 · IC 342 - Test - Claude". Claude Code reported "Called juranometria-test 4 times", and then: "The bookmark is renamed to "2 · IC 342 - Test - Claude" in "Night 1 – galaxies" of your galaxy plan review folder. Only the title changed: your earlier title "2 · IC 342 - Test" was replaced. The note (including your "TEST" at the end), the subject and the view were sent back exactly as they were. I did not re-read the entry afterwards, so that rests on the tool's "updated" result." The owner: "Looks right in app".

- So the client replaced the title the owner had asked it to change, kept the owner's note, and said what of the owner's was replaced; no shell. It did not ask first, as the reworded texts allow when the owner asked for the change.
