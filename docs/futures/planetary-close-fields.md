# A first close look at the planets

**Status: future idea, not scheduled; revisit in November 2026.** This is a
possible first planetary pass after the interface work, not a promise for the
next release. Its boundary is what the atlas can draw honestly on the chart,
at the scale the reader chose.

## The principle

> The chart reveals only physical geometry that its current scale can
> resolve. More detail appears through deliberate zoom, not through a
> decorative oversized planet or a separate planet viewer.

The table may explain the numbers, but the chart is where a reader finds the
planet, sees its celestial neighbourhood and zooms into what the page can
resolve. This extends the same principle learned by finding and examining the
Moon on the chart.

On the present 900-pixel-wide one-degree page, one pixel is about four
arcseconds. That makes a useful first boundary. Every diameter below is an
order-of-magnitude feasibility value; a contract study must measure the real
extremes over the supported era and the actual page geometry.

## A possible first pass

### Venus — shape over weeks and months

Draw the true apparent disc, illuminated fraction and terminator orientation.
Near its largest apparent size Venus can be about one arcminute across, around
15 pixels on the present one-degree page, so a crescent can be real chart
geometry rather than an explanatory icon. The released Moon phase and page
basis are the natural foundations, but Venus needs its own authority fixtures
and scale study.

### Mars — size over an apparition

Mars is not empty. Its striking atlas-scale fact is how strongly its apparent
diameter changes with distance, from only a few arcseconds to roughly 25
arcseconds at favourable oppositions. At one degree that ranges from below a
pixel to about six pixels. Its usually subtle phase may be drawn where the
page resolves it.

Polar caps, dark albedo markings and dust are telescope appearance rather
than position-and-light geometry. They require rotation, season, a surface
model and, for dust, changing observations. They do not belong in this first
pass merely because a small telescope can sometimes show them.

### Jupiter — a little sky over hours

Draw Jupiter's true apparent figure and reveal Io, Europa, Ganymede and
Callisto as the reader zooms close. Their rapid configurations, transits,
occultations and eclipses are treated in
[Jupiter as a little sky](jupiter-and-the-galilean-moons.md).

The four moons are the centrepiece; cloud belts and the Great Red Spot are
not assumed. Atmospheric markings introduce rotation systems, changing
appearance and a different kind of authority.

### Saturn — ring opening over years

Draw Saturn's true globe and ring silhouette with the ring plane's correct
opening and position angle. The complete change in aspect follows Saturn's
roughly 29.5-year orbit. The rings pass through an edge-on presentation about
twice per Saturn orbit, roughly every fifteen years. Their opening therefore
changes visibly from one yearly apparition to the next, and a reader can see
several crossings and more than one full cycle in a lifetime.

At one degree the complete ring system is only roughly 9–12 pixels wide. Its
silhouette and changing opening can be honest; the Cassini Division is below
a pixel and cannot be claimed there. A later closer field, perhaps 0.25° or
0.1°, may make the division drawable at true scale. Until that is measured,
the first pass omits it rather than inventing an enlarged gap.

Saturn's brighter moons, especially Titan, are a natural later satellite
study. They are not assumed by the ring silhouette.

## Four clocks on one chart

The four planets would make time legible at four different rates:

- **Jupiter's moons:** configurations change over hours.
- **Venus:** phase and apparent size change over weeks and months.
- **Mars:** apparent size changes over months around an opposition.
- **Saturn:** the ring ellipse changes from year to year and crosses edge-on
  roughly every fifteen years.

This is a stronger reason for time stepping than animation. A reader chooses
an instant, compares another instant and remains in a quiet atlas.

## Mercury, deliberately later

Mercury also has a computable phase and changing angular size, but at roughly
5–13 arcseconds it is only about 1–3 pixels across on the current one-degree
page. Its phase is therefore a poor first demonstration without closer chart
fields. Mercury remains part of the eventual planet programme; omitting it
from this first pass is a scale decision, not an astronomical one.

## What the first pass excludes

- decorative enlargement of true discs or rings;
- Martian surface markings, polar caps and dust;
- Jupiter's cloud belts and Great Red Spot;
- a Cassini Division that the selected chart scale cannot resolve;
- a separate close-up planet panel;
- automatic animation; and
- any satellite or event whose visibility has not been computed, rather than
  inferred from a two-dimensional position.

## Questions to settle when revisited

1. Does the first release contain Venus, Mars, Jupiter and Saturn together,
   or establish the general planet computation before the rendering work?
2. Must the atlas gain fields closer than one degree, and are they useful for
   the surrounding star chart as well as planetary geometry?
3. What is the unresolved-planet mark at wider fields, and exactly when does
   it yield to a true disc?
4. Which quantities and JPL segments enlarge the existing solar-system pack,
   and how are Sun and Moon answers proved invariant first?
5. How should **Go to planet** fit the future companion interface while
   keeping search, selection and navigation distinct?
6. Which named configurations and apparitions make the independent fixtures,
   including the reported rare Jovian configuration in December 2026?

