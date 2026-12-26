package juranometria.ui;

import java.awt.Cursor;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

import javax.swing.SwingUtilities;

import juranometria.chart.SkyPosition;
import juranometria.project.PanSolver;
import juranometria.project.PixelPoint;
import juranometria.project.PlanePoint;

/**
 * Direct grab-to-pan for the atlas page, per
 * docs/decisions/pan-navigation.md: press on the paper, and the sky
 * position under the pointer at press time follows the hand - anchored
 * to the press-time grab for the whole gesture, solved exactly by
 * {@link PanSolver} through the controller's single atomic pan
 * transition per event, synchronously on the EDT (the measured
 * decision; AWT's native drag coalescing is the backstop).
 *
 * A press only begins a gesture on the paper page itself - the
 * letterboxed surround is chrome, not sky - and only with the primary
 * button. Movement below the decided four-pixel threshold is a click
 * or jitter and never reaches the controller. Once live, a gesture
 * follows the pointer beyond the paper and the window (every finite
 * plane point has a pre-image) until the button releases; release,
 * wherever it happens, always ends the gesture and restores the
 * cursor, so no stuck drag state can survive.
 */
public final class PanInteraction extends MouseAdapter {

    /** Device pixels of movement separating a drag from a click. */
    static final int DRAG_THRESHOLD_PX = 4;

    private final ChartComponent chart;
    private final ChartViewController controller;
    private final PointerDrag drag;
    private final Cursor openHand;
    private final Cursor closedHand;

    /** Gesture state; null when no primary press is live. */
    private Point pressPoint;
    private SkyPosition grabbed;
    private boolean dragging;
    /**
     * The mode this gesture uses, read at the press (#691, C-2): a mode
     * chosen mid-drag, or Shift pressed or released mid-drag, changes
     * nothing until the next press.
     */
    private PointerDrag.Mode gestureMode = PointerDrag.Mode.FREE;
    /** Shift was held at the press of a free drag: its axis is decided at the threshold. */
    private boolean axisPending;

    private PanInteraction(ChartComponent chart, ChartViewController controller,
                           PointerDrag drag) {
        this.chart = chart;
        this.controller = controller;
        this.drag = drag;
        this.openHand = handCursor(false);
        this.closedHand = handCursor(true);
    }

    /** What holds the page; nothing until told (#770). */
    private ViewHold hold = ViewHold.NONE;
    /** Whether the live gesture is read on the centre column (#770, M-6). */
    private boolean gestureAlong;

    /**
     * Names what holds the page (#770, rulings M-6 and M-11 on #764):
     * kept on a line, a drag is read on the page's centre column and its
     * sideways part ignored, whatever the pointer mode but Locked; held,
     * no drag pans.
     */
    public void holdWith(ViewHold hold) {
        if (hold == null) {
            throw new IllegalArgumentException("a hold, or ViewHold.NONE");
        }
        this.hold = hold;
    }

    /** Installs grab-to-pan on the chart, free as it always was. */
    public static PanInteraction install(ChartComponent chart,
                                         ChartViewController controller) {
        return install(chart, controller, new PointerDrag());
    }

