package juranometria.sky;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import juranometria.chart.SkyPosition;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The geometry <em>Keep meridian fixed</em> stands on (#770, ruled on
 * #764): the drawn meridian of date, not the hour circle at the sidereal
 * time. Every expected position is asked of {@link LocalSky}, the
 * atlas's own; none is typed here.
 */
class MeridianAlignmentTest {

    private static final Instant EVENING = Instant.parse("2027-01-15T20:00:00Z");
    private static final Observer OSLO = new Observer(59.913, 10.752, EVENING);

    @Test
    void slidingKeepsTheDeclinationAndLandsOnTheDrawnMeridian() {
        LocalSky sky = new LocalSky(OSLO);
        for (double dec : new double[] {-25.0, 0.0, 30.0, 59.913, 80.0}) {
            SkyPosition centre = new SkyPosition(
                    SkyFrame.normalise(sky.localSiderealTimeDegrees() + 17.0), dec);
            SkyPosition onto = MeridianAlignment.slideOnto(sky, centre).orElseThrow();
            assertEquals(dec, onto.decDegrees(), 0.0, "the declination is kept");
            assertTrue(MeridianAlignment.on(sky, onto),
                    "on the meridian at dec " + dec + ": off by "
                            + MeridianAlignment.offDegrees(sky, onto));
        }
    }

    @Test
    void theMeridianOfDateIsNotTheHourCircleAtTheSiderealTime() {
        // The study's finding, held: a centre put at RA = LST is visibly
        // off the drawn meridian, and sliding moves it by a fraction of a
        // degree - not by nothing, and not by much.
        LocalSky sky = new LocalSky(OSLO);
        SkyPosition atSiderealTime = new SkyPosition(sky.localSiderealTimeDegrees(), 30.0);
        assertFalse(MeridianAlignment.on(sky, atSiderealTime));
        SkyPosition onto = MeridianAlignment.slideOnto(sky, atSiderealTime).orElseThrow();
        double moved = Math.abs(onto.raDegrees() - atSiderealTime.raDegrees());
        assertTrue(moved > 0.1 && moved < 1.0, "moved " + moved + " degrees of RA");
    }

    @Test
    void slidingTakesTheNearerCrossingSoAViewBeyondThePoleStaysBeyondIt() {
        LocalSky sky = new LocalSky(OSLO);
        double lst = sky.localSiderealTimeDegrees();
        SkyPosition south = MeridianAlignment.slideOnto(sky,
                new SkyPosition(SkyFrame.normalise(lst + 40.0), 20.0)).orElseThrow();
        SkyPosition beyond = MeridianAlignment.slideOnto(sky,
                new SkyPosition(SkyFrame.normalise(lst + 140.0), 20.0)).orElseThrow();
        assertTrue(MeridianAlignment.alongDegrees(sky, south) < 0.0,
                "south of the zenith");
        assertTrue(MeridianAlignment.alongDegrees(sky, beyond) > 90.0 - 59.913,
                "beyond the pole, on the half below it");
    }

    @Test
    void theAngleAlongTheMeridianNamesAPointAndComesBack() {
        LocalSky sky = new LocalSky(OSLO);
        for (double along : new double[] {-120.0, -60.0, -30.0, 0.0, 20.0, 75.0, 150.0}) {
            SkyPosition at = MeridianAlignment.at(sky, along);
            assertTrue(MeridianAlignment.on(sky, at));
            assertEquals(along, MeridianAlignment.alongDegrees(sky, at), 1e-9);
        }
        // The same points the atlas draws its ticks at.
        assertEquals(0.0, MeridianAlignment.at(sky, 0.0).separationDegrees(sky.zenith()),
                1e-9);
        assertEquals(0.0, MeridianAlignment.at(sky, -60.0)
                .separationDegrees(sky.onMeridian(30.0, false)), 1e-9);
        assertEquals(0.0, MeridianAlignment.at(sky, 15.0)
                .separationDegrees(sky.onMeridian(75.0, true)), 1e-9);
    }

    @Test
    void aHeldAngleIsTheSameAltitudeAtEveryInstant() {
        // What "the frame stands still" means: thirty degrees south of the
        // zenith is sixty degrees up, an hour later and six hours later.
        for (long seconds : new long[] {0, 30, 3600, 6 * 3600, 86400}) {
            LocalSky sky = new LocalSky(OSLO.at(EVENING.plusSeconds(seconds)));
            SkyPosition held = MeridianAlignment.at(sky, -30.0);
            assertEquals(60.0, sky.altitudeDegrees(held), 1e-9);
            assertTrue(MeridianAlignment.on(sky, held));
        }
    }

    @Test
    void noCrossingWithinThePoleOfDatesDistanceFromTheJ2000Pole() {
        LocalSky sky = new LocalSky(OSLO);
        assertTrue(MeridianAlignment.slideOnto(sky, new SkyPosition(10.0, 90.0)).isEmpty()
                || MeridianAlignment.on(sky,
                        MeridianAlignment.slideOnto(sky, new SkyPosition(10.0, 90.0)).get()));
        assertTrue(MeridianAlignment.slideOnto(sky, new SkyPosition(10.0, 89.0)).isPresent());
    }
}
