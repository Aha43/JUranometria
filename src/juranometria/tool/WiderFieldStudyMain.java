package juranometria.tool;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.Locale;

import juranometria.app.Atlas;
import juranometria.sheet.SheetRecorder;
import juranometria.chart.ChartScene;
import juranometria.chart.ChartViewState;
import juranometria.chart.SkyPosition;
import juranometria.chart.StarSizePolicy;
import juranometria.render.ChartOptions;
import juranometria.render.ChartPalette;
import juranometria.render.ChartRenderer;

/**
 * A fingerprint of every page the released atlas could draw
 * (Sprint 29, issue #284).
 *
 * <p>The gate that chose the 42-degree sheet step promised the
 * 1-36 degree atlas would stay byte-identical. That is a claim about
 * pixels, and only pixels can settle it: this renders each released
 * field step through the production assembler and renderer and
 * hashes what comes out.
 *
 * <p>The whole file - provenance and all - is emitted from here
 * rather than hand-kept beside it, so regenerating cannot silently
 * drop the header that says where the numbers came from (the lesson
 * of the ecliptic oracle, PR #276).
 */
public final class WiderFieldStudyMain {

    /** English, stated: a study says which language it renders (#350). */
    private static final juranometria.project.PageWords ENGLISH =
            juranometria.ui.language.PageText.in(juranometria.ui.language.InterfaceText.forLanguage("en"));

    private WiderFieldStudyMain() {
    }

    /** The steps the atlas offered before the sheet step was added. */
    private static final double[] RELEASED_FIELDS =
            {36.0, 24.0, 18.0, 12.0, 8.0, 6.0, 4.0, 3.0, 2.0, 1.0};

    /**
     * Four centres the atlas treats differently: the released
     * default, an equatorial page, a near-polar page whose corners
     * the projection constrains, and the RA seam.
     */
    private static final double[][] CENTRES = {
            {10.684708, 41.268750}, {83.0, 0.0},
            {0.0, 89.0}, {359.9, 0.0}};

    private static final int WIDE = 900;
    private static final int HIGH = 700;

    /** The commit the rows were first taken from. */
    private static final String RELEASED_AT = "9ffc9e3";

    /**
     * What a page's pixels depend on besides this repository. Two
     * machines rasterise the same geometry differently - fonts,
     * antialiasing, the JDK's own 2D pipeline - so the pixel column
     * is only an oracle on the platform that recorded it, and says
     * which one that was.
     */
    public static String platform() {
        // Every part of this has been seen to move rasterisation: the
        // OS and its version (the font stack, font versions, hinting),
        // the architecture, and the exact JDK build (the 2D pipeline
        // itself). A coarser key would let a byte comparison run
        // between environments that legitimately differ - two macOS
        // releases, or two JDK 21 builds (PR #289 review).
        return System.getProperty("os.name") + " "
                + System.getProperty("os.version") + "/"
                + System.getProperty("os.arch") + "/"
                + System.getProperty("java.vendor") + " "
                + System.getProperty("java.runtime.version");
    }

