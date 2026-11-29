# Hands-on test — #734 rendering and interface audit on Windows

**Status:** INCOMPLETE  
**Tester:** Arne Halvorsen  
**Date:** 2026-11-28 to 2026-11-29  
**Issue:** [#734 — Establish a clean Windows installation and rendering baseline](https://github.com/Aha43/JUranometria/issues/734)  
**Artifact:** Published `JUranometria-7.0.0-windows-x64.zip`, as installed in [subject A](734-windows-A-reader.md)  
**Archive SHA-256:** `19d5354f0ac0fbe174b1e2ce5abb0af16b3d472d880a28caf1d7a2d9d8d8968d`  
**Platform and displays:** as recorded in subject A, section 1  

Tick a box only after observing the expected behaviour. Add a short note beneath a failed or incomplete check, with a screenshot and the exact steps. Do not troubleshoot during the test. A picture that merely looks different from the Mac is not a failure: note it, and say what a reader would lose, if anything.

## 1. Controller

- [x] Open the Controller and resize it narrower and wider.
- [x] Controls wrap without overlapping, disappearing or forcing a surprising window size.
- [x] Open several sections and use a few switches; the section behaviour remains normal.
- [x] *Keep one section open* behaves as expected.

**Observation:**

"All fine, controls wrap ok and sections behave normal" (tester's words), at 200 % scaling on the 2560×1600 built-in display. *Keep one section open* "worked fine"; it is the setting the tester almost always uses.


## 2. Dialogs

- [x] *Place and Time*: all fields, labels and buttons fit without clipping; *Now* or an applied time updates the chart; it closes normally.
- [ ] *Export Sheet*: contents fit without clipping or unexpected shrinking.
- [x] *Chart Options*, *Settings* and *About*: text fits, nothing is cut off.

**Observation:**

Each of the five dialogs was looked at in turn and reported "fine": *Place and Time*, *Export Sheet*, *About*, *Chart Options*, *Settings* (tester's reports, at 200 % scaling). No clipping noted at the time.

**Amended after section 7:** the *Export Sheet* check was first reported "fine" and ticked, with the dialog as it opens. During the exports the tester found that selecting PDF in the format combo box clips the dialog's content (details in section 7; reproduced on an Intel Mac, so not Windows-specific). The box is unticked on that account: the expected behaviour, contents that fit, does not hold for the PDF selection.


## 3. Display scaling and displays

- [x] At the display's current scaling (note the percentage), chart text and lines are sharp, not blurred or doubled. *(200 %)*
- [x] Change scaling (for example 100 % ↔ 150 %), restart the application: windows and dialogs still fit and text is sharp. *(200 % → 150 % → 200 %)*
- [x] If a second display is available: move the main window and the Controller across; they redraw correctly and keep a sensible size. (Otherwise list it under *Not tested*.)

**Observation:**

At 200 % (the display's normal setting) chart text and lines are sharp. At 150 %, after a restart, "fine … text still sharp" (tester's words).

**Noticed at 150 %, not a failed check:** at a 24° field the chart showed no label for NGC 185, which the tester does see on their Mac. Back at 200 % the label was there again. The tester's reading: the label-placement algorithm, not a rendering fault. Not investigated; no screenshot taken; the window size and chart centre at the time were not recorded. What a reader would lose: the name of one object at that field and scaling.

Second display: a Samsung S24E391 at 1920×1080, at 100 % scaling (tester's report), placed to the right of the built-in 2560×1600 panel at 200 %. So the windows were moved between two different scalings. "Works fine with second display" (tester's words). This display was not connected when subject A's environment table was filled in.


## 4. Languages and grounds

- [x] Switch the interface to Norwegian and back to English: menus, Controller and dialogs change, nothing is clipped in either.
- [x] Switch between the two grounds (light and dark sky): chart, labels and furniture remain legible on both.

**Observation:**

"Looks good" (tester's words), reported for the section as a whole on 2026-11-29; sections 1 to 3 were done on 2026-11-28. The two checks were not reported separately.


## 5. Chart text and selection

- [x] Star names, constellation labels and the chart title are readable and do not collide with the furniture more than expected.
- [x] Click an object: the selected-object box appears, fits its text and sits clear of the object.
- [ ] Enlarged text (Settings): labels grow, dialogs still fit.
- [x] Keyboard access: the chart keyboard commands (pan, zoom) work, and menus open with Alt and the Ctrl shortcuts (for example Ctrl-Shift-B for bookmarks).

**Observation:**

Checks 1, 2 and 4 "ok" (tester's words).

**Check 3 cannot be performed as written — a defect in this checklist, not in the application.** The step says "Enlarged text (Settings)", but the application's *Settings* has no text-size control: "We never implemented that feature" (the owner). In the 7.0.0 source the application's text scale is read from the look and feel's label font (`SymbolChip.textScale()`), not from a preference of its own. Left unticked and listed under *Not tested*. A substitute through Windows' own text size (Settings → Accessibility → Text size) was offered and declined: the owner has never tested or used enlarged text on the Mac either, so there is no baseline to compare it with.


## 6. Whole sky and ecliptic notation

- [x] Enter *Whole sky* and show the ecliptic.
- [x] Enable *Longitude scale* and *Solar longitude marker* in Chart Options.
- [x] The ruler is readable and the marker is visible with its numeric longitude.
- [x] Switch ground; the notation remains legible and correctly placed.

**Observation:**

All four "ok" (tester's words): whole sky with the ecliptic, the longitude scale and solar longitude marker enabled in Chart Options, the ruler readable and the marker showing its numeric longitude, and the notation legible and in place on the other ground (the *Black sky* switch).


## 7. Export

- [x] Export one PNG and one PDF or SVG (whichever the sheet offers) into a folder whose path contains a space.
- [x] Open each: it contains the expected chart, title and furniture, with the same text as on screen.

**Observation:**

All three formats were exported into `C:\Users\arneh\Documents\JUranometria Export\` (a path with a space), the same 36° view each time:

| File | Size | Written | Read from the file |
|---|---|---|---|
| `juranometria-16h-24-7m-15-56-36deg.svg` | 318,863 bytes | 02:25:34 | 841.89 × 595.28 pt (A4 landscape); title begins "JUranometria kartark: 16h 24.7m, …" |
| `juranometria-16h-24-7m-15-56-36deg.png` | 369,130 bytes | 02:27:07 | 3508 × 2480 px at 300 dpi |
| `juranometria-16h-24-7m-15-56-36deg.pdf` | 503,162 bytes | 02:30:26 | header `%PDF-1.4` |

**Finding — the Export Sheet dialog clips its content when PDF is chosen.** With PNG or SVG selected in the format combo box the dialog is fine. On switching the selection to PDF, the dialog's content is clipped, and the tester must drag the dialog larger to finish. The tester notes that nothing visible in the dialog changes except the combo box's selection, and that "PDF", like "PNG" and "SVG", is a three-letter name. **Not Windows-specific: the tester reproduced it on an Intel Mac.** What happens, in the tester's description: the text of the check box "Include the working selection's mark" suddenly wraps when it does not need to, the content grows taller than the dialog, and the dialog must be resized to reach its upper or lower part. Not investigated; no screenshot yet. Filed as [#739](https://github.com/Aha43/JUranometria/issues/739).

**Finding — the title block's text runs outside its frame in Norwegian. Not Windows-specific.** The last word of the title block's third line, the projection name, crosses the block's right-hand border. The tester first took it for Windows-specific, the Intel Mac reference being in English at the time; with the Mac switched to Norwegian the same overflow appears there.

Confirmed in the exported PNG of this section: the line reads "Felt 36.0° · Stjerner ned til V 4.0 · Himmelsk nord opp · himmelsk øst til venstre · gnomonisk", and the border falls inside "gnomonisk", between the "i" and the "s". Crop: `734-screenshots/title-block-overflow-png-export-crop.png`. The exported SVG carries the same line as text with `font-family="sans-serif"`, size 11, and the application folder ships no font files, so each platform draws this text in its own sans-serif face.

The tester opened all three exports: the overflow appears in the PNG, the SVG and the PDF alike. It shows only in the exports, not on screen (tester's report). Not investigated. Filed as [#740](https://github.com/Aha43/JUranometria/issues/740).

Content: the tester opened all three exports and found each "fine in content": the expected chart, title and furniture, with the same text as on screen.

**Noticed in the exports, not Windows-specific, not classified:** in all three formats the information boxes (the title block and the place-and-time box) take up much more of the chart's area than they do on screen; the same is true on the Mac (tester's observation). In the exported PNG of this 36° view the title block spans roughly half the chart's width and covers part of a star label ("Alniyat σ"). Whether this is the intended paper layout is a design question for the owner, not a platform finding.

**Both findings of this section depend on the language, not the platform** (tester's report after testing both machines): with the interface in Norwegian, the Export Sheet clipping (#739) and the title block overflow both appear on Windows and on the Intel Mac. Neither is a Windows finding. That they do not appear in English is implied by the tester's account but was not stated as a separate observation. See also section 2, whose Export Sheet check is amended accordingly.


## 8. Saturn close view

- [x] Set chart time to 2034-01-08, centre Saturn and choose the 0.25° field.
- [x] No isolated dark or light dots near the Cassini gap resemble extra moons.
- [x] Real moon marks and labels remain distinct where drawn.
- [x] Take a screenshot of this view whatever the result.

**Observation:**

"It look fine … Saturn like good on this machine" (tester's words): no false moons in this view with the published application on its bundled 21.0.12.1 runtime.

Context from the tester: the false "moon problem" this check looks for was seen on a different Windows machine, the tester's company PC. There the application could not be properly installed as it was here; it was run under the Java that ships with the Rider IDE, and other problems showed there too that do not show here. The tester attributes those to that unofficial setup, not to Windows as such. That machine is not part of this record.

Screenshot: `734-screenshots/saturn-2034-01-08-0.25deg-windows.png` (2538 × 1366 px), copied from the tester's `Skjermbilde 2026-11-29 035921 Saturn.png`. It shows the chart at 2034-01-08 02:21:07 UTC, "Nærfelt 0.25°", white ground, Norwegian interface: Saturn's globe and rings inside the selection circle, and seven labelled moon marks (Titan, Dione, Tethys, Mimas, Enceladus, Rhea, Iapetus), each a single dot beside its name. No unlabelled dot lies near the rings; the one unlabelled dot in the view is far off at the lower left. The on-screen title block's last line, ending "gnomonisk", sits inside its frame here, consistent with #740 being export-only.


## 9. Bookmarks and persistence

- [x] Add a bookmark, change the view, return through the bookmark: object, time and place come back.
- [x] *Library → Export Bookmarks…* writes a file; *Restore from File…* reads it back.
- [x] Quit and restart: window size and position, language, ground and bookmarks are as left.

**Observation:**

"9 is ok" (tester's words), reported for the section as a whole. The files agree with the export and restore:

- Export wrote `C:\Users\arneh\Documents\JUranometria Export\JUranometria-bokmerker 2026-11-29.json`, 597 bytes, at 03:46:03 (a path and a file name with spaces).
- Restore rewrote `%APPDATA%\JUranometria\bookmarks.json` at 03:56:41 to the same 597 bytes, and kept the library it replaced as `bookmarks-before-restore-20261129T025641Z.json` and `bookmarks.json.bak` (95 bytes each).


## Not tested in this record

List here anything above that was skipped, and why (for example: no second display).

- **Section 5, enlarged text.** The application's *Settings* has no text-size control, so the step cannot be done as written. Windows' own text size was not tried in its place: the owner has no Mac baseline for it and chose to skip it for this task.

## Verdict

Replace `DRAFT` below and at the top with exactly one of `PASS`, `FAIL` or `INCOMPLETE`.

**INCOMPLETE**

**Overall observation:**

Verdict given by the owner on 2026-11-29. All nine sections were walked on the published 7.0.0 application, on a 2560×1600 display at 200 % and a second 1920×1080 display at 100 %, in English and Norwegian and on both grounds. Two boxes are unticked, which is why this is not a PASS:

- Section 2, *Export Sheet*: the dialog clips when PDF is selected with the interface in Norwegian (#739). The same happens on an Intel Mac.
- Section 5, enlarged text: the step names a setting the application does not have. A defect in this checklist.

**No Windows-specific defect was found.** Everything this audit turned up is either shared with the Mac or belongs to the checklist:

- #739, the Export Sheet clipping, and #740, the title block's last line running past its frame in Norwegian exports (all three formats, not on screen): both depend on the language, and both appear on Windows and on the Intel Mac.
- The information boxes take up much more of the chart in exports than on screen, on the Mac too. Not classified; a design question.
- At 150 % scaling and a 24° field, NGC 185 had no label; at 200 % it did. Read by the tester as the label-placement algorithm. Not reproduced or recorded in detail.
- The Saturn close view is clean here. The false-moon appearance it checks for was seen by the tester on another Windows PC running the application under an IDE's Java, outside this record.

Evidence: `734-screenshots/title-block-overflow-png-export-crop.png` and `734-screenshots/saturn-2034-01-08-0.25deg-windows.png`.

