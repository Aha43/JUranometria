# Jupiter as a little sky

**Status: future idea, not scheduled.** Recorded in October 2026 after a club
member mentioned a rare configuration of Jupiter's moons expected in
December. The exact event and date have not been identified or checked here.
They would be named and verified in an eventual authority study.

## The product idea

Finding the Moon, centring it and zooming into its phase among neighbouring
stars established a useful principle:

> Objects of interest are found and explored in the chart. A separate viewer
> does not replace their celestial neighbourhood.

Jupiter offers the same idea at another scale. A reader could find Jupiter,
use an explicit **Go to Jupiter** action, keep or choose a one-degree field,
and see Io, Europa, Ganymede and Callisto in their apparent configuration.
The ordinary chart would become a small map of the Jovian system without
ceasing to be a map of the surrounding sky.

This is future planetary work. It is not part of the 5.0 interface milestone,
and recording it does not choose the order or scope of a planetary release.
The possible wider first pass is recorded separately in
[A first close look at the planets](planetary-close-fields.md).

## Why a one-degree page is enough

JPL's published mean semimajor axes are approximately 421,800 km for Io,
671,100 km for Europa, 1,070,400 km for Ganymede and 1,882,700 km for
Callisto. At a representative Earth–Jupiter distance around 600 million km,
Callisto's greatest apparent separation is about 10.8 arcminutes. The system
can therefore span roughly twenty arcminutes from one side to the other,
about one third of a one-degree page.

That estimate is for feasibility, not a rendering contract. The later study
must measure the extremes over the atlas's supported era and every relevant
field and page size.

At one degree on the present 900-pixel chart, one arcminute is about fifteen
pixels. Jupiter's apparent disc, roughly 30–50 arcseconds across, would be
several pixels wide. The Galilean moons' true discs are below one arcsecond
and cannot be honest true-scale discs on that page. They need a deliberate
point-mark vocabulary, distinct from both catalogue stars and an enlarged
planetary disc. At wider fields the study must decide whether they disappear
or receive a minimum mark; no answer is assumed here.

## What can be computed

JPL publishes **JUP365**, a high-precision SPK ephemeris for the Jovian
satellite system covering 1600–2200. It includes Io (501), Europa (502),
Ganymede (503) and Callisto (504), and JPL Horizons uses planetary-satellite
ephemerides to produce observations. Horizons can report each satellite's
apparent plane-of-sky offset from Jupiter directly as X/Y offsets and a
position angle.

That gives an authoritative route to:

- the apparent place of each Galilean moon beside Jupiter;
- its east/west and north/south offset on the page;
- the rapid change of the configuration with time; and
- independent fixtures from Horizons for the same observer and instant.

JPL's mean elements are useful for understanding the scale and periods, but
JPL explicitly says they should not be used for high-fidelity applications.
They are not the proposed production authority.

The full `jup365.bsp` is about 1.1 GB and is plainly not a candidate for the
application bundle. A future contract study should measure a bounded extract
for JUranometria's supported era and only the bodies it needs, following the
Sun/Moon pack precedent. It must settle source terms, redistribution, exact
time range, size, transformation and invariance of the already released
solar-system answers before any data is bundled.

## Configurations are more than four positions

Four sky-plane points are the first useful result, not the whole Jovian
system. A later scope decision can distinguish these layers:

1. **Configuration:** draw the four moons at their apparent positions.
2. **Transit and occultation:** determine whether a moon lies in front of
   Jupiter, behind it, or clear of its limb. This needs line-of-sight depth,
   Jupiter's apparent figure and orientation, not just X/Y offsets.
3. **Eclipse:** determine whether a moon lies in Jupiter's shadow. This needs
   Sun–Jupiter–satellite geometry and a separately tested shadow model.
4. **A moon's shadow on Jupiter:** project the shadow onto Jupiter's disc.
   This is another visible event and another contract, not a free consequence
   of drawing the moon.

Those distinctions matter because a moon can be hidden behind Jupiter,
crossing its face, or eclipsed while standing away from the disc. The chart
must never show all four merely because the ephemeris returned four
positions.

## Interaction suggested by the idea

The useful interaction is deliberate navigation, not a special planet panel:

- **Go to Jupiter** centres the current chart on Jupiter at Place and Time's
  frozen instant;
- it should preserve the current field unless a future usability study rules
  otherwise;
- the reader deliberately zooms to reveal the satellite system;
- time stepping or a bounded range can expose configurations and the
  Galilean moons' rapid motion; and
- tables may explain the numbers, but the chart remains the observing
  surface.

Whether navigation enables a hidden Jupiter layer is deliberately unsettled.
Selection, search and navigation remain separate operations under the
existing chart rules.

## Questions for the eventual contract

1. Which planet work must exist first: a general planet computation/table,
   Jupiter on the chart, or a deliberately Jupiter-first slice?
2. What bounded JUP365 extract is sufficient, and under what distribution
   terms?
3. What accuracy follows from combining DE440, JUP365, the atlas's time model,
   light time and the observer's topocentric position?
4. What mark honestly represents each unresolved moon at 1°, 3°, 6° and
   wider fields?
5. When are labels useful, and how do four fast-moving names participate in
   the existing obstacle and precedence rules?
6. Which of transit, occultation, eclipse and shadow transit belongs in the
   first release?
7. What time-stepping interaction reveals a configuration without turning
   the quiet atlas into an animated planetarium?
8. Which published rare configurations make good named fixtures? The club
   member's December example should be identified and verified here.

## Starting authorities

- JPL Solar System Dynamics, [Planetary Satellite Ephemerides](https://ssd.jpl.nasa.gov/sats/ephem/)
  — identifies JUP365 as the ephemeris for the Galilean moons.
- JPL Solar System Dynamics, [ephemeris files](https://ssd.jpl.nasa.gov/sats/ephem/files.html)
  — gives JUP365's 1600–2200 span and SPK download.
- JPL Solar System Dynamics, [Planetary Satellite Mean Elements](https://ssd.jpl.nasa.gov/sats/elem/)
  — useful scale and period values, with JPL's warning against high-fidelity
  use.
- JPL Horizons, [manual](https://ssd.jpl.nasa.gov/horizons/manual.html)
  — defines non-lunar satellite X/Y offsets and position angle relative to
  the primary.
- JPL Solar System Dynamics, [physical parameters](https://ssd.jpl.nasa.gov/sats/phys_par/)
  — radii and other physical quantities needed by later visibility studies.
