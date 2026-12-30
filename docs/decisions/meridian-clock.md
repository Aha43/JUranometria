# A fixed meridian and Clock mode for observing (#764)

**Status: ruled on 2026-12-26.** The owner accepted M-1 to M-15 as
proposed, with one change of wording recorded under "The rulings" below.
The build has its own issue; nothing here is built by this record. The pictures are mock-ups: the charts are drawn by the
application's own classes, and the lower-right box and the control panel are
drawn over them by a throwaway study program kept outside the repository.
Every number below is measured with that program on the application's
classes at main `67cc5e50`; none is from memory.

The work is released as **7.5.0**: the owner named the release on
2026-12-30, after the build (#770) landed on main. When this record was
written no milestone and no release number were assigned, and the 7.3.0
publication was on a separate hold; 7.3.0 and 7.4.0 have since been
published.

## The rulings

Accepted by the owner on 2026-12-26: **M-1 to M-15 as written below**, with
this wording for the alignment.

- *Keep meridian fixed* promises that the drawn meridian crosses the centre
  of the chart and stays aligned as time advances. On the north-up page the
  line is described as **nearly vertical**, never as vertical or upright:
  the measured lean is 0.14° to 0.25° south of the zenith and 0.53° at 75°
  on the northern side. No page rotation is introduced.
- The alignment is to the **drawn meridian of date**. On entry the centre
  keeps its declination and slides onto the line. Afterwards the centre's
  altitude on the meridian is held as the chart time or the place changes.
- With the switch on and the clock off, dragging moves along the meridian
  and zooming is about the centre. Clock mode holds panning and zooming,
  updates at once on entry, and reads the actual clock every 30 seconds.
  Selecting and inspecting stay available. The stop rules stand as
  proposed: an explicit time edit, opening a bookmark, a navigation, and
  the whole sky.
- At the build checkpoint the framing is verified at 120°, in a narrow
  field and near the pole, and the transition into the whole sky is tested
  in the application, since the study did not draw it.
- The hands-on checklist uses the external-monitor workflow and checks that
  the meridian stays centred while the stars visibly move, that an explicit
  time edit stops the clock, that an export uses one chart instant, and
  that clock ticks leave open table results alone.
- The release number stays open. *(Named on 2026-12-30: 7.5.0.)*

Where the text below says "upright" or "straight", read it under this
wording: the line crosses the centre and is nearly vertical.

## As built (#770)

The geometry is `juranometria.sky.MeridianAlignment`; the two switches
and the timer are `juranometria.ui.placeandtime.MeridianHold`.

- **What is held** is the centre's angle along the meridian from the
  zenith, not its altitude: altitude names two points, and the centre
  may stand below the horizon.
- **How a change of view is read.** A change the hold did not make is
  read by where it leaves the centre: still on the meridian (a drag
  along it, a zoom, *Centre on zenith*) and the new place is held; off
  it, and the switch turns off. So every route that moves the page,
  present or future, is an explicit navigation without being listed.
- **How a time edit is told from a clock read.** Every *Update to now*
  reads the clock through the hold. An instant installed that is not
  the one last read is an explicit edit and stops the clock; the typed
  time, the sidereal field and *Next transit* all come this way.
- **The chart box** can carry several actions and lines for the screen
  alone. Paper gets the box as it was: no control, no session line, and
  nothing printed for *Centre on zenith*.
- **Zoom controls** are not offered while the clock runs, and the wheel,
  the pinch and the shortcuts do nothing.

**The lean near the pole, measured on the built page** (900 x 700,
Oslo, 2027-01-15 20:00 UTC; the same at 4, 60, 120 and 180 degrees of
field):

| Centre | Declination | Lean | Worst distance from the centre column |
|---|---|---|---|
| 60° south of the zenith | -0.15° | 0.14° | 0.8 px |
| 30° south of the zenith | +29.85° | 0.16° | 1.0 px |
| at the zenith | +59.85° | 0.27° | 1.7 px |
| 15° north of the zenith | +74.85° | 0.53° | 3.2 px |
| 25° north of the zenith | +84.85° | 1.53° | 9.3 px |
| 28° north of the zenith | +87.84° | 3.66° | 22 px |
| 29.5° north of the zenith | +89.33° | 11.9° | 74 px |

The study stopped at 75° and its "0.53° near the pole" understated what
lies beyond: the pole of date stands 0.15° from the J2000 pole, and that
is a larger angle the nearer the centre is to it. The line always
crosses the page centre. Within about five degrees of the pole it is no
longer nearly vertical. The build does nothing about this. The owner accepted the
measured lean as built on 2026-12-26, with the figures kept in the
record.

## The workflow this is for

An external monitor beside the telescope shows a steady 120° view of the
local sky while the scope is stacking. The framing is set once. After that
the sky should move through the frame as the night goes on, and the frame
itself should stand still: the meridian upright in the middle, the zenith
and the horizon where they were.

Today the opposite happens. *Update to now* redraws the meridian, horizon
and zenith for the new instant and leaves the page where it is, so the
stars stand still and the observer's lines walk across them. That is the
right behaviour for reading a chart, and it stays the behaviour when the
new switch is off.

## What is proposed, in one paragraph

Three things, each building on the one before. **Centre on zenith** joins
*Update to now* in the lower-right chart box. **Keep meridian fixed** is a
session-only switch, off at every start: turning it on puts the page centre
on the meridian, and from then on every change of chart time moves the page
along with the meridian, so the meridian keeps its place. **Clock mode**
needs the switch on: it reads the clock at once and then every 30 seconds,
and holds dragging and zooming while it runs.

## The pictures

The place is Oslo (59.913° N, 10.752° E), the field 120°, the page
1600 × 900 as on an external monitor, the centre on the meridian 60° above
the southern horizon.

![](meridian-clock/1-fixed-at-2000.png)

*1. 20:00 UTC, the meridian kept fixed. The box has both actions and says
that the meridian is kept fixed.*

![](meridian-clock/2-fixed-an-hour-later.png)

*2. One hour later with the meridian kept fixed and Clock mode on. The
meridian, the zenith and the altitude ticks are where they were. Aldebaran
has moved from left of the meridian to right of it; Orion has risen further
into the frame.*

![](meridian-clock/3-today-an-hour-later.png)

*3. The same hour as it is today, the switch off: the stars are where they
were in picture 1, and the meridian and zenith have moved left.*

![](meridian-clock/4-centred-on-zenith.png)

*4. After Centre on zenith at 20:00, with the meridian kept fixed.*

![](meridian-clock/6-controls-fixed.png)
![](meridian-clock/7-controls-clock.png)

*5 and 6. The two switches in the Controller's Place and Time group, with a
line that says what is in force. Clock mode is greyed until Keep meridian
fixed is ticked. Only the new part of the group is drawn.*

## What was measured

**The meridian is not the hour circle at sidereal time.** The first idea
was "centre right ascension = local sidereal time". It is wrong by a
visible amount. The chart is in J2000 and the meridian is drawn through the
pole of date, so in 2027 the drawn meridian stands 0.43° of right ascension
from that hour circle at declination +30°. With the centre at RA = LST the
drawn meridian was 2.5 to 3.0 px off the centre column of a 900 px page at
120°, 5 to 6 px at 60°, and 52 to 84 px at 4°.

**With the centre on the drawn meridian itself, it is straight and
upright.** Every great circle through the centre of these projections is a
straight line on the page, and the meridian is one when the centre lies on
it. Measured on a 900 × 700 page, centre on the meridian at altitudes 10°,
30° and 60° south, at the zenith, and 75° on the northern side:

| Field | Projection | Worst distance from the centre column | Lean over the page |
|---|---|---|---|
| 4° | gnomonic | 0.8 to 3.1 px | 0.14° to 0.53° |
| 42° | gnomonic | 0.8 to 3.2 px | 0.14° to 0.53° |
| 60° | stereographic | 0.8 to 3.2 px | 0.14° to 0.53° |
| 120° | stereographic | 0.8 to 3.2 px | 0.16° to 0.53° |
| 180° | orthographic | 0.8 to 2.9 px | 0.17° to 0.54° |

The small lean is the same precession: the page's "up" is J2000 north and
the meridian aims at the pole of date. South of the zenith it is 0.14° to
0.25°, about one pixel at the top and bottom of the page. It is largest
near the pole (0.53° at 75° on the northern side). Removing it would mean
rotating the page, which is the arbitrary-alignment work kept for later.

**Held at one altitude on the meridian, the frame stands still.** Centre
kept 60° above the southern horizon at 120°, 900 × 700:

| After | Zenith on the page | South point on the page | Aldebaran on the page |
|---|---|---|---|
| 0 s | 450.578, 141.155 | 448.755, 799.998 | 426.1, 440.8 |
| 30 s | 450.578, 141.155 | 448.754, 799.998 | 427.0, 440.9 |
| 10 min | 450.589, 141.155 | 448.731, 799.998 | 442.7, 441.2 |
| 1 h | 450.628, 141.155 | 448.646, 799.998 | 525.7, 438.4 |
| 6 h | 450.269, 141.154 | 449.421, 800.000 | 1076.7, 207.2 |
| 24 h | 450.582, 141.155 | 448.745, 799.998 | 432.6, 441.0 |

The zenith moves by at most 0.36 px in six hours and the south point by
0.67 px, both sideways and both from the changing lean. Stars move about
0.8 px per 30 seconds near the centre of this page, so a 30-second step is
just under one pixel of motion on a 900 px page and about 1.5 px at
1600 px.

**Today, without the switch, the meridian leaves.** With the centre left
where it was, the meridian is 0.7 px from the centre column after 30 s,
15 px after ten minutes, 89 px after an hour, and off the left edge after
six hours.

**A vertical drag keeps the alignment only on the centre column.** A drag
of 150 px straight down with today's *Vertical only* rule:

| Field | Pressed at | Centre RA changes by |
|---|---|---|
| 20° | centre column | 0.000° |
| 20° | 300 px left or right of it | 0.004° to 0.012° |
| 120° | centre column | 0.000° |
| 120° | 300 px left or right of it | 0.69° |
| 180° | 300 px left or right of it | the drag is held |

(20° is not a field on the zoom ladder; it stands in for the narrow
fields in this geometry-only table.) Read as if it had been pressed on the centre column, the same drag changes
the centre's right ascension by 0.000° at every field and gives the same
change in declination. A drag towards the pole stops there, as it does
today: from declination 70° at 120° one 100 px step reached 84.6° and the
next was held.

**Redrawing every 30 seconds is cheap.** The 1600 × 900 page at 120°
painted in 15 ms on average, 17 ms at worst, over ten paints on this
machine without a display.

**Not measured:** the whole-sky map; the study did not draw it. The
reasoning is given without a number: the Hammer map is drawn
ecliptic north up, and the local meridian is a curve on it.

## The proposed alignment rule

1. **Where the centre goes when the switch is turned on.** The centre keeps
   its declination and moves sideways onto the meridian, to the nearer of
   the two points where the meridian crosses that declination. A view south
   of the zenith therefore lands on the upper half of the meridian, and a
   view beyond the pole lands on the half below the pole. The field does not
   change. This is what "preserving vertical framing" is taken to mean: on
   a north-up page the centre's declination is its height.
2. **What is held afterwards.** The centre's position *along the meridian*:
   its altitude and which side of the zenith it is on. Whenever the chart
   time or the place changes, the centre is put back on the meridian at
   that same altitude. That is the rule measured in the third table.
3. **Upright means north up, as the atlas always is.** South of the zenith,
   and beyond the pole, higher on the page is higher in the sky. Between
   the zenith and the pole (a 30° stretch at Oslo) a north-up page has the
   zenith below the centre; the meridian is still straight and vertical
   there. Changing that needs a rotated page and is kept for later.
4. **Straight within the lean measured above**, at most about a pixel
   south of the zenith. The rule does not rotate the page to remove it.

## The rulings as proposed and accepted

### Centre on zenith in the chart box

- **M-1.** The lower-right box gets a second action, *Centre on zenith*,
  beside *Update to now*. It runs the existing Place and Time action
  unchanged and uses the chart time as it stands, a saved past or future
  instant included; it does not read the clock. The box holds one action
  today, so the box's model grows to hold two.
- **M-2.** The box is shown only when something on the page depends on the
  time, as today. Proposed: no change, so *Centre on zenith* is offered in
  the box exactly when the box is there, and always in the Controller.

### Keep meridian fixed

- **M-3.** A switch in the Controller's Place and Time group, off at every
  start and never stored. The alignment rule above. The box says *Meridian
  kept fixed* while it is on.
- **M-4.** Turning it on does not turn the meridian line on. If the line is
  hidden the page is still aligned to it. Alternative: turning the switch
  on also shows the line. Recommended: leave the line alone and let the box
  say what is in force.
- **M-5. Projections.** Eligible: every field up to and including 180°
  (gnomonic, stereographic, orthographic). Zooming across 42° or 180°
  changes the projection and keeps the switch on. Not eligible: the whole
  sky. Proposed: entering the whole sky turns the switch off, and Clock
  mode with it, and says so; leaving the whole sky does not turn it back
  on. Alternative: refuse the whole sky while the switch is on.
- **M-6. Dragging with the switch on (Clock mode off).** The drag's
  up-and-down part moves the centre along the meridian, read as if pressed
  on the centre column; its sideways part is ignored. This holds whatever
  *Pointer navigation* is set to, except *Locked*, which still holds
  everything. The drag stops at the pole, as today. The chart has no
  arrow-key panning today, so there is no keyboard case to rule.
- **M-7. Zooming with the switch on.** Zoom keeps the page centre where it
  is, in place of keeping the sky under the pointer, so the centre cannot
  leave the meridian. Zoom lock is respected as today.
- **M-8. Explicit navigation with the switch on.** An action that asks for
  a particular place (centre on a selected object, Centre on coordinates,
  a closer field, opening a bookmark) goes there and turns the switch off,
  saying so. *Centre on zenith* keeps it on, since the zenith is on the
  meridian. Alternative: go there and immediately slide back onto the
  meridian at the new declination. Recommended: turn it off; a reader who
  asked for an object should end up looking at it.
- **M-9. Time and place with the switch on.** *Update to now*, a typed
  chart time and a changed place all re-apply the rule, so the frame stays
  put and the sky moves. With the switch off all three behave as today.

### Clock mode

- **M-10. Entry.** Offered only while Keep meridian fixed is on. Turning it
  on reads the clock at once, through the *Update to now* path, and starts
  a 30-second timer. Each firing reads the actual clock; it never adds 30
  seconds to the last instant, so a firing after the computer has slept
  shows the present. The box shows the instant of the last read and
  *Clock mode: read every 30 s*.
- **M-11. What is held while it runs.** Dragging, wheel and pinch zoom
  and the zoom shortcuts do nothing and say that Clock mode holds the
  view. Selection by click, the selection box, hover
  explanations, the Solar System tables and the Bookmarks tab work as
  usual, as long as they do not move the view.
- **M-12. What stops the clock.** Each of these stops the timer first and
  then does what was asked:
  - unticking Clock mode, or unticking Keep meridian fixed;
  - an explicit chart-time edit in Place and Time;
  - opening a bookmark that restores a time;
  - an explicit navigation, as in M-8, including opening a bookmark that
    restores only a view;
  - entering the whole sky.

  After a stop the chart shows the last instant that was read, and nothing
  moves again until asked. Pressing *Update to now* while the clock runs
  reads the clock and leaves it running. Changing the place leaves it
  running and re-applies the rule. *Centre on zenith* leaves it running.
- **M-13. Exports and prints.** A firing that falls while an export or a
  print holds the chart's context is skipped, so a sheet is always of one
  instant; the next firing reads the clock as usual. Saving a bookmark
  takes the instant on the page at that moment.
- **M-14. What a tick recomputes.** Only the page. The Solar System tables
  keep their own "computed for" lines and are recomputed when asked, as
  ruled for one chart and one time.
- **M-15. Words.** *Update to now* is explained today as "The clock is
  read once; nothing moves afterwards", and the meridian module's own
  account says that nothing ticks. Both stay true with Clock mode off and
  need a sentence each for Clock mode. Proposed: the timer lives beside
  the *Update to now* action in the application layer, not in the module,
  so the module still holds one frozen instant at a time.

### Not in this proposal

Arbitrary azimuth alignment (a rotated page, which would also remove the
lean and let the frame face north upright), the altitude and azimuth grid
(#370), a remembered switch, an interval other than 30 seconds, and any
change to what *Update to now* does while the switch is off.

## Checks proposed for the build

- The centre is on the meridian after turning the switch on, at the same
  declination, for a centre south of the zenith and one beyond the pole.
- After a change of time, the zenith and the south point are on the same
  pixels within one pixel, and a named star is not.
- A vertical drag pressed far from the centre column leaves the centre on
  the meridian; a sideways drag moves nothing.
- Zooming across 42° and 180° keeps the switch on; the whole sky turns it
  off.
- With a clock the test controls: entry reads once, a firing reads again,
  a firing after a long gap shows the present, and each event in M-12
  stops the timer before its own effect is visible.
- With the clock running, a drag and a zoom change nothing and a click
  still selects.
- No timer exists while Clock mode is off, and none survives closing the
  window.

## Hands-on plan for the external-monitor workflow

One evening, or a daytime run with a saved night-time instant for
everything except the clock steps.

1. Put the chart window on the external monitor, full screen, field 120°.
   Turn on the meridian, the horizon and the zenith.
2. Press *Centre on zenith* in the lower-right box. Check that it used the
   chart time shown in the box, first with the present time and then with
   a saved time from another night.
3. Frame the southern sky as you would for a session. Tick *Keep meridian
   fixed*. Check that the page moved only sideways and that the meridian
   is upright in the middle.
4. Press *Update to now* a few minutes apart. Check that the meridian, the
   zenith and the horizon stay put and the stars move.
5. Drag up and down, then sideways, then zoom in and out through 42°.
   Check that the meridian never leaves the middle.
6. Tick *Clock mode* and leave it for at least ten minutes while stacking.
   Check from the telescope that the view is readable at a glance, that
   the instant in the box advances every 30 seconds, and that a bumped
   mouse or trackpad does not move the view.
7. Click a star and read its box while the clock runs.
8. Put the computer to sleep for a few minutes and wake it. Check that the
   next step shows the present.
9. Stop the clock four ways, one at a time: untick it, type a chart time,
   open a bookmark with a saved time, enter the whole sky. Check each time
   that the clock stopped before the change and that the box says so.
10. Note anything about the 30-second step: whether the jump is
    distracting on the monitor, and whether the lean of the meridian is
    visible at all.
