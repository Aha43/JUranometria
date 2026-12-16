# Hands-on test — #752 Folder-defined bookmark fields

**Status:** DRAFT  
**Tester:**  
**Date:**  
**Issue:** [#752](https://github.com/Aha43/JUranometria/issues/752), road [#750](https://github.com/Aha43/JUranometria/issues/750); design and rulings in [bookmark-fields.md](../decisions/bookmark-fields.md)  
**Build under test:** unqualified candidate, branch `feature/752-bookmark-fields`, commit `996f70ac` (later commits change documents only). On the Mac: `~/juranometria-runs/j753/build/app-image/JUranometria.app`. Its *About* shows 7.1.0, because the version is not raised before the release.

**Use a test library, not your own.** Once a library holds a field, 7.1.0 can no longer open it. The commands below keep the test's bookmarks in a folder of their own, `~/juranometria-fields-test`. Your real bookmarks are not read or changed.

The candidate:

```bash
JAVA_TOOL_OPTIONS="-Djuranometria.bookmarks.dir=$HOME/juranometria-fields-test" ~/juranometria-runs/j753/build/app-image/JUranometria.app/Contents/MacOS/JUranometria
```

The published 7.1.0, on the same test library (step 8 only):

```bash
JAVA_TOOL_OPTIONS="-Djuranometria.bookmarks.dir=$HOME/juranometria-fields-test" ~/juranometria-runs/runs/release-710-v7.1.0/extracted/macos-arm64/JUranometria.app/Contents/MacOS/JUranometria
```

Tick a box only after observing the expected behaviour. Add a short note beneath a failed or incomplete check, with a screenshot. Do not troubleshoot during the test.

## Platforms tested

Fill in one row for each platform actually used; leave the others as *not tested*.

| platform | version and machine | steps done | *Open Link* opened the browser |
|---|---|---|---|
| macOS, Apple silicon | | | |
| macOS, Intel | not tested | | |
| Windows | not tested | | |
| Linux | not tested | | |

## 1. Ordinary bookmarks are as quick as before

- [ ] *Add Bookmark…*, then Enter: the bookmark is added. The window looks as it does in 7.1.0, with nothing about fields.

**Observation:**


## 2. Define the fields

- [ ] *New Folder…* still asks only for a name. Make `Imaging`.
- [ ] Select `Imaging`, *Edit…*, *Add Field*: a line says that 7.1 or earlier can no longer open the library once it is saved with a field.
- [ ] Define **Image link** (Link), **Exposure** (Text) and **Filter** (Text) and save. *Details* lists the three names.
- [ ] Make a folder `December` inside `Imaging`.

**Observation:**


## 3. An imaging bookmark

- [ ] *Add Bookmark…* and choose `December`: the three fields appear under *Fields from Imaging*, and the window grows to fit them.
- [ ] Type an exposure, then choose the folder *Bookmarks* and then `December` again: the exposure is still there.
- [ ] Fill in all three, with a real `https://` address, and add it. *Details* shows the three texts.

**Observation:**


## 4. Opening the link

- [ ] *Details*: the button *Open Image link* opens the address in your browser. Nothing opened before you pressed it.
- [ ] *Edit…*: *Open Link* does the same.
- [ ] In *Edit…*, change the address to `my image.jpg`: *Open Link* is disabled and its hover text says why. Save works, and the text is kept. Put the address back.

**Observation:**


## 5. What was entered survives

- [ ] Rename *Exposure* to *Integration* in the folder: the bookmark shows the new name with its old text.
- [ ] Remove *Filter* from the folder: the bookmark still shows its text, as *Also kept*.
- [ ] *Edit…* on the folder again: *Bring Back* returns *Filter*, and the bookmark's text belongs to it again.
- [ ] Move the bookmark to the folder *Bookmarks* with *Edit…*: all three texts are kept. Move it back to `December`: they are ordinary fields again.

**Observation:**


## 6. The same name twice

- [ ] Give `December` its own field **Filter** (Text). In the bookmark's *Edit…*, the two are under *Fields from Imaging* and *Fields from December*. Type a different text in the second.
- [ ] *Details* shows *Filter (Imaging)* and *Filter (December)*, each with its own text.

**Observation:**


## 7. Export and restore

- [ ] *Library → Export Bookmarks…* to a file.
- [ ] Delete `Imaging` with its contents, then *Library → Restore from File…* with that export: the folders, fields and texts are all back.
- [ ] Quit and start again: they are still there.

**Observation:**


## 8. Going back to 7.1.0

- [ ] Quit the candidate and start the published 7.1.0 with the second command. The Bookmarks tab says that the bookmarks were saved by a newer JUranometria, are kept as they are, and cannot be shown or changed there.
- [ ] Quit 7.1.0 and start the candidate again: everything is as you left it.

**Observation:**


## 9. Norwegian and the dark theme

- [ ] With the interface in Norwegian, the new words read naturally in the bookmark window, the folder window and *Details*. Note any you would change. They have not been reviewed.
- [ ] The same surfaces are readable in the dark theme, with nothing clipped.

**Observation:**


## Not tested in this record

List here anything above that was skipped, and why.

## Verdict

Replace `DRAFT` below and at the top with exactly one of `PASS`, `FAIL` or `INCOMPLETE`.

**DRAFT**

**Overall observation:**

