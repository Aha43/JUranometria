package juranometria.ui.placeandtime;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import juranometria.app.Atlas;
import juranometria.chart.SelectionModel;
import juranometria.chart.SkyPosition;
import juranometria.meridian.MeridianModule;
import juranometria.sky.LocalSky;
import juranometria.sky.Observer;
import juranometria.ui.ChartComponent;
import juranometria.ui.ChartModuleHost;
import juranometria.ui.ChartViewController;
import juranometria.ui.language.InterfaceText;
import juranometria.ui.language.PageText;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What a reader sees of <em>Keep meridian fixed</em> and <em>Clock
 * mode</em> (#770, rulings M-1 to M-3, M-10 and M-11 on #764): the
 * chart box's second action and its screen-only lines. The panel's two
 * switches are held in {@link PlaceAndTimePanelTest}.
 */
class MeridianHoldBoxTest {

    private static final Instant EVENING = Instant.parse("2027-01-15T20:00:00Z");
    private static final Instant SAVED_NIGHT = Instant.parse("2026-03-02T23:15:00Z");

    private static final class Rig {
        final ChartViewController controller = new ChartViewController();
        final ChartComponent chart;
        final MeridianModule module;
        final MeridianHold hold;
        final InterfaceText said;
        int clockReads;

        Rig(String language) {
            said = InterfaceText.forLanguage(language);
            chart = new ChartComponent(Atlas.assembler(), PageText.in(said));
            chart.setSize(900, 700);
            controller.onChange(chart::setViewState);
            controller.recenter(new SkyPosition(80.0, 30.0), 120.0);
            ChartModuleHost host = new ChartModuleHost(chart, new SelectionModel(),
                    request -> controller.recenter(request.centre()));
            module = host.attach(new MeridianModule(new Observer(59.913, 10.752, EVENING)));
            module.showing(true, true, true);
            hold = new MeridianHold(controller, module, () -> {
                clockReads++;
                return EVENING.plusSeconds(900);
            }, (period, tick) -> () -> { }, () -> false);
            hold.onChange(chart::furnitureChanged);
            PlaceAndTimeFurniture.offer(module, () -> false,
                    new UpdateToNow(module, hold::readClock), said, hold);
        }

        void paint() {
            BufferedImage image = new BufferedImage(900, 700, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            try {
                chart.paint(g);
            } finally {
                g.dispose();
            }
        }

        List<ChartComponent.DrawnControl> controls() {
            paint();
            return chart.renderedControls();
        }

        List<String> lines() {
            paint();
            return chart.renderedFurniture().get(0).placed().furniture().lines();
        }
    }

    private static void onTheEventThread(Runnable work) throws Exception {
        try {
            javax.swing.SwingUtilities.invokeAndWait(work);
        } catch (java.lang.reflect.InvocationTargetException failed) {
            if (failed.getCause() instanceof Error error) {
                throw error;
            }
            throw failed;
        }
    }

    @Test
    void theBoxCarriesUpdateToNowAndCentreOnZenithSideBySideInsideItsFrame()
            throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig("en");
            List<ChartComponent.DrawnControl> controls = rig.controls();
            assertEquals(2, controls.size());
            assertEquals("Update to now", controls.get(0).action().label());
            assertEquals("Centre on zenith", controls.get(1).action().label());
            Rectangle first = controls.get(0).frame();
            Rectangle second = controls.get(1).frame();
            Rectangle box = rig.chart.renderedFurniture().get(0).placed().box();
            assertEquals(first.y, second.y, "one row");
            assertTrue(second.x > first.x + first.width, "side by side, apart");
            assertTrue(box.contains(first) && box.contains(second),
                    "both inside the box: " + box + " " + first + " " + second);
            assertEquals(controls.get(1), rig.chart.furnitureControlAt(
                    second.getCenterX(), second.getCenterY()).orElseThrow());
            assertEquals(controls.get(0), rig.chart.furnitureControlAt(
                    first.getCenterX(), first.getCenterY()).orElseThrow());
            assertEquals(2, rig.chart.getAccessibleContext().getAccessibleAction()
                    .getAccessibleActionCount());
            assertEquals("Centre on zenith", rig.chart.getAccessibleContext()
                    .getAccessibleAction().getAccessibleActionDescription(1));
        });
    }

    @Test
    void centreOnZenithInTheBoxUsesTheChartTimeAsItStandsAndReadsNoClock()
            throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig("en");
            // A saved time from another night, as a bookmark would restore it.
            rig.module.observer(rig.module.observer().at(SAVED_NIGHT));
            rig.chart.activateControl(rig.controls().get(1));
            assertEquals(SAVED_NIGHT, rig.module.observer().instant());
            assertEquals(0, rig.clockReads);
            assertEquals(0.0, rig.controller.state().centre().separationDegrees(
                    new LocalSky(rig.module.observer()).zenith()), 1e-9);
            // The other control is still the one clock read.
            rig.chart.activateControl(rig.controls().get(0));
            assertEquals(1, rig.clockReads);
            assertEquals(EVENING.plusSeconds(900), rig.module.observer().instant());
        });
    }

    @Test
    void theBoxSaysWhatIsInForceOnScreenAndPaperGetsTheBoxAsItAlwaysWas()
            throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig("en");
            List<String> plain = rig.lines();
            var paperBefore = rig.chart.paperFurniture();
            assertTrue(rig.hold.fix(true));
            List<String> fixed = rig.lines();
            assertEquals(plain.size() + 1, fixed.size());
            assertEquals("Meridian kept fixed", fixed.get(fixed.size() - 1));
            assertTrue(rig.hold.clock(true));
            List<String> clock = rig.lines();
            assertEquals("Clock mode: read every 30 s", clock.get(clock.size() - 1));
            String spoken = rig.chart.renderedFurniture().get(0).owned().furniture().spoken();
            assertTrue(spoken.endsWith("The meridian is kept through the centre of the"
                    + " chart. Clock mode is on; dragging and zooming are held."), spoken);
            // Paper: no control, no session line, the same frozen sentence.
            var paper = rig.chart.paperFurniture();
            assertNull(paper.get(0).box().action());
            assertEquals(paperBefore.get(0).box().lines().size(),
                    paper.get(0).box().lines().size());
            assertEquals("The chart is frozen at this instant.", paper.get(0).box().lines()
                    .get(paper.get(0).box().lines().size() - 1));
            assertFalse(paper.get(0).box().lines().contains("Meridian kept fixed"));
            // And the plain offer's paper is the same box, line for line.
            assertEquals(PlaceAndTimeFurniture.box(rig.module.observer(), rig.said).lines(),
                    paper.get(0).box().lines().subList(0, 3));
        });
    }

    @Test
    void theBoxSpeaksNorwegianToo() throws Exception {
        onTheEventThread(() -> {
            Rig rig = new Rig("nb-NO");
            assertEquals("Sentrer på senit", rig.controls().get(1).action().label());
            assertTrue(rig.hold.fix(true));
            assertTrue(rig.hold.clock(true));
            List<String> lines = rig.lines();
            assertEquals("Meridianen holdes fast", lines.get(lines.size() - 2));
            assertEquals("Klokkemodus: leses hvert 30. s", lines.get(lines.size() - 1));
        });
    }
}
