# Changelog

All notable changes to JUranometria will be documented here.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and the project uses [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [7.6.0] - 2027-01-02

**Bookmark integration: Claude can prepare bookmarks for you to review
(#781, ruled on #783).** A small program that comes with JUranometria,
`juranometria-mcp`, lets an assistant on this computer use your bookmark
library. It is off until you turn it on in *Bookmarks ▸ Library ▸
Integration…*, and that is where you turn it off.

What it writes goes into a review folder of its own, named for the task
and ending in *· review*. You look it over in the table and move what
you want into your library. It cannot delete anything, and it leaves
alone whatever you have edited, moved out of the review folder or
deleted: asking it to repeat an import does not duplicate entries, undo
your corrections or bring back what you removed, also after it has been
restarted. Outside review folders it reads only the titles of folders
and bookmarks, unless you allow more in the same dialog. What it reads
can become part of your conversation with the assistant.

JUranometria and the adapter can have the library open at the same
time. Each looks at the document again before it saves, so neither
overwrites the other, and the application shows what was written within
a second. If an entry changes while you have it open in a dialog, saving
tells you so and keeps your draft: you can see the entry as it now is,
save yours anyway, or go back to your draft.

JUranometria 7.5.0 and earlier do not take part in this. Close any older
JUranometria that uses the same bookmarks before turning the integration
on. The Windows launcher is built but has not been tested. Solar System
bodies cannot be bookmark subjects through the integration yet, and it
does not create objects inside an observation in a library that has
none, because that would make the library unreadable to older versions.

## [7.5.0] - 2026-12-30

**A chart that keeps time beside the telescope (#770, ruled on #764).**
For a wide chart left on a second screen while you observe.

*Centre on zenith* is now also in the Place and Time box on the chart,
beside *Update to now*. It uses the chart time as it stands, a saved
time included, and does not read the clock.

*Keep meridian fixed*, in the Controller's Place and Time, slides the
page sideways onto your meridian and keeps it there. When the chart time
or the place changes, the page follows, so the meridian, the zenith and
the horizon stay where they are and the sky moves past them. Dragging
moves along the meridian and zooming keeps the centre. Going to an
object, opening a bookmark or showing the whole sky turns it off. The
line crosses the centre of the chart and is nearly vertical: about a
sixth of a degree off in the south, more as the centre nears the pole
(1.5° at five degrees from it), because the page is north-up for the
year 2000 and the meridian aims at the pole of the date.

*Clock mode* needs the meridian kept fixed. It reads the clock at once
and then every 30 seconds, and holds dragging and zooming while it runs;
selecting and inspecting still work. Setting a chart time, opening a
bookmark, going to an object or showing the whole sky stops it, and the
chart stays at the last instant read. An export or a print is of one
instant, and open Solar System tables are not recomputed by the clock.

Both switches are off each time the atlas starts.

## [7.4.0] - 2026-12-27

**Objects inside an observation (#766).** One photograph often holds
several things worth finding again. A bookmark that keeps an observation
time and a place can now hold them: choose it on the Bookmarks tab and
press *Add Object…*. Each object has its own title, view and note, and
optionally the object it is; one marked by its view alone can be
something the atlas does not hold. The observation opens in the list like
a folder, with its objects under it.

An object has no time and no place of its own. It opens at its
observation's, so a correction of the observation is seen by all of its
objects, and while a bookmark holds objects it keeps its observation
time and its place. A folder's fields apply to an object too: a field
left empty shows the observation's text, such as its image link, and
the details say which lines are the observation's. Deleting an
observation says how many objects are deleted with it.

In the folder table, *Show objects* gives each object a row beneath its
observation, and an *In observation* column says where it belongs. It
lasts until you quit, like the table's other choices.

**Changed: the bookmark file's format.** The first object makes the
library format version 3, and it stays 3 when the last object is
removed. An earlier JUranometria cannot open a version 3 library. The
published 7.2.0 was measured: it refuses the library as written by a
newer version and leaves the file untouched. 7.3.0 reads the format with
the same code and is measured once a published build exists. A library
without objects is written
exactly as before. To go back, restore an export made before the first
object: *Library ▸ Export Bookmarks…* first, *Restore from File…*
later.

**For those who check what they downloaded: each application image says
where it was built (#774).** The `build-info.txt` beside every
self-contained download has two more lines. `runner:` names the kind of
machine that built it, and `jdk archive sha256:` gives the checksum of
the Java archive that machine verified before using it, or says that
none was verified. The macOS Apple silicon download can now be built on
a machine the project brings itself when GitHub's are not available; a
release says so on that line when it was.

## [7.3.0] - 2026-12-24

**A folder's bookmarks as a table (#758).** Select a folder on the
Bookmarks tab and press *Table…*: a window lists every bookmark in the
folder and the folders inside it, one to a row, newest first, with the
folder's fields as columns. Select *Bookmarks* itself for the whole
library.

Choosing a row shows the bookmark's details and never moves the chart;
*Open* does that, and *Open* followed by a link field's name hands that
link to your browser. Click a heading to sort. Numbers inside a text are
read as numbers, so exposures of 20, 90 and 180 come in that order, and
rows with nothing in the column stay last. *Columns…* hides and shows
columns, and offers the fields that only a folder inside this one
defines. *Copy Row* and *Copy Table* copy what is shown, separated by
tabs, ready to paste into a spreadsheet.

The table only reads. Your library is not changed by it, and what you
arrange in the table lasts until you quit.

## [7.2.0] - 2026-12-20

**Folders can give their bookmarks fields (#752).** *Edit…* on a bookmark
folder now lists fields, each a Text or a Link: for imaging, say, an image
link, an exposure and a filter. Every bookmark in the folder, and in the
folders inside it, can then hold its own text for each. All of them are
optional, and adding an ordinary bookmark is unchanged. Two fields of the
same name are shown with the folders they come from.

What you have entered is not lost when things are rearranged. It stays
with the bookmark when a field is renamed or removed, when the bookmark
or its folder moves, and when the folder is deleted but its contents are
kept. A removed field can be brought back, and has its texts again.

*Open Link* hands an `http` or `https` address to your browser when you
press it. JUranometria itself still fetches nothing.

**Before you add the first field: earlier versions cannot open a library
that has one.** A library without fields is written exactly as before and
can still be used in 7.1.0. Adding the first field changes the library's
format for good, even if the field is later removed. JUranometria 7.1.0
and earlier then say that the bookmarks were saved by a newer version,
and neither show nor change them; the file is left untouched, and this
version opens it as before. If you may want to go back, use *Library →
Export Bookmarks…* before adding a field. To return, quit JUranometria,
move `bookmarks.json` out of the bookmark folder, start the earlier
version and restore that export.

## [7.1.0] - 2026-12-14

**Export Sheet keeps its size whatever format is chosen (#739).** With
the interface in Norwegian, choosing PDF made one check box's text wrap
and the dialog clip its own contents; in English the dialog grew a few
pixels. The dialog now reserves room for the longest of the three
format explanations when it opens, in both languages, so a choice made
afterwards moves nothing.

**The title block holds its words on an exported sheet (#740).** On a
sheet the last line of the title block could run past the frame: in
Norwegian it crossed the border, in English it reached it. The frame
was sized with the screen's measure of the words and the sheet was
drawn with a slightly wider one. On a sheet the frame is now sized with
the measure the words are drawn with. The chart on screen is unchanged.
On the Solar System gallery sheet one grid label, "0h 30m", is left out
because it would sit under the wider frame. An SVG names its typeface
only as sans-serif, so a viewer that substitutes a wider face may still
draw a line wider than the frame.

**The macOS archives keep the application's signature seal.** The
published macOS archives stored fifteen symbolic links of the bundled
runtime as copies, so the unpacked application's ad-hoc signature no
longer matched its contents. The archives now keep the links, and the
release workflow verifies the seal on the unpacked archive for both
architectures. The application is still not notarized, and macOS may
still refuse a downloaded copy until told otherwise (#282).

**For those who build from source: `unzip` is a stated requirement
(#741).** `make test` and the release scripts need `unzip`. The README
now lists it, and the scripts say that the tool is missing instead of
reporting a faulty archive.

## [7.0.0] - 2026-11-19

**The ecliptic can be read as a ruler, and the chart time marked on it
(#719).** Two new switches stand beneath *Ecliptic* in Chart Options,
both off until asked for and remembered between sessions. *Longitude
scale* graduates the ecliptic in degrees of J2000 ecliptic longitude: a
stroke every 10° and a figure every 30° on the whole sky and wide
fields, every 5° and 10° on fields from 24° down to 12°, every degree
and 5° at 8° and closer. The four equinox and solstice marks stand for
0°, 90°, 180° and 270°; zero is never written as 360°; a figure that
finds no room is left out and its stroke stays. *Solar longitude
marker* puts two filled carets on the ecliptic at the Sun's J2000
ecliptic longitude at the chart time, with the number beside them to
one decimal - the solar longitude the Sun table and the meteor panel
state. It follows the chart time and not the place, is drawn whether or
not the Sun is shown, and keeps full ink below the horizon, where the
scale is subdued with its line. Both are drawn with the ecliptic and
hidden with it, are exported with the page, and select nothing; the
spoken description states the marked value and the view report states
both switches. The whole-sky and meteor-shower articles explain them in
both languages. The study and the ruling are
`docs/studies/ecliptic-longitude/` and
`docs/decisions/ecliptic-longitude.md`.

**The Norwegian licensing summary names Mars, Uranus and Neptune
(#721).** The short summary in Help > About, read in Norwegian, went
from the Saturn System straight to the meteor showers: the Mars,
Uranus and Neptune System ephemerides each had a paragraph in English
and none in Norwegian, and the planets paragraph did not mention
Mars's pole and rotation model. All four are now there. The full
notices behind *Notices and licences...* were complete in both
languages all along. A new test holds every summary to the English
one paragraph for paragraph - the same kernels, catalogues, licences
and bodies named in the same place - so the next pack cannot be added
to one language alone.

**The test suite reads each planetary service once (#708).** The whole
suite runs in one process, and seventy-five test classes each read their
own planetary service and kept it until the run ended: about 3.6 GB
held under the 4 GiB heap the CI runners happened to give it. The
computational tests now share one instance of each service, as the
application does; a new test refuses a static service, pack or kernel
holder anywhere else, and another holds the shared services to
answering by the question alone, whatever was asked before. `make test`
now states its heap, `-Xmx4g`; the suite ends holding about 0.8 GB of
it. Nothing the application does changes.

## [6.6.0] - 2026-11-15

**The meteor-shower panel, photographed and audited (#718).** The
panel's every word, in English and Norwegian, is now part of the
interface evidence, and its controls are in the control-explanation
audit; a selected radiant has a test of its own through the view report
and the exported sheet. The audit found that the panel's read-only text
had no spoken description; it now has the panel's own explanation.
Nothing else about the panel, the chart or the pack changes. The
evidence contracts (`make evidence-contracts` and its two sibling
routes) now run under a 3 GiB heap instead of 2 GiB; this is a
qualification resource and changes nothing the application does.

**Meteor showers and their radiants: the reader article (#717).** A
bilingual article - *Meteor showers and their radiants* and
*Meteorsvermer og radiantene deres* - explains what a radiant is and
why it moves, why the atlas reckons a shower by solar longitude and
needs a chart time to place it, why the radiant's height, the Moon and
the dark decide a shower night, what a ZHR and a nominal maximum do and
do not say, why a meteor is compatible with a shower and never proven
to belong to it, and what the atlas does not claim. Its seven figures
are production pages from a new as-built study,
`docs/studies/meteor-radiants` (`make meteor-radiant-study`), which
reads only the bundled pack and is registered in the evidence contract;
`MeteorShowerArticleTest` holds every figure, number and quoted word to
its source. Writing it found a localization defect, now corrected: the
Norwegian *Meteorsvermer* panel showed the activity period with the
calendar's English month names; it now says "17. juli til 24. aug.". The
bundled pack is unchanged.

**Meteor showers at chart time (#716, ruled on #715).** *Solar System >
Meteor showers...* and a *Meteor showers* group in the Controller open
one panel of nine annual showers - Quadrantids, Lyrids, Eta Aquariids,
Southern Delta Aquariids, Perseids, Orionids, Leonids, Geminids and
Ursids. Choose one and the panel says, for the chart time and place,
whether it is active, where its radiant is and how high, where the Sun
and the Moon are, and how long the Sun is more than 6, 12 and 18
degrees down that night - facts, never a verdict on the night. While
the chart time is inside the shower's activity period its radiant is
drawn as a six-rayed mark, on the ordinary chart and on the whole sky,
subdued below the horizon, named, selectable, described aloud and in
the selected-object box; outside the period nothing is drawn. Activity
and the nominal maximum are reckoned by the Sun's ecliptic longitude
(solar longitude), so they hold in any year the Sun is computed for,
and the radiant drifts with the chart time. *Set chart time to nominal
maximum* moves the one chart time - to this activity period's maximum
while the shower is active, also when it has passed, and otherwise to
the next; nothing here keeps a clock of its own. A radiant can be bookmarked and reopened at its saved time
and place; existing bookmarks are unchanged. The values are nominal,
from the IMO Meteor Shower Calendar 2027 - Source: International Meteor
Organization (IMO) – www.imo.net - with identities from the IAU Meteor
Data Center; positions between the printed rows, instants and
everything for a place are JUranometria's calculations. The pack's
notice is in About, in both languages. In English and Norwegian.

## [6.5.0] - 2026-11-10

**The whole sky at one chart time (#687, ruled on #686).** A *Whole sky*
toggle on the toolbar, in the Controller and in the Chart menu shows the
entire sky at the Place and Time instant as one equal-area map: Hammer
projection, ecliptic north up, ecliptic longitude increasing left at
centre, the central meridian at the zenith's ecliptic longitude, every
Solar System body you have switched on above or below the horizon. The
page states what it is - never a centre as a place or a radial field -
on the chart, aloud, in the exported sheet and in the view report. Zoom
and pan are unavailable in it and say so; *Open here* on a selected
object or position returns to the ordinary chart centred there at the
field you left; Reset view returns to the first page; On this page is
unavailable in it and points to Open here. A whole-sky view can be
bookmarked, with its chart time and place; existing bookmarks are
unchanged. Nothing about the mode is remembered between sessions. The
graticule is numbered sparsely at the map's outline and along its central
meridian, each figure placed only where it fits whole. Every existing page
is drawn exactly as before.

**A horizon whose east or west point is the equinox (#709).** With the
mathematical horizon shown, a chart could fail to draw when one of the
four cardinal points fell within a few hundred-trillionths of a degree
west of right ascension 0h: the point's right ascension was wrapped onto
exactly 360, which is not one. It needed about a picosecond of chart
time and no reader will have met it, but it was an error while
painting, in every release since 3.0.0. Found by measuring the whole-sky
page with the zenith at an ecliptic pole, where the horizon is the
ecliptic and its east or west point is the equinox. The same wrap in a
deep-sky object's outline is guarded too. Nothing else about any page
changes. The whole-sky page itself needed no correction there; what it
does at and near the poles, and how its central meridian moves at high
latitude, is measured in the as-built report (section 12) and recorded
in `docs/decisions/all-sky-projection.md` (section 9).

**The whole sky at one time: the reader article (#705).** A bilingual
article, *The whole sky at one time* / *Hele himmelen på ett tidspunkt*,
explains the whole-sky page: why no flat map keeps everything, why the
atlas chose Hammer with the ecliptic across the middle and the zenith's
meridian down it, what the map keeps and where it shears, how the
horizon, Subdue below horizon, the seam and the grid read on it, how
every Solar System body is accounted for, how Open here returns to an
ordinary chart, what zoom, pan and Reset view do there, which maps were
drawn and not chosen, and what the view does not claim. Its seven
figures are the as-built study's pages byte for byte - one of them new,
the evening page with the equatorial grid raised by Emphasis - and every
number is held to the record it is read from in both languages.

## [6.4.0] - 2026-11-07

**Keep one Controller section open (#698, #699).** A slim row at the
foot of the Controller offers *Keep one section open*: while it is on,
opening a section collapses the others in its group - the Chart tab's
sections, and the Solar System tab's body groups, each on its own - so
each tab keeps its one open section. Turning it on keeps the section
you are working in, otherwise the one opened last, otherwise the first;
turning it off reopens nothing. Off until you choose it, and
remembered; opening a Solar System group still computes nothing.

**Complete figures under an absolute stellar limit (#571).** The
stellar magnitude limit now means exactly what the magnitude key says:
no star fainter than the limit is drawn, named or selectable, at any
field, apart from the page's own named target, as before. Constellation figures stay complete, so a line may end in open
sky where its star is fainter than the limit; raising the limit shows
that star through the ordinary stellar path. This replaces #307's
figure anchors, which kept such stars drawn wherever figures were - so
zooming from 12° to 8° no longer removes stars the wider page had kept.
Turning figures on or off changes only the lines. The view report
counts the endpoints left in open sky (`figure-endpoints-below-limit`)
when there are any, and the figure option's explanation says it, in
both languages. Ruled in `docs/decisions/complete-figures.md` from the
measured pages.

## [6.3.0] - 2026-11-05

**Pointer navigation (#689, #691).** Controls → Chart → Pointer
navigation offers Free, Horizontal only, Vertical only and Locked. A
constrained drag keeps the grabbed sky on the screen row, or column,
where you pressed - a rule about the screen, not a line in the sky -
and Locked lets no drag move the chart while a click still selects.
Hold Shift as you press a free drag to keep that one drag to the
direction of its first movement. Every launch starts Free and nothing
is stored; Lock zoom is unchanged.

**The selected object, explained on the chart (#692).** Click a star,
a deep-sky object, the Moon or a planet and a small box in the upper
left says what it is - its name and designation, its magnitude or its
chart time, its position, and whether it stands below a drawn horizon -
while the selection ring, now around a selected body too, marks it.
Only the last selected object is described; the box leaves the page
with it and returns with it, hides with the toolbar, and travels to
every exported sheet with its ring. Chart Options → Chart → Selected
object box, on by default. Ruled in `docs/decisions/guide-and-explain.md`
from the study that measured both.

## [6.2.0] - 2026-11-03

**Bookmark the sky (#497, #681).** A bookmark saves the chart's view
and, by your choice, the objects on it in your order with one main
object, the chart time (as an event's or an observation's), the place,
and a note. **Bookmarks → Add Bookmark…** (⌘/Ctrl-D, or the toolbar's
bookmark button) proposes them from the page and your selection; the
time is pre-ticked only when a Solar System object is included, and
the dialog says why. **Bookmarks → Show Bookmarks** (⇧⌘/Ctrl-B) opens
the Controller's new Bookmarks tab: your folders, the details of a
bookmark without moving the chart, Open, Edit, Delete and New Folder.
Opening restores the view, applies a stored place and time to this
chart only (your remembered place is not changed), turns on a Solar
System object, draws the main object as the page's target - a star
fainter than your limit included, with no other star revealed - and
says what became of each object; your magnitude limit and Chart
Options are left as they are. The whole library exports to a file and
restores from one, checked first and replaced only on your yes, with
the previous library kept beside it. One local file in your own data
folder, written safely with a backup; an unreadable file is never
overwritten, and one from a newer JUranometria is never written. Ruled
in `docs/decisions/bookmarks.md` from the study that measured it.

## [6.1.0] - 2026-11-01

**The controls where they belong (#674, #675).** The View menu is now
the **Chart** menu, ordered by what a reader reaches for: Place and
Time, Chart Options and the Inspector, Centre on coordinates, the
Controls and the Toolbar, then Zoom. **Solar System** is a top-level
menu of its own; the Ecliptic is a box in Chart Options beside the
grid, the one switch the keyboard shortcut, the Controller and the
menu all read. The toolbar gains two icon buttons, Place and Time and
Controls, and draws Accumulate and Emphasis as icons too (Tabler
icons, MIT). The Controller's chart controls stand in one strip that
wraps to the window's width in keyboard order, and the Solar System
tables show their span and step fields only while a range is asked
for. Articles name the new routes, each with one note on where the
menu stood before 6.1.

**One altitude readout on the meridian (#563).** With altitude ticks
on, a page the meridian crosses with none of its 10° ticks on it
carries one short tick stating the line's altitude to the degree at
the point nearest the centre - and, when that point is the zenith,
at the page's farthest visible point instead. Spoken with the page's
directions; nothing new to switch on. Ruled R-1 to R-9 in
`docs/decisions/meridian-readout.md` from the study that measured it.

## [6.0.0] - 2026-10-31

**Neptune on the page (#670).** A new reader article, in English and
Norwegian (*Neptun på siden*): what the atlas draws of Neptune, Triton
and Nereid in the release that follows 5.5 - where its numbers come from,
DE442, the 74 km centre offset and the 100 km distance target, and how
closely they match JPL Horizons; a pole with a periodic term; the 6-pixel
symbol on every field; no rings; two moons drawn only at the 1-degree
field and the closer fields, each where it stands clear, and why a moon
ten magnitudes fainter than any star the atlas draws is never a lone dot
on a wider page - and what it does not claim. Every figure is an
evidence page and every number is quoted from the report that measured
it.

**Uranus on the page (#660).** A new reader article, in English and
Norwegian (*Uranus på siden*): what the atlas draws of Uranus as released
for 6.0 - where its numbers come from, DE442 and the 50 km distance
amendment, and how closely they match JPL Horizons; a planet that is
always full and lies on its side; the 6-pixel symbol on every field; the
rings that stay in the table; the five moons and the rule that draws
them only where they stand clear, their states and their years - and
what it does not claim. Every figure is a released evidence page and
every number is quoted from the report that measured it.

**Triton and Nereid on the chart (#659, part 2, ruled on #658).**
Neptune on the chart now draws Triton and Nereid from 2000 to 2100 as
3-pixel symbols at their own places, at the 1-degree field and the closer
fields only, each only where its mark stands clear of Neptune's and of the
other moon: Nereid on most 1-degree pages, Triton mostly at 0.25°. On
wider fields the moons are not drawn, so a moon fainter than any star the
atlas draws never stands alone among them. A moon in Neptune's shadow is a
hollow ring; a moon behind Neptune, in transit, or too close to tell apart
is not drawn, and the page's description says so. The moons are named and
not selectable. Before 2000 Neptune is drawn alone, as the table shows it.

**Neptune on the chart (#659, part 1, ruled on #658).** View > Solar
System gains *Neptune on the chart* after *Uranus on the chart*, and the
Controller's Neptune group its Show on chart and Centre on chart; the
Neptune table's dialog has Centre on chart too. Neptune is drawn as a
6-pixel cartographic symbol on every field - its true disc is never that
large, not even at the closest field - full and round, in the page's ink,
with no pole and no rings. It is selectable, said as a symbol, covered by
the Sun when behind it (as at the 2003 conjunction) and drawn beside the
Sun when not (as at the 2026 one), and offers the closer fields 0.5° and
0.25°. Hidden until you ask; in English and Norwegian. The Solar System
menu's spoken description now names every body the menu holds. Triton and
Nereid follow in part 2.

**Neptune on the page, measured (#658).** The cartography study and
its eleven rulings in `docs/decisions/neptune-cartography.md`: Neptune
always the 6-pixel symbol, its true disc never that large; unphased,
round and uncoloured, its pole not drawn; no rings; Triton and Nereid
drawn only where they stand clear of Neptune's mark, and offered only at
the 1-degree field and the closer fields, so that Nereid - fainter than
any star the atlas draws by ten magnitudes - is never a lone dot on a
wide page; every moon at its own J2000 place; Jupiter's vocabulary for
their states; Neptune selectable and its moons not; the closer fields;
the Solar System menu's spoken description to be made whole; and Neptune
first, then the moons.

**Neptune handed to cartography (#657).** The settled numerical contract
in one place: `docs/decisions/neptune-handover.md`.

**Neptune, Triton and Nereid in the Solar System tables (#656, ruled on
#654).** View > Solar System gains *Neptune...* directly after
*Uranus...*, and the Controller's Solar System tab a Neptune group in the
same place, introduced collapsed; both hosts share one session, and
opening, expanding or building either computes nothing. The Neptune card
gives the position, height, distance, apparent diameter across the
equator and from pole to pole, the illuminated fraction and the phase
angle - Neptune is never less than 99.97 % lit, so there are no phase
words - the north pole's position angle and how far that pole is tipped
towards you; Triton and Nereid follow in Jupiter's columns, with their
states - clear of Neptune, in front of it, behind it or in its shadow.
The moons are computed for 2000 to 2100: before 2000 Neptune is shown
alone and the table says why, and a range across 2000 keeps Neptune at
every instant. In English and Norwegian. *Neptune...* has no access
letter: every letter of its name is already taken on the menu, as for
*Mars...*. Neptune is not drawn on the chart yet.

**Neptune, computed offline (#655, ruled on #654).** A seventh pack,
Neptune System, holds two excerpts of NAIF's `nep098_part-1.bsp`:
DE442's Neptune barycentre over 1900-2100 (416,768 bytes), which stands
for the planet - Neptune's centre lies within 74.190 km of it,
re-measured by the builder, which refuses above 80 km - and Triton and
Nereid from NEP098 over 2000-2100 (50,302,976 bytes). Before 2000
Neptune answers and the moons refuse, naming their years. The Neptune
service gives the chart place, the apparent and horizontal place, the
distance, the equatorial and polar diameter at the tilt, the
illuminated fraction and phase angle, the north pole from the IAU model
with its periodic term, the planetocentric tilt, and each moon's
offsets, position angle and state - clear, in front of, behind, or in
Neptune's shadow. Its notice is in About, in both languages. No table
or chart shows Neptune yet; the first numbers are in
`docs/studies/neptune-system/service-accuracy.md`, which the evidence
contract now reproduces, as it now does Uranus's. The Sun and the
Earth stay DE440's, and every released answer, Uranus's included, is
unchanged.

**Neptune, Triton and Nereid: the system contract (#654).** The
authority, interval, frames, observables and words for Neptune and its
moons, ruled N-1 to N-14 - DE442's barycentre for Neptune with a 100 km
distance target, the pole with its periodic term, Triton and Nereid for
2000-2100, the inner moons excluded on measurement, no rings:
`docs/decisions/neptune-system.md`.

**Mars on the page (#639).** A new reader article, in English and
Norwegian (*Mars på siden*): what the atlas draws of Mars as released in
5.5 - where its numbers come from and how closely they match JPL
Horizons, its phase and planetocentric tilt, the switch from the 6-pixel
symbol to the true disc, the closer fields, Phobos and Deimos and the
rule that draws them only where they stand clear, their states and their
years - and what it does not claim. Every figure is a released evidence
page and every number is quoted from the report that measured it.

**Uranus's moons on the chart (#638, part 2, ruled on #637).** Uranus on
the chart now draws Miranda, Ariel, Umbriel, Titania and Oberon from 2000
to 2100 as 3-pixel symbols at their own places, each only where its mark
stands clear of Uranus's and of the moons already drawn - Mars's rule, so
mostly at the minimum and closer fields: at 1° Titania and Oberon often,
at 0.25° most of the system. A moon in Uranus's shadow is a hollow ring; a
moon behind Uranus, in transit, or too close to tell apart is not drawn,
and the page's description says so. The moons are named and not
selectable. Before 2000 Uranus is drawn alone, as the table shows it.

**Uranus on the chart (#638, part 1, ruled on #637).** View > Solar
System gains *Uranus on the chart* after *Saturn on the chart*, and the
Controller's Uranus group its Show on chart and Centre on chart; the
Uranus table's dialog has Centre on chart too. Uranus is drawn as a
6-pixel cartographic symbol on every field - its true disc is never that
large, not even at the closest field - full and round, in the page's ink,
with no pole and no rings (they stay in the table). It is selectable, said
as a symbol, covered by the Sun when behind it, and offers the closer
fields 0.5° and 0.25°. Hidden until you ask; in English and Norwegian. The
moons follow in part 2.

**Uranus on the page, measured (#637).** The cartography study and its
ten rulings in `docs/decisions/uranus-cartography.md`: Uranus always the
6-pixel symbol, its true disc never that large; unphased, round and
uncoloured, its pole not drawn; its rings table-only; the moons drawn
only where they stand clear of Uranus's mark, with no floor; Jupiter's
vocabulary for their states; Uranus selectable and its moons not; the
closer fields; the inherited contracts; and Uranus first, then the moons.

**Uranus handed to cartography (#636).** The settled numerical contract
in one place: `docs/decisions/uranus-handover.md`.

**Uranus and its five moons in the Solar System tables (#635, ruled on
#633).** View > Solar System gains *Uranus...* directly after
*Saturn...*, and the Controller's Solar System tab a Uranus group in the
same place, introduced collapsed; both hosts share one session, and
opening, expanding or building either computes nothing. The Uranus card
gives the position, height, distance, apparent diameter across the
equator and from pole to pole, the illuminated fraction and the phase
angle - Uranus is never less than 99.92 % lit, so there are no phase
words - the north pole's position angle and how far that pole is tipped
towards you; Miranda, Ariel, Umbriel, Titania and Oberon follow in
Jupiter's columns, with their states - clear of Uranus, in front of it,
behind it or in its shadow. The moons are computed for 2000 to 2100:
before 2000 Uranus is shown alone and the table says why, and a range
across 2000 keeps Uranus at every instant. In English and Norwegian.
Uranus is not drawn on the chart yet.

**Uranus, computed offline (#634, ruled on #633).** A sixth pack,
Uranus System, holds two excerpts of NAIF's `ura184_part-3.bsp`:
DE442's Uranus barycentre over 1900-2100 (387,072 bytes), which stands
for the planet - Uranus's centre lies within 45.136 km of it, re-measured
by the builder before it writes - and Miranda, Ariel, Umbriel, Titania
and Oberon from URA182.21 over 2000-2100 (38,055,936 bytes). Before
2000 Uranus answers and the moons refuse, naming their years. The
Uranus service gives the chart place, the apparent and horizontal
place, the distance, the equatorial and polar diameter at the tilt,
the illuminated fraction and phase angle, the north pole from the IAU
model, the planetocentric tilt, and each moon's offsets and state -
clear, in front of, behind, or in Uranus's shadow. Its notice is in
About, in both languages. No table or chart shows Uranus yet; the
first numbers are in `docs/studies/uranus-system/service-accuracy.md`.
The Sun and the Earth stay DE440's, and the released Sun, Moon,
Mercury, Venus, Mars, Jupiter and Saturn answers are unchanged.

**Uranus and its five major moons: the system contract (#633).** The
authority, interval, frames, observables and words for Uranus and
Miranda, Ariel, Umbriel, Titania and Oberon, ruled U-1 to U-13 - DE442's
barycentre for Uranus, the five moons for 2000-2100, no ring rows:
`docs/decisions/uranus-system.md`.

## [5.5.0] - 2026-10-27

**Saturn's rings on the page (#607).** A new reader article, in
English and Norwegian (*Saturns ringer på siden*): what the atlas draws
of Saturn as released in 5.4 - where its numbers come from and how
closely they match JPL Horizons, the planetocentric ring opening and
the face the Sun lights, the unlit face and the edge-on crossings, the
switch from the 6-pixel symbol to the true globe and rings, the near
and far halves of the rings over the years, the seven ruled moons and
their states - and what it does not claim. Every figure is a released
evidence page and every number is quoted from the report that measured
it.

**Phobos and Deimos on the chart (#606, part 2, ruled on #605).** With
*Mars on the chart* on, Mars's two moons are drawn from 2000 to 2049
as 3-pixel symbols at their own places, each only where its mark
stands clear of Mars and of the other moon, on every field: a filled
dot clear of Mars, a dot ringed in the page's ground in front of a
drawn disc at least 12 pixels across, a hollow ring in Mars's shadow.
On the ordinary fields they almost always stand on Mars's mark and are
not drawn; the closer fields show them. A moon behind Mars, or too
close to tell apart at the field, is not drawn, and the page's spoken
description says so. The moons are not selectable. Outside 2000-2049
Mars is drawn alone. The pages are in
`docs/studies/mars-on-the-chart/`.

**Mars on the chart (#606, part 1, ruled on #605).** View > Solar
System gains *Mars on the chart*, directly after *Moon on the chart*,
off until you ask and remembered across sessions, and the Mars group
and dialog gain *Show on chart* and *Centre on chart*. Mars is drawn as
Venus and Mercury are: the larger of its true disc and a 6-pixel
cartographic symbol, phased by the lit side the table states, in the
page's own ink with no colour; at the ordinary fields it is the symbol,
spoken as one, and near a close opposition its true disc from 1°. A
click on it selects Mars's occurrence. Zoom in at 1° now offers 0.5°
and 0.25° where Mars stands on the page. Behind the Sun it is covered
and the page says so; below a drawn horizon it is dimmed. Outside
1900-2100 nothing is drawn. The closer-field explanations name Mars, in
both languages. Phobos and Deimos are not drawn yet (part 2). The
production pages are in `docs/studies/mars-on-the-chart/`. *Mars on
the chart* has no access letter in either language, as *Mars...* has
none.

**Mars on the page, measured (#605).** The cartography study and its
eight rulings in `docs/decisions/mars-cartography.md`: rule M phased,
no colour, the moons only where they stand clear of Mars's mark with
no floor, Jupiter's vocabulary for their states, Mars selectable and
its moons not, the closer fields, the inherited contracts, and the
split into Mars first and the moons second.

**Mars handed to cartography (#604).** The settled numerical contract
in one place: `docs/decisions/mars-handover.md`.

**Mars, Phobos and Deimos in the Solar System tables (#603, ruled on
#601).** View > Solar System gains *Mars...* between *Moon...* and
*Jupiter...*, and the Controller's Solar System tab a Mars group in the
same place, introduced collapsed; both hosts share one session, and
opening, expanding or building either computes nothing. The Mars card
gives the position, height, distance, apparent diameter across the
equator and from pole to pole, the illuminated fraction and phase, the
elongation from the Sun and the lit side, the north pole's position
angle and how far that pole is tipped towards you; Phobos and Deimos
follow in Jupiter's and Saturn's columns, with their states - clear of
Mars, in front of it, behind it or in its shadow. The moons are computed
for 2000 to 2049: at an instant outside those years Mars is shown alone
and the table says why, and a range across them keeps Mars at every
instant and says where the moons are not computed. In English and
Norwegian. Mars is not drawn on the chart yet.

**Mars, computed offline (#602, ruled on #601).** The planets pack
gains a third kernel, DE440's Mars barycentre over 1900-2100 (709,632
bytes): NAIF's MAR099 puts Mars's centre within 0.210 m of it, which
the builder re-measures before it writes. Venus's and Mercury's files
are unchanged. A fifth pack, Mars System, holds Phobos and Deimos from
MAR099 (43,951,104 bytes), from 2000 up to, not including, the first
instant of 2050 (TDB): a reader is told 2000-2049, and the last civil
seconds of 2049 already lie past it. The Mars service gives the chart
place, the apparent and horizontal place, the distance, the equatorial
and polar diameter at the tilt, the phase and lit side, the north
pole from the IAU 2015 model with its periodic terms, the
planetocentric tilt, and each moon's offsets and state - clear, in
front of, behind, or in Mars's shadow. Its notice is in About, in both
languages. No table or chart shows Mars yet; the first numbers are in
`docs/studies/mars-system/`. The released Sun, Moon, Mercury, Venus,
Jupiter and Saturn answers are unchanged.

**Mars, Phobos and Deimos: the system contract (#601).** The
authority, interval, frames, observables and words for Mars and its
two moons, ruled M-1 to M-12 with M-7a: `docs/decisions/mars-system.md`.

**Centre on coordinates (#623, rulings C-1 to C-4).** View ▸ *Centre
on coordinates...* opens a modeless window where you type a J2000
right ascension and declination and centre the chart there, through
the same rule Search uses for typed coordinates; the selection is
cleared, and a small cross marks the requested position until the
next centring, search or selection - never selectable, inspected or
exported. Search's explanation now says its coordinates are J2000 and
promises a mark only for an object it finds.

**Subdue below horizon (#615, rulings of 2026-10-24).** Place and Time
gains *Subdue below horizon*, on by default: the sky below the
observer's mathematical horizon is drawn at reduced contrast - each ink
keeps 40 % of its distance from the ground - whether or not the
horizon line is drawn. A label follows its anchor, a curve changes tone
where it crosses the horizon, emphasis keeps its accent, and the
selection and the reader's working marks stay at full ink; screen and
paper use the same rule. It makes no claim about what can be seen.

**One chart, one time and place (#612, absorbing #569; Sprint 54).**
The chart's time and place are one shared context, installed together
on the event thread and read once per paint and export. Every Solar
System table computes for that context and no other: *Update from
Place and Time* is gone, and when the chart time or place moves on
after a table was computed the rows stay, readable but dimmed, under
*Computed for the previous chart time and place — Compute again*,
until the reader computes; nothing recomputes on its own, not even a
dialog coming to the front. The two views are *At chart time* and
*Over a time range*, and a range always starts at the chart time: a
span from 1 day to 365 days at the chosen step, the chart time its
first row, read again whenever it is computed, so every body's range
shares one start by construction; *From (UTC)* and *To (UTC)* are
gone with their refusals. A selected row offers *Set chart time to
this instant*,
which installs the row's instant through the path Place and Time uses
and redraws every enabled body. Place and Time gains a *Local sidereal
time* field (hh:mm) that resolves to the instant on the chart time's
UTC date, the nearer when the date holds it twice, and reads the
entered minute back; the Inspector gains *Set chart time to its next
meridian transit* for the selected star, deep-sky object or drawn
body, solved on the apparent right ascension of date, iterated to the
second for a moving body and refused past a declared bound, its answer
stating the altitude and naming *below the horizon*. The instant field
is labelled *Chart time (UTC)*, the Solar System tab says *Chart time:
… UTC*, and every explanation that located a table or a body "for the
place and instant set in Place and Time" says "for the chart time and
place"; the dialog, the furniture heading, the menu and the frozen note
keep *Place and Time*. The place still persists and the instant still
starts at the clock's now. Rulings and the inventory behind them are in
`docs/decisions/chart-context.md` and the `chart-instant.md` amendment.

## [5.4.0] - 2026-10-22

**Mercury, never far from the Sun (#580).** A new reader article, in
English and Norwegian (*Merkur, aldri langt fra Solen*): what the atlas
draws of Mercury as released in 5.3 - where its numbers come from and
how closely they match JPL Horizons, the phase words of the Mercury
table, why the chart so often has to draw Mercury as a phased symbol,
what the 0.5° and 0.25° closer fields add, a transit, a conjunction
and a whole apparition held against the table - and what it does not
claim. Every figure is a released evidence page and every number is
quoted from the report that measured it.

**Saturn on the chart (#579, ruled on #578).** A new switch, *Saturn on
the chart* - in View > Solar System after Jupiter's, and in the
Controller's Saturn group with Centre on chart - draws Saturn where it
stands for the place and instant set in Place and Time: its globe and
rings at their true size once the rings are at least 6 pixels across
(at 1° and the closer fields), otherwise a 6-pixel cartographic symbol
that hides nothing and says what it is. The rings' near half is drawn
over the globe and the far half behind it, by the ruled opening; seen
edge-on they are a line; the Cassini Division is a gap only on the arcs
where it is a pixel across; when their unlit face is seen they are dimmed;
below a drawn horizon the figure is dimmed and says so. Saturn joins
Mercury, Venus and Jupiter as a body that offers the 0.5° and 0.25°
closer fields. Exported sheets carry the same figure. Its seven ruled
moons - Mimas, Enceladus, Tethys, Dione, Rhea, Titan and Iapetus - are
drawn with it under the same switch as 3-pixel symbols, each decided on
its own against the drawn figure: behind Saturn omitted; at 1° and the
closer fields every other moon at its own place; above 1° only where its
mark stands clear of the figure and of every higher-priority moon, and in
front only over a globe wide enough to hold it. A moon in front is a dot
ringed in the page's ground over the figure; a moon in or partly in
Saturn's shadow a hollow ring; each is spoken with the table's state. Their
names are attempted one by one and refused where no clean place exists.
The moons consume no click and are never selectable. In both languages.

**Saturn's cartography measured (#578).** Before any Saturn ink, a study
measures Saturn, its rings and the seven ruled moons on the atlas's own
pages: the figure is a symbol on every ordinary field but 1°, where the
rings are 8.5-11.7 px across; the globe separates from the rings only on
the closer fields; the rings are edge-on at 1° in 30 % of the century's
weeks; each moon is decided on its own, with the drawn figure as the
primary's extent. Thirty-six mock-ups over production pages draw the
candidate rules - the true figure with its near half over the globe, the
6 px mark, the edge-on line, the dimmed unlit face, vocabulary A for the
moons - from 36° to 0.25°, and `docs/decisions/saturn-cartography.md`
proposes the eight rulings #578 asks for. Nothing is drawn by the
application yet.

**Saturn handed to cartography (#577).** `docs/decisions/saturn-handover.md`
closes Part I of the road to 5.4.0. It records the settled numerical contract:
- the authority, the pack and its licensing;
- the seven moons, with Hyperion left out;
- the rings' opening and its faces;
- the measured accuracy by era and the named cases, including the crossings
  validated only against Horizons;
- the table's verdict;
- every stopped or incomplete run, and the late native-resize repair of #584;
- the routes and the evidence movement, with no released chart output moved;
- the questions Part II must decide: Saturn's size on the page and its minimum
  mark, the rings and their near half, the inner moons inside the ring
  ellipse, vocabulary, selection, the closer fields and export;
- apart from the Saturn work, the test-only repair chain it needed to
  qualify: four capture sizing tests that left a native resize in flight
  (#588, #590).

**Saturn, its rings and seven moons in the Solar System tables (#576,
ruled on #574).** The Controller's Solar System tab gains a Saturn group
after Jupiter's, and View > Solar System gains *Saturn...* after
*Jupiter...*, both showing one table. For an instant: Saturn's position,
height, distance, apparent size, illuminated fraction and pole; how far
its rings are open to you and to the Sun, which face you see - edge-on
when it is too thin to name, and the unlit face when that is the one
you see - and how large the rings appear; then Mimas, Enceladus, Tethys,
Dione, Rhea, Titan and Iapetus, each with its side, offsets, separation
and whether it is clear of Saturn, in front of it, behind it or in its
shadow. A range groups every instant as Saturn's summary - position,
figure and rings - and its seven moons, up to 142 instants. Opening the
group or the dialog computes nothing. Saturn is not drawn on the chart
yet. In both languages.

**Saturn, computed offline (#575, ruled on #574).** A fourth ephemeris
pack carries two JUranometria-modified excerpts of NASA/JPL's SAT441:
Saturn and its barycentre for 1900 to 2100, and Mimas, Enceladus,
Tethys, Dione, Rhea, Titan and Iapetus for 2000 to 2100, with the IAU
2015 constants and four ring radii quoted from NASA's Planetary Data
System Rings Node. A new Saturn service computes Saturn's place,
distance and size, the rings' true opening to the observer and to the
Sun - and when their unlit face is seen - and each moon's offsets,
separation and state: clear of Saturn, in front of it, behind it or in
its flattened figure's shadow. Its notice is in About, in both
languages. No table or chart draws Saturn yet. The released Sun, Moon,
Mercury, Venus and Jupiter answers are unchanged.

**All star identities where they fit (#558, ruled on #557).** A new
Chart Options switch, under Stars and in the Controller, writes every
name, Bayer letter and Flamsteed number the star catalogue knows for
the stars on the page - of the kinds switched on - wherever one fits.
The usual labels keep their places, and each star they name is written
in full (Mesarthim, not just γ¹); further identities take only free
room and are left out where there is none. Bare Flamsteed numbers still
appear only below 12°. Off by default and remembered. In both languages.

**Emphasis survives zooming and panning (#537).** Raised constellation
figures or boundaries stay raised when you zoom or pan to a
page that draws none of them, can still be ticked or unticked there,
and come back in deep red when they are drawn again. Switching a layer
off still clears its emphasis.

**The chart says when it is drawn for (#259, ruled on #556).** Whenever
the meridian, the horizon, the zenith or a Solar System body is on, the
chart carries a small *Place and Time* box beside the title block: the
place, the frozen instant in UTC to the second, and the local sidereal
time - no civil time and no time zone. Its one control, *Update to
now*, reads the clock once and redraws the chart for that instant;
nothing ticks afterwards. Place and Time's *Now* is renamed *Update to
now*, and the same action is on the chart keyboard (W), the chart's
keyboard focus (Tab, then Enter), assistive technology, and the top of
the Controller's Solar System tab, which now opens with the instant the
chart is frozen at. On an exported sheet the box carries no control and
says the chart is frozen at that instant. Every Solar System table and
dialog opens with a line saying whether its table is for the chart's
place and instant, and when it is not, names both and offers *Update
from Place and Time* - saying so never recomputes the table. The view
report gains a furniture line. In both languages.

## [5.3.0] - 2026-10-17

**The phases of Venus (#545).** A new reader article, in English and
Norwegian (*Venus' faser*): what the atlas draws of Venus, where its
numbers come from and how closely they match JPL Horizons, the phase
words of the Venus table, how to read the phased mark on the chart and
a transit across the Sun, a whole apparition held against the table,
and what the atlas does not claim. Every figure is a released evidence
page and every number is quoted from the report that measured it.

**Closer fields for Mercury, Venus and Jupiter (#544, #481).** Zoom in
now goes past 1° to 0.5° and 0.25° when Mercury, Venus or Jupiter,
shown on the chart, is on the page the step would show - by the
toolbar, the Controller, the View menu, the shortcuts or the wheel. At
0.25° Mercury's phase is plainly visible, and Jupiter is drawn large
enough to show its moons crossing it. The page says it is a closer field; panning keeps
the field, and if the planet leaves the page the chart says why it
offers nothing closer. Zoom out returns to the usual fields, Home is
unchanged, and a closer field is never saved. Most useful on a large
chart monitor. In both languages.

**Place and Time opens again after a refused entry (#551).** Typing an
instant the dialog cannot read - a date with no time - and then closing
the dialog left it impossible to open again for the rest of the
session: the View menu did nothing. It now opens every time. Found at
the #544 checkpoint; the defect was in 5.2.0.

**Closer fields prepared, not yet offered (#543).** The chart can now
stand at 0.5° and 0.25°, below the 1° floor, though no control reaches
them yet: the zoom stops at 1° as before. At those fields the title,
the spoken description, the toolbar, the export and its file name say
0.5 and 0.25 exactly; the grid takes finer steps (15 seconds of time,
2 arcminutes); the catalogue is asked for the closer page itself; and
zooming out walks back to the ladder. Nothing on the ordinary fields
changes.

**Mercury on the chart (#542).** View > Solar System gains *Mercury on the
chart*, between the Sun and Venus. Mercury is drawn as Venus is: a
small phased symbol showing which side is lit, beneath the stars, and
drawn over the Sun's disc during a transit. The page says whether
Mercury is in front of or behind the Sun. The Controller's Mercury
group gains Show on chart, and the Mercury table's Centre on chart
centres Mercury. Off until chosen, and remembered like Venus. In both
languages.

**The Sun's centre dot is a small symbol (#541).** On close pages the
dot at the Sun's centre is now drawn at about 3 pixels instead of a
sixth of the Sun's radius, so a planet crossing near the Sun's centre
stays visible. The ring, its true size and everything else about the
Sun are unchanged.

**Mercury handed to cartography (#531).** Part I of the road to 5.3.0
closes with `docs/decisions/mercury-handover.md`: the settled numerical
contract, the measured accuracy and named cases, the two emphasis
decisions, every stopped run, the routes and evidence movement, and
the questions Part II must decide - Mercury's size on the page, the
phased minimum mark, #481, conjunction painting, selection and Centre
on chart.

**Emphasis in the Controller (#525).** The Controller's Chart tab gains
an Emphasis group: one checkbox for every choice of the toolbar's
Emphasis popup, and Normal, so several structures can be raised or
lowered in one visit. It reads and writes the same chart state as the
popup, which stays for quick single changes; opening or collapsing the
group changes nothing, and emphasis remains off at every start. In
both languages.

**Solar System labels as one emphasis class (#526).** The Emphasis menu
gains one choice, Solar System labels, which writes the label of every
drawn Solar System body - the Sun, the Moon, the planets drawn,
Jupiter's moons - in the atlas's existing deep red. Labels only: marks,
discs, phases and every other ink keep their rules; a refused name
stays refused; a name below the horizon stays quieted. Transient like
the other choices, independent of them, carried onto an exported sheet
under its own token. In both languages.

**Mercury in the Solar System tables (#530).** View > Solar System >
Mercury... and the Controller's Mercury group, between the Sun and
Venus, show where Mercury is for an instant or over a range in the
Sun's, the Moon's and Venus's table family: position, altitude and
azimuth, distance, the solid body's apparent diameter, the illuminated
fraction, the phase in the words Venus uses, the elongation with its
side of the Sun, and the lit side - in English and Norwegian. Opening,
expanding or restoring computes nothing. Nothing of Mercury is drawn on
the chart yet.

**Mercury, computed (#529).** The planets pack is version 2: Mercury's
DE440 excerpt joins Venus's in a file of its own, Venus's file byte for
byte as 5.2.0 shipped it, and the notice names both. `MercuryService`
answers where Mercury is and how it is lit for an observer at an
instant or over a range, under the contract ruled on #528, measured
against every committed Horizons row and Espenak's named events inside
the ruled targets; the first generated Mercury table is a study page.
Nothing in the interface or on the chart shows Mercury yet.

## [5.2.0] - 2026-10-13

**The article "Jupiter's little sky" (#516).** A reader article, in
English and Norwegian, on what the atlas draws of Jupiter and the four
Galilean moons as released in 5.1: where the numbers come from and how
they are held to JPL Horizons, the named evening of 11 December 2026,
how the marks are read - a filled dot clear of Jupiter, a dot ringed
in the page's ground in front of it, a hollow ring in its shadow,
nothing behind it, the 6-pixel symbol against the true disc - and
what the atlas does not claim. Every figure is a released evidence
page copied byte for byte and every cited number is held to the report
it quotes. Listed in the articles index and published with the gallery.

**Altitude ticks on the meridian (#515).** Place and Time's fourth
switch, Altitude ticks, graduates the meridian every 10° of altitude
above the mathematical horizon on both halves, with the figure beside
each tick where the page has room; drawn with the meridian in its own
ink, in the dialog and the companion over one module, off at every
session start like the other lines, exported as drawn, named in the
view report as `altitude-ticks`. Nothing selects a tick, and no word of
the sky's moves for one. In both languages.

**Venus on the chart (#514).** View ▸ Solar System ▸ Venus on the chart,
and the Controller's and the dialog's Show on chart and Centre on chart
for Venus, draw Venus where it stands for the place and instant set in
Place and Time: its solid-body disc phased exactly as the Venus table
states, or - while the true disc is smaller - a 6-pixel cartographic
symbol phased the same way and spoken as a symbol. A transit shows as
Venus's dark disc inside the Sun's ring and the page says so; Venus can
be selected as an occurrence. Hidden until asked, remembered like the
Sun's and the Moon's switches, in both languages.

**The Sun, the Moon and Jupiter can be selected (#513).** A click on
the Sun's or the Moon's disc, or on Jupiter's disc or symbol, now
selects that body as an occurrence - the body at the instant and the
observer set in Place and Time - and the Inspector says so in both
languages, following the page when the instant moves and saying when
the body is no longer present. Nothing hidden behind a disc is offered,
as before; the Galilean moons are not selectable yet. This is the seam
Venus selects through.

**The Controller has two tabs (#507).** JUranometria Controller now
opens on a Chart tab holding Chart controls, Place and Time and Chart
Options as before, and a Solar System tab holding the Sun, Venus, Moon
and Jupiter groups directly, each still collapsing on its own; in
Norwegian the tabs are Kart and Solsystemet. Choosing a tab computes
nothing, the Controller still starts closed, and the tab last chosen
is remembered. The Sun, Venus, Moon and Jupiter dialogs are unchanged.

**Fixed: menu help showed HTML source (#508).** On macOS the help for
View > Solar System > Sun..., Venus..., Moon... and Jupiter..., and for
Help > Copy View Report, appeared as markup (`<html><body …>`) because a
long tooltip was wrapped for Swing while the system draws menu tooltips
as plain text. Menu help is now plain text, in both languages; the
words, the spoken descriptions and every other tooltip are unchanged.

**Venus, computed offline (#499–#501).** A third bundled pack, the
`planets` pack, holds one JUranometria-modified excerpt of NASA/JPL's
DE440 per planet, Venus first, from the released Solar System pack's
own source; a later planet adds its own file and a released one is
never rewritten. Venus's place, distance, solid-body apparent
diameter, elongation and side of the Sun, phase angle, illuminated
fraction, phase word and bright-limb direction are computed the way
the Sun's, the Moon's and Jupiter's are, and held to JPL Horizons and
to Espenak's published conjunctions and elongations at the targets
the numerical contract set (#500). The Sun, the Moon and Jupiter are
unchanged: their packs are byte-identical. The About dialog lists the
new pack's notice.

**The Venus table (#502).** View > Solar System > Venus... and a Venus
group in the Controller, between the Sun and the Moon: Venus at the
instant Place and Time holds or over a range, in English and Norwegian
- its place, height, distance, solid-body apparent diameter (the cloud
deck stated, not drawn), illuminated fraction, phase in the words the
contract ruled (in front of or behind the Sun, near inferior
conjunction, crescent, near half lit, gibbous, near full), elongation
with the side of the Sun, and lit side. One session shared by both
hosts; opening or expanding computes nothing. No chart mark, Show on
chart or Centre on chart yet - no Venus is drawn.

## [5.1.0] - 2026-10-10

**Jupiter.** Sprints 44 and 45 bring Jupiter and its four large
moons, Io, Europa, Ganymede and Callisto, into the atlas. They are
computed offline, explained in tables, found on the chart with one
button, drawn honestly at every scale, exported to paper and shown
in the public gallery (#472–#475, #482–#487).

Until now the Solar System stopped at the Sun and the Moon. This
release adds the first planet the way the atlas adds anything. Its
numbers are measured against JPL's own and kept to the precision
that measurement supports. Its marks are drawn at their true size
where that can be seen, and say they are symbols where it cannot.
Its limits are written down rather than hidden. Nothing else the
atlas draws has changed.

**Computed offline, from JPL's own ephemeris.** A second bundled pack
holds two modified excerpts of NASA/JPL's JUP365 ephemeris. Jupiter
is covered from 1900 to 2100, and the four moons from 2000 to 2100.
The IAU 2015 size and pole of Jupiter are copied verbatim from NAIF's
planetary constants. Jupiter is computed the way the Sun and the
Moon are, for your place and instant: where it is, how high, how
far, how large across the equator and the poles, how much of it is
lit, and where its north pole points. Each moon's place beside
Jupiter is given in the same terms as JPL Horizons' own. Measured
against Horizons on tens of thousands of rows, Jupiter's position
agrees within about a tenth of an arcsecond, and the moons'
positions relative to Jupiter within a thousandth of one. The
pack's notice is in the About window, in English and Norwegian.

**The Jupiter table.** A Jupiter group in the Controller's Solar
System section, and *View → Solar System → Jupiter...*, show one
shared result in English and Norwegian.
- **For an instant:** a Jupiter card, and the four moons in order.
  Each moon shows which side of Jupiter it is on, how far east or
  west and north or south, its distance from Jupiter in arcseconds
  and in Jupiter radii, and whether it is clear of Jupiter, in front
  of it, behind it or in its shadow.
- **Over a range:** each sampled instant is one group, Jupiter's full
  summary and then its four moons, up to 250 instants.
- **What it refuses:** before 2000 Jupiter answers and the moons are
  refused, naming their years. Outside 1900–2100 Jupiter is refused
  too.

**Centre on chart.** A button beside the Sun, the Moon and Jupiter, in
the Controller and in each table, finds the body on the chart. It
computes what is typed, turns the body on the chart if it is off,
centres the chart on it at 1° and brings the chart window forward,
leaving the Controller or table open. A range centres on its first
instant.

**Jupiter on the chart.** *View → Solar System → Jupiter and moons on
the chart*, or the same switch in the Jupiter group, draws Jupiter
where it stands. The switch is off until you choose it, and it is
remembered.
- **At ordinary fields** Jupiter's disc is smaller than the faintest
  star, so it is drawn as a 6-pixel cartographic symbol. The symbol
  sits beneath the stars and never hides one, and the chart says it
  is a symbol, not Jupiter's apparent diameter.
- **From 6 pixels across, at the 1° field,** it is Jupiter's true disc.
  It is opaque, and its outline turns towards the planet's flattened
  figure, with the short axis along the pole.
- **Below a drawn horizon** it is dimmed and says so. Its name takes a
  free place beside it, or is left off.

**The four moons on the chart.** Each moon is drawn as a 3-pixel
symbol at its own computed place. Its true disc is smaller than a
pixel.
- **Clear of Jupiter:** a filled dot.
- **In front of Jupiter:** a dot ringed in the page's colour, over the
  disc.
- **In Jupiter's shadow:** a hollow ring.
- **Behind Jupiter:** not drawn at all.

At 1° every moon not behind Jupiter is drawn, even where moons crowd
together. On the evening of 11 December 2026, three moons cross
Jupiter at once, and all three are shown. At wider fields a moon is
drawn only where its mark can be told apart from the others. Each
moon is decided on its own, so a crowded pair never removes the rest.
Names go around the marks or are left off one at a time, and the
chart speaks each moon with where it stands.

**On paper and in the gallery.** An exported sheet draws Jupiter and
its moons exactly as the screen does, with the same places, states
and names. On an A4 sheet the moons in front of Jupiter can be told
apart only at the 1° field, and that is the scale this release
measured and checked. The public gallery gains a room, *Jupiter and
its moons*, at the gallery's shared moment.

**Honest limits.**
- **Estimated instants.** After mid-2027 the atlas's clock model can
  only estimate the instant, so Jupiter's position is good to about two
  arcseconds. The table marks those instants *est.*, and its states
  are not offered as predicted event times. The chart draws them
  without that mark.
- **No surface or shadows.** There are no cloud belts, no Great Red
  Spot, no rotation and no moon shadows on Jupiter's disc.
- **No events and no closer zoom.** There is no event search, no
  notification and no zoom below 1°.
- **One planet.** Jupiter is the only planet in this release.

**Unchanged.** The Sun and Moon pack is byte for byte as 5.0.0 shipped
it, and every released chart, sheet and gallery image other than the
new room draws exactly as before. Everything still works offline, with no
network request of any kind.

**Under the hood.** The ephemeris reader now selects a segment by the
epoch it covers, as NAIF's own reader does. JUP365 splits each body at
1997, and the reader previously could not read past that point. After
a pull request merges, a check now verifies that the merged tree is
the one CI already tested, instead of rebuilding it (#494).

## [5.0.0] - 2026-10-06

**The Controller.** Sprints 38–42 — the usability programme: the
field kept where you put it (#428), the controls kept at hand in one
window (#433, #434), chart choices kept at hand and never rolled back
(#442, #443), a clean chart with its controls kept (#449, #450), and
the Solar System brought into the Controller (#455, #457, #458).

At 4.0 the chart was right and using it was not easy. Every control
lived in a dialog that was opened, used and closed, or on a toolbar
that occupied the chart; a careless wheel notch threw away a field
chosen on purpose; two windows on two displays did not remember
themselves. This release changes nothing about what the atlas draws
and everything about how it is operated.

**JUranometria Controller.** View → Controls opens a window of its
own, beside the chart, that stays above it and minimises with it. It
holds four sections, each remembering whether it is open: **Chart
controls** (zoom, Lock zoom, the star limit, Home, Inspector,
Accumulate, Emphasis, search and the field-and-magnitude readout),
**Place and Time**, **Solar System** and **Chart Options**. Every
control in it is the same control as in its dialog or on the toolbar:
one state, followed by every host, so nothing a reader sees is ever
stale. The Controller remembers where it was and how large, and
starts closed at every launch — only the chart opens, and the
Controller is one gesture away.

**A clean chart on one display, the controls on another.** View →
Chart Toolbar (⇧⌘T, Ctrl+Shift+T) hides the toolbar and remembers it
hidden; the chart window remembers its bounds and whether it was
maximised, and uses them only on a display that still exists. The
arrangement the programme was for — the chart maximised and clean on
the external monitor, the Controller on the laptop — survives a
restart and the loss of a display.

**Chart choices are immediate.** Every accepted change to the chart
options is the chart at once and is saved at once, whether it comes
from a box in the Controller, a box in the dialog, the chart keyboard
or Restore Defaults, which now asks first. The dialog's OK and Cancel
are gone, because there is no transaction to confirm or roll back; at
4.0 Cancel could undo a change the keyboard had already saved.

**Lock zoom.** On the toolbar and in the Controller: locked, the wheel
and the trackpad cannot change the field, and nothing is banked for
later; the zoom buttons, View's items and their keys, search and
recentring still can. The choice is remembered.

**The Solar System in the Controller.** The Sun and Moon tables, with
every control of their dialogs but Close, as two groups of one
section, each with its own **Show on chart** box; an instant shown as
a card, a range as the complete table scrolling sideways. A query
applied in the Controller is what the dialog shows, and the other way
round; nothing is computed until asked. View groups the four Solar
System entries into **View → Solar System**: Sun on the chart, Moon on
the chart, Sun…, Moon….

**Everything reachable.** Every new control has a label, a hover and
an explanation in English and Norwegian, an accessible name and a
place in the Tab order; Emphasis, which the keyboard could not reach
at 4.0, is reached in both hosts.

**What it keeps.** The Place and Time, Chart Options, Sun and Moon
dialogs remain, behaviour-compatible, until using the Controller says
whether they should go. Every stored chart choice, place, instant and
Sun or Moon switch is read under the key it always had.

**What it does not do.** Native macOS full screen is a Space of its
own that the Controller does not follow; the supported arrangement is
a maximised chart. The chart keyboard (⌘/Ctrl-K) works while the
chart window has focus, not while the Controller has it. The
Controller's groups carry no access letters, since they would collide;
Tab reaches everything. The collapsed Controller keeps a minimum
height. Layout refinements noticed while using it are a later
sprint's.

**macOS downloads remain unsigned and not notarised.** A browser
download is quarantined, and macOS may refuse it as "damaged" — the
archive is not corrupt, and `SHA256SUMS.txt` answers that. Ordinary
Finder installation is **not supported** for this release either;
[#282](https://github.com/Aha43/JUranometria/issues/282) stays open,
and the documented quarantine-removal step is a workaround rather
than the accepted route. Nothing in this release changes how it is
installed.

**Still not printed.** No page has been read on paper, and no globe
at arm's length.
[#293](https://github.com/Aha43/JUranometria/issues/293) is open for
anyone who prints one.

### Added

- **Lock zoom**, a toolbar toggle that stops the wheel and the trackpad
  from changing the field while every deliberate route still can,
  remembered between sessions (#428).
- **View → Controls**, the modeless companion window beside the chart,
  with Place and Time as its first section: one module that notifies,
  two hosts that follow it, refused input explained in both (#433,
  #434).
- **Chart Options in the Controller**, as four groups that remember
  their collapse, with Restore Defaults (#442, #443).
- **Chart controls in the Controller**: zoom, Lock zoom, the star
  limit, Home, Inspector, Accumulate, Emphasis, search and the readout
  (#449, #450).
- **View → Chart Toolbar** (⇧⌘T / Ctrl+Shift+T) to hide and show the
  toolbar, remembered; the chart window's bounds and maximised state
  remembered and validated against the displays that exist (#450).
- **The Solar System section** of the Controller — the Sun and Moon
  tables and their Show on chart boxes, sharing one applied query and
  result per body with the dialogs — and **View → Solar System**,
  grouping Sun on the chart, Moon on the chart, Sun… and Moon… (#457,
  #458).

### Changed

- **Chart Options are shared and immediate.** A change in either host,
  by the chart keyboard or by Restore Defaults is the chart at once and
  saved at once; the dialog's OK and Cancel are gone, its footer is
  Restore Defaults (which asks first) and Close (#443).
- **The companion is titled JUranometria Controller** and **starts
  closed at every launch**; whether it was open is no longer
  remembered (#455).
- **The Solar System entries moved** from View's top level into
  View → Solar System; the preferences behind Sun on the chart and
  Moon on the chart are unchanged (#458).
- **Emphasis is reached by Tab** on the toolbar as well as in the
  Controller (#449, #450).
- Developer-facing: CI chooses a **narrow, interaction or wide** route
  from the compiled dependency graph, so interface work no chart
  producer reaches no longer re-draws every chart picture (#427, #428,
  #432); the interaction route's contract puts back the platform
  records it judged, so a green run leaves the tree as it found it
  (#463).

### Fixed

- A meridian turned on by the chart keyboard while the Place and Time
  dialog was open was turned back off by the next click in the dialog,
  because the dialog never refreshed (#434).
- Cancel in the Chart Options dialog rolled back a change the chart
  keyboard had already saved, and a stale box re-applied options the
  keyboard had changed (#443).
- The toolbar's Emphasis control was skipped by the keyboard's Tab
  order (#449, #450).

## [4.0.0] - 2026-10-01

**The Sun and the Moon.** Sprints 35–37 — the Sun computed and
tabulated (#398–#400), the Moon computed and tabulated (#406–#408,
#410), and both drawn on the chart, on paper and in the gallery
(#414–#416, #418), with two reader articles (#419).

Until 4.0 the atlas drew a fixed sky: stars, deep-sky objects and the
lines that frame them, for any place and instant but with nothing in
it that moved against the stars. This release adds the two bodies that
do, and does it in the order a chart can trust - first as numbers held
to an independent authority, then as tables a reader can check, and
only then drawn, at the size they really are.

**Where the Sun and the Moon are, offline.** The atlas carries a small,
digest-verified excerpt of JPL's DE440 ephemeris for 1900–2100 - the
Sun, the Earth–Moon barycentre, the Earth and the Moon, as a
JUranometria-modified SPICE kernel under NAIF's rules - and the IERS
leap-second record. From them it computes each body's position in the
chart's own frame, its altitude and azimuth for Place and Time's
observer, its distance and apparent diameter, and for the Moon its
illuminated fraction, phase, elongation and the direction of its lit
side. Nothing is fetched. Every quantity was compared row by row with
JPL Horizons - 12 670 rows for the Sun and 52 870 for the Moon, for
five observers from the Arctic to the Chatham Islands - and the
measured limits are stated with their causes rather than rounded away.

**View → Sun… and View → Moon….** Two tables beside Place and Time:
one instant or a range with a step, in English and Norwegian, every
column named, a below-horizon altitude saying so, and a range that
cannot be answered refused with its reason. The Moon's table adds how
much is lit, the phase in words, how far it stands from the Sun and on
which side, and which way its lit side faces.

**The Sun and the Moon on the chart.** View → Sun on the chart and View
→ Moon on the chart, each off until chosen and remembered. Both are
drawn at their true angular size on every page and never enlarged: the
Sun as a ring with its centre dot, the Moon as a disc lit on the side
the table states, its lit area the table's fraction, its dark side
inked. The phase is turned into the page's own north and east at the
Moon, so it faces the right way anywhere on a page. A disc covers what
lies under it, and a click on it never selects a star it hides; the
nearer Moon draws over the Sun. Below a drawn horizon a body is dimmed
and says so. Names sit beside the discs or are left off, and a disc
is never allowed to cover another label - the equinox's, a line's or a
direction letter. An exported sheet carries the bodies the screen
shows.

**The gallery and the articles.** The public gallery gains a room, *The
Sun and the Moon*, at its one moment over Oslo. Two articles explain
the work: *Where the Sun is* and *Which way the light falls*, which
tells what the Moon's phase is, which way it faces on a chart and in
your sky, and what a chart drawn at true scale can and cannot show.

**What it does not do.** No libration, surface or earthshine; no
eclipses drawn as such or the Earth's shadow
([#417](https://github.com/Aha43/JUranometria/issues/417) is an
optional experiment); no rise, set or twilight; no tracks; the bodies
are not selectable in the inspector; no planets. On a wide page a
thin crescent can be narrower than the line that draws the disc's
edge, and is then not resolved - true scale, not an error.

**macOS downloads remain unsigned and not notarised.** A browser
download is quarantined, and macOS may refuse it as "damaged" — the
archive is not corrupt, and `SHA256SUMS.txt` answers that. Ordinary
Finder installation is **not supported** for this release either;
[#282](https://github.com/Aha43/JUranometria/issues/282) stays open, and
the documented quarantine-removal step is a workaround rather than the
accepted route. Nothing in this release changes how it is installed.

**Still not printed.** No page has been read on paper, and no globe at
arm's length.
[#293](https://github.com/Aha43/JUranometria/issues/293) is open for
anyone who prints one.

### Added

- **The Sun, computed.** A bundled, digest-verified excerpt of JPL's
  DE440 ephemeris and the IERS leap-second file, with a removable
  service that computes the Sun's chart position, altitude and azimuth,
  distance and apparent diameter for Place and Time's observer and
  instant - offline, held row by row to JPL Horizons. Help → About lists
  the new notice (#398, #399).
- **View → Sun…**, a table of where the Sun is for the place and instant
  set in Place and Time, at that instant or over a range, in English and
  Norwegian (#400).
- **The Moon, computed**, from the same excerpt regenerated once to carry
  it (14 910 464 bytes): position, altitude and azimuth, distance and
  diameter, phase angle, illuminated fraction, elongation and side, the
  waxing or waning trend, the phase in words and the bright limb's
  direction, held to JPL Horizons, Meeus and named lunar events (#406,
  #407).
- **View → Moon…**, the Moon's table, beside the Sun's (#408).
- **View → Sun on the chart** and **View → Moon on the chart**: both
  bodies drawn at true scale, the Moon phased and oriented, on screen
  and on exported sheets (#414, #415, #416, #418).
- The gallery room *The Sun and the Moon*, a printable two-body sample
  sheet, and the articles *Where the Sun is* and *Which way the light
  falls* (#418, #419).

### Changed

- How many labels a chart sheet places is recorded per machine rather
  than in the portable evidence report, because it depends on the
  fonts. This is developer-facing and changes nothing a reader sees
  (#418).

## [3.0.0] - 2026-09-28

**The chart explains itself.** Sprint 34 — the observer's directions
(#359), coordinates named on wide pages (#360), structures that rise
from the page (#361, #369), and a report of the view (#372).

A chart that is correct is not yet a chart that explains itself. By
2.1.0 the atlas drew an honest sky in two languages, but a reader
still had to bring knowledge the page could have carried: which *east*
the page meant, which declination a line was when it never reached the
edge its figure was allowed on, which of several overlapping lines
they were following, and — when something looked wrong — what exactly
they had been looking at. This release puts each of those on the page
or within reach of it.

**The observer's N, E, S and W on the horizon.** With Place and Time
on and the mathematical horizon drawn, the observer's four cardinal
points are marked on it, lettered in the page's language (N/Ø/S/V in
Norwegian), and placed under the same collision rules as every other
label — tied to the sky, so they travel with the stars when the chart
is dragged. The page itself stays north up with *celestial* east to
the left, and now says so, because those two easts disagree and a
reader holding the chart up to the sky meets the difference. On a
globe the letters sit outward on the limb, in the unused paper, and
the title block leaves South its room. A direction that cannot be
placed honestly is left out rather than moved: six crowded globe pages
omit one mark each by design.

**Coordinates named where their lines meet the frame.** On a wide
chart, a major grid line that never reaches its preferred edge but
cleanly meets another is now labelled once where it does, so a
declination or right ascension line is no longer anonymous for having
left the page by the side. Narrow pages keep the notation they had.
Screen and every export format follow the same rule.

**Structures may rise from the page.** The **Emphasis** control lets
the meridian, the ecliptic, the equatorial grid, the mathematical
horizon, the constellation boundaries and the constellation figures
each rise in their own ink, and any number of them at once; **Normal**
settles the chart back. The six accents are a fixed palette measured
on white paper and black sky, in monochrome and under the common
colour-vision differences, and each raised line keeps its dash pattern,
so the distinction does not rest on colour alone. Emphasis is
transient: it is never saved, and an ordinary export is the canonical
chart, byte for byte. **Include current emphasis** in the export
dialog carries it onto the sheet, and the sheet names what it carries
in its SVG, PDF and PNG metadata alike.

**Help → Copy View Report.** Copies a plain-text description of the
view to the clipboard — centre, field and projection, page size,
ground, languages, star limit and chart options, modules, emphasis,
the stated observing place and instant, and the selections — ending
with a blank `Comment:` section to write beneath after pasting. It
says, before it is chosen, that the observing place and instant go
with it; nothing is sent, saved or remembered.

Major, for what the chart now says rather than for anything it takes
away: new reference ink on the page, a new way of reading its
structures, and a new Help action. Nothing a reader stored is
invalidated, no option changes meaning, and no file format moves;
upgrading from 2.1.0 preserves every preference, page and view.

Some things are known and deliberately left as they are:

- **Several raised structures cannot promise hue alone.** Some pairs
  of accents are close under colour-vision differences, most of all
  with all six raised. Their geometry, dash pattern, position and the
  menu's checked items remain part of how they are told apart.
- **A grid label may change ends.** A small drag can make a parallel
  prefer its other valid frame crossing. The label stays on a real
  crossing, once, never duplicated — but it moves.
  [#373](https://github.com/Aha43/JUranometria/issues/373) tracks it.
- **A selected star's best name is not yet shown** when its label is
  withheld by the page's scale and magnitude limits;
  [#387](https://github.com/Aha43/JUranometria/issues/387).
- A horizontal (altitude–azimuth) grid is not part of this release;
  [#370](https://github.com/Aha43/JUranometria/issues/370). Finding a
  constellation by name is still
  [#356](https://github.com/Aha43/JUranometria/issues/356).

**macOS downloads remain unsigned and not notarised.** A browser
download is quarantined, and macOS may refuse it as "damaged" — the
archive is not corrupt, and `SHA256SUMS.txt` answers that. Ordinary
Finder installation is **not supported** for this release either;
[#282](https://github.com/Aha43/JUranometria/issues/282) stays open, and
the documented quarantine-removal step is a workaround rather than the
accepted route. Nothing in this release changes how it is installed.

**Still not printed.** No page has been read on paper, and no globe at
arm's length.
[#293](https://github.com/Aha43/JUranometria/issues/293) is open for
anyone who prints one.

### Added

- The observer's cardinal points (N, E, S, W; N, Ø, S, V in Norwegian)
  on the mathematical horizon, drawn on screen, in every export format
  and in what a screen reader is told about the page (#359, #371).
- Wide-chart coordinate labels where a major grid line meets the frame
  away from its preferred edge (#360).
- **Emphasis**, with independent choices for the meridian, ecliptic,
  equatorial grid, mathematical horizon, constellation boundaries and
  constellation figures, and **Normal** to clear them (#361, #369).
- **Include current emphasis** when exporting, recorded by name in the
  exported SVG, PDF and PNG (#361, #369).
- **Help → Copy View Report** (#372).

### Fixed

- Dragging the chart could slide the far, invisible half of the
  horizon, meridian and ecliptic across the near sky on a globe, and a
  drag through the page centre near the pole could stop the chart with
  an internal error. Reference lines now draw only their visible half,
  and the near-degenerate case is handled rather than refused (#368).
- On a real globe page every cardinal letter could be crowded out by
  the page's own labels and furniture, so none was drawn; and North at
  latitude 0 could be judged a hair behind the limb (#371).

### Changed

- The page states its orientation as north up, *celestial* east left
  (#359).
- On a globe, the title block's fact lines wrap to leave the limb's
  lowest point clear (#371).
- The Chart Options descriptions on the Deep sky and Chart tabs break
  at different words on macOS 27; the text is unchanged (#375).
- The widget photographs in the evidence were re-recorded for macOS
  27.0 and Java 21.0.12.1, and the machinery that takes them now
  refuses a picture of a window size nobody established instead of
  taking it (#374, #376, #378, #380, #384, #390, #393). This is
  developer-facing and changes nothing a reader sees.

## [2.1.0] - 2026-09-20

**The atlas speaks Norwegian.** Sprints 32–33 — the language gate,
the foundation (#348), the constellation names (#349) and the
application's own words (#350).

A reader can now choose **Norsk bokmål** — and choose it twice, because
the atlas asks two separate questions. One setting decides the words
the application says: its menus, dialogs, controls and the sentences
it speaks to a screen reader. The other decides what the *sky* is
called on the chart, where the choice is Latin or Norwegian Bokmål.
They are independent because they answer to different things: a reader
may want the application in their own language while keeping the Latin
names an atlas is usually read in, or the reverse. A third option,
**Follow interface**, ties the chart to the application for anyone who
wants one decision instead of two, and says which language that
currently means.

The Norwegian names are a reviewed set carried with its own notice,
licence and provenance, and they change what a constellation is
*called* without touching what it *is*. IAU abbreviations, canonical
identity, designations such as M 31 and TYC 2801-2090-1, notation like
ICRS J2000 and V, and the format and paper identities SVG, PDF, A4 and
US Letter are the same in every language, because they are notation
rather than words. A reader switching languages sees the same sky with
different labels on it. Search behaviour is unchanged; exports retain
the same canonical identities while their chart labels and descriptive
metadata follow the chosen languages.

The ordinary visible and spoken prose the application presents is
Norwegian too: the menu bar, Settings, Chart Options, the Chart
Keyboard, the toolbar and its search field, the Inspector, On This
Page, Place and Time, About with its licence notices, exporting a
sheet, and the reporter that explains a failed start — which is
translated whenever the resources it needs can be read, and keeps one
embedded English sentence for the case where they cannot, since that
is the half which has to survive the language machinery being the
thing that failed. So does the page itself — the title block above the
chart, the magnitude key, what a screen reader is told about the page,
and the metadata written inside every exported SVG, PDF and PNG, so a
chart drawn in one language cannot describe itself in another.

Two things surprised us and are worth stating plainly. The buttons a
reader presses to answer a dialog — **Yes**, **No**, **Cancel**, and
every label in the file chooser — were never the atlas's to begin with:
they came from the toolkit, which resolves them against the operating
system rather than the language a reader chose. The JDK ships no
Norwegian for those at all, so a Norwegian reader answered a Norwegian
question with **Yes** on every machine, and a reader on a German
desktop met German under Norwegian sentences. The atlas now supplies
its own forty-one of them, in both languages — an English interface on
a German desktop had the same fault in the other direction.

**The interface language applies fully at the next start.** Some
windows take it immediately, because a dialog chooses its words when it
opens; the menu bar, the toolbar and the drawn page keep the language
they were built in until the application is restarted. The Settings
explanation says so before the choice is made, and a notice says so
after it: *"Programmet må startes på nytt — Språket i programmet er
lagret. Start JUranometria på nytt for å ta det i bruk i hele
programmet."* The chart language needs no restart and applies at once.

**Nothing a reader stored is invalidated.** Upgrading from 2.0.0
preserves every preference, page and view. A 2.0.0 installation has no
interface-language setting at all, because the setting did not exist;
that reader starts in English, silently, with no notice and nothing to
answer, and their chart language and page state untouched.

Some things are deliberately not translated, and the descriptor beside
the Norwegian text says why. Canonical notation and identity stay as
they are, above. On macOS the first items of the application menu —
About, Services, Hide, Quit — are drawn by the operating system in the
desktop's own language, and the atlas does not own them. The startup
reporter's embedded English headline, described above, is the third.

Four parts of the reader's experience are **not** in this release and
are tracked separately: the keyboard access letters and the toolkit's
mnemonics; how the Chart Keyboard separates its standing help from its
changing status for a screen reader; what Place and Time says when a
reader types a latitude it cannot use; and finding a constellation by
name — by its Latin name, its Norwegian name or its abbreviation —
which does not exist yet and is
[#356](https://github.com/Aha43/JUranometria/issues/356).

**macOS downloads remain unsigned and not notarised.** A browser
download is quarantined, and macOS may refuse it as "damaged" — the
archive is not corrupt, and `SHA256SUMS.txt` answers that. Ordinary
Finder installation is **not supported** for this release either;
[#282](https://github.com/Aha43/JUranometria/issues/282) stays open, and
the documented quarantine-removal step is a workaround rather than the
accepted route. Nothing in this release changes how it is installed.

**Still not printed.** No page has been read on paper, and no globe at
arm's length.
[#293](https://github.com/Aha43/JUranometria/issues/293) is open for
anyone who prints one.

### Added

- Norwegian Bokmål constellation names on the chart, from a reviewed
  set bundled with its notice, licence and provenance, offered beside
  Latin. They reach the constellation labels a reader sees on screen
  and in every exported chart; identity, order, marks and geometry are
  unchanged, so the same page is drawn with different names written on
  it.
- A chart-language setting independent of the application's language,
  with **Follow interface** for a reader who wants one decision, and a
  note saying which language that currently means.
- Norsk bokmål for the ordinary visible and spoken prose the
  application presents, including the page's title block, magnitude
  key, spoken description and the metadata inside exported files.
- The words the toolkit puts around the atlas's dialogs — the answer
  buttons and the whole file chooser — supplied by the application in
  both languages rather than by the operating system.
- An explicit restart boundary for the interface language: stated in
  Settings before the choice, and confirmed by a notice afterwards.
- Languages arrive by being installed: the application discovers what
  it offers from the descriptors it ships, rather than from a list
  written in code, and a language with no translation for a phrase
  falls back to English visibly rather than showing a resource key.

### Fixed

- Two of the 88 canonical Latin constellation names were wrong, and had
  been: **Serpens** was recorded as "Serpens Caput", the name of half of
  itself, and **Corona Australis** as "Corona Austrina" with the
  malformed genitive "Coronae Austrini". Found by comparing all 88
  against the IAU's own list, and corrected where they enter the atlas
  rather than where they are read.
- Chart Options could settle at either of two widths from identical
  inputs — a wrapped explanation asked how wide it should be and was
  answered with how wide it had been. The dialog now states the line
  width its prose is broken to, so it has one answer.

### Changed

- The evidence that shows these surfaces is held by a gate of its own:
  twelve photographers share one capture rule, and every companion and
  image is regenerated and compared rather than trusted. This is
  developer-facing and changes nothing a reader sees, but it is why the
  Norwegian screens in this release can be shown to have been checked.


## [2.0.0] - 2026-09-14

**The sky as a sphere.** Sprint 32 — Hold the celestial sphere.

The atlas could draw the sky on flat paper at any field a reader
asked for, and at the widest fields that flatness showed: a
constellation near the edge was stretched into a shape the sky does
not have. This release gives the atlas a second way of showing the
sky, and it is the one a reader already owns a model of — a globe,
seen from outside, with a limb you can see the sky curve away
behind.

Every part of the page follows the sphere. Deep-sky objects are
foreshortened by the same transform that places them, so a galaxy
near the limb is squashed the way the projection squashes everything
else; labels are placed against the circular page rather than a
rectangle, so no name is written off the disc; the grid, the
ecliptic, the meridian and the mathematical horizon stay continuous
as the globe turns, and an edge-on great circle becomes a diameter
rather than vanishing. A subdued limb circle at a quarter of the
grid's strength closes the disc, because a page whose edge is only
implied by where ink stops is a page a reader has to infer.

Major, for the sky it shows rather than for anything it takes away:
the atlas gains a projection, a page kind, and a rung of field width
it did not have. Nothing a reader stored is invalidated, no option
changes meaning, and no file format moves.

Four existing pages do draw one label in a different place, and that
is deliberate. The globe work left ordinary pages untouched — every
rule it added is reached only by a page whose sky has an edge — but
the label-stability fix below moves eight renders across four pages:
M32 at six, three and one degrees on the Andromeda page, and
TYC 4771-1188-1 at six degrees on another, with cost splits of
2.9e-11 and 7.3e-12 square pixels. Each was a tie the old code
resolved by rounding, so those positions were chosen by arithmetic
noise rather than by the placement rule, and they are not worth
preserving for byte identity.

Two defects found by owner testing are fixed here, both reproduced
before they were touched. A label could oscillate between candidate
positions while the chart was dragged — M32's designation hopped 163
times in 201 steps, up to 64 px, because eight equally buried
candidates differed by five hundredths of a billionth of a square
pixel and a strict comparison let whichever rounded down take the
label. And the page a reader opened exempted its own galaxy from the
deep-sky switches they had saved, so M31 was drawn to a reader who
had switched galaxies off and disappeared on the first drag, which
read as settings being applied late.

**macOS downloads are unsigned and not notarised.** A browser
download is quarantined, and macOS may refuse it as "damaged" — the
archive is not corrupt, and `SHA256SUMS.txt` answers that. Ordinary
Finder installation is **not supported** for this release;
[#282](https://github.com/Aha43/JUranometria/issues/282) stays open
until the application is signed, notarised and stapled, and the
documented quarantine-removal step is a temporary workaround rather
than the accepted route.

**Still not printed.** No page has been read on paper, and no globe
has been read at arm's length.
[#293](https://github.com/Aha43/JUranometria/issues/293) is open for
anyone who prints one and can say what they find.

### Added

- The celestial globe: an orthographic projection showing the sky as
  a sphere seen from outside, with a subdued limb circle at a quarter
  of the grid's edge strength drawn after all sky-derived ink, and a
  field-width rung that reaches it.
- Extended objects are foreshortened by the projection that places
  them, so what is drawn, what can be clicked, what blocks a label
  and what enters the page inventory are all the same answer.
- Label placement takes the page's own region, so a circular page
  refuses a name that would leave the disc instead of writing it off
  the edge.
- The Place and Time, ecliptic and meridian modules draw on a globe
  under the same rules as on flat paper, with great circles continuous
  through every orientation and an edge-on circle drawn as a diameter.

### Fixed

- A label no longer oscillates between candidate positions as the
  chart is dragged. Costs that differ only by floating-point noise no
  longer displace an incumbent candidate, and a genuinely cheaper
  candidate still wins however small the improvement. The same settled
  page places its text identically however the reader reached it, so a
  printed or exported sheet never depends on navigation history
  ([#340](https://github.com/Aha43/JUranometria/issues/340)).
- The page a reader opens no longer exempts its own galaxy from the
  deep-sky switches they saved. A page's subject and the target a
  reader searched for are now separate: the opening page keeps its
  title and claims no target, while an explicitly searched object is
  still drawn whatever was hidden earlier
  ([#341](https://github.com/Aha43/JUranometria/issues/341)).

### Changed

- The macOS notes in the release, the application-image README and the
  portable README now describe the dialog readers actually meet and
  say the ordinary Finder route is unsupported, instead of offering a
  Privacy & Security approval that macOS does not present for a
  quarantined unsigned application
  ([#282](https://github.com/Aha43/JUranometria/issues/282)).

## [1.12.0] - 2026-09-10

Sprint 31 — Give every label a place. The atlas drew its text in
three passes that avoided different things, and it showed: a star's
name could be written across another star's mark, a constellation's
name could be crossed by half a dozen star labels, and a label whose
one position was taken was simply not drawn. A reader who reported
`Nunki` sitting on top of `Namalsadirah` had found all three at once.

Every piece of text on a page is now placed by one decision, in a
stated order, avoiding every mark, every symbol, the furniture and
each other. Nothing is cut short by the paper's edge, because a word
cut short is very often another word — `SAGITTARIUS` cut reads
`SAGITTA`.

The sprint also gave the chart a keyboard and the controls a voice:
twenty layers answer to one prefix and a letter, and every control a
reader can operate either explains itself or is recorded as needing
no explanation.

Minor, because nothing a reader could do before has been taken away.
What moved is where text sits: a star's name across an unrelated mark
fell from 252 to 32 over the study's 23 pages, and the atlas draws
115 more pieces of text than it did, because a name whose usual place
is taken now moves instead of vanishing.

**Still not printed.** No page has been read on paper.
[#293](https://github.com/Aha43/JUranometria/issues/293) is open for
anyone who prints one and can say what they find.

### Changed

- **Every label on a page is placed by one decision** (issue #314).
  Star names, deep-sky labels and constellation names used to be
  placed by three passes that avoided different things: a star's name
  could be written across another star's mark, a constellation's name
  could be written through by half a dozen star names, and a label
  whose one box was taken was simply not drawn. They now share the
  gate's decision (`docs/decisions/label-placement.md`) - eight
  positions around what a label names, in a stated order, avoiding
  every mark, every symbol, the furniture and each other, with a
  constellation name kept inside its own figure's region.

  Over the study's 23 pages: a star's name across an unrelated mark
  fell from 252 to 32 and a constellation name crossed by a star
  label from 56 to 9; the atlas draws 115 more pieces of text than it
  did, because a name whose usual place is taken now moves instead of
  vanishing. The named regression is repaired: Nunki's name no longer
  shares a pixel with Namalsadirah's disc, and Namalsadirah has its
  own Bayer letter back.

- **No label is cut short by the page edge** (issue #314). A label
  that cannot be drawn whole is drawn somewhere else, and one with
  nowhere else is not drawn at all - because a word cut short is very
  often another word: `SAGITTARIUS` cut reads `SAGITTA`, `NGC 2024`
  cut reads `NGC 202`. On the released pages this costs 29 labels, 26
  of which were being drawn entirely outside the paper, and 3 of
  which were cut by the edge; no label that was wholly on the page is
  lost. `docs/studies/wider-field/released-text.txt` lists every
  label on every released page and what moved.

### Added

- **Every control explains itself** (issue #311). The atlas had ten
  tooltips, and five whole surfaces - Place and Time, Export Chart
  Sheet, Settings, About, and the entire menu bar - had none at all.
  Now every one of the **79** controls a reader can operate carries a
  decision: a tooltip, a tooltip that follows the state, or a
  recorded reason for needing none because the words on it are the
  whole meaning. A control that nobody has decided about fails the
  build.

  Two audiences, one meaning, and neither copied into the other: a
  tooltip is read beside a control you can see, an accessible
  description is heard by somebody who cannot see it, and the seam
  refuses a description that is the tooltip word for word. Four
  controls were doing exactly that, one of them invisibly - the tab
  strip's own button had a tooltip from the look and feel and no
  description at all, and Swing was reading the tooltip back to the
  one reader who could not see it.

  A control that has gone grey now says **why**, not just what it
  would do. Fields say what they take, with an example. Keys a
  tooltip names come from the registry that binds them, so no tooltip
  can promise a stroke the atlas does not answer - and a Chart
  Options checkbox now quotes the same chart-keyboard sequence the
  palette does. Long tooltips are laid out in a stated width, so they
  grow downwards rather than off the side of the screen at enlarged
  text. Audited in
  `docs/studies/control-explanations/measurements.md`, decided in
  `docs/decisions/control-explanations.md`. The chart itself gains no
  hover behaviour: pointing at it is still answered by the Inspector.

- **A keyboard route to what the chart shows** (issue #312). Twenty
  switches that until now could only be reached through a dialog or a
  menu answer to **⌘K** (Ctrl-K where that is the platform's menu
  key), which opens the chart's own keyboard: a panel naming every
  switch, its letter and whether it is on, so the letter is read off
  the screen rather than remembered. It stays open while a reader
  throws two or three switches together - the same key closes it -
  and says what each press promised - `Galaxies on — saved.` for a
  layer that will be there tomorrow, `Your meridian on — for this
  session.` for one that will not, `Constellation names unavailable
  — enable constellation figures first.` for one whose master is
  off. The zenith is refused
  and says why on its own line: it is not an independent switch, and
  is turned on with the observer's other lines in Place and Time. The
  prefix will not open over a half-typed star name - the search field
  keeps all 49 of its own editing strokes - and the letters, the
  keystroke and its reader-facing spelling live in one registry, so
  no surface spells a key twice. Measured in
  `docs/studies/toggle-shortcuts/measurements.md`, decided in
  `docs/decisions/chart-toggle-shortcuts.md`. Held by pressing the
  keys: every switch through both the reader's own control and the
  palette letter, in both directions, and the letters pressed at the
  application's own chart, which repaints without reassembling the
  page to draw them.

- **A deterministic label-placement seam** (issue #313). One boundary
  decides where a page's text may go and why a candidate was refused,
  and it never measures a string: rendering decides what the text and
  figure geometry is, the seam decides where supplied geometry may go.
  Nothing a reader can see has changed - no family has been migrated
  to it, which is #314's - but the atlas now publishes what a
  placement policy has to ask: each deep-sky symbol's **ink** rather
  than the silhouette a reader aims at, each constellation figure's
  drawn ink and the point its name is anchored on, the graticule's
  notation with its boxes, the reference layer's names, and what the
  title block covers as distinct from what it is laid out in.

- **Nothing a reader can see: the atlas's evidence is classified**
  (issue #315). `make evidence-contracts` ran for the first time on a
  machine that was not the one that wrote it and reported 189
  breaches — every one of them a font, a desktop's own spelling of a
  modifier, or floating-point rounding, and none of them stale
  evidence. Evidence is now classified rather than normalised:
  deterministic reports are held to their bytes everywhere, platform
  records to reproducing within their own machine, renderings to
  being drawn twice on the runner, and promoted images to the account
  they carry of themselves. Two commands are named apart —
  `make evidence-contracts-ci`, which CI runs and which may not
  compare a rendering with another machine's pixels, and
  `make evidence-contracts`, which may. Decided in
  `docs/decisions/test-evidence.md`.

- **A study of how labels share a page** (issue #310, the Sprint 31
  gate): what the atlas does with text today, inventoried by
  measurement rather than by reading the code, and the candidate
  placement policies for #313 to build against. 23 pages, both
  grounds, the screen and both paper extents, a searched target and a
  working selection. Every collision it reports names both pieces of
  ink and is measured by painting the page with each of them withheld,
  because a rectangle overlap is not a collision a reader can see and
  ink at a place is not that thing's ink. `make label-study`, and the
  decision it settles is in `docs/decisions/label-placement.md`.
  Nothing a reader can see has changed: production placement is
  #313's and #314's.

## [1.11.0] - 2026-09-08

Sprint 30 — See the shape of the sky. The atlas could show a
telescope field and it could show a printable page, and both are the
same kind of chart: a tangent plane, centred where the reader is
looking, true near the middle and degrading outwards. It had no way
to answer *where is this in the sky?* — the question a reader asks
before the telescope, standing outside and looking up. This release
gives it one.

Zooming out past the 42° sheet page now continues onto three wider
rungs — 60°, 90° and 120° — drawn by a stereographic projection
chosen against measured alternatives rather than by taste, and every
page now says in its title block which projection drew it.

Minor, because nothing a reader could do before has been taken away.
Every page from 1° to 42° draws exactly the same geometry as in
1.10.0 — held by the released pages' mark and ink digests — and gains
one phrase in its title block: the name of the projection.

**Still not printed.** No overview page has been looked at on paper.
Everything about how a 120° page reads is measured in pixels against
a control, which is not the same thing.
[#293](https://github.com/Aha43/JUranometria/issues/293) is open for
anyone who prints one and can say what they find.

### Added

- **A study of what lies beyond 42°** (issue #296, the Sprint 30 gate):
  49 candidate pages of the real sky under the gnomonic, stereographic
  and orthographic projections, with what each costs in shape, scale,
  domain, curve form and page density. `make overview-study`.

### Changed

- Nothing a reader can see. The gate changed no production behaviour:
  it decided that the first overview projection is stereographic, at
  60°, 90° and 120° as three more rungs on the existing field ladder,
  and recorded the rule that a module says what belongs on the sky
  while a projection says how the sky becomes a page
  (`docs/decisions/overview-projection.md`, `docs/architecture.md`).

- **A page says which projection drew it** (issue #300), on every
  page: in the title block, in the chart's accessible description,
  and in the exported sheet's metadata. The metadata had claimed
  "gnomonic" on every sheet the atlas ever wrote — true of every page
  it could draw until the overview arrived, and a false claim from
  the moment it did. A PNG could not say what it was at all, carrying
  only its resolution; it now carries the sheet's own account of
  itself. Every page from 1° to 42° draws the same geometry as
  before; its title block gains the projection's name.

- **A constellation keeps its own stars** (issue #307). The
  overview's brighter default magnitude limits were removing stars
  that constellation figures are drawn to: the lines stayed and the
  familiar shape lost a node — 74 of 189 figure endpoints on a 120°
  page, counted on the painted page and not on the renderer's list of
  marks. A star a visible figure is drawn to is now kept however
  faint, at the size its own brightness asks for, without a label it
  had not earned and without any other faint star coming with it; it
  goes away again with the figures. Found by looking at a finished
  page.

- **The sky has a wide view** (issue #299). Zooming out past the
  42° sheet page now continues onto three more rungs — 60°, 90° and
  120° — drawn by the overview's own projection, where shape survives
  and a constellation is still the shape a reader knows. It is not a
  mode and there is no projection menu: which projection draws a page
  is a property of its field, so zoom, pan, pointer zoom, recentre
  and every module carry across unchanged. A wide page arrives at a
  brighter star limit than the atlas's own, because a 120° page with
  every star to V 8.0 is half ink; the magnitude control still wins,
  and Home restores everything. The detailed atlas from 1° to 42° is
  untouched, byte for byte.

- **Reference circles are carried as curves** (issue #298). The atlas
  drew a great circle as a straight line between two page edges,
  which is true of a tangent plane and of no other projection. The
  seam now asks the projection what the circle is, asks the page what
  shape that is there, and draws it — a line, or an exact circular or
  elliptical arc, in as many runs as the page cuts it into, and
  clipped to where there is sky rather than only to where there is
  paper. Screen, SVG, PDF and PNG carry the same curve, because they
  all replay one recording of one render. Still nothing a reader can
  see: at every field the atlas offers, the two answers differ by
  less than a tenth of a pixel.

- **Projection is a core strategy now** (issue #297), with the atlas's
  gnomonic projection and the overview's stereographic one as two real
  implementations behind one boundary. Still nothing a reader can see:
  every released page from 1° to 42° renders byte for byte as before,
  and no reader can choose the overview yet. What changed is that
  nothing outside `juranometria.project` names a projection any more —
  a chart asks its own for an answer.

## [1.10.0] - 2026-09-07

Sprint 29 — Take the chart to the observing table. The sprint the
atlas learned to make something a reader can carry outside, cut as a
minor release.

It exists because a club member printed his own star charts for an
evening at Fanafjellet, having written the code himself in Python
because the atlas could not give him one. He asked for an SVG export
and for a field a little wider than 36°. Both are here.

### Added

- **File, Export Chart Sheet.** One item, one dialog, three formats:
  SVG to edit, PDF to print, PNG to send. The dialog asks only what
  the gate found worth asking - format, paper, resolution, and one
  switch for the working selection's transient marks - because the
  chart already decides everything else and a sheet is the chart.
  Defaults produce a useful observing-club sheet from a reader who
  knows nothing about pixels, dots per inch or projections.
- **PDF**, genuine vector at the paper's own size, with the labels as
  glyph outlines: the base-14 fonts every reader has cannot spell the
  chart's own notation, and embedding a font was out of scope for
  this sprint.
- **PNG**, the whole sheet at a stated resolution, with a `pHYs`
  chunk so a printer sizes it rather than fitting it to whatever page
  it has. It replays the sheet's own recorded ink rather than
  rendering the chart a second time, so a point on it is a point.
- **A chart sheet, and SVG that writes it.** `juranometria.sheet` is the
  boundary where a chart becomes paper: it plays the production render
  into a recording `Graphics2D` and hands what the renderer did to a
  writer. Not a screenshot - it reads no pixels - and not a second
  description of a chart assembled from parallel rules, which is the
  fork the sprint's gate forbade.
- **A4 and US Letter**, landscape, half-inch margins, in millimetres:
  chart rectangles of 271.6 x 184.6 mm and 254.0 x 190.5 mm. Both
  papers, because guessing one from a locale would be guessing.
- **SVG, self-contained.** No stylesheet, script, font, image or network
  reference of any kind; text stays text in a generic family so a label
  can be retyped in Inkscape; the sheet and the chart are named groups
  and each run of ink or labels carries its own class, so the two can
  be selected apart without any of it being reordered. The sheet states
  its own centre, field, frame, magnitude limit, paper and version - and
  nothing about the machine that made it. An outline variant is offered
  for a machine whose fonts are unknown.
- Module ink travels to paper when the chart is carrying it, and the
  sheet never goes looking for a module it was not handed.
- [Taking the chart away with you](docs/exporting.md) - what the
  three formats are for, what the paper is, and why the PDF's labels
  cannot be edited.

- **A 42-degree field step**, the widest page the atlas offers. It
  is reached the way every other step is - Zoom out, the View menu,
  the keyboard - and it is the end of the sequence. The number comes
  from the printable-chart gate, which measured five candidate fields
  and chose on a stated budget: corner anisotropy no worse than 12%,
  half again the 8.1% the atlas already accepted at 36 degrees. That
  admits 40 and 42 and excludes 45 and 48. See
  [the printable-chart decision](docs/decisions/printable-chart.md).
- `docs/studies/wider-field/released-pages.txt` - every page the
  released atlas could draw, digested three ways: the marks it
  decided on, every shape it drew (the grid, the boundaries, the
  figures, the ground), and the rasterised page. The first two are
  arithmetic and hold anywhere; the third carries the labels too,
  which font metrics both place and select, so it depends on the
  machine and is an oracle only on the exact platform named in the
  file. The promise that the 1-36 degree atlas is untouched is
  therefore a standing contract rather than a claim. Regenerated by
  `make wider-field-study`.

### Fixed

- **Constellation names no longer read through the title box.** The
  recorder kept shapes and text in two lists and every writer emitted
  all of one and then all of the other, which is not the order the
  chart draws in: it draws a name, fills the title panel over it, and
  writes the title on top. Replaying shapes-then-text lifted the name
  back above the panel, and "CANIS MAJOR" read straight through the
  title box of every exported Orion sheet, in all three formats.
  There is one sequence now and the writers walk it in order. Found
  by opening an exported sheet and looking at it - the SVG directly,
  and the PDF through an independent renderer - which is what no
  automated check in this repository had done.

### Changed

- The recorder now carries a stroke whole - cap, join, miter and dash
  phase, not only width and dash - and every writer says as much of
  it as its format can. The SVG had been writing one blanket line cap
  for the whole sheet, which was not the cap half its ink was drawn
  with.

### Removed

- **Exporting into a folder that cannot be written to.** A sheet is
  written beside its destination and moved onto it in one step, so
  that a failure or a crash can never leave half a chart wearing a
  whole chart's name. A folder that cannot hold that working file
  cannot hold a safe export, so the atlas says so and writes
  nothing, rather than writing the destination directly and hoping.
  Replacing a file in a read-only folder used to work; what it
  worked at was a risk nobody had asked for.
- The gate's SVG, PDF and PNG prototypes, and the sheets they made.
  Production has writers of its own now, so the prototypes would have
  been a second set of the same thing - the fork the gate forbade.
  What they proved is proved against the sheets a reader actually
  gets, in `docs/studies/chart-sheet`.

### Not yet verified on paper

- **The PDF has not been printed and measured**, and nothing here
  claims otherwise. The sheets have automated evidence for their
  geometry, their physical dimensions, their metadata, their
  clipping, the order they are painted in, and for being readable by
  parsers and decoders that did not write them — but no sheet from
  this sprint has been on paper, held against a ruler, or read by
  torchlight at an observing table.

  **If you print one, please tell us what you find** on
  [issue #293](https://github.com/Aha43/JUranometria/issues/293).
  What is useful:

  - your printer model;
  - that you used **A4** at **Actual size / 100%**;
  - that **Fit to page**, **Shrink oversized pages**, **borderless**
    and any **scale to fit** were switched off;
  - the measured margin from paper edge to chart frame, and the
    chart frame itself;
  - whether the faintest star reads as a **mark rather than a
    speck**;
  - whether the smallest label reads as a **word rather than a
    smudge**, under a torch at arm's length.

  The expected figures in `docs/studies/chart-sheet/measurements.md`
  are provisional targets taken from the sheet's own ink. Paper
  evidence outranks them: if a printed sheet disagrees, the sheet is
  what changes.

### Unchanged

- **The projection.** The chart is gnomonic at 42 degrees exactly as
  it is at 36, because that is what lets the meridian, the horizon
  and the ecliptic be clipped to the paper analytically rather than
  sampled. The gate measured the stereographic alternative and
  rejected it.
- **Every page at 36 degrees and below**: eighty of them across ten
  field steps, four centres and both chart grounds - identical in
  what they draw, where, and in what ink, and identical to the pixel
  on the platform the rows were recorded on.

## [1.9.0] - 2026-09-06

Sprint 28 — Put the ecliptic on the fixed sky. The sprint the atlas
gained its third removable module, and its first line that belongs
to nobody, cut as a minor release. The **meridian** belongs to a
place and a moment; the **ecliptic** belongs to the frame itself.

A reader who wants it turns on **Ecliptic** in the View menu and
gets one permanent circle — the mean ecliptic of J2000 — with the
**March equinox**, **June solstice**, **September equinox** and
**December solstice** marked where they sit in the chart's own fixed
frame. Named by month, because the geometry has no observer to have
a season. The March equinox falls at exactly 0h of right ascension,
which is not a coincidence: right ascension is measured from it.

This is a reference circle and **not the Sun**. The atlas draws
where the Sun's yearly path lies; it draws no Sun, no Moon, no
planet, and nothing's position tonight. Nothing ticks and nothing
needs a date.

The chart learned two new ways to ink geometry it is handed, and no
astronomy: a **permanent circle of the sphere** is drawn dash-dot,
distinct from the meridian's solid and the horizon's dash, and a
**landmark** on a line is drawn as an open diamond, distinct from
the zenith's ring and tick. Neither is named for the ecliptic — a
module drawing the galactic equator would use the same words.

The geometry is held to **IAU SOFA** at 0.06 arcseconds, against a
measured residual of 0.0403 arcseconds; the atlas ships no
dependency on it.
The gallery gains an **Ecliptic** room with two slides.

Hidden by default: installing the module changes no reader's page,
and the ordinary chart is byte-identical with it absent, hidden or
detached. Only one preference is kept, and only if a reader uses the
control.

## [1.8.0] - 2026-09-05

Sprint 27 — Sirius: Use the atlas. The sprint the atlas went
public and grew its first cross-page reader state, cut as a minor
release. The gallery is live at
https://aha43.github.io/JUranometria/ — nine curated slides in
three rooms, self-contained, navigable by keyboard and readable
with JavaScript off, under a least-privilege main-only deployment.
On the chart, a reader now builds a **working selection** that
survives navigation: chart clicks, table rows and search feed one
session set with one lead, gestures accumulate through the visible
**Accumulate** control or the platform's own modifier, the
Inspector's **Working set** section lists every member across
pages with off-page members labelled in words, and each drawn
member wears the chart's existing ring while each on-page undrawn
member wears the existing cross — never both, nothing off-page.
The On-this-page **Chart** column earned its width with five
compact words that sort by meaning. Nothing about the selection is
ever persisted — every session begins empty by decision — the
ordinary chart is byte-identical throughout, and an upgrading
reader keeps every choice they had.

### Added

- **The working selection across every reader surface** (Sprint 27,
  issue #261). The chart, the On-this-page table, search and the
  Inspector become four views of the one session model the #258
  gate decided. Chart clicks replace ordinarily and toggle
  additively - Accumulate on, or the platform's add-to-selection
  modifier, which always works - with the ambiguous additive click
  a captured transaction against the pre-click set; empty sky
  answers the place without editing when additive. Table gestures
  follow the same table, with both range transactions anchored and
  recomputed whole so no retraction can drop a pre-existing or
  off-page member. Search replaces or adds the found object, and
  it leads. The chart draws its existing selection ring once per
  drawn member and the existing cross once per on-page undrawn
  member - never both, no ink off-page - and the answering model
  is driven by the lead, ending the two-leads disagreement the
  gate photographed. The toolbar gains the visible **Accumulate
  selection** control; the Inspector gains the **Working set**
  section - every member across pages in joining order, the lead
  named, off-page members labelled in words, per-member remove and
  Clear selection. Navigation never edits membership, nothing is
  ever persisted, and the Sprint 24 page-scoped adapter retires
  with its last consumer.

- **The working-selection foundation** (Sprint 27, issue #260). The
  session-level model the #258 gate decided: `WorkingSelection` -
  one ordered set of unique identities with one lead, transitions
  for replace, toggle, add, remove, lead and clear under the exact
  decided rules, whole-state reentrant delivery in the project's
  standing discipline, no page-pruning operation and no persistence
  route, held by a bytecode boundary and a preference-door proof.
  The page-bound `WorkingMarksModel` is narrowed to a page-scoped
  one-way compatibility view over the one model - it carries
  presentation state of its own (the delivered page scope), never
  membership; its Sprint 24 API and the page-pruning seam survive
  only for today's surfaces, with the stated retirement in the
  surfaces issue - and chart services expose the model and the
  session Accumulate switch. Reader
  surfaces are unchanged; every Sprint 24 test passes against the
  adapter unmodified.
- **The working-selection gate** (Sprint 27, issue #258). The
  decision for a temporary cross-page working set - an ordered set
  of identities with one lead, built from chart points and
  On-this-page rows alike, never pruned by navigation and never
  persisted - is measured and recorded before any code:
  docs/decisions/working-selection.md settles the full gesture
  semantics (ordinary replaces, a visible Accumulate control and
  the platform modifier toggle, the lead-replacement rule), the
  migration of today's two disagreeing models onto one session
  truth, the ink rule (the existing ring once per drawn member,
  the existing cross once per on-page undrawn member, never both,
  nothing off-page), and the Inspector's working-set surface. The
  study photographs today's two leads disagreeing and previews the
  decided presentation through unchanged production painters.
  Production behaviour is untouched by this gate.
- **The public atlas gallery, live** (Sprint 27, issue #253). The
  curated gallery is published at
  https://aha43.github.io/JUranometria/ through GitHub Pages: a
  self-contained artifact generated from the one manifest, its
  images byte-identical to the repository's reviewed evidence,
  deployed by a main-only workflow whose jobs hold three explicit
  permissions and nothing else - contents-read to build, then
  pages-write and the OIDC id-token to deploy - with `main` the
  sole branch the environment accepts. Keyboard navigation rides plain
  previous/next links (the one small script only saves reaching
  for the pointer), and the downloads link points at the immutable
  release tag.
- **The public atlas gallery, decided and curated** (Sprint 27,
  issue #252). Nine slides in three rooms — Core chart, On This
  Page, Place and Time — under `docs/gallery/`: one manifest
  recording caption, region, ink attribution, source and
  provenance per slide, static HTML derived from it, keyboard-usable
  with plain prev/next links and no remote asset of any kind. The
  module chart slides are composed by the production component with
  the real painters (`GalleryPageMain`), because the existing
  place-and-time pages were pre-#227 candidate previews and no
  committed artifact showed working crosses — the study previews
  were rejected rather than promoted, and the rule is now executable
  in the gallery test. UI photographs appear only labelled
  "Application UI". Publication followed as issue #253
  (docs/decisions/gallery.md).

### Changed

- **The On-this-page chart-status column earns its width** (Sprint
  27, issue #257). The column header is now **Chart** and the five
  answers read **Shown, Hidden, Faint, Small, No mark** - measured
  against the real Inspector widths, where the old wording needed
  319 px of the ordinary 320 at normal text and the compact one
  needs 287. Nothing is lost: the header carries the complete
  question and every cell its whole answer as tooltip and
  accessible description, the column stays independently sortable -
  now by the states' declared meaning rather than their spelling -
  and reorderable, and where all four columns honestly cannot fit,
  the table still scrolls rather than truncating an answer.

## [1.7.0] - 2026-09-04

Sprint 26 — Keep the evidence trustworthy. A maintenance sprint
with a measuring gate at its head, cut as a minor release for the
two reader-facing repairs that rode with it: the chart's second
intentional ground — **Black sky**, white stars and restrained light
ink on black, derived by measurement and chosen in Chart Options
inside either application theme — and the Mac application identity
verified from the public downloads, with packaging that now
refuses a missing, substituted, malformed, or unreferenced icon.
Beneath them, the suite's shared state rides one guard, every
journey presses what a reader presses, and every generated
artifact is held to an executable contract; the ordinary
white-paper chart is byte-identical throughout, and an upgrading
reader keeps every choice they had.

### Added

- **Black sky** (Sprint 26, issue #246). The chart's ground is the
  reader's: a persisted Chart Options choice (View > Chart Options >
  Chart) draws white stars and restrained light ink on black, in
  either application theme. Not an inversion: every ink keeps the
  WCAG contrast ratio it earned on white paper, derived by
  measurement (`make black-sky-study`), pinned in one `ChartPalette`
  type, and verified on rendered sparse, dense, polar, RA-seam,
  narrow and wide pages - every pixel grey, every bulk colour a
  reviewed palette value, geometry identical across grounds to the
  measured mask bound. Switching is repaint-only, Cancel reverts,
  Restore Defaults returns to white paper, the theme boundary holds
  in both directions, and the released white-paper chart stays
  byte-identical. The Milky Way's dark treatment is explicitly
  deferred with its unlicensed source
  (docs/decisions/black-sky.md).

### Fixed

- **The Andromeda mark is the Mac application identity** (Sprint 26,
  issue #245). Reproduced from the published 1.6.0 downloads on
  macOS/arm64: the native `JUranometria.app` shows the mark on every
  surface inspected — Finder before launch, the Dock, the
  application switcher, a Desktop alias, a copy in `/Applications` —
  while the portable JAR's Dock tile shows Java's generic icon —
  the current launcher executes a plain `java -jar` with no runtime
  Dock-icon integration, and Finder cannot brand a JAR at all —
  recorded narrowly rather than papered over, with a runtime
  Taskbar icon noted as a possible follow-up. The README now
  names the `.app` as the branded route plainly. Packaging closed
  its one real gap: `build-app-image.sh` now reads
  `CFBundleIconFile` back from the built image, so an ICNS that is
  present, byte-identical, yet **unreferenced** fails the build —
  missing, substituted and malformed were already caught. The visual
  evidence ships digest-pinned under `docs/studies/mac-identity/` as
  a new captured-evidence class in the evidence contracts.
- **Executable evidence contracts** (Sprint 26, issue #242).
  `make evidence-contracts` regenerates the generated evidence and
  reports a verdict per artifact — reproduced, legacy-baseline,
  inspection-imagery (drift restored, never churned, never claimed
  inspected by a command without eyes), deliberately-unchanged — while
  the ordinary suite reproduces the fast reports from their mains,
  pins the SOFA fixtures by digest, and holds inspection imagery to
  structure: themes, sizes, distinctness. Making the contracts
  executable immediately found a committed dialog photograph
  carrying a stale-class rendering defect and fifteen Sprint 19–20
  study images quietly stale against production; all re-baselined.
- **Display-test discipline** (Sprint 26, issue #243). Every
  route-claiming journey now presses what a reader presses, through
  one shared `ReaderInput`: premise-asserted pointer clicks,
  focus-proven typing that aborts honestly where a desktop refuses,
  and pointer-chosen tabs. The premises caught three standing
  dishonesties on their first runs — two journeys drove windows
  never made visible, one toggled a checkbox on a tab nobody had
  opened, one typed into a field attached to no window — each now
  honest and each reintroduction failing its journey. Six
  consecutive full-suite runs, two under stated random class-order
  seeds, all clean.
- **The suite's shared-state consolidation** (Sprint 26, issue
  #224). `SwingSession` grew the whole restoring vocabulary — a
  locale guard, a time-zone guard, a repaint-manager guard, a
  scratch-preferences guard whose removal survives a failing body,
  and a `capture()`/`restore()` pair for disturbances that span
  JUnit fixtures — and every JVM-global state in the suite now
  flows through it. The gate's five flagged files are settled,
  including the two real leaks: the Sprint-1 smoke test that had
  themed every later test in the JVM for twenty-six sprints, and a
  scratch preference node that outlived every run. The exit probe
  cleans up in a JVM shutdown hook, the only place that runs on a
  path whose success is `System.exit`. The gate test now pins the
  settled state: zero unprotected, and the only local restorer of
  a JVM-global is the guard's own body.

### Added

- **The test-and-evidence friction gate** (Sprint 26, issue #241).
  A mechanical scan of the test suite (`make test-evidence-study`)
  and the decision document `docs/decisions/test-evidence.md`: what
  process-wide state the suite touches and how it is protected (two
  real leaks found: a look and feel installed by the first smoke
  test and never restored, and a scratch preference node written to
  the developer's real store on every run), which display tests state their
  premises, where the event-thread traffic runs, what each kind of
  generated evidence must promise, and five guards — each proven
  against a deliberately broken fixture, with the remaining debt
  pinned so it can shrink under its named owner but never grow.
  Production is untouched.

## [1.6.0] - 2026-09-03

Sprint 25 — Orient the chart to place and time. The atlas has
always drawn one fixed sky for every reader alike; it can now
answer the first question an observer standing outside asks of a
chart: *where is all this, for me, tonight?* A removable module
lays the reader's own meridian, zenith and mathematical horizon
over the unchanged chart, for one frozen instant at one stated
place — computed properly across the reference frames, checked
against the IAU's own code to a hundredth of an arcsecond, drawn
as exact straight lines, and honestly absent from every page they
do not cross. Nothing ticks, nothing phones anywhere, and with the
module quiet the atlas is the released atlas, byte for byte.

### Added

- **The place-and-time journey and packaged evidence** (Sprint 25,
  issue #229). One production-path journey from the View menu to a
  byte-identical homecoming, packaged acceptance that proves the
  model, the module, the painter and the stored-place restart inside
  every native image, reader documentation for the new controls, and
  the sprint handover in `docs/reviews/sprint-25-handover.md`.
- **Place and Time controls** (Sprint 25, issue #228). A dialog on
  the View menu, beside Chart Options: latitude, east-positive
  longitude (the label says which way it counts), and a frozen UTC
  instant, with switches for the meridian, the mathematical horizon
  and the zenith, and exactly two actions — **Now**, which re-freezes
  on the moment it is pressed, and **Center on zenith**, the one
  thing that moves the page. Typing applies nothing until the field
  is committed. The place is remembered between sessions; the
  instant and the switches deliberately are not.
- **The removable meridian module and reference-line ink** (Sprint
  25, issue #227). The atlas's first sky-reading module: it owns an
  observer and offers the meridian, the mathematical horizon and the
  zenith to the chart as typed geometry, which the chart inks in its
  own quiet vocabulary — a solid grey line, a dashed boundary, a
  small ring for the point overhead — above the grid and beneath
  every star. Clipped analytically, silent off the page, and
  removable to the byte: with the module absent or quiet the chart
  is the released page exactly.
- **The observer, sidereal time, and the sky's orientation** (Sprint
  25, issue #226). The atlas can now be told where a reader is and
  when they are looking, and work out what is overhead, where their
  meridian runs and where the mathematical horizon lies — all in the
  chart's own J2000 frame, carrying precession and nutation properly
  rather than taking the shortcut the gate measured and rejected.
  UI-independent: no window, no preferences, no clock, no network.
  Held to IAU SOFA to a hundredth of an arcsecond.

## [1.5.0] - 2026-09-03

Sprint 24 — Discover what is on this page. The atlas could always
draw the sky; it could not tell a reader what was on the page in
front of them, and least of all about the things it had decided not
to draw. A reader looking at Andromeda saw M31 and had no way to
learn that NGC 206 was there too, because the atlas draws nothing
for its type and therefore said nothing at all.

Four issues: a design gate that measured the feature before building
it, a page inventory and the chart's first module seam, the table
and its working crosses, and the closing journey.

### Added

- **On this page** (Sprint 24, issues #214–#217). The Inspector can
  now answer *what is on the page in front of me* — including what
  the page does not draw. It lists every catalogued object on the
  paper with its magnitude and band, its distance from the centre,
  and why it can or cannot be seen; marking a row draws a small
  cross wherever the chart shows nothing, so an object that is
  present and invisible can still be found. Nothing is remembered
  between sessions, and a page with nothing marked is the page the
  atlas has always drawn.
- **The table and the crosses, in detail** (issue #216). The Inspector gains a second mode listing everything the
  atlas holds on the page in front of the reader - object, magnitude
  with its band, distance from centre, and what it is doing on the
  chart - sortable by any column with the decided order beneath, and
  worked entirely by the platform's own gestures. Marking rows draws
  restrained crosses at the positions of the objects the page does
  <em>not</em> already draw; a visible object keeps its own symbol
  and gains nothing. The row a reader last reached leads, and its
  facts appear where they always have. **Center here** and **Clear
  marks** are explicit: reading a row never moves the page. Panning,
  zooming or searching elsewhere prunes the marks and the rows
  together, and nothing is remembered between sessions.

- **A page inventory, and the reader's working marks** (Sprint 24,
  issue #215). The chart can now be asked what is on the page it is
  showing: every catalogue object whose recorded ellipse reaches the
  paper, each carrying production's own answer for why it can or
  cannot be seen there - drawn, hidden by a chart option, fainter
  than the magnitude limit, no symbol for its type, or too small at
  this field. Presence is a fact about the sky and visibility is a
  fact about the reader's choices, and the two are now separable.
  Alongside it, a UI-independent model of the reader's *working
  marks*: an ordered set with one lead, the lead feeding the chart's
  existing singular selection, pruned in one transition when the
  page moves, and never persisted.
- **The chart's first module seam** (issue #215). The chart
  publishes services; modules consume them. A module contributes
  typed geometry with an ink role - a point, a path, a region, each
  with an identity and an accessible name - and never a graphics
  context, so the chart keeps its cartography. Every contribution is
  owned: a module registers under its own name and holds the one
  handle that withdraws it, so modules cannot overwrite each other
  and a detaching module takes back its own ink and nothing else.
  Asserted rather than described: the core imports neither the
  services nor the seam, and the atlas builds and draws its ordinary
  chart with every module absent.

### Changed

- The renderer's paper rectangle is now published as
  `ChartRenderer.paperOf` and shared, rather than copied wherever
  "on the paper" is asked. The Sprint 24 study also gave up its own
  copies of the page geometry, the visibility rules and the ordering
  - it consumes the production services now, and its report
  reproduces byte for byte through the change.

## [1.4.0] - 2026-09-02

Sprint 23 — Polish the instrument. A maintenance sprint, and the
kind only possible once an application is real enough to be used:
most of it came from opening the atlas and finding it wanting. The
founding Andromeda page named three galaxies and drew two, a switch
labelled "Galaxies" left one galaxy behind, the Inspector had no way
to close itself, the version needed a dialog to read, and the
application arrived in the dock wearing Java's default cup. All of
it decided at measured gates and reviewed at every step
([docs/reviews/sprint-23-handover.md](docs/reviews/sprint-23-handover.md)).

### Added

- **JUranometria has its own application mark**
  ([#200](https://github.com/Aha43/JUranometria/issues/200),
  [#202](https://github.com/Aha43/JUranometria/issues/202)). A
  cropped piece of Andromeda cartography - a galaxy crossing the
  corner and leaving the frame, three stars above it - drawn in the
  chart's own palette. Chosen at a coded gate over four candidates
  and generated by `make icons` from **one geometry**, so the window
  icon the application draws at run time and every container it
  installs are the same drawing rather than a resampling. It replaces
  the Tabler `north-star` glyph the images carried through 1.3.0, and
  it is the project's own MIT-licensed source rather than a third
  party's.
- The mark is now the **real window icon** on every launch, packaged
  and portable alike; before this the application set none at all and
  a task switcher showed Java's default cup. It appears in Help -
  About beside the version, decoratively: the version, the licensing
  summary and the way to the notices all keep their room, and
  assistive technology is told the application's name rather than
  where three stars sit.

- **The running version and a way out, at the end of the toolbar**
  ([#198](https://github.com/Aha43/JUranometria/issues/198)). The
  version is quiet status text - `v1.3.0`, not focusable, handed to
  the toolbar from the same `AppInfo.version()` About prints, so
  there is no second copy and no second way to format one. When the
  bar is squeezed the version is the first thing to go, hidden whole
  rather than truncated into an ambiguous number, and every control
  stays. **Exit JUranometria** sits after it, at the far right.
- **One shutdown path** ([#198](https://github.com/Aha43/JUranometria/issues/198)).
  The toolbar button, the window's close box and the platform's Quit
  all take the same route: detach, flush preferences, dispose every
  window, terminate - in that order, once, however many times it is
  asked. Nothing terminates on its own any more.

### Fixed

- **Packaging can no longer ship a broken or substituted application
  icon** ([#202](https://github.com/Aha43/JUranometria/issues/202)).
  A missing icon was a silent fallback rather than a failure, and a
  container present but wrong passed everything: eight bytes of
  rubbish named `JUranometria.icns` built a complete, passing
  application image, because jpackage copies the container verbatim
  and every check compared that copy against the same rubbish.
  `scripts/verify-icons.sh` now regenerates every container from the
  chosen geometry and compares it byte for byte with what is
  committed, and the build refuses to run without it.

- **Every toolbar control is reachable by keyboard again**
  (found while building [#198](https://github.com/Aha43/JUranometria/issues/198)).
  Each button is built asking to be focusable and FlatLaf's toolbars
  take it away when the button is added, by their own convention -
  so in practice no control on the bar could be reached without a
  pointer, though the code had said otherwise since the toolbar was
  written. The intent is now re-asserted after the bar is built, and
  a regression checks it under the look and feel the application
  actually runs.

- **A close button in the Inspector's own heading**
  ([#197](https://github.com/Aha43/JUranometria/issues/197)). The
  toolbar toggle remains the obvious way to reopen the pane, but once
  it is open a reader looks inside it - at the upper-right corner -
  for the way to dismiss it, as they would in any other side pane.
  The button writes the same requested visibility the toggle writes,
  so there is one wish and one switch: the toolbar and the View menu
  follow immediately, and a pane closed deliberately does not
  reappear when the window widens. Closing leaves navigation, the
  searched target, the chart options and the selection exactly as
  they were, and the chart relays itself out for the width it gets
  back - as it always has when the pane is toggled from the toolbar.
  Escape and the button share one dismissal, which hands the reader
  back to the chart. The mark is the pinned Tabler `x`, added
  through the existing icon and notice workflow.

### Fixed

- **Hiding a deep-sky family now hides its searched target too**
  ([#196](https://github.com/Aha43/JUranometria/issues/196)). Search
  M 33, switch **Galaxies** off, and every galaxy disappeared except
  M 33 - because a chart titled for an object drew that object, which
  was internally consistent and read as one unexplained galaxy on a
  page with galaxies switched off. The explicit hide now wins: the
  target retires where it stands, its label and identity clearing
  together, the chart falling back to its honest coordinate title,
  and the centre, field width, limiting magnitude and every unrelated
  option untouched - the same transition panning already makes. The
  master switch follows the same rule; selection survives and the
  Inspector says plainly that what is selected is no longer on the
  page; hiding an unrelated family is still repaint-only. Decided at
  [docs/decisions/target-retirement.md](docs/decisions/target-retirement.md).

- **Large deep-sky symbols no longer hide their smaller companions**
  ([#201](https://github.com/Aha43/JUranometria/issues/201)). The
  default Andromeda page named three galaxies and showed two: the
  bundled rows arrive as NGC 205, NGC 221, NGC 224, and the galaxy
  symbol fills opaquely, so M 31's 178-arcminute disc was painted last
  and covered M 32 completely. Its label still drew, leaving a name
  with no mark to attach it to. The renderer now paints deep-sky
  symbols by one cartographic rule - the larger painted footprint goes
  behind, ties broken by catalogue identity - measured from the drawn
  axes so it neither turns with a rotated ellipse nor ignores the
  practical-minimum clamp. Across 18 measured pages, storage order
  fully buried 60 symbols; the rule leaves none. Decided at
  [docs/decisions/deep-sky-stacking.md](docs/decisions/deep-sky-stacking.md).
  `docs/reference/m31-stars.png` changes by 201 pixels, all of them
  M 31's companions becoming visible.

- A duplicate delivery of one tag push no longer leaves a red release
  run beside a correct release ([#195](https://github.com/Aha43/JUranometria/issues/195)).
  Releasing 1.3.0 produced two runs from a single `git push origin
  v1.3.0`; the guard serialised them, the first published, and the
  second refused - correctly, since a release people may already have
  downloaded is never silently replaced. The refusal is now two
  answers rather than one. The publishing job reads the existing
  release back and finishes green, having changed nothing, when that
  release is this same delivery; a release it did not build still
  fails, loudly, naming what differs. The identity is carried by the
  portable archive, which `make dist` builds reproducibly from source
  - the four native images cannot carry it, because jpackage does not
  build them byte-identically across runners, as the two 1.3.0 runs
  themselves demonstrated. Every published archive is downloaded and
  hashed against the published checksums, so an archive substituted
  under its own name is caught; and each application image now
  records the **source commit** it was packaged from, which is what
  notices a change in the packaging scripts or the bundled runtime
  that an identical portable archive would not.

## [1.3.0] - 2026-09-01

Sprint 21 — Read the deep sky. The chart has drawn five different
deep-sky symbols since Sprint 6 and never said what any of them
meant. Now each one is a family you can switch on and off, and the
dialog that switches them is where you learn them. Decided at a
measured gate
([docs/decisions/deep-sky-vocabulary.md](docs/decisions/deep-sky-vocabulary.md))
over all 13,371 bundled deep-sky rows, and reviewed at every step.

### Added

- **The five deep-sky families are yours to choose.** Galaxies, open
  clusters, globular clusters, nebulae and planetary nebulae each have
  their own switch, beneath the deep-sky master that still governs
  them all. A family you switch off is remembered while the master is
  off, and comes back exactly as you left it.
- **Chart Options now has four tabs** — Deep sky, Stars,
  Constellations, Chart. The Deep sky tab is a legend as much as a
  control: every family shows the mark the chart actually draws for
  it, with a sentence saying what the family holds and objects you
  may know.

### Changed

- **Nebula boxes are drawn a little darker** (grey 150 to 132). They
  are still the quietest mark on the page, but a mark you are asked
  to recognise has to be visible: the old grey fell just under the
  contrast floor for a graphical object.
- The Inspector now writes **H II region** rather than "hii region".

## [1.2.0] - 2026-09-01

Sprint 20 — Chart furniture. The chart has always drawn brightness as
circle size without saying so; now it can. The Inspector moves to the
toolbar, and the page's own furniture becomes the reader's to choose.
Decided at a measured gate
([docs/decisions/chart-furniture.md](docs/decisions/chart-furniture.md)),
reviewed at every step, and deliberately small.

### Added

- A **stellar-magnitude key**: the chart draws brightness as circle
  size, and now it can say so. Three circles in the upper right at
  exactly the sizes the chart uses, including the page's own limiting
  magnitude. Off until you ask for it in Chart Options, because on a
  crowded page it covers stars.
- The **title block** in the lower left is now a Chart Option too,
  for a reader who wants the bare page.
- The **Inspector** has a toolbar button beside the other essential
  controls. It, the View menu item, and the window's width always
  agree about whether the panel is showing - and a window too narrow
  to show it says so rather than claiming otherwise.

## [1.1.0] - 2026-09-01

Sprint 19 — Explore the map. The atlas could always find Betelgeuse;
now it can answer the opposite question. Point at any mark and it
tells you what it is, states plainly what the catalogue does not
record, and offers the choice where marks overlap — without moving
the chart or adding a line of permanent ink to it. Decided at a
measured gate
([docs/decisions/point-and-identify.md](docs/decisions/point-and-identify.md))
and reviewed by Codex at every step.

### Added

- **Point at the chart and ask what it is.** Clicking a star or a
  deep-sky symbol names it in a new Inspector panel
  (View → Inspector): designations, magnitude with its band, size
  and orientation where the catalogue records them, and "not
  recorded" where it does not. Overlapping marks are offered as a
  choice rather than resolved silently; empty sky answers with its
  coordinates. Selecting never moves the chart - `Center here` is
  the only action that does - and searching for an object selects
  it, so the inspector is reachable from the keyboard.
- Deep-sky records now keep what the source actually measured beside
  the values the chart draws, so a substituted size or a blue
  magnitude is never presented as a recorded visual one.

## [1.0.0] - 2026-08-31

**JUranometria 1.0.** A quiet, fully offline desktop star atlas:
white paper, black ink, north up and east left, the whole sky to
V 8.0. Search it by name, designation, identifier, or coordinates;
grab the paper and pan; zoom where you point; read the
constellations by their own Bayer and Flamsteed notation under an
equatorial grid.

Everything 1.0 promises is written down in
[the 1.0 contract](docs/decisions/one-point-zero-contract.md), and
the audit that held the application to it is in
[docs/reviews/one-point-zero-audit.md](docs/reviews/one-point-zero-audit.md).
This release changes no chart behaviour: it is 0.17.0, audited,
with its distribution and release path proven.

### Added

- Releases are published by pushing an annotated `vX.Y.Z` tag. The
  tag, `VERSION`, and the changelog section must agree before
  anything is built; the five artifacts are produced by the same
  workflows that gate every pull request, verified as a set, and
  published once with their checksums.

### Fixed

- A damaged or incomplete download now says so. Previously a
  corrupt bundled file threw before the window existed, printing a
  stack trace to a console a packaged reader does not have and
  leaving the application running with nothing on screen; it now
  names the file that failed to verify, gives the remedy (download
  again, check the published SHA-256, unpack fresh), and exits.

## [0.17.0] - 2026-08-31

Sprint 17 — Letter the stars. The Bayer and Flamsteed identities
that Sprint 13 bundled and made searchable become restrained chart
notation, so a constellation page now names the pattern it draws.
Reviewed by Codex at the design gate and at every implementation
step, including the closing journey.

### Added

- The stars are lettered: Bayer designations now reach the wide
  constellation pages in conventional notation - the letter with
  its component digits raised (π³, α¹) - and travel beside a
  traditional name where a star has both ("Betelgeuse α",
  "Gacrux γ"). Greek letters draw at every field; the post-omega
  Latin letters wait for the regional charts, where Flamsteed
  numbers keep their released limit.
- Three independent Chart Options controls replace the single star
  label toggle: **Star names**, **Bayer letters**, and **Flamsteed
  numbers**. A preference store from an earlier release carries its
  single choice into all three, and from the first confirmation
  each layer answers to its own setting.

## [0.16.0] - 2026-08-30

Sprint 16, in progress — the distribution work of the reviewed 1.0
contract, released early so the atlas can be installed and used
while the remaining stabilization issues close. Reviewed by Codex
at the distribution gate, the contract amendment, and each
implementation step.

### Added

- **Self-contained application images: users no longer install
  Java.** Each platform download - macOS Apple silicon, macOS
  Intel, Windows x86-64, Linux x86-64 - carries its own pinned
  Temurin 21 runtime, trimmed by `jlink` to the six modules the
  atlas actually uses (about 80 MB unpacked, 25 MB compressed).
  Built natively on each platform, never cross-packaged, and
  verified there: launch with no system Java at all, light and
  `--dark`, from paths containing spaces, with the About surface
  and a real preference change-and-reload exercised through the
  bundled runtime, the complete licensing inventory and the
  runtime's own legal notices asserted mechanically, and the images
  byte-reproducible across repeated builds - the two macOS
  architectures even render identical charts to each other. The
  applications are unsigned; the packaged README explains
  Gatekeeper and SmartScreen plainly.
- The unpack-and-run release archive: `make dist` deterministically
  builds `JUranometria-X.Y.Z.zip` - the application JAR, its pinned
  libraries, POSIX and Windows launch helpers with readable
  missing/old-Java diagnostics, and every licence and notice
  including the runtime libraries' - verified for exact contents and
  a packaged headless smoke render, then exercised on macOS, Linux,
  and Windows CI with real GUI launches from paths containing
  spaces.

### Fixed

- The build selects its own JDK instead of trusting whichever one
  leads the shell `PATH`: `make` resolves an explicit `JAVA_HOME`
  first, then a local Homebrew `openjdk@21`, then the `PATH` tools, so
  a shell whose `PATH` still leads with an older release builds and
  runs the atlas with no manual environment setup. A toolchain older
  than the recorded JDK 21 minimum stops the build with a message
  naming the required and detected versions instead of compiler
  errors.

## [0.15.0] - 2026-08-30

Sprint 15 — Read the coordinates. Reviewed by Codex at the design
gate, at each implementation step, and at the sprint close; the
review trail lives in `docs/reviews/`.

### Added

- The charts read their coordinates: a quiet equatorial (ICRS/J2000)
  grid - projection-correct meridians and parallels drawn beneath
  everything, with right-ascension labels along the bottom edge and
  signed declination labels along the left, adapting its intervals
  to every field width and converging cleanly at the poles. One new
  Chart Options control, "Equatorial coordinate grid" (default on,
  Content group), gates it repaint-only; the M31 reference
  deliberately gains the reviewed graticule.

## [0.14.0] - 2026-08-30

Sprint 14 — Zoom where you point. Reviewed by Codex at the design
gate, at each implementation step, and at the sprint close; the
review trail lives in `docs/reviews/`.

### Added

- Zoom where you point: the mouse wheel steps the field width with
  the sky beneath the pointer held exactly beneath the pointer -
  projection-correct through the pan solver's closed-form geometry,
  never a screen-space approximation. One notch is one step;
  trackpad rotations accumulate to whole steps; each accepted step
  is exact and preflight-reversible (a step the chart cannot anchor
  or reverse - near a celestial pole - honestly refuses rather than
  drift), and a pointer step that moves the centre clears the
  searched target like a pan. Platform zoom shortcuts (Cmd/Ctrl
  with +, -, =, and the keypad forms) and View-menu Zoom In/Out
  zoom about the centre, keeping the target, even while Search has
  focus - unmodified typing is never intercepted.

## [0.13.0] - 2026-08-30

Sprint 13 — Name the stars. Reviewed by Codex at the design gate, at
each implementation step, and at the sprint close; the review trail
lives in `docs/reviews/`.

### Added

- The charts name their stars: a restrained, scale-sensitive label
  pass renders traditional names, Bayer letters, and Flamsteed
  numbers per the reviewed policy - names V ≤ 2.5 on the widest
  pages, names and Bayer V ≤ 3.0 from 12-18°, all three forms on
  regional pages (Flamsteed to V 5.0) - brightest first,
  deterministic, yielding to deep-sky labels and the title block
  (prefer omission). A searched star always keeps its best identity
  label, exempt from thresholds and collisions, with no new symbol.
  One new Chart Options control, "Star names and identifiers"
  (default on), gates the pass; the M31 reference deliberately gains
  its one accepted label (35 And).
- Stars are findable by identity, fully offline: traditional names by
  prefix ("betel", "Polaris"), Bayer designations as the Greek letter
  or its spelled-out name plus the constellation ("α Ori",
  "alpha orionis" - IAU abbreviation and genitive both accepted, with
  and without a component digit), and Flamsteed numbers the same way
  ("58 Ori"). A bare letter or number lists its candidates rather
  than guessing, and every star result shows its full identity
  ("Betelgeuse · α Ori · V 0.6"). Star records carry a structured
  identity loaded from the checksummed pack; existing object,
  coordinate, and TYC searches are unchanged.
- Bundled star-identity pack (`star-identities.csv`, 4,805 rows):
  traditional star names, Bayer designations, Flamsteed numbers, and
  constellation memberships from the pinned d3-celestial
  `starnames.json` (BSD-3-Clause), joined to the bright-sky pack by
  Hipparcos number through the raw Tycho-2 catalogue - the reviewed
  decision's join, reproduced by `make import-star-identities` with
  every exception category counted and a checksummed manifest. The
  application does not read the new fields yet.

## [0.12.0] - 2026-08-30

Sprint 12 — Let the reader choose the chart. Reviewed by Codex before
release; the review trail lives in `docs/reviews/`.

### Added

- The reader chooses the chart: View > Chart Options... offers five
  content and label toggles - deep-sky objects, deep-sky labels,
  constellation figures, boundaries, and names - previewing live on
  the chart as they change, confirmed with OK, abandoned safely with
  Cancel or Escape, and remembered across restarts. Restore Defaults
  brings back the released chart exactly. Every scale rule stays
  automatic inside an enabled layer, and a searched target with an
  established symbol is always drawn and labelled whatever the
  toggles - the chart never titles itself by an object it hides.
  Labels follow their symbols and names follow their figures; Home
  still resets navigation only.

## [0.11.0] - 2026-08-30

Sprint 11 — Give the application a public face. Reviewed by Codex
before release; the review trail lives in `docs/reviews/`.

### Added

- A restrained menu bar: Help > About JUranometria shows the packaged
  version, the product description, and the licensing of the code and
  every bundled resource - with the complete notices readable offline -
  and File > Settings... holds a persistent Light/Dark
  appearance choice, applied live on OK and remembered across
  restarts. The --dark launch flag remains a session-only override
  that never rewrites the saved setting; the chart page keeps its own
  white paper and dark ink in both appearances.

## [0.10.0] - 2026-08-30

Sprint 10 — Refresh the foundations. A maintenance release; reviewed
by Codex before release, the trail lives in `docs/reviews/`.

### Changed

- Dependencies refreshed to current releases: FlatLaf and FlatLaf
  Extras 3.4.1 -> 3.7.2 and JSVG 1.7.2 -> 2.1.0 (moved together -
  FlatLaf Extras 3.7.2 requires JSVG 2), and the JUnit console runner
  1.10.2 -> 6.1.3. The application's chrome, icons, themes, and the
  chart itself are unchanged; the M31 reference remains
  byte-identical.
- The PowerShell bootstrap script is retired: the supported
  contributor environments are macOS and Linux (Windows via WSL), and
  scripts/lib-versions.env with scripts/download-libs.sh is the one
  bootstrap authority.

## [0.9.0] - 2026-08-30

Sprint 9 — Make a clean checkout dependable. A maintenance release;
reviewed by Codex before release, the trail lives in `docs/reviews/`.

### Added

- A POSIX dependency bootstrap: `scripts/download-libs.sh` fetches the
  pinned dependencies on macOS and Linux without PowerShell, sharing
  one authoritative version-and-checksum file
  (`scripts/lib-versions.env`) with the PowerShell script and the
  Makefile. Both scripts verify every existing and downloaded jar
  against its pinned SHA-256 (repairing partial or corrupt files,
  downloading atomically), and a build without the dependencies stops
  with a one-line instruction naming the script instead of compiler
  errors.
- A required GitHub Actions check: every pull request runs the full
  test suite on JDK 21 with the same command a contributor runs
  locally, and branch protection on `main` requires it before any
  merge.

### Fixed

- The application grants FlatLaf explicit native access (launcher flag
  on `make run`, manifest attribute in the packaged jar), so JDK 24+
  launches carry no restricted-native-access warning and keep native
  window integration under the stricter future default. The packaged
  jar's manifest also carries the runtime `Class-Path`, so
  `java -jar build/app/JUranometria.jar` now actually launches.
- The README's status, document list, and the development guide's
  sprint-record convention describe the repository as it exists after
  eight releases; a dead `.gitignore` section is gone.

## [0.8.0] - 2026-08-30

Sprint 8 — Pan across the local sky. Reviewed by Codex before release;
the review trail lives in `docs/reviews/`.

### Added

- The chart is now directly draggable: press on the paper and the sky
  position under the pointer follows the hand exactly - anchored to
  the press-time grab for the whole gesture, solved with the real
  projection (never degrees-per-pixel), smooth across RA 0 and honest
  near the poles, where the sky follows as far as a north-up chart
  allows. A real drag departs a searched target into an honest
  coordinate title; clicks and jitter change nothing; field width and
  magnitude ride along untouched; Reset view still returns exactly
  home. An open hand marks the draggable paper, a closed hand the
  live grab.

## [0.7.0] - 2026-08-29

Sprint 7 — Give the wider sky its geography. Reviewed by Codex before
release; the review trail lives in `docs/reviews/`.

### Added

- Regional charts now teach constellation geography: at 12 degrees and
  wider, traditional line figures draw in quiet grey with constellation
  names (Latin, by the atlas convention) placed on each figure's
  visible ink; at 18 degrees and wider, the official IAU boundaries
  join as faint dotted lines - reconstructed true arcs that curve
  smoothly around the poles and across RA 0. Searching M42 and zooming
  out now ends with the whole of Orion named around the still-centred
  nebula. Geography sits under stars, symbols, labels, and the title
  block; the released 1-8 degree pages keep exactly their shipped ink,
  and the M31 reference chart is unchanged.
- The application now bundles reproducible constellation geography:
  the 88 IAU constellation identities (Latin names, genitives,
  abbreviations), traditional line-figure segments, and the official
  IAU boundaries reconstructed along their constant-coordinate B1875
  arcs to within one arcminute - generated offline from pinned,
  checksum-verified sources (d3-celestial, BSD-3-Clause; provenance
  and notices bundled) via make import-constellations. Nothing draws
  yet; the rendering arrives with the constellation layer.

## [0.6.0] - 2026-08-29

Sprint 6 — Reveal the wider sky. Reviewed by Codex before release; the
review trail lives in `docs/reviews/`.

### Added

- Regional zoom: the field width now extends through 12, 18, 24, and 36
  degrees, so zooming out from a searched object progressively reveals
  its celestial neighbourhood - Orion whole around M42, Cassiopeia and
  the Perseus Milky Way around M31 - while the searched target's exact
  position, title, and identity remain the centre through every step.
  Reset still restores exactly M31 at 8 degrees and V 8.0.
- Regional detail policy: at fields wider than 18 degrees, deep-sky
  symbols draw only at their true projected size - the practical-minimum
  clamp no longer inflates hundreds of sub-pixel objects into speckle
  (M13's 36-degree page drops from 256 drawn symbols to 2). Messier
  objects are always drawn, clamped when necessary, and the searched
  target is always drawn and labelled when its type has a chart symbol;
  labels otherwise attach only to Messier objects shown at true size,
  which dissolves the M31/M32/M110 label pile naturally. The 18-degree
  and narrower pages, and the user's star magnitude limit, are untouched.

## [0.5.0] - 2026-08-29

Sprint 5 — Build the local sky. Reviewed by Codex before release; the
review trail lives in `docs/reviews/`.

### Added

- Every deep-sky type now draws its chart symbol from the chart
  conventions: open clusters as dotted circles, globular clusters as
  circles with a central cross, nebulae of every kind as restrained
  light-grey outlined boxes, planetary nebulae as small crossed circles,
  and galaxy pairs and groups as oriented ellipses - so M42, the
  Pleiades, M13, and M57 appear on their charts with their Messier
  labels. Stellar-type NGC entries and associations remain searchable
  but undrawn. The M31 reference chart gains two honest marks (a small
  globular symbol and the NGC 317 pair) and was regenerated and
  visually reviewed.

### Fixed

- The chart title follows the current view instead of always claiming
  the M31 region: a search target titles its chart (for example
  "M 42 · Great Orion Nebula region"), a coordinate recenter titles by
  its position, zooming keeps the target, and reset restores the exact
  M31 default. Search messages now state what is true of the whole
  bundled catalogue.
- Large objects can no longer be silently omitted from a chart: the
  query margin now comes from the pack manifest's declared maximum
  object semi-extent (5.39 degrees, the Large Magellanic Cloud)
  instead of a constant sized for M31, so the LMC, the Hyades, and
  other giants appear whenever their symbols reach into the visible
  frame.

### Added

- The local sky: the application now loads, queries, and searches the
  bundled bright all-sky catalogue pack - the complete sky to stars of
  V 8.0 with 13,371 deep-sky objects - so offline searches such as M42,
  the Pleiades, or 47 Tuc recenter onto complete local charts anywhere,
  including across the RA wrap and near the poles. Scene queries read
  only the tiles a view needs, each verified against its manifest
  checksum at first read, and a missing, corrupt, or incompatible pack
  fails with a clear diagnostic instead of a sparse sky. Non-galaxy
  deep-sky types are searchable and recentre the chart but await their
  chart symbols. The Sprint 3 M31 regional resource retired; the M31
  reference chart reproduces from the pack byte-identically.

## [0.4.0] - 2026-08-29

Sprint 4 — Search and recenter. Reviewed by Codex before release; the
review trail lives in `docs/reviews/`.

### Added

- Search and recenter: a compact toolbar search resolves bundled object
  names, identifiers, and coordinates entirely offline and recentres the
  atlas. The current field width is preserved when the bundled coverage
  allows; otherwise the chart steps to the widest field that remains
  complete, and a result beyond local coverage leaves the chart unchanged
  with a concise message. Reset restores the M31 default and clears the
  search. Windows taller than the honest page letterbox the atlas page on
  the application surface.

## [0.3.0] - 2026-08-29

Sprint 3 — Local catalogue foundation. Reviewed by Codex before release;
the review trail lives in `docs/reviews/`.

### Changed

- Chart scenes are now assembled by querying the local catalogue from the
  current view state and window geometry: zooming, magnitude changes, and
  window resizes issue a fresh bounded query whose radius always covers
  the visible chart corners (including tall or wide windows), while plain
  repaints reuse the assembled scene without touching the catalogue.
- The chart now draws from the bundled regional catalogue generated from
  Tycho-2 and OpenNGC (3204 stars to V 10.0 and 47 galaxies within 10
  degrees of M31) instead of the hand-curated SIMBAD fixture. M31's
  ellipse takes its OpenNGC dimensions (177.8 by 69.7 arcminutes), M110
  now shows its true oriented shape, Messier objects are labelled by
  their Messier names, and fainter catalogue galaxies appear as
  unlabelled symbols.

## [0.2.0] - 2026-08-28

Sprint 2 — Navigate the chart. Reviewed by Codex before release; the
review trail lives in `docs/reviews/`.

### Added

- The first interactive controls: a compact atlas toolbar with zoom in,
  zoom out, and reset view, stepping the field width through 8, 6, 4, 3,
  2, and 1 degrees centred on M31, with a live field-width readout,
  bundled Tabler icons, and controls that disable at the fixture bounds.
- A limiting-magnitude control: fewer/more stars step the stellar limit
  between V 4.0 and V 8.0 in whole magnitudes with immediate chart
  updates; the toolbar readout, title block, and rendered stars always
  agree, and reset restores the complete 8°/V 8.0 default view.

## [0.1.0] - 2026-08-28

Sprint 1 — The first convincing chart. Reviewed by Codex before release;
the review trail lives in `docs/reviews/`.

### Added

- Initial product, chart, architecture, catalogue, development, and Sprint 1
  specifications.
- Application appearance specification based on FlatLaf and bundled Tabler SVG
  icons.
- Executable project foundation: Make-based build targeting Java 21, pinned
  dependency download script (FlatLaf, FlatLaf Extras, JSVG, JUnit console
  runner), and a minimal FlatLaf application window launched on the EDT.
- The first rendered chart: the application window now shows a fixed
  8-degree M31-region star chart on white paper with a restrained frame,
  drawn from the bundled fixture, with a tunable magnitude-to-radius star
  scale and a `make chart-image` target that writes a deterministic
  reference image.
- The complete Sprint 1 chart: M31, M32, and M110 drawn as oriented
  ellipses from their catalogued dimensions and position angles, restrained
  labels, and a formal title block stating target, centre, ICRS J2000,
  field width, limiting magnitude, and orientation. A `--dark` flag runs
  the dark application theme; the chart stays white paper in both.
