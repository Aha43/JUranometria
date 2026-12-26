# Hands-on test — #766 Objects inside an observation

**Status:** PASS on macOS, Apple silicon — the owner's verdict of 2026-12-26, recorded on the owner's instruction  
**Tester:** the owner  
**Date:** 2026-12-26 (the day the verdict was given)  
**Issue:** [#766](https://github.com/Aha43/JUranometria/issues/766), road [#750](https://github.com/Aha43/JUranometria/issues/750); design and rulings in [secondary-bookmarks.md](../decisions/secondary-bookmarks.md)  
**Build under test:** unqualified candidate, branch `feature/766-secondary-bookmarks`, commit `ff49734c` (later commits change this checklist only). On the Mac: `~/juranometria-runs/j765/build/app-image/JUranometria.app`. Its *About* shows 7.3.0, because the version is not raised before the release.

**Use a test library, not your own.** The command below keeps the test's bookmarks in a folder of their own, `~/juranometria-objects-test`, which starts with a small library made for this test. Your real bookmarks are not read or changed.

```bash
JAVA_TOOL_OPTIONS="-Djuranometria.bookmarks.dir=$HOME/juranometria-objects-test" ~/juranometria-runs/j765/build/app-image/JUranometria.app/Contents/MacOS/JUranometria
```

**The test library.** *Imaging* defines **Image link**, **Exposure** and **Notes on object**. In it are three bookmarks. *M 13, wide field* is an observation of 2027-05-14 22:30:00 UTC with a place (latitude 59.913°, longitude 10.752° east), a photo link and an exposure. *Andromeda, wide* has an observation time and no place. *Crescent, to frame* has no time. The library holds no objects yet, and is format version 2.

The two objects the test adds are both in the atlas: the galaxy **NGC 6207** and the faint galaxy **IC 4617**, between it and the cluster. A third, in step 4, is something the atlas does not hold.

**How this record was filled in.** The owner tested the candidate by hand and gave the verdict and three observations in the working session; they are quoted under *Verdict* and written under the steps they belong to. A box is ticked only where the owner reported that one check. Every other box is left unticked and its step says *no individual observation reported*: those steps are covered by the owner's overall verdict, not by a record of each check. Nothing here was observed by anyone but the owner.

Tick a box only after observing the expected behaviour. Write what you saw under **Observation**, including anything unexpected, with a screenshot for a failed check. Do not troubleshoot during the test. A step you skip stays unticked; say so at the end.

## Platforms tested

Fill in one row for each platform actually used; leave the others as *not tested*.

| platform | version and machine | steps done | *Open Image link* opened the browser |
|---|---|---|---|
| macOS, Apple silicon | the owner's Mac; version and machine not reported | not reported step by step; overall verdict PASS | not reported |
| macOS, Intel | not tested | | |
| Windows | not tested | | |
| Linux | not tested | | |

## 1. Before the first object

- [ ] On the Bookmarks tab a new button, *Add Object…*, is beside *Table…*.
- [ ] With *Crescent, to frame* chosen it is disabled, and its hover says to choose a bookmark with an observation time and a place.
- [x] With *Andromeda, wide* chosen (an observation time, no place) it is disabled too.
- [ ] With *M 13, wide field* chosen it is enabled.
- [ ] *Library ▸ Export Bookmarks…*: save the file as `before-objects.json` on the Desktop. Step 11 uses it.

**Observation:** The owner: "the disabled Add Object… action on Andromeda, wide makes sense because that bookmark has no saved place." The other checks of this step: no individual observation reported.

## 2. The first object: NGC 6207

Choose *M 13, wide field* and press *Open*. Search for **NGC 6207**, so that it is selected, and zoom in until it is framed as you like. Choose *M 13, wide field* on the tab again and press *Add Object…*.

- [ ] The window says which observation it is in, and states the observation's time and place. Neither can be changed there.
- [ ] *Object* says NGC 6207, and *Title* proposes its name.
- [ ] *View* is the chart as it stands now.
- [ ] Under *Fields*, *Image link* and *Exposure* show the observation's text in grey. Clicking into one shows it is empty.
- [x] A line says that once saved with an object, the library can no longer be opened by JUranometria 7.3 or earlier.
- [ ] Give it the title *The little galaxy*, write a note, type `spindle` in *Notes on object*, leave the other fields empty, and press *Add*.
- [ ] In the tree *M 13, wide field* now opens like a folder, with *The little galaxy* under it, chosen.

**Observation:** The owner: "I checked the first-object library warning in a separate disposable library." That check was made in a library of the owner's own making, not in `~/juranometria-objects-test`. The other checks of this step: no individual observation reported.

## 3. The second object: IC 4617

Search for **IC 4617**, frame it, choose *M 13, wide field* and press *Add Object…*.

- [ ] *Object* says IC 4617. The line about 7.3 or earlier is not shown this time.
- [ ] Clear the title and press *Add*: nothing is added, and the window says an object needs a title.
- [ ] Type a title and press *Add*: the object is second under the observation.

**Observation:** No individual observation reported.

## 4. An object the atlas does not hold

Click empty sky so that nothing is selected, frame a spot inside the cluster, choose *M 13, wide field* and press *Add Object…*.

- [ ] *Object* says *None: marked by its view alone*, and the title is empty.
- [ ] Give it the title *The propeller* and press *Add*: it is third under the observation.
- [ ] Select two objects on the chart and press *Add Object…* again: *Object* offers both and *None*. Press *Cancel*: nothing is added.

**Observation:** No individual observation reported.

## 5. Details

- [ ] With *M 13, wide field* chosen, *Details* has the line *Objects bookmarked in this observation: 3*.
- [ ] With *The little galaxy* chosen, *Details* names the observation it is in and the object, NGC 6207.
- [ ] The observation time, the place, *Image link* and *Exposure* each end with *(the observation's)*. *Notes on object: spindle* does not.
- [ ] *Open Image link* is offered under the details, and opens the observation's photo address in your browser. The chart does not move.
- [ ] With *The propeller* chosen, *Details* says *No object: marked by its view alone*.

**Observation:** No individual observation reported.

## 6. Opening

First move the chart somewhere else, and in Place and Time set another time.

- [ ] Choose *The little galaxy* and press *Open*: the chart shows the view you framed, at 2027-05-14 22:30:00 UTC and the observation's place.
- [ ] NGC 6207 is selected, and M 13 is not.
- [ ] *Open* on *The propeller* shows its view. The selection is left as it was, because this object has none of its own.
- [ ] *Open* on *M 13, wide field* itself is as before: its own view, with M 13 selected.
- [ ] Your own place in Place and Time is unchanged after quitting and starting again (check at the end, with step 11).

**Observation:** No individual observation reported. The owner accepted the candidate's behaviour as tested, "including the current selection behavior when opening a targetless child": opening an object without a target shows its view and leaves the chart's selection as it was.

## 7. Editing the observation is seen by its objects

Choose *M 13, wide field* and press *Edit…*.

- [ ] *Include chart time*, *Observation time* and *Include place* are ticked and cannot be changed. Their hover says the observation holds objects.
- [ ] Change the time to `2027-05-14 23:05:00`, change *Image link* to an address ending `m13-v2.jpg`, and press *Save*. The three objects are still under it.
- [ ] Choose *The little galaxy*: *Details* shows 23:05:00 and the new address, both marked *(the observation's)*.
- [ ] *Open* on it sets the chart to 23:05:00.
- [ ] *Edit…* on the observation again offers *Use the chart's place instead*. Tick it and *Save*: the objects' details show the chart's place. (Set a different place in Place and Time first to see a difference.)

**Observation:** No individual observation reported.

## 8. Editing and ordering an object

- [ ] *Edit…* on *The little galaxy* opens *Edit Object* with its title, object, note and `spindle`.
- [ ] Type an address of its own in *Image link* and *Save*: *Details* now shows it without *(the observation's)*, and *Open Image link* opens that address.
- [ ] *Edit…* again, clear *Image link*, *Save*: the observation's address is back, marked.
- [ ] *Edit…* with *Use the current view instead* ticked takes the chart's view; without it the saved view stays.
- [ ] The two arrows move the chosen object up and down among the three. At the top or the bottom nothing happens: an object does not leave its observation.

**Observation:** No individual observation reported.

## 9. The folder table

Choose *Imaging* and press *Table…*.

- [ ] The table is as in 7.3.0: three rows, one for each bookmark, and no *In observation* column. *Show objects*, beside *Columns…*, is not ticked.
- [ ] Tick *Show objects*: six rows. The three objects are directly beneath *M 13, wide field*, in their order on the tab.
- [ ] *In observation* is the second column. It names *M 13, wide field* on the three object rows and is empty on the others.
- [ ] An object's row shows the observation's time, the object under *Main object* (empty for *The propeller*), and the observation's *Image link* and *Exposure*.
- [ ] The line above the table counts 3 bookmarks and 3 objects inside observations.
- [ ] Click *Time (UTC)* to turn the order: the objects are still directly beneath their observation.
- [ ] Click *Title*: the objects sort among the other rows, and *In observation* still says where each belongs.
- [ ] Choose an object's row: *Details* is the same as on the tab, and *Open Image link* is offered. *Open* opens the object on the chart.
- [ ] *Copy Table*, pasted into a spreadsheet, has the *In observation* column.
- [ ] *Columns…* lists *In observation*; unticking it hides the column.
- [ ] Close the table and open it again for *Imaging*: *Show objects* is still ticked.
- [ ] Untick *Show objects*: three rows again, and the column is gone.

**Observation:** No individual observation reported.

## 10. Moving and deleting

- [ ] Make a folder *Elsewhere* at the top of the library. *Edit…* the observation and choose *Elsewhere* as its folder: the three objects went with it.
- [ ] *The little galaxy* still shows `spindle`, now as *Also kept: Notes on object*. Move the observation back to *Imaging*: it is *Notes on object* again.
- [ ] *Delete…* on *The propeller* asks *Delete the object The propeller from the observation M 13, wide field?* Confirm: only that object is gone.
- [ ] *Delete…* on *M 13, wide field* says that the observation and the 2 objects bookmarked in it are deleted together. Press *Cancel*: nothing is deleted.

**Observation:** No individual observation reported.

## 11. The format, an older version, and the way back

Quit JUranometria.

- [ ] This command prints a line with `"version": 3`:

```bash
grep '"version"' ~/juranometria-objects-test/bookmarks.json
```

- [ ] Optional. Start the published 7.2.0 on the same folder with the command below. Its Bookmarks tab says the bookmarks were saved by a newer JUranometria and shows none of them. Quit it. (What 7.2.0 does to the file is measured separately and recorded in the decision record; this step is to see the words.)

```bash
JAVA_TOOL_OPTIONS="-Djuranometria.bookmarks.dir=$HOME/juranometria-objects-test" ~/juranometria-runs/runs/measure-766-7.2.0/app/JUranometria.app/Contents/MacOS/JUranometria
```

- [ ] Start the candidate again with the command at the top: the observation and its two objects are as you left them.
- [ ] *Library ▸ Restore from File…* with `before-objects.json`: the summary is read, and after *Replace* the library is as it was in step 1, with no objects. The message names the file the previous library was kept as.
- [ ] Quit. The `grep` command above now prints `"version": 2`, and the folder holds a `bookmarks-before-restore-….json` with the objects in it.

**Observation:** No individual observation reported.

## 12. Norwegian wording

The Norwegian words below are new and have **not** been reviewed. Set the interface to Norwegian to see them in place, then set it back to English.

| English | Norsk bokmål |
|---|---|
| Add Object... | Legg til objekt... |
| Add an object to the observation | Legg til et objekt i observasjonen |
| Bookmark something inside the chosen observation | Bokmerk noe inne i den valgte observasjonen |
| Adds an object inside the chosen observation: one thing in the frame, with its own title, view and note. It takes its time and place from the observation. | Legger til et objekt i den valgte observasjonen: én ting i bildet, med egen tittel, eget utsnitt og eget notat. Tid og sted tar det fra observasjonen. |
| Choose a bookmark with an observation time and a place | Velg et bokmerke med observasjonstid og sted |
| An object is added inside an observation: a bookmark that keeps an observation time and a place. Choose one, or edit a bookmark to include both. | Et objekt legges til i en observasjon: et bokmerke som har både observasjonstid og sted. Velg et slikt, eller rediger et bokmerke slik at det får begge. |
| Add Object | Legg til objekt |
| Edit Object | Rediger objekt |
| One thing bookmarked inside an observation: its own title, view, note and fields. The time and the place are the observation's. | Én ting bokmerket i en observasjon: egen tittel, eget utsnitt, eget notat og egne felt. Tid og sted er observasjonens. |
| In the observation | I observasjonen |
| Time and place | Tid og sted |
| {0}, latitude {1}, longitude {2} east (the observation's) | {0}, bredde {1}, lengde {2} øst (observasjonens) |
| Object | Objekt |
| The object this is | Objektet dette er |
| Which selected object this is, or none | Hvilket valgt objekt dette er, eller ingen |
| The object selected when this opens, chosen from the chart's selection. None marks something the atlas does not hold by its view alone. | Objektet som blir valgt når dette åpnes, valgt blant kartets valgte objekter. Ingen markerer noe atlaset ikke har, bare med utsnittet. |
| None: marked by its view alone | Ingen: markert bare med utsnittet |
| View | Utsnitt |
| centre {0}, field {1} | sentrum {0}, synsfelt {1} |
| {0} (the chart now) | {0} (kartet nå) |
| Ticked, the object keeps the chart's present centre and field instead of the ones it was saved with. | Avkrysset beholder objektet kartets sentrum og synsfelt nå, i stedet for dem det ble lagret med. |
| Title | Tittel |
| Title of the object | Objektets tittel |
| The object's name, in your own words | Objektets navn, med dine egne ord |
| The name the object is listed under, inside its observation. It is your text and is kept as you type it. | Navnet objektet står oppført under, inne i observasjonen. Det er din tekst og beholdes slik du skriver den. |
| Note | Notat |
| Note on the object | Notat om objektet |
| Your own note, kept with the object | Ditt eget notat, lagret med objektet |
| An optional note in your own words about this object, kept exactly as you write it. | Et valgfritt notat med dine egne ord om dette objektet, beholdt nøyaktig slik du skriver det. |
| Fields. Left empty, a field shows the observation's text. | Felt. Et tomt felt viser observasjonens tekst. |
| Your own text for this object; left empty, it shows the observation's | Din egen tekst for dette objektet; tomt viser det observasjonens |
| Optional text for this object alone. Left empty, nothing is stored and the object shows the observation's text: {0} | Valgfri tekst for bare dette objektet. Står feltet tomt, lagres ingenting, og objektet viser observasjonens tekst: {0} |
| Once saved with an object inside an observation, this bookmark library can no longer be opened by JUranometria 7.3 or earlier. | Når biblioteket er lagret med et objekt i en observasjon, kan det ikke lenger åpnes av JUranometria 7.3 eller tidligere. |
| Save the object | Lagre objektet |
| Save the object in its observation | Lagre objektet i observasjonen |
| Saves the object inside its observation and closes this window. | Lagrer objektet i observasjonen og lukker dette vinduet. |
| Closes this window and leaves the observation as it was. | Lukker dette vinduet og lar observasjonen være som den var. |
| An object needs a title. | Et objekt må ha en tittel. |
| The object could not be saved: {0} | Objektet kunne ikke lagres: {0} |
| Objects bookmarked in this observation: {0,number,integer} | Objekter bokmerket i denne observasjonen: {0,number,integer} |
| In the observation: {0} | I observasjonen: {0} |
| Object: {0} | Objekt: {0} |
| No object: marked by its view alone | Ikke noe objekt: markert bare med utsnittet |
| Observation time: {0} (the observation's) | Observasjonstid: {0} (observasjonens) |
| Place: latitude {0}, longitude {1} east (the observation's) | Sted: bredde {0}, lengde {1} øst (observasjonens) |
| {0}: {1} (the observation's) | {0}: {1} (observasjonens) |
| Delete the object {0} from the observation {1}? | Slette objektet {0} fra observasjonen {1}? |
| Delete the observation {0} and the {1,choice,1#1 object\|1<{1,number,integer} objects} bookmarked in it? They are deleted together. | Slette observasjonen {0} og {1,choice,1#1 objekt\|1<{1,number,integer} objekter} som er bokmerket i den? De slettes sammen. |
| Delete the observation and its objects | Slett observasjonen og objektene |
| This observation holds objects: it keeps its observation time and its place | Denne observasjonen inneholder objekter: den beholder observasjonstiden og stedet |
| The objects bookmarked in this observation are read at its observation time and its place, so both stay while it holds any. The instant can still be corrected. | Objektene som er bokmerket i denne observasjonen, leses ved dens observasjonstid og sted, så begge blir stående så lenge den inneholder noen. Selve tidspunktet kan fortsatt rettes. |
| Use the chart's place instead: latitude {0}, longitude {1} east | Bruk kartets sted i stedet: bredde {0}, lengde {1} øst |
| Use the chart's place instead | Bruk kartets sted i stedet |
| Replace the saved place with the chart's place now | Erstatt det lagrede stedet med kartets sted nå |
| Ticked, the observation keeps the chart's present place instead of the one it was saved with. The objects in it open at the new place. | Avkrysset beholder observasjonen kartets sted nå, i stedet for det den ble lagret med. Objektene i den åpnes på det nye stedet. |
| Show objects | Vis objekter |
| Show the objects inside observations | Vis objektene i observasjonene |
| Give each object inside an observation a row of its own | Gi hvert objekt i en observasjon en egen rad |
| Ticked, every object bookmarked inside an observation has a row of its own, under its observation when the table is sorted by time, and the column In observation names where it belongs. It lasts until you quit JUranometria. | Avkrysset får hvert objekt som er bokmerket i en observasjon, en egen rad, under observasjonen når tabellen er sortert etter tid, og kolonnen I observasjon sier hvor det hører hjemme. Det varer til du avslutter JUranometria. |
| {0}: {1,choice,0#no bookmarks\|1#1 bookmark\|1<{1,number,integer} bookmarks} and {2,choice,0#no objects\|1#1 object\|1<{2,number,integer} objects} inside observations, in this folder and the folders inside it | {0}: {1,choice,0#ingen bokmerker\|1#1 bokmerke\|1<{1,number,integer} bokmerker} og {2,choice,0#ingen objekter\|1#1 objekt\|1<{2,number,integer} objekter} i observasjoner, i denne mappen og mappene i den |
| In observation | I observasjon |

- [ ] The words read naturally. Note any you would change, with the word you want.

**Observation:** No individual observation reported. The Norwegian words remain unreviewed.

## Verdict

- [ ] Every step above was done, or the skipped ones are named here.

**Skipped or failed:** None reported as failed. Which steps were done was not reported step by step, so the box above is left unticked. Not reported at all: step 11's optional look at the published 7.2.0, step 12's Norwegian wording, and whether *Open Image link* opened the browser. Not tested: macOS on Intel, Windows, Linux.

**Overall:** PASS on macOS, Apple silicon. The owner, 2026-12-26:

> I accept the #766 packaged candidate at `ff49734c`. My Mac hands-on verdict is PASS. The secondary-object workflow worked well, I checked the first-object library warning in a separate disposable library, and the disabled Add Object… action on Andromeda, wide makes sense because that bookmark has no saved place.
