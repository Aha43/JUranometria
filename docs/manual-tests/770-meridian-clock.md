# Hands-on test — #770 Keep meridian fixed and Clock mode

**Status:** PASS on macOS, Apple silicon — the owner's overall verdict of 2026-12-26, recorded on the owner's instruction  
**Tester:** the owner  
**Date:** 2026-12-26  
**Issue:** [#770](https://github.com/Aha43/JUranometria/issues/770); design and rulings in [meridian-clock.md](../decisions/meridian-clock.md) (#764)  
**Build under test:** unqualified candidate, branch `feature/770-meridian-clock`, commit `3bb6b5af` (later commits change this checklist and the decision record's wording only, until the evidence is regenerated). On the Mac: `~/juranometria-runs/j764/build/app-image/JUranometria.app`. Its *About* shows 7.3.0, because the version is not raised before a release.

**Use a test library, not your own.** The command below keeps the test's bookmarks in a folder of their own. Your real bookmarks are not read or changed. Step 9 needs one bookmark with a saved time; the M 13 bookmark of the #766 test is already there.

```bash
JAVA_TOOL_OPTIONS="-Djuranometria.bookmarks.dir=$HOME/juranometria-objects-test" ~/juranometria-runs/j764/build/app-image/JUranometria.app/Contents/MacOS/JUranometria
```

**The workflow.** The chart window on the external monitor, as you would have it beside the telescope while the scope is stacking. Steps 1 to 5 and 8 to 11 can be done in daylight. Steps 6 and 7 want at least ten minutes of the clock running.

Tick a box only after observing the expected behaviour. Write what you saw under **Observation**, including anything unexpected, with a screenshot for a failed check. Do not troubleshoot during the test. A step you skip stays unticked; say so at the end.

## Platforms tested

| platform | version and machine | external monitor | steps done |
|---|---|---|---|
| macOS, Apple silicon | the owner's Mac; version and machine not reported | not reported | not reported step by step; overall verdict PASS |
| macOS, Intel | not tested | | |
| Windows | not tested | | |
| Linux | not tested | | |

## 1. Set up the monitor

Move the chart window to the external monitor and make it fill the screen. Set the field to 120°. In the Controller's *Place and Time*, switch on *Meridian*, *Horizon* and *Zenith*.

- [ ] The Place and Time box in the chart's lower right has two controls: *Update to now* and *Centre on zenith*.
- [ ] Hovering over *Centre on zenith* says that it uses the chart time shown and does not read the clock.
- [ ] Under the two buttons in the Controller's *Place and Time* are two new boxes, *Keep meridian fixed* and *Clock mode*, both unticked, and *Clock mode* is greyed.

**Observation:** No individual observation reported; covered by the overall verdict only.

## 2. Centre on zenith in the box

- [ ] Press *Centre on zenith* in the box. The zenith ring is at the centre of the chart, and the time in the box has not changed.
- [ ] Type a chart time from another night in *Place and Time* (for example `2026-03-02 23:15:00`), drag the chart away, and press *Centre on zenith* in the box again. The zenith of that night is at the centre, and the box still shows the time you typed.

**Observation:** No individual observation reported; covered by the overall verdict only.

## 3. Keep meridian fixed

Press *Update to now*. Frame the southern sky as you would for a session, with the meridian line off to one side.

- [ ] Tick *Keep meridian fixed*. The page moves sideways only: what was at the centre's height is still at that height.
- [ ] The meridian line now crosses the centre of the chart and looks vertical, or very nearly.
- [ ] The box on the chart has a new line, *Meridian kept fixed*.
- [ ] The line under the two boxes in the Controller says the meridian is kept through the centre.

**Observation:** No individual observation reported; covered by the overall verdict only.

## 4. The sky moves, the frame stays

- [ ] Press *Update to now* a few minutes apart, two or three times. The meridian, the zenith ring and the horizon stay exactly where they are. The stars step to the right.
- [ ] Type a chart time one hour later. The frame is still where it was, and the stars have visibly moved.
- [ ] Change the longitude by a few degrees and back. The meridian stays at the centre both times.

**Observation:** No individual observation reported; covered by the overall verdict only.

## 5. Dragging and zooming with the meridian fixed

- [ ] Drag straight sideways. Nothing moves.
- [ ] Drag up and down, also starting far from the centre and with a slanted stroke. The chart moves up and down only, and the meridian stays at the centre.
- [ ] Zoom in with the wheel or trackpad, with the pointer well away from the centre, down through 42° to a narrow field (8° or less), and back out to 180°. The centre stays put and the meridian stays at the centre the whole way. Note under Observation whether the line still looks vertical in the narrow field.
- [ ] Back at 120°, press *Centre on zenith*. *Keep meridian fixed* stays ticked.

**Observation:** No individual observation reported; covered by the overall verdict only.

## 6. Clock mode

Frame the southern sky again at 120°. Tick *Clock mode*.

- [ ] The time in the box jumps to the present at once, and the box gains the line *Clock mode: read every 30 s*.
- [ ] The time in the box advances every 30 seconds. Watch four or five steps.
- [ ] Over ten minutes or more, seen from where you stand at the telescope: the meridian stays centred and the stars visibly move. Note whether the 30-second jump is distracting on the monitor.
- [x] Dragging does nothing, the wheel does nothing, and the zoom buttons are greyed. A bumped mouse or trackpad does not move the view.
- [ ] Click a bright star. It is selected and its box and the Inspector describe it. The view has not moved and the clock is still running.
- [ ] Press *Update to now* while the clock runs. The clock keeps running.

**Observation:** The owner: "Ok, clock mode worked fine. Just as cool as imagine." and, with the verdict: "Clock mode worked as I wanted. I confirmed that it holds drag and zoom and that I can reframe with Clock mode off and Keep meridian fixed still on." The owner first tried to zoom and to drag vertically at 120° with the clock running and could not; that was a misreading of the tester's description, not a fault ("Fine as such, just misread what you wrote I guess"). The box ticked is for the hold of drag and zoom as the owner reported it; the greyed zoom buttons were not reported separately. The other checks of this step: no individual observation reported.

## 7. The clock after sleep

- [ ] With *Clock mode* running, put the computer to sleep for a few minutes and wake it. Within 30 seconds the box shows the present time, not the time before sleep plus 30 seconds.

**Observation:** No individual observation reported; covered by the overall verdict only.

## 8. Open tables and exports while the clock runs

With *Clock mode* running, open the *Solar System* tab and compute a table (for example the Moon for the chart time).

- [ ] After the next two clock steps the table's rows are unchanged. Its own line says what time it was computed for; the clock did not recompute it.
- [ ] *Export Chart Sheet…* in the menu: export a PDF while the clock runs. The time printed in the sheet's Place and Time box is one instant, and the stars on the sheet are where the screen had them at that instant. Note the time on the sheet and the time in the box on screen just before you pressed *Export*.
- [ ] The exported sheet has no *Centre on zenith* line, no *Meridian kept fixed* line and no *Clock mode* line.
- [ ] After the export the clock is still running.

**Observation:** No individual observation reported; covered by the overall verdict only.

## 9. What stops the clock

Start *Clock mode* again before each check.

- [ ] Untick *Clock mode*. The time in the box stays at the last step and does not advance. *Keep meridian fixed* is still ticked.
- [ ] Type a chart time in *Place and Time* and press Return. *Clock mode* unticks itself, the chart shows the time you typed, and the line under the boxes says the clock stopped because the chart time was set. The meridian is still at the centre.
- [ ] Open the *M 13, wide field* bookmark. Both boxes untick themselves, the chart shows the bookmark's time and view, and the line says a bookmark was opened.
- [ ] Tick both again, search for a star and centre on it. The chart goes to the star, both boxes untick, and the line says the chart was moved off the meridian.
- [ ] Tick both again and untick *Keep meridian fixed*. *Clock mode* unticks with it.

**Observation:** The owner confirmed reframing with *Clock mode* off and *Keep meridian fixed* still on (quoted under step 6). No check of this step was reported individually, so none is ticked.

## 10. Whole sky

- [ ] With both boxes ticked, switch to *Whole sky*. Both boxes untick, *Keep meridian fixed* is greyed, the box on the chart loses its two lines, and the time no longer advances.
- [ ] Leave *Whole sky*. *Keep meridian fixed* can be ticked again, and is not ticked by itself.

**Observation:** No individual observation reported; covered by the overall verdict only.

## 11. Near the pole

This step is a measurement to look at, not a pass or fail. On the built page the line leans 0.5° when the centre is 15° from the pole, 1.5° at 5° from it and 3.7° at 2° from it.

- [ ] At 120°, with *Keep meridian fixed* ticked, drag upward until the centre is near declination +85°, then as far as the drag goes. Describe under Observation how the meridian looks: whether the lean is visible, and whether "nearly vertical" is still a fair word for it.
- [ ] Restart the atlas. Both boxes are unticked.

**Observation:** No observation of the lean reported. The owner's ruling of 2026-12-26: "Accept the measured near-pole lean as built and keep the figures in the record."

## Verdict

- [x] PASS — the external-monitor workflow works as ruled
- [ ] FAIL — say which steps

**Notes, and anything skipped:** The owner tested the candidate by hand and gave the verdict in the working session: "Record my overall PASS in the #770 checklist for macOS on Apple silicon. Clock mode worked as I wanted. I confirmed that it holds drag and zoom and that I can reframe with Clock mode off and Keep meridian fixed still on. Leave the other steps unticked unless I reported them individually." Earlier in the session: "Cool. Ok I tested and happy."

A box is ticked only where the owner reported that one check. Every other step is covered by the overall verdict, not by a record of each check: sleep and wake, the export, the open table, the stop rules, the whole sky and the look near the pole have no individual observation. Whether an external monitor was used was not reported. Nothing here was observed by anyone but the owner.