    public static void main(String[] args) throws Exception {
        StringBuilder out = new StringBuilder();
        out.append("# Released page renders, hashed\n\n");
        out.append("What this file is: a fingerprint of every page the"
                + " atlas could draw\nbefore the 42-degree sheet step"
                + " was added, so that adding it can be\nshown to have"
                + " changed none of them.\n\n");
        out.append("The gate that chose the step"
                + " (docs/decisions/printable-chart.md)\npromised the"
                + " 1-36 degree atlas would stay byte-identical. That"
                + " is a\nclaim about pixels, and only pixels can"
                + " settle it.\n\n");
        out.append("## How this was made\n\n");
        out.append("Each row carries three digests, and they are not"
                + " interchangeable.\n\n");
        out.append("**marks** is what the renderer decided to draw and"
                + " where: every star\nand deep-sky mark, its subject,"
                + " its centre and its reach.\n\n");
        out.append("**ink** is every shape it then drew or filled,"
                + " with that shape's own\ncoordinates, its colour and"
                + " its stroke width. It sees the grid, the"
                + "\nconstellation boundaries and figures, and the"
                + " chart ground - none of which\nmarks can reach."
                + " It stops at text, and the boundary is font"
                + " metrics:\nthey place a label and decide whether it"
                + " fits, so both where the labels\nare and which ones"
                + " there are may legitimately differ between"
                + " machines.\n\n");
        out.append("Both of those are arithmetic, so they hold on any"
                + " machine, and the test\nchecks them everywhere."
                + " **pixels** is the rasterised page - every label"
                + " the\nother two leave out, and every pixel of"
                + " everything they cover. It depends\non the font"
                + " stack and the JDK's own 2D pipeline, so it is an"
                + " oracle only\non the exact platform named below -"
                + " OS and version, architecture, and JDK\nbuild - and"
                + " the test skips it out loud anywhere else rather"
                + " than\npretending.\n\n");

        out.append("Every released field step, at four centres that"
                + " exercise the cases\nthe atlas treats differently -"
                + " the M31 default, Orion on the\nequator, a"
                + " near-polar page, and the RA seam - on both chart"
                + " grounds,\n" + WIDE + " x " + HIGH + ", stars to V"
                + " 8.0. Each page is rendered through the\nproduction"
                + " SceneAssembler and ChartRenderer, and both digests"
                + " are\nSHA-256, recorded to their first eight"
                + " bytes.\n\n");
        out.append("Generated from commit " + RELEASED_AT + ", the"
                + " merge of PR #288 - the last\ncommit before the step"
                + " was added, and the code released as 1.9.0.\n"
                + "juranometria.tool.WiderFieldStudyMain regenerates"
                + " the same table\nfrom whatever is checked out; a row"
                + " that no longer matches is a\nreleased page that has"
                + " changed.\n\n");
        out.append("The pixel column was re-recorded once, at Sprint"
                + " 31's issue #314, when\nthe label families moved to"
                + " the shared placement decision: 46 of the 80"
                + "\nrows draw their text somewhere else. The marks"
                + " and ink columns did not\nmove at all, which is the"
                + " useful half of the statement - nothing but text"
                + "\nchanged on any released page - and"
                + " `released-text.txt` beside this file lists\nwhich"
                + " label moved where, one line each.\n\n");
        out.append("## The rows\n\n");
        // The two digests the study itself calls arithmetic stay
        // here, where the contract pins their bytes on any machine.
        // The pixel digest is the rasterised page, which the study
        // itself calls an oracle only on the platform named in it -
        // so it is recorded beside this rather than pinned here
        // (#315).
        out.append("field  ra           dec          ground "
                + " marks             ink\n");
        StringBuilder observed = new StringBuilder();
        PlatformEvidence.preface(observed,
                "Released pages, rasterised on one machine",
                "Sprint 29, issue #288; classified in Sprint 31,"
                        + " issue #315.");
        observed.append("The pixel digest of every released page. It"
                + " is an oracle on this exact\nplatform and nowhere"
                + " else: every label the mark and ink digests leave"
                + " out,\nand every pixel of everything they cover,"
                + " comes out of a font stack and a\n2D pipeline. The"
                + " report beside this one carries the two digests"
                + " that are\narithmetic and hold anywhere.\n\n");
        observed.append("field  ra           dec          ground "
                + " pixels\n");

        ChartRenderer renderer = new ChartRenderer(StarSizePolicy.DEFAULT, ENGLISH);
        for (double field : RELEASED_FIELDS) {
            for (double[] centre : CENTRES) {
                for (boolean black : new boolean[] {false, true}) {
                    out.append(String.format(Locale.ROOT,
                            "%-6.0f %-12.6f %-12.6f %-7s %-17s %s%n",
                            field, centre[0], centre[1],
                            black ? "black" : "paper",
                            markFingerprint(renderer, centre, field),
                            inkFingerprint(centre, field, black)));
                    observed.append(String.format(Locale.ROOT,
                            "%-6.0f %-12.6f %-12.6f %-7s %s%n",
                            field, centre[0], centre[1],
                            black ? "black" : "paper",
                            fingerprint(renderer, centre, field,
                                    black)));
                }
            }
        }
        System.out.print(out);
        PlatformEvidence.write(observed,
                "docs/studies/wider-field/platform.md");
    }

