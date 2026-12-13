package juranometria.sheet;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.List;

import org.junit.jupiter.api.Test;

import juranometria.app.Atlas;
import juranometria.chart.ChartViewState;
import juranometria.chart.SkyPosition;
import juranometria.chart.StarSizePolicy;
import juranometria.render.ChartOptions;
import juranometria.render.ChartRenderer;
import juranometria.render.PaperText;
import juranometria.ui.language.InterfaceText;
import juranometria.ui.language.PageText;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The title block's frame holds its words on paper (Sprint 62, issue
 * #740, repaired in #735).
 *
 * <p>7.0.0 sized the frame from the screen's metrics and the PDF
 * writer filled it with glyph outlines about two per cent wider: the
 * last word of the Norwegian facts line crossed the border, and the
 * English one reached it. Held here against the measure the PDF
 * writer itself draws with, in both languages, and held on a sheet
 * only: the screen's block is what it was.
 */
class TitleBlockOnPaperTest {

    /** The view of the #734 audit: Hercules at a 36 degree field. */
    private static final ChartViewState HERCULES = new ChartViewState(
            new SkyPosition(246.2, 15.9), 36.0, 4.0, "Hercules", null);

    private static final int PADDING_PX = 8;

    private static PageText words(String language) {
        return PageText.in(InterfaceText.forLanguage(language));
    }

    @Test
    void theFrameHoldsEveryLineAsThePdfWriterDrawsIt() {
        for (String language : new String[] {"en", "nb-NO"}) {
            PageText words = words(language);
            SheetRecording sheet = ChartSheet.record(
                    Atlas.assembler()::assemble, HERCULES,
                    ChartOptions.DEFAULTS, ChartRenderer.ReferenceLayer.NONE,
                    PaperSize.A4, words);
            Rectangle frame = frameOn(sheet, words);

            // The frame the renderer reports is the frame it drew.
            assertTrue(sheet.recorder().operations().stream()
                            .filter(SheetRecorder.Drawn.class::isInstance)
                            .map(SheetRecorder.Drawn.class::cast)
                            .anyMatch(drawn -> !drawn.filled()
                                    && drawn.shape().getBounds()
                                            .equals(frame)),
                    language + ": the reported frame " + frame
                            + " is the one on the sheet");

            List<SheetRecorder.Text> lines = sheet.recorder().operations()
                    .stream()
                    .filter(SheetRecorder.Text.class::isInstance)
                    .map(SheetRecorder.Text.class::cast)
                    .filter(text -> frame.contains(text.x(), text.y()))
                    .toList();
            assertEquals(3, lines.size(),
                    language + ": the block's three lines");
            for (SheetRecorder.Text line : lines) {
                double right = line.x()
                        + PaperText.width(line.font(), line.text());
                assertTrue(right <= frame.getMaxX() - PADDING_PX,
                        language + ": \"" + line.text() + "\" ends at "
                                + right + " as outlines, and the frame's"
                                + " padding begins at "
                                + (frame.getMaxX() - PADDING_PX));
            }
        }
    }

    @Test
    void theScreenKeepsTheBlockItHad() {
        PageText words = words("nb-NO");
        SheetRecording sheet = ChartSheet.record(
                Atlas.assembler()::assemble, HERCULES,
                ChartOptions.DEFAULTS, ChartRenderer.ReferenceLayer.NONE,
                PaperSize.A4, words);
        FontMetrics screen = ChartRenderer.TextMetrics.offscreen().labels();
        assertFalse(PaperText.onPaper(screen),
                "an off-screen image's metrics are not a sheet's");
        ChartRenderer renderer =
                new ChartRenderer(StarSizePolicy.DEFAULT, words);
        Rectangle onScreen = renderer.titleBlockLayout(screen,
                sheet.scene());
        // Sized from the screen's own measure and nothing else: the
        // widest line plus the padding on both sides.
        int widest = renderer.titleBlockLines(sheet.scene()).stream()
                .mapToInt(screen::stringWidth).max().orElseThrow();
        assertEquals(widest + 2 * PADDING_PX, onScreen.width,
                "the screen's block is as wide as the screen measures");
        // Never narrower than the screen's, and not required to be
        // wider: whether outlines need more room than the screen's
        // metrics give is the machine's fonts' business. They do on
        // the Mac this was written on and do not on CI's runner,
        // where this line once demanded "wider" and failed (PR #744).
        assertTrue(frameOn(sheet, words).width >= onScreen.width,
                "and paper's frame is never narrower than the screen's"
                        + " block: " + frameOn(sheet, words).width
                        + " against " + onScreen.width);
    }

    private static Rectangle frameOn(SheetRecording sheet, PageText words) {
        Graphics paper = sheet.recorder().create();
        try {
            FontMetrics metrics = paper.getFontMetrics(
                    new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            assertTrue(PaperText.onPaper(metrics),
                    "a sheet's metrics say they are a sheet's");
            return new ChartRenderer(StarSizePolicy.DEFAULT, words)
                    .titleBlockLayout(metrics, sheet.scene());
        } finally {
            paper.dispose();
        }
    }
}
