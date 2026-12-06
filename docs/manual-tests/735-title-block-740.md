# Hands-on test — #740 the title block holds its words on paper

**Status:** DRAFT  
**Tester:**  
**Date:**  
**Issue:** [#740](https://github.com/Aha43/JUranometria/issues/740), repaired as part of [#735](https://github.com/Aha43/JUranometria/issues/735)  
**Build under test:** unqualified candidate, branch `fix/735-platform-repairs`. On the Mac: the local application image `~/juranometria-runs/j735/build/app-image/JUranometria.app`; the file `build-info.txt` beside it names the exact source commit.  
**Platform:** (fill in: macOS version, machine)  
**Open verification points, not part of this record:** an SVG names only `sans-serif`, so a viewer on another platform may draw the words wider than the frame; and the PNG overrun recorded on Windows has not been measured since. Windows confirmation is **pending** until the PC is available.

Tick a box only after observing the expected behaviour. Add a short note beneath a failed or incomplete check, with a screenshot. Do not troubleshoot during the test.

What changed: on an exported sheet only, the title block's frame is now sized for the words as the PDF draws them, so it is a few points wider than in 7.0.0. On screen nothing changes.

## 1. Norwegian

- [ ] Interface in Norwegian, a 36° field with the title block on (the #734 view: around 16h 25m, +16°).
- [ ] Export **PDF** (A4). The last line of the title block, ending "gnomonisk", is inside the frame with a visible margin before the border.
- [ ] Export **PNG** and **SVG** of the same view. In each, as opened on this Mac, the last line is inside the frame.

**Observation:**


## 2. English

- [ ] Interface in English, same view. Export **PDF**: the last line, ending "gnomonic", is inside the frame with a visible margin.

**Observation:**


## 3. On screen

- [ ] The title block on screen looks as it did in 7.0.0: same size, text inside.

**Observation:**


## 4. The wider frame

- [ ] On the exported sheets the frame, a few points wider than before, does not look wrong, and nothing beside it is covered that should not be. (Known and expected: a grid label that would sit under the wider frame is left out, as labels always are under the title block.)

**Observation:**


## Not tested in this record

List here anything above that was skipped, and why.

- Windows, and an SVG opened on another platform: pending (see the header).

## Verdict

Replace `DRAFT` below and at the top with exactly one of `PASS`, `FAIL` or `INCOMPLETE`.

**DRAFT**

**Overall observation:**