    /**
     * The first eight bytes of a page's <em>ink</em> digest: every
     * shape the renderer drew or filled, with its own coordinates,
     * its colour and its stroke width.
     *
     * <p>This is what the pixel digest was reaching for, taken
     * before rasterisation instead of after, so it holds on any
     * machine. It sees the grid, the constellation boundaries and
     * figures and the chart ground, none of which the mark digest
     * can reach.
     *
     * <p>It stops at text, and the boundary is font metrics: they
     * place a label and they decide whether it fits, so both where
     * the labels are and which ones there are can differ between
     * machines. Anything a metric touched belongs to the pixel
     * digest, on the one platform where pixels mean anything.
     */
    public static String inkFingerprint(double[] centre, double field,
                                        boolean black) throws Exception {
        SheetRecorder recorder = new SheetRecorder(WIDE, HIGH);
        new ChartRenderer(StarSizePolicy.DEFAULT, ENGLISH).render(recorder,
                scene(centre, field),
                black ? ChartOptions.DEFAULTS.withPalette(
                        ChartPalette.BLACK_SKY) : ChartOptions.DEFAULTS);

        // The title block is a panel sized to its own text, so its
        // rectangle is a font-metrics measurement wearing a shape's
        // clothes: 258 px wide here, 284 px on the CI image, for the
        // same chart (PR #289, third round). It is named and skipped
        // rather than quietly widening the tolerance - the pixel
        // digest still covers it where pixels mean anything.
        //
        // Measured through the recorder that drew it (#740): a
        // recording's title block makes room for the outlines paper
        // draws, so an image's metrics would name a rectangle this
        // recording never had.
        java.awt.Rectangle titleBlock = new ChartRenderer(juranometria.chart.StarSizePolicy.DEFAULT, ENGLISH).titleBlockLayout(
                recorder, scene(centre, field));

        StringBuilder ink = new StringBuilder();
        int skipped = 0;
        for (SheetRecorder.Drawn drawn : recorder.drawn()) {
            if (titleBlock != null && drawn.shape().getBounds2D()
                    .getBounds().equals(titleBlock)) {
                skipped++;
                continue;
            }
            ink.append(drawn.filled() ? "fill " : "draw ")
                    .append(Integer.toHexString(drawn.colour().getRGB()))
                    .append(' ')
                    .append(String.format(Locale.ROOT, "%.4f",
                            drawn.stroke() == null ? 0.0
                                    : drawn.stroke().width()))
                    .append(' ')
                    .append(pathOf(drawn.shape()))
                    .append('\n');
        }
        if (skipped != 2) {
            // The fill and the outline, and nothing else. If the
            // title block stops being two shapes this digest has
            // started skipping something it was not told to.
            throw new IllegalStateException("expected to skip the"
                    + " title block's fill and outline, skipped "
                    + skipped);
        }

        // Text is deliberately absent. Not only its placement: which
        // labels a page carries is decided partly by what fits, and
        // what fits is a font-metrics question, so the set of runs
        // can legitimately differ between machines (CI on PR #289).
        // Labels are covered by the pixel digest, on the one platform
        // where pixels mean anything.
        return digest(ink.toString()
                .getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** A shape as its own coordinates, to four decimals of a pixel. */
    private static String pathOf(java.awt.Shape shape) {
        StringBuilder path = new StringBuilder();
        double[] segment = new double[6];
        for (java.awt.geom.PathIterator each = shape.getPathIterator(null);
                !each.isDone(); each.next()) {
            int kind = each.currentSegment(segment);
            path.append(kind);
            int points = switch (kind) {
                case java.awt.geom.PathIterator.SEG_QUADTO -> 4;
                case java.awt.geom.PathIterator.SEG_CUBICTO -> 6;
                case java.awt.geom.PathIterator.SEG_CLOSE -> 0;
                default -> 2;
            };
            for (int i = 0; i < points; i++) {
                path.append(String.format(Locale.ROOT, " %.4f", segment[i]));
            }
            path.append(';');
        }
        return path.toString();
    }

    /**
     * The first eight bytes of a page's <em>geometry</em> digest:
     * what the renderer decided to draw and where, before anything
     * was rasterised.
     */
    public static String markFingerprint(ChartRenderer renderer,
                                         double[] centre, double field)
            throws Exception {
        StringBuilder marks = new StringBuilder();
        for (ChartRenderer.DrawnMark mark
                : renderer.drawnMarks(scene(centre, field),
                        ChartOptions.DEFAULTS)) {
            marks.append(String.format(Locale.ROOT, "%s %s %.4f %.4f %.4f%n",
                    mark.kind(),
                    mark.star() != null ? mark.star().id()
                            : mark.deepSky().id(),
                    mark.centre().x(), mark.centre().y(), mark.reach()));
        }
        return digest(marks.toString()
                .getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static ChartScene scene(double[] centre, double field) {
        return Atlas.assembler().assemble(
                new ChartViewState(
                        new SkyPosition(centre[0], centre[1]), field, 8.0),
                WIDE, HIGH);
    }

    /** The first eight bytes of a page's pixel digest. */
    public static String fingerprint(ChartRenderer renderer, double[] centre,
                              double field, boolean black)
            throws Exception {
        ChartScene scene = scene(centre, field);
        ChartOptions options = black
                ? ChartOptions.DEFAULTS.withPalette(ChartPalette.BLACK_SKY)
                : ChartOptions.DEFAULTS;

        BufferedImage image =
                new BufferedImage(WIDE, HIGH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            renderer.render(g, scene, options);
        } finally {
            g.dispose();
        }

        int[] pixels = image.getRGB(0, 0, WIDE, HIGH, null, 0, WIDE);
        ByteBuffer buffer = ByteBuffer.allocate(pixels.length * 4);
        for (int pixel : pixels) {
            buffer.putInt(pixel);
        }
        return digest(buffer.array());
    }

    private static String digest(byte[] bytes) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            hex.append(String.format(Locale.ROOT, "%02x", digest[i]));
        }
        return hex.toString();
    }
}
