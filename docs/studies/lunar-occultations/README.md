# Lunar occultations: notes for a future module

**Not a contract and not scheduled.** These are the notes from a
discussion on 2026-10-25 about a possible separate module that computes
lunar occultations of stars and planets. Nothing here has been measured
or ruled. They are kept so that the module starts well defined and the
work the chart itself owes it is known beforehand.

## Before design starts: two things the chart owns

The owner asked to be told about these when the module is taken up.

1. **Observer height.** The observer is latitude, east longitude and an
   instant (`juranometria.sky.Observer`); there is no height, because a
   chart does not need one. Occultation timing does: height, with WGS 84
   geodetic latitude and longitude, must be added to the location
   setting first.
2. **Star proper motion.** The bright-sky catalogue is at epoch J1991.25
   with no proper-motion propagation
   (`src/resources/catalog/bright-sky/PROVENANCE.md`). That has to be
   fixed first: roughly 2 s of timing error per arcsecond of position
   error.

Both were checked against the code at 7.5.0 on 2027-01-01 and still
hold. The Solar System service already carries the WGS 84 ellipsoid
constants (`SolarSystemService`), so the ellipsoid is there; the height
is not.

## The shape discussed

**Inputs**

- observer location (an existing, non-null setting)
- time span
- magnitude limit

**Visibility filters**

- Moon phase
- bright or dark limb
- altitude of the Moon
- altitude of the Sun

**Method**

1. A coarse geocentric screen: candidates within about 1.5° of the Moon.
2. A topocentric contact solve for the candidates that pass.

**Output**

- an event table, linked to the chart

**Special lists**

- planets and bright stars
- grazes, which need a lunar limb profile and so come later

## Open

Everything a contract would settle: the accuracy target and the
authority to measure against, which catalogue depth the magnitude limit
can reach, how the table links to the chart, and where the module sits
beside `juranometria.solar`.
