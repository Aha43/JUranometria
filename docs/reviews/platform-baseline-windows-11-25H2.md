# The Windows 11 platform baseline (#734)

Sprint 62, road #733. A measurement study of the published `v7.0.0`
application and of a source clone on the owner's private Windows PC.
**No production change.** Written on 2026-12-06 from the records the
owner committed on 2026-11-28 and 2026-11-29 and from the issues filed
during the test; the PC was not available when this was written, and
section 4 says exactly what that leaves unrecorded.

The measurements are the owner's, made with an assistant session on the
Windows PC. This document classifies them; it adds no observation of
its own.

## 1. The records

| Record | Verdict | Where |
|---|---|---|
| Subject A, clean reader installation | **PASS** (2026-11-28) | `docs/manual-tests/734-windows-A-reader.md` |
| Rendering and interface audit | **INCOMPLETE** (2026-11-29) | `docs/manual-tests/734-windows-hands-on.md` |
| Subject B, clean source clone | **no committed record** | `docs/manual-tests/734-windows-B-source.md` is still the blank draft; see section 4 |

Screenshots: `docs/manual-tests/734-screenshots/`.

## 2. The environment

From subject A, section 1.

| | |
|---|---|
| Windows | Windows 11 Home, 25H2, build 26200.9974 |
| Machine | Lenovo Yoga Pro 7 14IRH8, Intel Core i5-13500H, x86-64, Intel Iris Xe |
| Displays | built-in 2560×1600 at 200 % (also run at 150 %); for the audit a second Samsung S24E391, 1920×1080 at 100 % |
| Locale and language | nb-NO, Norwegian (bokmål) |
| Theme, accessibility | light, text size 100 %, high contrast off |
| Account | administrator account, not elevated |
| Security | Microsoft Defender, real-time protection on |
| Java on the PATH | JDK 17 (Microsoft build); not used by the application |

## 3. Subject A and the audit: what holds

- **The reader route works as the README describes it.** The archive
  downloaded with Chrome without a warning, matched its checksum,
  unpacked with Explorer, and launched from its own bundled 21.0.12.1
  runtime although a Java 17 was on the PATH.
- **The packaged acceptance passes**: 81 lines, every one `OK`, ending
  `PACKAGED ACCEPTANCE OK`, run from a path with a space.
- **State lives where the source says**: bookmarks in
  `%APPDATA%\JUranometria\bookmarks.json`, preferences in
  `HKCU\Software\JavaSoft\Prefs\juranometria`. Nothing is written into
  the application folder. State survives deleting and re-unpacking the
  application; with the state removed by hand the application starts
  as on a first run and does not create its folder merely by starting.
- **The interface holds at 200 % and 150 % scaling and across two
  displays of different scaling**: Controller wrapping and sections,
  Place and Time, Chart Options, Settings, About, both languages, both
  grounds, selection box, keyboard access, whole sky with the longitude
  scale and solar-longitude marker, bookmarks export and restore,
  restart.
- **Exports are written and open** in all three formats, into a path
  with a space.
- **The close Saturn view is clean** at 2034-01-08 on the 0.25° field:
  seven labelled moons, no unlabelled dot near the rings (screenshot
  committed). The false-moon appearance was earlier seen by the owner
  on a different Windows PC running the application under an IDE's
  Java; that machine is outside this record.

## 4. Subject B: what is and is not recorded

