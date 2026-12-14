# JUranometria 7.1.0 — the platform baseline: handover to release

*Issue #736, closing road #733 (Sprint 62). Written on the integrated
head of `docs/736-platform-handover` (main `261d2f68` plus one packaged
journey, the unreleased changelog entries and this handover), before
any `VERSION`, tag or publication decision. `VERSION` is 7.0.0. Since
7.0.0 (`122c3187`, published 2026-11-20) three landings stand on main:
the macOS baseline #737 (`e362aa90`), the Windows baseline #734
(`83ae9bbb`) and the ruled repairs #735 (`261d2f68`). The road's
purpose, from #733: **establish what JUranometria does on the owner's
updated Mac and on a clean Windows PC before changing production code,
and repair only what those studies found.***

## 1. What a reader gets in 7.1.0

As the unreleased changelog states them:

- **Export Sheet keeps its size whatever format is chosen** (#739).
- **The title block holds its words on an exported sheet** (#740).
- **The macOS archives keep the application's signature seal** (#737
  F-2, linked to #282). Not notarization.
- **For those who build from source, `unzip` is a stated requirement**
  (#741).

Nothing else a reader sees has changed. No chart on screen, catalogue,
ephemeris, projection, bookmark or preference changed; section 8.

**The changelog entries are written with this head.** PR #744 landed
the repairs without them, so the *Unreleased* section was empty; the
four paragraphs are mine and are for the owner to read with this
document.

## 2. Every ruling of the road

| ruling | where it stands | in short |
|---|---|---|
| the road (owner, 2026-11-22) | #733 | #737, then #734, then #735, then this handover; measure first; no production change before a study's checkpoint and ruling; none of #734 to #736 started automatically |
| the macOS baseline (owner, 2026-11-23) | `platform-baseline-macos-27.2.1.md`, section 9 | accepted within its recorded scope; **F-1 completed inside #737** by regenerating the platform records; **F-2 enters #735**, linked to #282, both architectures, the claim a valid seal and nothing more; the owner's hands-on before #737 closes; the external display untested and carried forward |
| #737 gate plan (owner, 2026-11-23) | PR #738 | gates 1, 2, 4 and 7; the canonical contract's recorded result on the exact clean head counted as gate 3; 5, 6 and the site skipped |
| the Windows baseline (owner, 2026-12-06) | `platform-baseline-windows-11-25H2.md` | accepted; subject B (the source build) accepted as reported only through the issues; #739, #740 and #741 enter #735 although none is Windows-specific |
| #740: measure first, then export only (owner, 2026-12-06) | #740; section 4.3 | of three measured repairs the one that touches a sheet's title block and nothing else; the screen and the shared label layout untouched |
| #741: the test split (owner, 2026-12-06) | #741; section 4.4 | rehearsal tests that need `unzip` report a missing prerequisite; one test hides the tool and asserts the diagnostic; under GitHub Actions its absence is a failure |
| #734 gate plan (owner, 2026-12-06) | PR #742 | gates 1 and 7; a document and three checklists |
| the Mac candidate (owner, 2026-12-13) | #735, comment of 2026-12-13 | `5d77e641` accepted by hand: "The Export Sheet dialog and exported title block both look good." **The two checklists stay `DRAFT` and the acceptance stands on that statement**, by the owner's ruling; Windows confirmation stays pending |
| gates on `3f21e0b1` (owner, 2026-12-13) | PR #744 | all seven |
| gates on `e16eea90` (owner, 2026-12-13) | PR #744 | gates 1 and 7: the diff since `3f21e0b1` is one test and two workflows |
| the crash diagnosis (owner, 2026-12-13) | #745; section 5 | development runs only; identify the test, compare Metal with OpenGL and confirm OpenGL took effect, compare heads, compare a JDK 21.0.12 only from an unpacked directory with its vendor recorded; preserve the crash reports; change neither suite nor gate configuration |
| the Temurin run (owner, 2026-12-13) | section 5 | gates 1 and 7 once under an unpacked Temurin 21.0.13.1+2 by local override; leave `ExportLanguageTest` as it is; **keep the recorded JDK tied to the run that produced the evidence**; bring back results before any toolchain or evidence change |
| **the non-run ruling (owner, 2026-12-13)** | #745 | qualification stays on Homebrew's JDK; **a JVM crash with no tally is a non-run**, recorded, at most three attempts, and any completed run decides; a move to Temurin is its own issue. **Given for #735**; section 11 asks whether it holds for this head |
| the landing (owner, 2026-12-14) | #735 | push `e16eea90`, CI once, merge pinned |

## 3. The owner's checkpoints and verdicts

- **#737 study checkpoint, 2026-11-23:** the baseline accepted and the
  findings ruled, section 2.
- **#737 hands-on, 2026-11-25:** **PASS**, the owner's own record,
  `docs/manual-tests/737-macos-27.2.1.md` at commit `1394c7a0` on the
  branch `manual/737-hands-on` (kept on origin on purpose; the record
  is not on main): Controller, Place and Time, Export Sheet with a PNG,
  the whole sky with ruler and marker, Saturn at 0.25° on 2034-01-08.
- **#734, 2026-11-28 and 2026-11-29**, the owner with an assistant
  session on the Windows PC: subject A **PASS**; the rendering and
  interface audit **INCOMPLETE** (it stopped at the Export Sheet clip
  that became #739, and one step of my checklist named a setting the
  application does not have); subject B **no committed record**.
- **#734 study checkpoint, 2026-12-06:** accepted, written from the
  committed records with the PC not available.
- **#735 candidate, 2026-12-13:** accepted on the Mac in the owner's
  words; no filled-in checklist. One observation: the dialog reopens on
  SVG after a PNG export. That is the design; my checklist step said
  otherwise and was corrected (`6ac8b761`); remembering the last choice
  is filed as #743, outside this road.
- **This handover:** for the owner's acceptance, with the gate plan of
  section 11.

## 4. The road as built

### 4.1 The two baselines

**The machines.**

| | the Mac | the Windows PC |
|---|---|---|
| system | macOS 27.2.1 (26B131), was 27.0.1 (26A434); Command Line Tools 27.2 | Windows 11 Home 25H2, build 26200.9974 |
| hardware | MacBook Pro `Mac17,2`, Apple M5, 24 GB | Lenovo Yoga Pro 7 14IRH8, Core i5-13500H, Iris Xe |
| displays | built-in 3024 x 1964 drawn at 1512 x 982 (2x); **no external display** | built-in 2560 x 1600 at 200 % and at 150 %; a second 1920 x 1080 at 100 % |
| language | `en_NO`; `en-NO`, `nb-NO` | nb-NO |
| Java | Homebrew OpenJDK 21.0.12.1 at the study, **21.0.13.1 from 2026-12-13** | a Microsoft JDK 17 on the PATH, not used by the application |
| build tools | GNU Make 3.81, Git 2.54.0, Python 3.14.7 | under WSL: Ubuntu 24.04, OpenJDK 21.0.13.1, GNU Make 4.3 |

The full tables are in the two study documents,
`docs/reviews/platform-baseline-macos-27.2.1.md` and
`docs/reviews/platform-baseline-windows-11-25H2.md`.

**Published reader and source build, kept apart.**

| | published 7.0.0 (subject A) | source build at `v7.0.0` (subject B) |
|---|---|---|
| Mac | checksums OK; launches, quits and relaunches; `PACKAGED ACCEPTANCE OK`; the reader's preferences and bookmarks byte-identical before and after; **signature seal invalid** (F-2) | suite 2 817: 1 failed, 12 focus aborts; interface gate 1 failed; canonical contract breached; portable contract, app image, archive, site OK. **All three failures were one "Recorded on" line** (F-1). Seal valid |
| Windows | downloads without a warning, checksum OK, runs from its own bundled runtime with a Java 17 on the PATH; `PACKAGED ACCEPTANCE OK` from a path with a space; SmartScreen once per unpacked copy | under WSL, one run: 2 817 tests, **18 failed, 5 aborted**; four of the failures follow from a missing `unzip` (#741); the other fourteen and the five aborts are **not recorded by name**. The built application ran |

**What held on both**, by the studies: Controller wrapping and
sections; Place and Time, Chart Options, Settings and About; both
languages and both grounds; the selected-object box; the whole sky with
its longitude scale and solar-longitude marker; bookmarks, export and
restart; and **the close Saturn view at 2034-01-08 on the 0.25° field,
with no false moon on the rings**: on the Mac byte-identical between
the published jar and the built classes at 1x and 2x, on Windows seven
labelled moons and no unlabelled dot (screenshot committed). On Windows
the interface held at 200 %, at 150 % and across two displays of
different scaling. The macOS update moved no rendered byte (F-3).

**Where state lives.** macOS: preferences in
`com.apple.java.util.prefs`, node `juranometria`; bookmarks in
`~/Library/Application Support/JUranometria/bookmarks.json`. Windows:
`HKCU\Software\JavaSoft\Prefs\juranometria` and
`%APPDATA%\JUranometria\bookmarks.json`. Nothing is written into the
application folder; state survives deleting and unpacking again; with
the state removed by hand the Windows application starts as on a first
run and does not create its folder merely by starting.

### 4.2 Every finding, its class and its ruling

| | finding | class | ruling and outcome |
|---|---|---|---|
| F-1 | fifty platform records named macOS 27.0.1, and three local checks failed on 27.2.1 for that line alone | test and evidence fragility | **repaired inside #737**: 50 files, 53 lines, regenerated, nothing else moved (`29e1f048`) |
| F-2 | CI zipped the macOS image with `zip -r`, storing 15 symbolic links as copies and breaking the ad-hoc seal | packaging defect | **repaired in #735**, section 4.4 |
| F-3 | the macOS update moved no rendered byte | portable and correct | recorded |
| F-4 | the portable jar's manifest says `Created-By: 21.0.13 (Eclipse Adoptium)` while the images bundle 21.0.12.1 | harmless, known | recorded and left |
| F-5 | the image's `Info.plist` carries jpackage's defaults | harmless | left for the signing work, #282 |
| F-6 | published application, source build and packaged acceptance share the reader's one preference node | observation | recorded; no true first run was observed on the Mac |
| W-1 | the published application is a sound Windows 11 application at 200 %, 150 % and mixed scaling | portable and correct | accepted |
| W-2 | Export Sheet clips when PDF is chosen, in Norwegian (#739) | released product defect, not Windows-specific | **repaired**, section 4.3 |
| W-3 | the title block's last line runs past the frame in Norwegian exports (#740) | released product defect, not Windows-specific in its presence | **repaired**, section 4.3 |
| W-4 | `make test` needs `unzip`; its absence was reported as a faulty archive (#741) | documentation and tooling defect | **repaired**, section 4.4 |
| W-5 | SmartScreen appears once per unpacked copy; the executable is not Authenticode-signed | platform behaviour, as the README says | recorded and left |
| W-6 | under WSLg, fourteen further failures and five aborts | fragility on an environment the suite is not recorded for; **details unrecorded** | accepted as reported only; an addendum if the PC's record turns up |
| W-7 | Defender uploaded two executables for analysis and blocked nothing | harmless | recorded |
| W-8 | the packaged acceptance runs about 70 s with no sign of progress | harmless to readers | recorded |
| W-9 | in exports the title block and place-and-time box take more of the chart than on screen | **not classified**: the owner's design question | not entered |
| W-10 | at 150 % and a 24° field NGC 185 had no label; at 200 % it had | **not classified**: seen once, no screenshot | not entered; needs a reproduction |
| W-11 | my audit checklist asked for an "enlarged text" setting that does not exist | a defect in the checklist | rule added: every control a checklist names is verified to exist first |

**No Windows-specific product defect was found.** The three product
and tooling defects were found on Windows and exist on every platform.
Nothing was deferred that had been ruled in; nothing ruled in was
refused.

### 4.3 The two export repairs

**#739, the Export Sheet dialog.** *The fault:* each format has its own
explanation beneath the format box, and the dialog was sized for the
one it opened on. Choosing PDF brought a longer one: measured headless
on 7.0.0, the content went from 321 x 211 to 327 x 226 in English and
from 314 to 331 wide in Norwegian, where a check box's text then
wrapped and the dialog clipped. *The repair*
(`app/ExportSheetDialog`): the explanation reserves the room of the
longest of the three. *Held by*
`ExportSheetDialogTest.choosingAFormatNeverChangesTheRoomTheDialogNeeds`,
both languages, every opening format against every choice; it fails on
7.0.0.

**#740, the title block on paper.** *The fault:* a sheet is laid out
with the screen's font metrics, whole pixels at the label size, so that
its line breaking and collisions are the page's. The PDF writer then
draws each line as glyph outlines, measured in fractions, and those are
wider: on this Mac 497.5 units for the Norwegian facts line in a frame
with room for 487. *Measured before it was ruled:* on the Mac the PDF
overran by about two per cent, the PNG fitted, and an SVG depended on
its viewer; on Windows the PNG overran too (the owner's screenshot,
committed). Three repairs were built and measured in scratch worktrees:

| repair | what it moved |
|---|---|
| every surface's title block | 617 files in 47 studies |
| the sheet recorder's metrics, shared | at least 21 files, and it broke the wider-field study |
| **the title block on a sheet only** | **20 export sheets and one platform record** |

*The repair, as ruled* (`render/PaperText`, `render/ChartRenderer`,
`sheet/SheetRecorder`, `sheet/PdfSheetWriter`): `PaperText` is the one
definition of the measure the PDF writer draws with; a sheet's font
metrics say they are a sheet's; and the title block, on a sheet only,
makes room for that measure. The screen's block is sized exactly as it
was. *Held by* `TitleBlockOnPaperTest`, English and Norwegian; it fails
on 7.0.0. *One visible consequence, accepted:* on
`sheet-a4-solar-system` the grid label "0h 30m" is left out, because it
would sit under the wider frame.

### 4.4 The two packaging and tooling repairs

**The macOS archive seal** (`.github/workflows/app-image.yml`,
`scripts/verify-archived-seal.sh`). Both macOS cells archive with
`zip -y`, and the check runs on the zip that is published, extracted:
the seal verifies and the runtime's fifteen links are still links.
Proven in CI on both architectures (run 47701989283, and again on PR
#744). On a local image the old archive form makes the check exit 8.
**The claim is narrow:** the seal survives the archive. Whether the
broken seal was what made macOS call the download damaged (#282) is
not proven; no quarantined download and no Gatekeeper dialog was
observed on this road.

**`unzip`** (`scripts/release-artifacts.sh`,
`scripts/release-duplicate.sh`, `README.md`). Both scripts exit 69 and
name the tool when it is missing. With `unzip` hidden from the PATH:
0 failed, 7 passed, 8 report a missing prerequisite; with it, 15 pass.
Not rerun on a machine that actually lacks it.

**A consequence found by CI.** Between 2026-12-06 and 2026-12-13
GitHub's Windows image (`windows-2025-vs2026`, 20261207.335) lost
`unzip` in Git Bash, and the Windows jobs of `app-image.yml` and
`dist.yml` failed on PR #744's first head with `unzip: command not
found`. Both jobs now install it with Chocolatey when it is missing
and print its version; the run on `e16eea90` shows UnZip 6.00
installed.

### 4.5 The packaged journey this handover adds

**The unheld journey.** Both export defects shipped in 7.0.0 because
nothing looked for them where they were found. How wide a line of
words is belongs to the machine's sans-serif face; the suite runs on
the Mac and on CI's Ubuntu and nowhere else; and the packaged
acceptance, which does run inside every native image (macOS arm64 and
Intel, Linux, Windows), exported in English and asserted only that
three files were written. The repairs' own tests are suite tests, so
on Windows they are still held by nothing.

`PackagedAcceptanceMain.exportOnPaperJourney` (marker **`export on
paper OK`**) proves in the image, on that machine's fonts, in English
and Norwegian, for the view of the Windows audit (Hercules at 36°):

- the frame the renderer reports for a sheet's title block is the one
  drawn on the sheet, and it holds each of its three lines as the
  outlines the PDF writer draws, clear of the padding;
- on the PNG at 150 dpi a strip three points wide inside the frame's
  right edge is bare of ink the height of the block, and the frame's
  own stroke is inked just beyond it;
- Export Sheet's content needs the same room for every format chosen
  after it opens, whichever format it opened on.

**What it can detect, shown.** With the #740 repair switched off in a
scratch build the acceptance stops:

```
PACKAGED ACCEPTANCE FAILED: en: "Field 36.0° · Stars to V 4.0 · Celestial north up · celestial east left · gnomonic" ends at 429.4169921875 as outlines, and the frame's padding begins at 421.0
```

**What it shows on each platform's fonts.** A development run of the
app-image workflow by dispatch on this branch (run 49189264209, on
`33ac9302`, the head before this paragraph was written) passed in all
four images, each built and accepted twice:

| image | English: frame for its longest line | Norwegian |
|---|---|---|
| macOS arm64 and Intel | 426 units for 409.4 | 514 for 497.5 |
| Linux | 458 for 422.4 | 548 for 510.5 |
| **Windows** | **390 for 373.1** | **465 for 448.8** |

So on Windows's own face the frame holds every line as outlines, the
PNG's strip inside the frame is bare, and Export Sheet keeps one size.
(#734 recorded a 451-point frame on Windows for the Norwegian block in
7.0.0, drawn too narrow for its words.) **This is the measured half of
the Windows confirmation and not the owner's eyes on a Windows
desktop.** The PNG strip has not been shown to catch an overrun
anywhere: on the Mac the PNG of 7.0.0 fitted, and no Windows build
without the repair was run through it.

**Not in the journey:** an SVG in another viewer's face, which no
image can prove; and the dialog as a window on a real Windows desktop,
which is the owner's pending confirmation. No other journey was added:
the seal is held by the workflow on the published archive, and `unzip`
by the suite and the workflow.

## 5. Every stopped, incomplete, superseded and crashed run

Every record is under `~/juranometria-runs/runs/` unless a place is
named; nothing was rerun into green. **No capture refusal occurred in
any gate run of this road.**

| run | what happened | disposition |
|---|---|---|
| #737 subject B on `v7.0.0` (`platform-737`) | suite 1 failed; interface gate 1 failed; canonical contract breached; each once | **the finding** (F-1), not retried; repaired by regeneration |
| gates on `29e1f048` (`gates-j737-29e1f048-plan`) | 1, 2, 4, 7 OK. **Gate 1 had 49 aborts, all keyboard-focus assumptions** (2 768 passed): the desktop did not give the test windows the focus | **qualified** by the gate's standing rule; CI's display job ran all 2 817 |
| #734 rendering audit | **INCOMPLETE** by the owner's verdict | accepted within its scope; what it did not reach is section 9 |
| #734 subject B under WSL | one run, 18 failed and 5 aborted, **no committed record** | accepted as reported only (W-6) |
| gates on `1a2ec68d` (`gates-j734-1a2ec68d-plan`) | 1 and 7 OK, 12 focus aborts | **qualified**; PR #742 |
| `71136e3c`, `f68506a4`, `5d77e641` (#735 candidates) | unqualified candidates; the suite was not run on them | **superseded** in turn; `5d77e641` accepted by hand |
| three #740 prototypes (`measure-740`) | section 4.3; the first all-surface marker leaked (it marked font metrics by identity, and instances are shared) | scratch worktrees removed; the export-only repair ruled |
| the first evidence-contract measurement for #740 | died with an unrelated error: I had started two contract runs at once | void; rerun alone. **Never two evidence-contract runs in parallel** |
| **gates on `f43605f1`** (`gates-j735-f43605f1-plan`) | **stopped at gate 1: the test JVM died** (SIGSEGV, 378 s, no tally) | never counted; record and crash report kept |
| a diagnostic gate-1 run on `f43605f1` (`diagnostic-j735-f43605f1-gate1`) | no crash; **1 real failure**, `PlacedTextTravelsToTheSheetTest.thePngHidesWhatTheFurnitureCovers`: the test measured the title block with screen metrics | fixed in the test only, a new head `3f21e0b1` |
| gates on `3f21e0b1` (`gates-j735-3f21e0b1-plan`) | all seven OK; 2 822 found, 2 810 passed, 12 focus aborts | **qualified locally** |
| **CI on `3f21e0b1`** (PR #744, first run) | **failed, not rerun.** `test` and `display`: my `TitleBlockOnPaperTest.theScreenKeepsTheBlockItHad` demanded that paper's frame be wider than the screen's block, true of the Mac's fonts and false of the runner's. The two Windows jobs: `unzip: command not found`, section 4.4. `evidence` passed | a new head, `e16eea90` |
| **gates 1 and 7 on `e16eea90`, twice** (`stopped-j735-e16eea90-gate1-run1`, `-run2`) | **the JVM died both times**, 378 s and 379 s, no tally | never counted; diagnosed before any further gate run |
| the crash diagnosis (`diag-crash`, `RESULTS.md`) | development runs. One void run among them: zsh did not split a variable and the harness ran the wrong selection (`12-interleaved-VOID-harness-error`) | #745; the table below |
| gates 1 and 7 on `e16eea90` under Temurin 21.0.13.1+2 (`stopped-j735-e16eea90-gate1-temurin`) | no crash; **gate 1 stopped on 1 failure**, `InterfaceEvidenceGateTest`: 17 of 201 interface artifacts differ. Gate 7 not run | Temurin is not the gate JDK; no record changed |
| gates 1 and 7 on `e16eea90` under Homebrew (`gates-j735-e16eea90-plan`) | **green on the first of at most three attempts**: 2 822 found, 2 810 passed, 0 failed, 12 focus aborts; tree and provenance unchanged | **qualified** under the non-run ruling |
| CI on `e16eea90` (PR #744, second head) | all 17 checks green, six skipped by design | landed `261d2f68` |
| the journey's mutation run on this head | the acceptance failed as section 4.5 shows, with the repair switched off on purpose | a development run; the file restored |

**The JVM crash, read together** (#745). Under Homebrew's OpenJDK
21.0.13.1 on macOS 27.2.1 the suite dies in native code on Java2D's
queue-flusher thread while `ExportLanguageTest` runs (a frame is
packed, never shown, and disposed): a call into an object already
freed. Three of seven full-suite runs died, always at about 378 s.
Measured on a 20-class slice of the suite, one JVM per attempt:

| head | JDK | pipeline | attempts | crashes |
|---|---|---|---|---|
| `e16eea90` | Homebrew 21.0.13.1 | Metal | 33 | 6 |
| `e16eea90` | Homebrew 21.0.13.1 | OpenGL, confirmed in effect | 30 | 6 |
| `3f21e0b1` | Homebrew 21.0.13.1 | Metal | 30 | 5 |
| main `83ae9bbb` | Homebrew 21.0.13.1 | Metal | 30 | 4 |
| `e16eea90`, interleaved | Homebrew 21.0.13.1 | Metal | 20 | 3 |
| `e16eea90`, interleaved | Temurin 21.0.12.1+1 | Metal | 20 | 0 |
| `e16eea90`, interleaved | Temurin 21.0.13.1+2 | Metal | 20 | 0 |

It is not the repairs (main crashes), not the rendering pipeline and
not the patch level as such: **it follows Homebrew's build.** The root
cause is not found, and neither is the earlier class that sets it up;
`ExportLanguageTest` alone did not crash in fifteen attempts. Crashes
are rare when the desktop denies the test windows the focus, so only
an interleaved comparison means anything. I first called it
intermittent and blamed Metal and the patch level; the measurements
refuted both.

**Why Temurin is not a drop-in gate JDK.** Under Temurin, sixteen
companion-window pictures come out 370 x 872 where the committed ones
are 370 x 868: four extra rows mid-picture, the first 534 rows and the
last 35 identical, two Temurin runs agreeing with each other. What is
four pixels taller is not known. The seventeenth artifact,
`export-strings.md`, differs only in the vendor of its "Recorded on"
line. The committed evidence is therefore tied to Homebrew's build,
and a move is an evidence migration with its own decision.

Lessons this road adds:

- **a font-dependent inequality measured on one machine is not a
  test**: "wider on paper than on screen" was true of one face;
- **the full suite runs on a candidate before gates are asked for**:
  `f43605f1` went to the gates with a failing test of mine in it;
- **a JVM that dies is not a failing test**: it leaves no tally and
  says nothing about the head, and it is still recorded, never
  discarded;
- **a comparison across JDKs or pipelines is interleaved**, because
  the desktop's focus behaviour changes the rate under it;
- **the gate JDK is the JDK that recorded the evidence**: the
  interface gate compares bytes;
- **a checklist names only controls that exist**, and a hands-on
  verdict is the owner's committed record or the owner's explicit
  ruling, never a word taken from conversation;
- **CI's images change under a road**: a tool present on 2026-12-06
  was gone a week later;
- **bash, not zsh, for a harness**: zsh does not split an unquoted
  variable.

## 6. Routes, evidence movement and performance

### 6.1 Routes

| head | local gates | CI | outcome |
|---|---|---|---|
| `29e1f048` (#737) | 1, 2, 4, 7 once, 36 min; 3 counted from the exact-head record; 5, 6 skipped | PR #738 once, green (test 45156230967, app-image 45156231036, dist 45156231003) | merged pinned → `e362aa90` (2026-11-25) |
| `1a2ec68d` (#734) | 1 and 7 once, 12 min | PR #742 once, green (test 47708024388, app-image 47708024398, dist 47708024332) | merged pinned → `83ae9bbb` (2026-12-07) |
| `5d77e641` (#735 candidate) | none, unqualified by design | app-image by dispatch on the branch, for the seal (47701989283) | accepted by hand |
| `f43605f1` | stopped at gate 1, the JVM | none | superseded |
| `3f21e0b1` | all seven once, 55 min | PR #744, **failed**, not rerun | superseded |
| `e16eea90` | 1 and 7; two crashed non-runs, one Temurin stop, then green, 12 min; 2 to 6 carried from `3f21e0b1` by the diff | PR #744 once on this head, green (test 49170376843, app-image 49170376796, dist 49170376790); the evidence job 38 min | merged pinned → `261d2f68` (2026-12-13 UTC) |
| `33ac9302` (this branch, before qualification) | a development suite run: 2 822 found, 2 810 passed, 0 failed, 12 focus aborts, no crash | app-image by dispatch, a development run (49189264209), green in all four images | unqualified |
| the integrated head with this handover | the final qualification, section 11 | once | - |

Every merge was proven after it by `scripts/verify-merge-identity.sh`,
four of four. For `261d2f68`: second parent `e16eea90`, first parent
`83ae9bbb`, tree `1633a6be`, the tree of trial merge `709a7c51`.

The suite stood at **2 817** tests at 7.0.0 and stands at **2 822** at
`261d2f68`; all five came with #735. This head adds none.

### 6.2 Evidence movement

From `122c3187` to `261d2f68`: **100 files, +1 797 / −358 lines**.

- **#737** (51 files): the study document; 50 records, the operating
  system in the "Recorded on" line, 53 lines. Provenance did not move.
- **#734** (6 files): the study document, three checklists, two
  screenshots. No evidence.
- **#735** (93 files, 77 of them under `docs/`):
  - *caused by the repairs* (`2b383e5c`): 20 export sheets and
    `chart-sheet/platform.md` (#740); the four Export Sheet pictures
    that open on SVG or PNG and `export-strings.md` (#739); 24
    provenance rows re-dated. The 20 sheets are byte for byte what the
    measurement of 2026-12-06 produced under the earlier JDK;
  - *the Java version alone* (`f43605f1`): 48 platform records,
    21.0.12.1 to 21.0.13.1, because Homebrew moved the machine's JDK
    during the road. No measurement, picture or other word moved.

**Platform records, as they stand.** Fifty-three "Recorded on" lines
under `docs/studies` name `Mac OS X 27.2.1/aarch64/Homebrew 21.0.13.1`.
Three do not and are left as recorded: `all-sky/platform.md` and
`figure-anchors/platform.md` name macOS 27.0.1 with 21.0.12.1 (both
historical, no generator on this machine, as #737 ruled), and
`wider-field/released-text.txt` names macOS 26.5.2 with 21.0.11 (the
text of a released page, held as committed).

**What did not move.** No screen picture, and no picture outside the
repairs' own evidence. The provenance record holds **1 085** promoted
artifacts, as at 7.0.0.

**What this head moves:** nothing under `docs/studies`; one journey in
`PackagedAcceptanceMain`, the changelog and this document.

### 6.3 Timings and heap

**Timings**, from the gate records: suite 12.4 min on `29e1f048`, 11.7
on `1a2ec68d`, 11.6 on `3f21e0b1` and on `e16eea90`; interface gate
3.8 and 4.0 min; canonical contract 17.5 min; portable contract 20.0
and 20.1 min; app image 56 s; archive 19 s. All within seconds of the
7.0.0 road's on macOS 27.0.1: neither the macOS update nor the JDK
patch changed what the gates cost.

**Heap: not measured on this road.** It registered no study and moved
twenty sheets in place; `make test` states `-Xmx4g` and the contracts
3 GiB, as 7.0.0 left them. The 7.0.0 handover's note stands unchanged:
the evidence floor had risen by about 400 MB without attribution, and
it is to be measured again before the next evidence-heavy road.

The road from the owner's instruction (2026-11-22) to the third
landing (2026-12-13) took three weeks.

## 7. What CI proves, and what only a real desktop proved

| | proves | does not |
|---|---|---|
| CI `test` and `display` (Ubuntu, Temurin 21.0.12.1 pinned) | the suite, headless and under a virtual display with zero aborts | anything about macOS's or Windows's fonts; **it does not byte-compare interface evidence** |
| CI `evidence` (Ubuntu) | the portable contract | the canonical contract, which needs raw sources no clone has |
| CI `app-image` (macOS arm64 and Intel, Ubuntu, Windows) | each native image builds and passes its packaged acceptance on that machine's fonts; the macOS archive's seal; with this head, the two export repairs | a window on a desktop a person looks at; scaling; two displays |
| CI `dist` | the portable archive, exactly, and a GUI launch through the shipped helpers | - |
| local gates on the Mac | the interface evidence and both contracts, byte for byte, on one machine and one JDK build | any other machine |
| **the owner's Mac, by hand** | Controller, Place and Time, Export Sheet, the whole sky, close Saturn on 27.2.1; the #735 candidate | an external display; a first run; Gatekeeper |
| **the owner's Windows PC, by hand** | clean install and launch; SmartScreen and Defender; 200 %, 150 % and mixed scaling; state paths; exports that open; close Saturn; **and the two defects no automated check had found** | the repairs: the PC has not seen a build with them |

## 8. What did not change

- **Charts on screen.** Byte-identical under both contracts on every
  gated head. The only pages that moved are twenty exported sheets, in
  their title block's frame.
- **Ephemerides, catalogues, packs, projections, the whole sky, the
  grid.** Untouched; the licensing inventory is as at 7.0.0.
- **Bookmarks.** Schema 1 and its writer unchanged.
- **Export contracts.** The same three formats, papers, resolutions,
  metadata and file names. A sheet's title block is wider by the
  difference between two measures of its words, and nothing else on a
  sheet is laid out differently, but for the one grid label of section
  4.3.
- **Preferences and user-data paths.** No key added, changed or
  removed; the paths of section 4.1 are as shipped in 7.0.0.
- **Keyboard, menus, languages.** No shortcut, command or string
  changed.
- **No ruling of this road changed a contract.** The one ruled change
  of behaviour is #740's frame, on paper only.
- **The source files the road touched**, for the record:
  `app/ExportSheetDialog`, `render/{ChartRenderer,PaperText}`,
  `sheet/{PdfSheetWriter,SheetRecorder}`, `tool/WiderFieldStudyMain`;
  with this head `app/PackagedAcceptanceMain`.

## 9. What 7.1.0 contains, what it does not claim, and what stays open

**Contains:** everything 7.0.0 contained, and the four repairs of
section 1.

**Verification still open, none of it blocking by any ruling so far:**

- **Windows confirmation of #739 and #740**, PNG export included: the
  PC has not seen the repairs. Section 4.5's journey answers the
  measured half in CI's Windows image; the window on a desktop is the
  owner's;
- **an SVG in another viewer's face**: it names `sans-serif`, and a
  wider substitute may still pass the frame;
- **#741 on a real Ubuntu without `unzip`**;
- **the two #735 checklists** remain `DRAFT`, by ruling;
- **an external display on the Mac**, carried from #737;
- **a true first run and a Gatekeeper dialog on the Mac**; a standard
  Windows account; Windows' own text size; a native Windows build;
- **subject B's record**, if it still exists on the PC;
- **W-9 and W-10**, unclassified.

**Does not claim:** a notarized or Gatekeeper-accepted macOS
application (#282, #566); an Authenticode-signed Windows executable; a
native Windows development workflow, or a suite that passes under WSL;
verification on an older Mac or on Linux by hand; anything section 8
of the 7.0.0 handover did not claim.

## 10. Remaining platform limitations, and the next road toward 8.0.0

**The local gate JDK is the first decision of the next road** (#745).
Three of seven full-suite runs under Homebrew's current build died; the
non-run ruling makes qualification possible and not comfortable; CI
uses Temurin, pinned at 21.0.12.1, a patch behind the machine; and a
move to Temurin is an evidence migration whose size is unmeasured
beyond the interface gate's seventeen artifacts. Open under it: whether
a later Homebrew bottle ends the crash, what is four pixels taller in
the companion window, and what the canonical contract moves.

Recorded for that road and **not filed or begun**:

- **platform records name the operating system's patch version and the
  JDK's**, and each update of either makes local checks fail for a line
  that says nothing about rendering. It happened twice on this road
  (macOS in #737, the JDK in #735). The owner's question from #737
  stands: whether the record should go on naming them;
- **the suite runs on two operating systems, neither of them
  Windows**; the packaged acceptance is the only automated check
  there;
- **signing**: the seal is now sound, and notarization (#282) and
  Authenticode are the two warnings a reader still meets;
- **the WSL build** is documented and its failures are not recorded;
- **CI's Temurin pin** and the jar job's floating patch (F-4);
- **an older Mac and an external display**, from the 7.0.0 handover,
  still untested.

**Still open after this road:** #745, #743, and the 7.0.0 handover's
list unchanged: #697, #688, #618, #617, #613, #598, #594, #589, #566,
#554, #553, #417, #387, #373, #370, #362, #356, #355, #351, #339, #327,
#326, #324, #295, #293, #282, and the Milky Way sprint #189 to #192.
**#735, #739, #740 and #741 are landed and still open**; closing them
is the owner's. **#733 shows as closed since 2026-11-25**, the moment
PR #738 merged, although the road was not finished; whether it is
reopened until 7.1.0 is published is the owner's.

## 11. The final qualification, and the owner's separate decisions

- **What this head changes.** From `261d2f68`: one journey and one
  helper in `app/PackagedAcceptanceMain` (section 4.5), four paragraphs
  in `CHANGELOG.md`, and this document. No application behaviour and no
  evidence.
- **The proposed gate plan, by the diff:**

| gate | on the path? | why |
|---|---|---|
| 1 full suite | yes | never skipped; no test added (2 822) |
| 2 interface evidence | no | no interface surface, photographer or committed artifact changed; the journey calls the dialog's content and does not alter it |
| 3 canonical contract | yes | `PackagedAcceptanceMain` is inside the rendering closure the contract computes |
| 4 portable contract | yes | the same closure on the portable route |
| 5 packaged acceptance | yes | the journey is the change; it must print `export on paper OK` in the image |
| 6 portable archive | yes | a `src/` class changed, so the jar's bytes changed |
| site build | no | no article or site input changed |
| 7 tree and provenance | yes | never skipped |

- **Which JDK, and what a crash means.** The gates would run under
  Homebrew's 21.0.13.1, the JDK that recorded the evidence. The non-run
  ruling was given for #735. **It is the owner's to say whether it
  holds for this head**, with the same bound of three attempts.
- **Before the gates, the pre-flight** on the exact head: raw-source
  parity with the main checkout, the full suite, the packaged
  acceptance, both contracts, the archive, provenance with a clean
  tree.
- Then the pull request (closing #736; the Sprint 62 milestone stays
  open), CI once with the display job at zero aborts and the journey in
  all four images, and the stop for the owner's pinned merge.

Then, as #736 states, each of the following is a separate owner
decision, asked for in turn:

1. the `VERSION` bump to 7.1.0 with its changelog date and every
   version-fed regeneration, and the release pull request;
2. the release rehearsal, which publishes nothing;
3. the local annotated tag;
4. the tag push, which publishes and is the owner's to make;
5. the public verification, closing #733 and the Sprint 62 milestone,
   and cleanup.