    /**
     * Installs grab-to-pan on the chart, each drag constrained as
     * {@code drag} says at its press (#691).
     */
    public static PanInteraction install(ChartComponent chart,
                                         ChartViewController controller,
                                         PointerDrag drag) {
        if (chart == null || controller == null || drag == null) {
            throw new IllegalArgumentException(
                    "chart, controller and pointer drag are required");
        }
        PanInteraction interaction = new PanInteraction(chart, controller, drag);
        chart.addMouseListener(interaction);
        chart.addMouseMotionListener(interaction);
        // The cancellation contract: a gesture whose release the chart
        // can never receive - the chart hidden or removed mid-drag, or
        // its window deactivated (the platform switching applications) -
        // is cancelled through the same gesture-ending path as a
        // release, restoring the default cursor. The next hover offers
        // the open hand again.
        chart.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentHidden(java.awt.event.ComponentEvent event) {
                interaction.cancelGesture();
            }
        });
        chart.addHierarchyListener(event -> {
            if ((event.getChangeFlags()
                    & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0
                    && !chart.isShowing()) {
                interaction.cancelGesture();
            }
        });
        java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addPropertyChangeListener("activeWindow", event -> {
                    if (event.getNewValue() == null
                            || (chart.isShowing() && event.getNewValue()
                                    != SwingUtilities.getWindowAncestor(chart))) {
                        interaction.cancelGesture();
                    }
                });
        // The chart's own words, taken from the component rather
        // than resolved here: what a reader is told about moving the
        // page is in the same language as the page (#350).
        chart.getAccessibleContext().setAccessibleDescription(
                chart.words().chartInstructions());
        // A constrained or locked drag is said with the page (#691, C-5);
        // free says nothing, so the released page's words are unchanged.
        drag.onChange(mode -> chart.setPointerNote(
                chart.words().pointerDragNote(mode.token())));
        return interaction;
    }

    /**
     * Ends a live gesture without a release: clears the press state and
     * restores the default cursor. Idempotent; safe with no gesture.
     */
    void cancelGesture() {
        if (pressPoint == null) {
            return;
        }
        pressPoint = null;
        grabbed = null;
        dragging = false;
        chart.setCursor(Cursor.getDefaultCursor());
    }

    @Override
    public void mousePressed(MouseEvent event) {
        if (!SwingUtilities.isLeftMouseButton(event)) {
            return;
        }
        // Nothing to grab where there is no sky. A press on the paper
        // around a globe's limb is not a drag that goes wrong later;
        // it is a press on nothing (#301).
        // Locked (#691, C-1): no drag pans. The press is still the
        // click's, which the selection interaction answers on release.
        if (drag.mode() == PointerDrag.Mode.LOCKED || hold.held()) {
            return;
        }
        var under = skyUnder(event.getPoint());
        if (under.isEmpty()) {
            return;
        }
        gestureAlong = hold.alongTheLine();
        if (gestureAlong) {
            // Kept on a line (#770, M-6): the grab is the sky on the
            // centre column at the press's height, so the drag moves the
            // centre along the column and nowhere else.
            var scene = chart.scene();
            under = PanSolver.skyAt(scene.viewport(), PanSolver.planeFromPixel(
                    scene.viewport(), new PixelPoint(scene.viewport().widthPx() / 2.0,
                            pagePixel(event.getPoint()).y())));
            if (under.isEmpty()) {
                return;
            }
        }
        pressPoint = event.getPoint();
        grabbed = under.get();
        dragging = false;
        gestureMode = drag.mode();
        axisPending = gestureMode == PointerDrag.Mode.FREE && event.isShiftDown();
    }

    @Override
    public void mouseDragged(MouseEvent event) {
        if (pressPoint == null) {
            return;
        }
        if (!dragging) {
            if (event.getPoint().distance(pressPoint) < DRAG_THRESHOLD_PX) {
                return;
            }
            dragging = true;
            chart.setCursor(closedHand);
            if (axisPending) {
                // Shift held at the press: this drag keeps to the axis of
                // its first real movement, decided once (C-2).
                gestureMode = PointerDrag.modeFor(PointerDrag.dominant(
                        pagePixel(pressPoint), pagePixel(event.getPoint())));
                axisPending = false;
            }
        }
        var scene = chart.scene();
        if (scene == null) {
            return;
        }
        if (gestureAlong) {
            if (!hold.alongTheLine()) {
                // The line was let go mid-gesture: the gesture ends.
                cancelGesture();
                return;
            }
            PlanePoint along = PanSolver.planeFromPixel(scene.viewport(),
                    new PixelPoint(scene.viewport().widthPx() / 2.0,
                            pagePixel(event.getPoint()).y()));
            PanSolver.solveCentre(controller.state().projection(), grabbed, along,
                    controller.state().centre()).centre().ifPresent(hold::dragTo);
            return;
        }
        // The pixel the grabbed sky stands under: the pointer's, or its
        // column on the press row, or its row on the press column - a
        // statement about the screen, never about the sky (#691).
        var pixel = PointerDrag.target(gestureMode, pagePixel(pressPoint),
                pagePixel(event.getPoint()));
        if (pixel.isEmpty()) {
            return;
        }
        // planeFromPixel depends on page size and field only - both fixed
        // during a gesture - so the press-time grab plus the current
        // pointer fully determine the solve, whatever the centre now is.
        PlanePoint target = PanSolver.planeFromPixel(scene.viewport(), pixel.get());
        controller.pan(grabbed, target);
    }

    @Override
    public void mouseReleased(MouseEvent event) {
        pressPoint = null;
        grabbed = null;
        dragging = false;
        updateHoverCursor(event.getPoint());
    }

    @Override
    public void mouseMoved(MouseEvent event) {
        updateHoverCursor(event.getPoint());
    }

    @Override
    public void mouseEntered(MouseEvent event) {
        if (pressPoint == null) {
            updateHoverCursor(event.getPoint());
        }
    }

    @Override
    public void mouseExited(MouseEvent event) {
        if (pressPoint == null) {
            chart.setCursor(Cursor.getDefaultCursor());
        }
    }

    /** Whether a gesture is live past the threshold; for tests. */
    boolean dragging() {
        return dragging;
    }

    /**
     * The open hand where a grab can begin, and nowhere else.
     *
     * <p>On paper was the whole question until the globe, because
     * every page was sky to its corners. A globe page has a margin
     * around its disc that is paper and not sky, and the press
     * refuses to grab there - so a cursor that asked only about the
     * paper offered a gesture the next click would decline, which
     * reads as broken rather than as inert (review of PR #337).
     */
    private void updateHoverCursor(Point point) {
        // Locked offers no grab, so no hand (#691, C-1).
        chart.setCursor(drag.mode() != PointerDrag.Mode.LOCKED && !hold.held()
                && skyUnder(point).isPresent()
                ? openHand : Cursor.getDefaultCursor());
    }

    /**
     * The sky a grab at this component point would take hold of, or
     * empty where there is none.
     *
     * <p>The one place the question is answered, because the first
     * repair answered it twice and said in a comment that the two
     * could not disagree. They could, exactly as the hover rule had
     * already drifted from the press: two routes computing the same
     * thing agree until one of them is edited (review of PR #337).
     *
     * <p>So the hover asks whether there is an answer and the press
     * takes the answer itself. A change to what a page shows - a
     * different frame, a projection with another kind of edge, paper
     * that stops meaning what it means today - reaches both, or
     * neither.
     */
    private java.util.Optional<juranometria.chart.SkyPosition> skyUnder(
            Point point) {
        if (!chart.isOnPaper(point)) {
            return java.util.Optional.empty();
        }
        // Nothing to grab on the whole sky (#687, R-9): its central
        // meridian follows the observer, not the hand, so neither the
        // press nor the hover offers a drag.
        if (controller.state().wholeSky()) {
            return java.util.Optional.empty();
        }
        // Nor on a drawn furniture control (#259): a press there is the
        // control's, and the pointer there is the ordinary one.
        if (chart.furnitureActionAt(point.x, point.y - chart.pageOffsetY())
                .isPresent()) {
            return java.util.Optional.empty();
        }
        var scene = chart.scene();
        if (scene == null) {
            return java.util.Optional.empty();
        }
        return PanSolver.skyAt(scene.viewport(),
                PanSolver.planeFromPixel(scene.viewport(),
                        pagePixel(point)));
    }

    /** Component coordinates to page-pixel coordinates. */
    private PixelPoint pagePixel(Point point) {
        return new PixelPoint(point.x, point.y - chart.pageOffsetY());
    }

    /**
     * A restrained monochrome hand cursor drawn programmatically - an
     * open palm with fingers, or the closed grabbing fist - matching
     * the atlas's quiet ink. Falls back to the platform hand/move
     * cursors where custom cursors are unavailable.
     */
    private static Cursor handCursor(boolean closed) {
        try {
            Toolkit toolkit = Toolkit.getDefaultToolkit();
            java.awt.Dimension best = toolkit.getBestCursorSize(24, 24);
            if (best.width <= 0 || best.height <= 0) {
                throw new UnsupportedOperationException("no custom cursors");
            }
            BufferedImage image = new BufferedImage(best.width, best.height,
                    BufferedImage.TYPE_INT_ARGB);
            var g = image.createGraphics();
            try {
                g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new java.awt.Color(255, 255, 255, 220));
                g.setStroke(new java.awt.BasicStroke(3.5f,
                        java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND));
                drawHand(g, closed);
                g.setColor(new java.awt.Color(34, 34, 34));
                g.setStroke(new java.awt.BasicStroke(1.6f,
                        java.awt.BasicStroke.CAP_ROUND,
                        java.awt.BasicStroke.JOIN_ROUND));
                drawHand(g, closed);
            } finally {
                g.dispose();
            }
            return toolkit.createCustomCursor(image, new Point(11, 11),
                    closed ? "juranometria-closed-hand"
                            : "juranometria-open-hand");
        } catch (RuntimeException e) {
            return Cursor.getPredefinedCursor(closed
                    ? Cursor.MOVE_CURSOR : Cursor.HAND_CURSOR);
        }
    }

    private static void drawHand(java.awt.Graphics2D g, boolean closed) {
        if (closed) {
            g.drawRoundRect(6, 9, 11, 8, 6, 6);
            g.drawLine(9, 9, 9, 7);
            g.drawLine(12, 9, 12, 6);
            g.drawLine(15, 9, 15, 7);
        } else {
            g.drawRoundRect(7, 10, 9, 9, 5, 5);
            g.drawLine(8, 10, 8, 4);
            g.drawLine(11, 10, 11, 3);
            g.drawLine(14, 10, 14, 4);
            g.drawLine(16, 12, 19, 8);
        }
    }
}