No subject B record was committed. What is known comes only from the
issues written during the session on 2026-11-29 (#741, and follow-up
comments on #739 and #740):

- the documented route was followed: a fresh Ubuntu 24.04 under WSL,
  OpenJDK 21.0.13.1 and GNU Make 4.3 from Ubuntu's packages, Git and
  curl from the distribution, clone at `v7.0.0` (`122c3187`);
- `make test`, run once: 2,817 tests, **18 failed, 5 aborted**;
- four of the failures are `ReleaseAutomationTest` cases reporting a
  faulty archive on a machine with no `unzip` (#741; the link is read
  from the scripts, not demonstrated);
- the other 14 failures and the 5 aborts "concern windows, keyboard
  focus, the pointer and rendered evidence under WSLg" (#741's words).
  Their names and messages are not in any committed record;
- the built application ran: #739 reproduced in it, and its exports
  were compared with the Windows ones for #740.

Not known from here: the bootstrap step's outcome in detail, the full
test log, whether `make run` needed anything further, and whether a
native Windows build was attempted. If the record still exists on the
PC it can be committed later as an addendum; this document does not
depend on it for any ruling proposed below except W-6.

## 5. Findings, classified

The classes are the macOS study's.

| | Finding | Class | Platform-specific? |
|---|---|---|---|
| W-1 | The published Windows application installs, runs, renders and persists correctly on Windows 11 25H2 at 200 %, 150 % and mixed-scaling displays | portable and correct | — |
| W-2 | Export Sheet: with the interface in Norwegian, selecting PDF wraps one check box's text and the dialog clips (#739) | product defect, released | **no**: Windows, an Intel Mac, and a WSL source build |
| W-3 | Title block: the last line runs past the frame in Norwegian exports, all three formats, not on screen (#740). The frame's width differs with the platform that made the export (451 pt on Windows, 548 pt under WSL) and matches the drawn text in neither | product defect, released | **no** in its presence (Windows and Intel Mac); the size of the mismatch depends on the platform's sans-serif face |
| W-4 | `make test` needs `unzip`; the README does not list it, and the release scripts report its absence as a faulty archive (#741) | documentation and tooling defect | no: any machine without `unzip` |
| W-5 | SmartScreen's "Windows protected your PC" appears once per unpacked copy, not once per PC; `JUranometria.exe` is not Authenticode-signed | platform behaviour, as the README already tells the reader | Windows |
| W-6 | Under WSLg, 14 further suite failures and 5 aborts in window, focus, pointer and rendered-evidence tests | test and evidence fragility on an environment the suite is not recorded for; **details unrecorded** | WSL |
| W-7 | Defender silently uploaded two of the executables for analysis; nothing was blocked | harmless, record | Windows |
| W-8 | The packaged acceptance runs about 70 s with no sign of progress, and its name is easily confused with the application's | harmless to readers (it is not on the reader route), record | — |
| W-9 | In exports the title block and place-and-time box take much more of the chart than on screen, on the Mac too | not classified: a design question for the owner | no |
| W-10 | At 150 % scaling and a 24° field NGC 185 had no label; at 200 % it did | not classified: seen once, no screenshot, window size and centre not recorded | unknown |
| W-11 | The audit checklist asked for an "enlarged text" setting the application does not have | defect in the checklist (mine), not in the application | — |

**No Windows-specific product defect was found.**

## 6. What was not tested

- A standard (non-administrator) account.
- Unpacking directly into a path with a space (covered only by moving
  the unpacked folder into one).
- The plain `.\juranometria-acceptance.exe` form in PowerShell.
- A first launch with no registry key at all, at the start (an empty
  key left by 0.16.0 was most likely present; the keyless first run was
  seen only at the end).
- Enlarged text of any kind, including Windows' own text size.
- Subject B beyond what section 4 lists; a native Windows build.
- Whether #739 and #740 appear with the interface in English (implied
  not, never stated as an observation); #739 against display scaling.
- Carried from #737 and still open: an external display on the Mac.

## 7. Proposed rulings

1. **Accept the Windows reader baseline within this scope**: the
   published 7.0.0 archive is a sound Windows 11 application, and the
   README's reader instructions, including the SmartScreen sentence,
   are accurate.
2. **Subject B**: accept it as reported only through the issues, with
   W-6 unrecorded, and let the PC's record be committed as an addendum
   if it turns up. The README's position (WSL, no native workflow
   promised) is neither confirmed nor refuted in detail.
3. **W-2 (#739), W-3 (#740) and W-4 (#741) enter #735**, though none is
   Windows-specific: they were found by this road's studies, are
   released defects, and each has a stated expected behaviour.
   - #739: the check box text is laid out the same for every format and
     the dialog's content fits, in both languages.
   - #740: the title block's frame contains its text in every export
     format, in both languages, whatever face the platform draws.
   - #741: the README lists `unzip`, and the scripts say that a
     required tool is missing instead of calling the archive faulty.
4. **W-5, W-7, W-8**: record and leave.
5. **W-9 and W-10**: not entered. W-9 is the owner's design question;
   W-10 needs a reproduction before it is anything.
6. **W-11**: the checklist pattern gains one rule, already recorded:
   every control a checklist names is verified to exist first.

#735 then holds four items: the macOS archive seal (#737 F-2, already
ruled), #739, #740 and #741.
