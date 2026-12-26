package juranometria.ui.placeandtime;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import juranometria.app.Atlas;
import juranometria.chart.SelectionModel;
import juranometria.chart.SkyPosition;
import juranometria.meridian.MeridianModule;
import juranometria.project.PlanePoint;
import juranometria.sky.LocalSky;
import juranometria.sky.MeridianAlignment;
import juranometria.sky.Observer;
import juranometria.ui.ChartComponent;
import juranometria.ui.ChartModuleHost;
import juranometria.ui.ChartViewController;
import juranometria.ui.language.InterfaceText;
import juranometria.ui.language.PageText;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * <em>Keep meridian fixed</em> and <em>Clock mode</em>, held to the
 * rulings M-3 to M-15 on #764 (issue #770;
 * docs/decisions/meridian-clock.md). A production controller, chart and
 * module; the clock and the ticker are the test's, so a firing is a call
 * and "after the computer slept" is a clock that jumped.
 */
class MeridianHoldTest {

    private static final InterfaceText EN = InterfaceText.forLanguage("en");
    private static final Instant EVENING = Instant.parse("2027-01-15T20:00:00Z");
    private static final SkyPosition ALDEBARAN_NEAR = new SkyPosition(69.0, 16.5);

    /** The atlas's parts as the application composes them, with a clock and a ticker held by hand. */
    private static final class Rig {
        final ChartViewController controller = new ChartViewController();
        final ChartComponent chart = new ChartComponent(Atlas.assembler(), PageText.in(EN));
        final MeridianModule module;
        final MeridianHold hold;
        final ChartModuleHost host;
        Instant now = EVENING.plusSeconds(600);
        int clockReads;
        Runnable tick;
        int started;
        int stopped;
        boolean busy;

        Rig(double field, SkyPosition centre) {
            chart.setSize(900, 700);
            controller.onChange(chart::setViewState);
            controller.recenter(centre, field);
            host = new ChartModuleHost(chart, new SelectionModel(),
                    request -> controller.recenter(request.centre()));
            module = host.attach(new MeridianModule(new Observer(59.913, 10.752, EVENING)));
            module.showing(true, true, true);
            hold = new MeridianHold(controller, module, () -> {
                clockReads++;
                return now;
            }, (Duration period, Runnable firing) -> {
                assertEquals(Duration.ofSeconds(30), period);
                started++;
                tick = firing;
                return () -> {
                    stopped++;
                    tick = null;
                };
            }, () -> busy);
        }

        Rig() {
            this(120.0, new SkyPosition(80.0, 30.0));
        }

        LocalSky sky() {
            return new LocalSky(module.observer());
        }

        SkyPosition centre() {
            return controller.state().centre();
        }

        double[] page(SkyPosition position) {
            BufferedImage image = new BufferedImage(900, 700, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            try {
                chart.paint(g);
            } finally {
                g.dispose();
            }
            return host.projection().toPage(position).orElseThrow();
        }
    }


