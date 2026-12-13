package juranometria.render;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.font.FontRenderContext;
import java.awt.font.LineMetrics;
import java.awt.geom.Rectangle2D;
import java.text.CharacterIterator;

/**
 * How wide words are on paper (Sprint 62, issues #740 and #735).
 *
 * <p>A sheet is laid out with the screen's font metrics - whole pixels
 * at the label size - so that its line breaking and collision policy
 * are the page's. The PDF writer then draws each label as the outlines
 * of its glyphs, measured in fractions and unhinted, and those are a
 * little wider: about two per cent for the title block's longest line
 * on the machine that measured it. A frame sized from the first and
 * filled by the second let its last word cross the border.
 *
 * <p>This is the one definition of the second measure. The PDF writer
 * takes its glyphs from {@link #OUTLINES}, and the title block, on a
 * sheet only, makes room for {@link #width}. Nothing else is measured
 * this way: screen pictures and the shared label layout keep the
 * metrics they have always had.
 */
public final class PaperText {

    private PaperText() {
    }

    /** The context the PDF writer's glyph outlines are made in. */
    public static final FontRenderContext OUTLINES =
            new FontRenderContext(null, true, true);

    /** The advance of the words as the PDF writer will draw them. */
    public static double width(Font face, String words) {
        return face.getStringBounds(words, OUTLINES).getWidth();
    }

    /** Whether these metrics were handed out by a sheet. */
    public static boolean onPaper(FontMetrics metrics) {
        return metrics instanceof Metrics;
    }

    /**
     * A sheet's font metrics: the screen's, answer for answer, and
     * known to be a sheet's. Every question is passed to the metrics
     * it wraps, so nothing a page measures changes by being asked
     * through here; only {@link PaperText#onPaper} can tell.
     */
    public static final class Metrics extends FontMetrics {

        private final FontMetrics screen;

        public Metrics(FontMetrics screen) {
            super(screen.getFont());
            this.screen = screen;
        }

        @Override public FontRenderContext getFontRenderContext() {
            return screen.getFontRenderContext();
        }
        @Override public int getLeading() { return screen.getLeading(); }
        @Override public int getAscent() { return screen.getAscent(); }
        @Override public int getDescent() { return screen.getDescent(); }
        @Override public int getHeight() { return screen.getHeight(); }
        @Override public int getMaxAscent() { return screen.getMaxAscent(); }
        @Override public int getMaxDescent() {
            return screen.getMaxDescent();
        }
        @Override public int getMaxAdvance() {
            return screen.getMaxAdvance();
        }
        @Override public int charWidth(int codePoint) {
            return screen.charWidth(codePoint);
        }
        @Override public int charWidth(char ch) {
            return screen.charWidth(ch);
        }
        @Override public int stringWidth(String str) {
            return screen.stringWidth(str);
        }
        @Override public int charsWidth(char[] data, int off, int len) {
            return screen.charsWidth(data, off, len);
        }
        @Override public int bytesWidth(byte[] data, int off, int len) {
            return screen.bytesWidth(data, off, len);
        }
        @Override public int[] getWidths() { return screen.getWidths(); }
        @Override public boolean hasUniformLineMetrics() {
            return screen.hasUniformLineMetrics();
        }
        @Override public LineMetrics getLineMetrics(String str,
                                                    Graphics context) {
            return screen.getLineMetrics(str, context);
        }
        @Override public LineMetrics getLineMetrics(String str, int begin,
                                                    int limit,
                                                    Graphics context) {
            return screen.getLineMetrics(str, begin, limit, context);
        }
        @Override public LineMetrics getLineMetrics(char[] chars, int begin,
                                                    int limit,
                                                    Graphics context) {
            return screen.getLineMetrics(chars, begin, limit, context);
        }
        @Override public LineMetrics getLineMetrics(CharacterIterator ci,
                                                    int begin, int limit,
                                                    Graphics context) {
            return screen.getLineMetrics(ci, begin, limit, context);
        }
        @Override public Rectangle2D getStringBounds(String str,
                                                     Graphics context) {
            return screen.getStringBounds(str, context);
        }
        @Override public Rectangle2D getStringBounds(String str, int begin,
                                                     int limit,
                                                     Graphics context) {
            return screen.getStringBounds(str, begin, limit, context);
        }
        @Override public Rectangle2D getStringBounds(char[] chars, int begin,
                                                     int limit,
                                                     Graphics context) {
            return screen.getStringBounds(chars, begin, limit, context);
        }
        @Override public Rectangle2D getStringBounds(CharacterIterator ci,
                                                     int begin, int limit,
                                                     Graphics context) {
            return screen.getStringBounds(ci, begin, limit, context);
        }
        @Override public Rectangle2D getMaxCharBounds(Graphics context) {
            return screen.getMaxCharBounds(context);
        }
    }
}
