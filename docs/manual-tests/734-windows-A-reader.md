# Hands-on test — #734 subject A: clean reader installation on Windows

**Status:** PASS  
**Tester:** Arne Halvorsen  
**Date:** 2026-11-28  
**Issue:** [#734 — Establish a clean Windows installation and rendering baseline](https://github.com/Aha43/JUranometria/issues/734)  
**Artifact:** Published `JUranometria-7.0.0-windows-x64.zip` from the [v7.0.0 release](https://github.com/Aha43/JUranometria/releases/tag/v7.0.0)  
**Archive SHA-256:** `19d5354f0ac0fbe174b1e2ce5abb0af16b3d472d880a28caf1d7a2d9d8d8968d`  
**Platform:** the owner's private Windows PC (fill in section 1)  

This is an owner-operated check of the published application, as a reader would meet it. Tick a box only after observing the expected behaviour. Add a short note beneath a failed or incomplete check. Do not troubleshoot during the test: preserve what happened, with a screenshot and the exact steps for every mismatch. Use an ordinary non-administrator account if practical.

Screenshots: attach them to a comment on #734, or commit them under `docs/manual-tests/734-screenshots/`, and name them in the observation.

## 1. Environment

Paste the output of these PowerShell lines under the block, or fill the table by hand.

```powershell
Get-ComputerInfo | Select-Object OsName, OsVersion, OsBuildNumber, OsArchitecture, CsModel, CsProcessors
Get-CimInstance Win32_VideoController | Select-Object Name, CurrentHorizontalResolution, CurrentVerticalResolution
Get-Culture; Get-WinUserLanguageList | Select-Object LanguageTag
where.exe java
```

| | |
|---|---|
| Windows edition, version, build | Windows 11 Home, 25H2, build 26200.9974 (OsVersion 10.0.26200) |
| Machine, processor, architecture | Lenovo Yoga Pro 7 14IRH8 (82Y7), 13th Gen Intel Core i5-13500H, x86-64 |
| Graphics | Intel Iris Xe Graphics |
| Displays: resolution and scaling of each | One built-in display, 2560×1600 at 200 % |
| Locale and display language | nb-NO, Norsk (bokmål) |
| Theme (light/dark), text size or other accessibility settings | Light (apps and system), text size 100 %, high contrast off |
| Account type (administrator or standard) | Administrator account, running non-elevated (UAC) |
| Antivirus or security product | Microsoft Defender, real-time protection on, definitions 1.463.507.0 of 2026-11-28 |
| Is a Java found on the PATH? (`where.exe java`) | Yes: `C:\Program Files\Microsoft\jdk-17.0.19.10-hotspot\bin\java.exe` (JDK 17) |

## 2. Download and verify

- [x] Download `JUranometria-7.0.0-windows-x64.zip` with a browser from the release page.
- [x] `Get-FileHash .\JUranometria-7.0.0-windows-x64.zip -Algorithm SHA256` prints the SHA-256 above (letter case aside).
- [x] Neither the browser nor the security product blocked, quarantined or warned about the download.

**Observation:**

Downloaded 12:45 to `C:\Users\arneh\Downloads\`, 275,190,281 bytes. The file carries the downloaded-from-internet mark (`ZoneId=3`, referrer the v7.0.0 release page). SHA-256 computed afterwards: `19D5354F0AC0FBE174B1E2CE5ABB0AF16B3D472D880A28CAF1D7A2D9D8D8968D`, a match.

Defender did not block or quarantine anything and recorded no threat. It did upload two files for further analysis (Defender operational log, event 2050): `juranometria-smoke.exe` at 12:47:15, just after unpacking, and `JUranometria.exe` at 12:47:39, at first launch. That is automatic sample submission, silent to the reader.

Browser: Chrome. It gave no warning about the download (tester's report).


## 3. Unpack and first launch

- [x] Unpack with Explorer's *Extract All* into a folder whose path contains a space (for example `C:\Users\<you>\Star Atlas\`). *(Met by moving the unpacked folder; see the deviation below.)*
- [x] Launch `JUranometria\JUranometria.exe` by double-click.
- [x] If SmartScreen shows "Windows protected your PC", *More info* then *Run anyway* starts it. Note whether the dialog appeared.
- [x] The application window opens with a chart; no console window stays open and no error dialog appears.
- [x] The window, taskbar button and Alt-Tab entry carry the application's own name and icon.
- [x] No Java was needed: either no Java is installed, or the application runs from the bundled runtime (Task Manager → Details → `JUranometria.exe`, *Open file location* is the unpacked folder).

**Observation:**

**Deviation from the first step:** unpacked at 12:47 into `C:\Users\arneh\Downloads\JUranometria-7.0.0-windows-x64\`, a path with no space, and first launched from there. The tester then moved the unpacked folder into a new folder with Explorer's default Norwegian name, giving `C:\Users\arneh\Downloads\Ny mappe\JUranometria-7.0.0-windows-x64\`, a path with a space, and launched from the new location with no problem (tester's report; the folder's new location was confirmed afterwards, the application was not running when checked). So the space case is covered by a move after unpacking, not by unpacking into such a path. On this second launch no SmartScreen dialog or other warning appeared; it opened like any program (tester's report).

The SmartScreen dialog appeared; *Run anyway* started the application, which opened as normal (tester's report). `JUranometria.exe` is not Authenticode-signed. The unpacked files carry the downloaded-from-internet mark, as Explorer's extraction leaves them; after *Run anyway* the mark is gone from `JUranometria.exe` only, and `juranometria-acceptance.exe`, `juranometria-smoke.exe` and the JAR still carry it.

Running processes: a 9 MB launcher `JUranometria.exe` and its child `JUranometria.exe` (225 MB), window title `JUranometria 7.0.0`, both from the unpacked folder, with no console host attached. The child loaded `jvm.dll`, `java.dll`, `jli.dll` and `awt.dll` from the unpacked `JUranometria\runtime\bin\`, the bundled 21.0.12.1 runtime per `build-info.txt`, although JDK 17 is on the PATH.

The window opened showing a chart, and the application's name and icon were correct (tester's report).


## 4. The packaged acceptance

- [x] In PowerShell, from the unpacked `JUranometria` folder: `.\juranometria-acceptance.exe` ends with `PACKAGED ACCEPTANCE OK`. (If it prints nothing in the window, run `cmd /c "juranometria-acceptance.exe > acceptance.log 2>&1"` and read the last line of `acceptance.log`.)

**Observation (paste the last five lines):**

Run by the fallback route, `cmd /c "juranometria-acceptance.exe > acceptance.log 2>&1"`, from `C:\Users\arneh\Downloads\Ny mappe\JUranometria-7.0.0-windows-x64\JUranometria` (a path with a space). The plain `.\juranometria-acceptance.exe` form was not tried: on the first attempt the tester launched `JUranometria.exe` by mistake, the names being alike, and then went straight to the fallback.

The log was created 13:03:44 and last written 13:04:54, about 70 seconds. No SmartScreen dialog or other prompt appeared (tester's report), although `juranometria-acceptance.exe` still carried the downloaded-from-internet mark. No window opened, and for that time the prompt gave no sign of progress, which the tester read as "still running or hanging?". The log has 81 lines, every one ending in `OK`; no line reports a failure. The run left nothing behind: no `%APPDATA%\JUranometria` folder and no `HKCU\Software\JavaSoft\Prefs\juranometria` key afterwards.

Last five lines:

```
saturn on the chart OK (the packaged component draws Saturn where the Saturn pack puts it: at 8° a 6 px cartographic symbol, spoken as one, that hides nothing; at the normal minimum field its true figure of globe and rings, spoken as Saturn, a click on it selecting nothing behind it; Centre on chart turns the switch on and centres there)
saturn moons on the chart OK (the packaged component draws the seven ruled moons with Saturn at the card instant: at the normal minimum field 6 of 6 moons not behind Saturn, each a 3 px symbol at its own J2000 place with its state, none selectable, no click consumed by a moon; at 36° none is told apart from the figure)
jovian moons on the chart OK (the packaged component draws 4 Galilean moons at the 22:45 triple transit at the normal minimum field, each at its own J2000 place, the three in front over Jupiter's disc and spoken as in front of it; at 36° none is drawn)
jovian sheet OK (the application's A4 export at the triple transit and the measured 1.0° field is the inspected recording pixel for pixel; screen and paper draw the same Jupiter disc and figure and the same 4 moons, three in front, at the same places with the same states and names)
PACKAGED ACCEPTANCE OK
```


## 5. Where things live

- [x] Add one bookmark (*Bookmarks → Add Bookmark…*). A file appears under `%APPDATA%\JUranometria`.
- [x] Change one Chart Options switch. Preferences exist in the registry at `HKEY_CURRENT_USER\Software\JavaSoft\Prefs\juranometria` (`reg query HKCU\Software\JavaSoft\Prefs\juranometria`).
- [x] Export one PNG from *Export Sheet*; the dialog proposes a sensible folder and the file is written where chosen.

**Observation (the folders actually used):**

Bookmark: `C:\Users\arneh\AppData\Roaming\JUranometria\bookmarks.json`, 613 bytes, written 13:08:36. It holds one bookmark, "M 81" (NGC 3031, 8° field, note "Testing"), `writtenBy` 7.0.0. It is the only file in that folder.

Switch: the tester turned on "Black sky", found under Chart, whose default is off (tester's words; first reported loosely as "dark sky"). The tester's own `reg query HKCU\Software\JavaSoft\Prefs /s`, run in their terminal after the relaunch of section 6, shows `HKEY_CURRENT_USER\Software\JavaSoft\Prefs\juranometria` with 27 values: window and companion geometry (`window.x` 184, `window.width` 912, `companion.tab` bookmarks, …), the chart switches, and `chart.palette    REG_SZ    black-sky`. The preferences are where this step says. When the key was first written (at the change or at quit) was not observed.

**Correction to this record's method, not a finding about the application:** the assistant's checks of this key, made from inside the Claude desktop app, reported it missing throughout. Those checks were wrong. That shell does not see the tester's real registry for this key; the likely cause, not confirmed, is that the desktop app is a packaged Windows app whose registry changes are kept private to it, so the assistant's earlier `reg delete` of this key only hid it from the assistant. Every registry statement in this record now rests on the tester's own terminal.

**Starting state, for the same reason:** version 0.16.0 had been run on this PC on 2026-08-31. Its files were removed before the test. Its registry key was seen as present and empty (no values, no subkeys) before the assistant's `reg delete`, which did not reach the real registry. So the first launch most likely met an existing, empty `juranometria` key, not a missing one.

PNG: `C:\Users\arneh\Documents\juranometria-10h-14-5m-74-00-8deg.png`, 247,533 bytes, written 13:10:48, 3508×2480 px at 300 dpi. The dialog opened in Documents; the tester kept that folder and the file was written there (tester's report, file confirmed).

Nothing was written inside the application folder by the application; the only new file there is the tester's own `acceptance.log`.


## 6. Restart, remove, reinstall

- [x] Quit and launch again: the bookmark and the changed switch are still there.
- [x] Delete the unpacked folder, unpack the archive again into a different folder, launch: the application starts, and the bookmark and switch are still there (state lives outside the application folder).
- [x] Remove the state by hand (delete `%APPDATA%\JUranometria`; `reg delete HKCU\Software\JavaSoft\Prefs\juranometria /f`), launch: the application starts as on a first run, with no error.

**Observation:**

Quit: the tester closed the application with the window frame's close button. At 13:16, with no JUranometria process running, `%APPDATA%\JUranometria\bookmarks.json` was unchanged (613 bytes, 13:08:36). The registry was not validly checked at that moment (see the correction in section 5).

Relaunch: the "M 81" bookmark was still there and "Black sky" was still on (tester's report). The tester's `reg query` after the relaunch shows `chart.palette = black-sky` in `HKCU\Software\JavaSoft\Prefs\juranometria`, consistent with that.

Files: the only files under the user profile written by the application since 13:05 are `bookmarks.json` and the exported PNG (searched seven levels deep, leaving out browser, Microsoft, OneDrive, Claude and Temp folders). Nothing was written inside the application folder.

Remove and reinstall: the tester deleted the unpacked folder (`Downloads\Ny mappe\` is gone) and unpacked the archive again into `C:\Users\arneh\JUranometria\`, a path without a space, at 13:25. The application was launched from `C:\Users\arneh\JUranometria\JUranometria\JUranometria.exe` at 13:25:24, running from that folder's own bundled runtime. The "M 81" bookmark and "Black sky" were still there (tester's report); `bookmarks.json` is unchanged since 13:08:36. Defender logged nothing for this unpack or launch. The freshly unpacked `juranometria-acceptance.exe` carries the downloaded-from-internet mark and `JUranometria.exe` no longer does, as after the first launch's *Run anyway*. The SmartScreen dialog appeared again for this fresh unpack and *Run anyway* started the application (tester's report). So the dialog is met once per unpacked copy, not once per PC.

Remove the state by hand: with the application closed, the tester ran `Remove-Item "$env:APPDATA\JUranometria" -Recurse` and `reg delete HKCU\Software\JavaSoft\Prefs\juranometria /f` in their own terminal; `reg query HKCU\Software\JavaSoft\Prefs /s` then printed nothing. Launched again at 13:30:55 from `C:\Users\arneh\JUranometria\`: the application opened with no error and no Windows prompt, "Black sky" was off and there were no bookmarks (tester's report). A minute later `%APPDATA%\JUranometria` did not exist: the application does not create it merely by starting.


## Not tested in this record

List here anything above that was skipped, and why.

- **Unpacking directly into a path with a space.** Both unpacks went to paths without one (`Downloads\JUranometria-7.0.0-windows-x64\` and `C:\Users\arneh\JUranometria\`). The space case was covered only by moving the unpacked folder into `Downloads\Ny mappe\` and launching and running the acceptance from there.
- **The plain `.\juranometria-acceptance.exe` form.** Only the `cmd /c … > acceptance.log` fallback was run, so whether the plain form prints to a PowerShell window is not known.
- **A standard (non-administrator) account.** The test ran in an administrator account, non-elevated.
- **A truly clean registry at first launch.** A key left by 0.16.0 was most likely present and empty at the first launch (see section 5). The first-run behaviour with no key at all was observed only at the end of section 6.

## Verdict

Replace `DRAFT` below and at the top with exactly one of `PASS`, `FAIL` or `INCOMPLETE`.

**PASS**

**Overall observation:**

Verdict given by the owner on 2026-11-28. Every check was observed as expected: the published archive downloaded with Chrome without a warning, matched its checksum, launched from its bundled runtime with a Java 17 on the PATH, passed the packaged acceptance (81 lines, all `OK`), kept its bookmarks in `%APPDATA%\JUranometria` and its preferences in `HKCU\Software\JavaSoft\Prefs\juranometria`, survived removal and a fresh unpack, and started as on a first run once that state was removed by hand.

For the study report, none of them a failed check:

- SmartScreen's "Windows protected your PC" appeared once per unpacked copy (twice in this test), not once per PC; it did not appear for the acceptance program or after the unpacked folder was moved.
- Defender uploaded `juranometria-smoke.exe` and `JUranometria.exe` for analysis at first unpack and launch, silently; nothing was blocked.
- The packaged acceptance ran for about 70 seconds with no window and no sign of progress, which the tester took for a possible hang.
- `JUranometria.exe` and `juranometria-acceptance.exe` were confused on the first acceptance attempt.

The limits of this record are listed under *Not tested*. Registry statements rest on the tester's own terminal (see the correction in section 5).