    @Test
    void offAtTheStartAndClockModeNeedsTheSwitch() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertFalse(rig.hold.fixed());
            assertFalse(rig.hold.running());
            assertFalse(rig.hold.clock(true), "Clock mode is offered only with the meridian fixed");
            assertEquals(0, rig.started);
            assertEquals(0, rig.clockReads);
        });
    }

    @Test
    void turningItOnSlidesTheCentreOntoTheMeridianAtItsOwnDeclination() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            double field = rig.controller.state().fieldWidthDegrees();
            assertTrue(rig.hold.fix(true));
            assertEquals(30.0, rig.centre().decDegrees(), 0.0, "the vertical framing is kept");
            assertTrue(MeridianAlignment.on(rig.sky(), rig.centre()));
            assertEquals(field, rig.controller.state().fieldWidthDegrees(), 0.0);
            assertEquals(0, rig.clockReads, "turning it on reads no clock");
        });
    }

    @Test
    void aChangeOfTimeMovesTheSkyAndLeavesTheFrameWhereItWas() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            double[] zenith = rig.page(rig.sky().zenith());
            double[] south = rig.page(rig.sky().onMeridian(10.0, false));
            double[] star = rig.page(ALDEBARAN_NEAR);
            rig.module.observer(rig.module.observer().at(EVENING.plusSeconds(3600)));
            assertTrue(MeridianAlignment.on(rig.sky(), rig.centre()));
            double[] zenithLater = rig.page(rig.sky().zenith());
            double[] southLater = rig.page(rig.sky().onMeridian(10.0, false));
            double[] starLater = rig.page(ALDEBARAN_NEAR);
            assertEquals(zenith[0], zenithLater[0], 1.0);
            assertEquals(zenith[1], zenithLater[1], 1.0);
            assertEquals(south[0], southLater[0], 1.0);
            assertEquals(south[1], southLater[1], 1.0);
            assertTrue(Math.abs(star[0] - starLater[0]) > 50.0,
                    "the sky moved through the frame: " + star[0] + " to " + starLater[0]);
            assertTrue(rig.hold.fixed());
        });
    }

    @Test
    void theMeridianCrossesTheCentreNearlyVerticalAt120InANarrowFieldAndNearThePole() throws Exception {
        onTheEventThread(() -> {
            // The owner's build checkpoint: the framing at 120 degrees, in a
            // narrow field and near the pole. Nearly vertical, never claimed
            // vertical: within the study's measured lean.
            double[][] cases = {{120.0, 30.0, 0.30}, {4.0, 30.0, 0.30}, {120.0, 75.0, 0.60},
                // Five degrees from the pole the lean is no longer a
                // fraction of a degree: the pole of date stands 0.15
                // degrees from J2000's, and that is a larger angle the
                // nearer the centre is to it. Measured, and held here so
                // the words "nearly vertical" are never read as a promise
                // about the pole itself.
                {120.0, 85.0, 2.00}, {60.0, 85.0, 2.00}};
            for (double[] one : cases) {
                Rig rig = new Rig(one[0], new SkyPosition(70.0, one[1]));
                assertTrue(rig.hold.fix(true), "fixed at field " + one[0] + " dec " + one[1]);
                double along = MeridianAlignment.alongDegrees(rig.sky(), rig.centre());
                double step = one[0] / 8.0;
                double[] centre = rig.page(rig.centre());
                double[] up = rig.page(MeridianAlignment.at(rig.sky(), along + step));
                double[] down = rig.page(MeridianAlignment.at(rig.sky(), along - step));
                assertEquals(450.0, centre[0], 0.5, "through the page centre");
                assertEquals(350.0, centre[1], 0.5);
                double lean = Math.toDegrees(Math.atan2(Math.abs(up[0] - down[0]),
                        Math.abs(up[1] - down[1])));
                assertTrue(lean <= one[2], "lean " + lean + " at field " + one[0]
                        + " dec " + one[1]);
            }
        });
    }

    @Test
    void aChangeOfPlaceReappliesTheRule() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            double altitude = rig.sky().altitudeDegrees(rig.centre());
            rig.module.observer(rig.module.observer().from(50.0, 20.0));
            assertTrue(rig.hold.fixed());
            assertTrue(MeridianAlignment.on(rig.sky(), rig.centre()));
            assertEquals(altitude, rig.sky().altitudeDegrees(rig.centre()), 1e-6);
        });
    }

    @Test
    void aDragMovesAlongTheMeridianAndASidewaysDragMovesNothing() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.alongTheLine());
            SkyPosition before = rig.centre();
            // What the drag hands over: a centre at another declination, a
            // little off the line as the page's own column is.
            rig.hold.dragTo(new SkyPosition(before.raDegrees(), 45.0));
            assertEquals(45.0, rig.centre().decDegrees(), 0.0);
            assertTrue(MeridianAlignment.on(rig.sky(), rig.centre()));
            assertTrue(rig.hold.fixed());
            // The same declination asked again is no movement at all.
            SkyPosition there = rig.centre();
            rig.hold.dragTo(new SkyPosition(
                    juranometria.sky.SkyFrame.normalise(there.raDegrees() + 3.0), 45.0));
            assertEquals(there, rig.centre());
            // And the held place is the new one.
            rig.module.observer(rig.module.observer().at(EVENING.plusSeconds(1800)));
            assertEquals(45.0, rig.centre().decDegrees(), 0.2);
        });
    }

    @Test
    void zoomingKeepsTheSwitchAcrossBothProjectionChanges() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig(36.0, new SkyPosition(80.0, 30.0));
            assertTrue(rig.hold.fix(true));
            SkyPosition centre = rig.centre();
            java.util.Set<juranometria.chart.ChartProjection> seen = new java.util.HashSet<>();
            while (rig.controller.canZoomOut()) {
                seen.add(rig.controller.state().projection());
                rig.controller.zoomOut();
                assertTrue(rig.hold.fixed(), "at " + rig.controller.state().fieldWidthDegrees());
                assertEquals(centre, rig.centre());
            }
            seen.add(rig.controller.state().projection());
            assertEquals(java.util.Set.of(juranometria.chart.ChartProjection.GNOMONIC,
                    juranometria.chart.ChartProjection.STEREOGRAPHIC,
                    juranometria.chart.ChartProjection.ORTHOGRAPHIC), seen);
        });
    }

    @Test
    void theWholeSkyTurnsItOffAndLeavingDoesNotTurnItBackOn() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            List<String> told = new ArrayList<>();
            rig.hold.onChange(() -> told.add(rig.hold.fixed() + " " + rig.hold.running()));
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.clock(true));
            juranometria.ui.WholeSkySession wholeSky = new juranometria.ui.WholeSkySession(
                    rig.controller, rig.module::observer);
            wholeSky.enter();
            assertTrue(rig.controller.state().wholeSky(), "the whole sky is entered");
            assertFalse(rig.hold.fixed());
            assertFalse(rig.hold.running());
            assertEquals(1, rig.stopped);
            assertEquals(MeridianHold.Released.WHOLE_SKY, rig.hold.released());
            assertFalse(rig.hold.offered());
            assertFalse(rig.hold.fix(true), "never on the whole sky");
            wholeSky.leave();
            assertFalse(rig.hold.fixed());
            assertTrue(rig.hold.offered());
            assertEquals("false false", told.get(told.size() - 1));
        });
    }

    @Test
    void anExplicitNavigationGoesThereAndTurnsItOffButCentreOnZenithKeepsIt() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            rig.module.centreOnZenith();
            assertTrue(rig.hold.fixed(), "the zenith is on the meridian");
            assertEquals(0.0, rig.centre().separationDegrees(rig.sky().zenith()), 1e-9);
            rig.controller.recenter(ALDEBARAN_NEAR);
            assertEquals(ALDEBARAN_NEAR, rig.centre(), "the reader ends up looking at it");
            assertFalse(rig.hold.fixed());
            assertEquals(MeridianHold.Released.NAVIGATION, rig.hold.released());
            // And nothing follows the time any more.
            rig.module.observer(rig.module.observer().at(EVENING.plusSeconds(3600)));
            assertEquals(ALDEBARAN_NEAR, rig.centre());
        });
    }

    @Test
    void clockModeReadsAtOnceThenTheActualClockAtEveryFiring() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.clock(true));
            assertEquals(1, rig.clockReads, "one read on entry");
            assertEquals(1, rig.started);
            assertEquals(rig.now, rig.module.observer().instant());
            rig.now = rig.now.plusSeconds(30);
            rig.tick.run();
            assertEquals(2, rig.clockReads);
            assertEquals(rig.now, rig.module.observer().instant());
            // After the computer slept: the present, not thirty seconds on.
            rig.now = rig.now.plusSeconds(4 * 3600);
            rig.tick.run();
            assertEquals(rig.now, rig.module.observer().instant());
            assertTrue(rig.hold.running());
            assertTrue(MeridianAlignment.on(rig.sky(), rig.centre()));
        });
    }

    @Test
    void whileTheClockRunsDragAndZoomChangeNothing() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.clock(true));
            var state = rig.controller.state();
            assertTrue(rig.hold.held());
            assertFalse(rig.hold.alongTheLine());
            assertFalse(rig.controller.canZoomIn());
            assertFalse(rig.controller.canZoomOut());
            rig.controller.zoomIn();
            rig.controller.zoomOut();
            rig.controller.zoomAt(new PlanePoint(0.1, 0.1), true, 900, 700);
            assertFalse(rig.controller.pan(ALDEBARAN_NEAR, new PlanePoint(0.2, 0.0)));
            rig.hold.dragTo(new SkyPosition(10.0, 10.0));
            assertEquals(state, rig.controller.state());
            assertTrue(rig.hold.running());
            // Turned off, the zooms are offered again.
            assertTrue(rig.hold.clock(false));
            assertTrue(rig.controller.canZoomOut() || rig.controller.canZoomIn());
        });
    }

    @Test
    void updateToNowAndAPlaceChangeLeaveTheClockRunning() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.clock(true));
            rig.now = rig.now.plusSeconds(7);
            new UpdateToNow(rig.module, rig.hold::readClock).run();
            assertTrue(rig.hold.running());
            assertEquals(rig.now, rig.module.observer().instant());
            rig.module.observer(rig.module.observer().from(50.0, 20.0));
            assertTrue(rig.hold.running());
            rig.module.centreOnZenith();
            assertTrue(rig.hold.running());
            assertEquals(0, rig.stopped);
        });
    }

    @Test
    void anExplicitTimeEditStopsTheClockAndKeepsTheMeridian() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.clock(true));
            Instant typed = Instant.parse("2027-03-01T22:00:00Z");
            rig.module.observer(rig.module.observer().at(typed));
            assertFalse(rig.hold.running());
            assertEquals(1, rig.stopped);
            assertEquals(MeridianHold.Released.TIME_EDIT, rig.hold.released());
            assertEquals(typed, rig.module.observer().instant());
            assertTrue(rig.hold.fixed(), "the switch stays on and re-applies the rule");
            assertTrue(MeridianAlignment.on(rig.sky(), rig.centre()));
            assertEquals(1, rig.clockReads, "nothing read the clock again");
        });
    }

    @Test
    void aBookmarkStopsTheClockAndLetsTheMeridianGoBeforeItIsApplied() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.clock(true));
            SkyPosition before = rig.centre();
            rig.hold.bookmarkOpening();
            assertFalse(rig.hold.running());
            assertFalse(rig.hold.fixed());
            assertEquals(1, rig.stopped);
            assertEquals(MeridianHold.Released.BOOKMARK, rig.hold.released());
            // What the opener then installs moves nothing by itself.
            rig.module.observer(rig.module.observer().at(EVENING.plusSeconds(7200)));
            assertEquals(before, rig.centre());
        });
    }

    @Test
    void anExplicitNavigationStopsTheClock() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.clock(true));
            rig.controller.recenter(ALDEBARAN_NEAR);
            assertFalse(rig.hold.running());
            assertFalse(rig.hold.fixed());
            assertEquals(1, rig.stopped);
            assertEquals(ALDEBARAN_NEAR, rig.centre());
        });
    }

    @Test
    void turningEitherSwitchOffStopsTheTimerAndLeavesTheLastInstant() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.clock(true));
            Instant last = rig.module.observer().instant();
            assertTrue(rig.hold.clock(false));
            assertEquals(1, rig.stopped);
            assertTrue(rig.hold.fixed());
            assertEquals(last, rig.module.observer().instant());
            assertTrue(rig.hold.clock(true));
            assertTrue(rig.hold.fix(false));
            assertEquals(2, rig.stopped);
            assertFalse(rig.hold.running());
            assertEquals(null, rig.tick, "no timer exists while Clock mode is off");
            assertNotEquals(0, rig.started);
        });
    }

    @Test
    void aFiringWhileThePageIsHeldForAnExportIsSkipped() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig();
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.clock(true));
            Instant shown = rig.module.observer().instant();
            rig.busy = true;
            rig.now = rig.now.plusSeconds(30);
            rig.tick.run();
            assertEquals(shown, rig.module.observer().instant(), "one sheet, one instant");
            assertEquals(1, rig.hold.skipped());
            assertEquals(1, rig.clockReads);
            rig.busy = false;
            rig.now = rig.now.plusSeconds(30);
            rig.tick.run();
            assertEquals(rig.now, rig.module.observer().instant());
        });
    }

    /** The chart's time and place are installed on the event thread, so every case runs there. */
    private static void onTheEventThread(Runnable work) throws Exception {
        try {
            javax.swing.SwingUtilities.invokeAndWait(work);
        } catch (java.lang.reflect.InvocationTargetException failed) {
            if (failed.getCause() instanceof Error error) {
                throw error;
            }
            if (failed.getCause() instanceof RuntimeException exception) {
                throw exception;
            }
            throw failed;
        }
    }
}
