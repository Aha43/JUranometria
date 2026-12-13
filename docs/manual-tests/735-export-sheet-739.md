# Hands-on test — #739 Export Sheet stays stable across formats

**Status:** DRAFT  
**Tester:**  
**Date:**  
**Issue:** [#739](https://github.com/Aha43/JUranometria/issues/739), repaired as part of [#735](https://github.com/Aha43/JUranometria/issues/735)  
**Build under test:** unqualified candidate, branch `fix/735-platform-repairs`, commit `71136e3c` (source for the application is unchanged by later documentation commits). On the Mac: the local application image `~/juranometria-runs/j735/build/app-image/JUranometria.app`, built from that commit; its *About* shows 7.0.0.  
**Platform:** (fill in: macOS version, machine, display and scaling)  
**Windows:** confirmation **pending** until the PC is available; repeat this checklist there with a build of the same commit and add a second record.

Tick a box only after observing the expected behaviour. Add a short note beneath a failed or incomplete check, with a screenshot. Do not troubleshoot during the test.

What changed: the line under the format box that explains the chosen format now always keeps room for the longest of the three explanations. The dialog is therefore slightly larger than in 7.0.0 when SVG or PNG is selected, and must not change size or clip when the format changes.

## 1. Norwegian

- [ ] Set the interface language to Norwegian and open *Export Sheet*.
- [ ] With the format the dialog opens on, everything fits: no clipped text, no scroll, no cut-off buttons.
- [ ] Select **PDF**: the dialog keeps its size, nothing jumps, the check box "Include the working selection's marks" (Norwegian wording) stays on the lines it had, and everything still fits.
- [ ] Select **PNG**, then **SVG**, then **PDF** again: same size and same layout each time; only the explanation line's words and the resolution box's enabled state change.
- [ ] Close the dialog, reopen it: it opens on SVG again (the dialog remembers nothing between exports, by design, in 7.0.0 and in this candidate) and fits as before.

**Observation:**


## 2. English

- [ ] Set the interface language to English and repeat the five steps above.

**Observation:**


## 3. The larger dialog

- [ ] The dialog for SVG and PNG, a little taller or wider than in 7.0.0, looks acceptable: the reserved room under the format box does not read as a gap or a mistake.

**Observation:**


## 4. An export still works

- [ ] Export one PDF from the Norwegian dialog without resizing it; the file is written and opens.

**Observation:**


## Not tested in this record

List here anything above that was skipped, and why.

- Windows: pending (see the header).

## Verdict

Replace `DRAFT` below and at the top with exactly one of `PASS`, `FAIL` or `INCOMPLETE`.

**DRAFT**

**Overall observation:**

