package juranometria.ui;

import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;

import juranometria.chart.ChartViewport;
import juranometria.project.PanSolver;
import juranometria.project.PixelPoint;
import juranometria.project.PlanePoint;

/**
 * Direct wheel navigation per docs/decisions/pointer-zoom.md
 * (issue #125): the sky beneath the pointer stays beneath the
 * pointer as the wheel steps the field through the discrete
 * sequence. Rotation toward the reader zooms out; one notch is one
 * step; high-resolution trackpad rotations accumulate until a whole
 * step is due (the remainder is kept, and a direction reversal
 * discards the opposing remainder). Events over the paper are
 * consumed - including at sequence ends and refused pointers, where
 * the wheel honestly does nothing - while events over letterbox
 * chrome are left alone: an anchored gesture with no anchor refuses,
 * it does not guess. Every accepted step is the controller's atomic
 * pointer-zoom transition with its reviewed acceptance contract.
 *
 * <p>While the {@link ZoomLock} is locked (issue #428), a wheel or
 * trackpad event over the paper is consumed and does nothing, and any
 * banked remainder is dropped, so unlocking never releases a step the
 * reader made while locked. This is the only continuous pointer route
 * to the field: AWT delivers trackpad scrolling as wheel events, and
 * the atlas listens to no gesture or magnification.
 */
public final class ZoomInteraction implements MouseWheelListener {

    private final ChartComponent chart;
    private final ChartViewController controller;
    private final ZoomLock lock;
    private double accumulated;

    private ZoomInteraction(ChartComponent chart,
                            ChartViewController controller,
                            ZoomLock lock) {
        this.chart = chart;
        this.controller = controller;
        this.lock = lock;
    }

    /** What holds the page; nothing until told (#770). */
    private ViewHold hold = ViewHold.NONE;

    /**
     * Names what holds the page (#770, rulings M-7 and M-11 on #764):
     * kept on a line, a step keeps the page centre; held, the wheel
     * visibly does nothing.
     */
    public void holdWith(ViewHold hold) {
        if (hold == null) {
            throw new IllegalArgumentException("a hold, or ViewHold.NONE");
        }
        this.hold = hold;
    }

    /** Installs wheel zoom on the chart, never locked; returns it. */
    public static ZoomInteraction install(ChartComponent chart,
                                          ChartViewController controller) {
        return install(chart, controller, new ZoomLock());
    }

    /** Installs wheel zoom that the given lock can stop (#428). */
    public static ZoomInteraction install(ChartComponent chart,
                                          ChartViewController controller,
                                          ZoomLock lock) {
        if (lock == null) {
            throw new IllegalArgumentException(
                    "a zoom lock, unlocked or not, is required");
        }
        ZoomInteraction interaction =
                new ZoomInteraction(chart, controller, lock);
        chart.addMouseWheelListener(interaction);
        return interaction;
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent event) {
        if (!chart.isOnPaper(event.getPoint())) {
            // Letterbox chrome: no anchor, no zoom, event not consumed.
            return;
        }
        var scene = chart.scene();
        if (scene == null) {
            return;
        }
        event.consume();
        if (controller.state().wholeSky()) {
            // The whole sky (#687, R-9): the wheel visibly does nothing,
            // and nothing is banked for later.
            accumulated = 0.0;
            return;
        }
        if (hold.held()) {
            // Held (#770, M-11): the wheel visibly does nothing, and
            // nothing is banked for later.
            accumulated = 0.0;
            return;
        }
        if (lock.locked()) {
            // Locked: the wheel visibly does nothing, and nothing is
            // banked for later.
            accumulated = 0.0;
            return;
        }
        double rotation = event.getPreciseWheelRotation();
        if (rotation == 0.0) {
            return;
        }
        if (accumulated != 0.0
                && Math.signum(rotation) != Math.signum(accumulated)) {
            // A direction reversal discards the opposing remainder.
            accumulated = 0.0;
        }
        accumulated += rotation;

        // The pointer's WINDOW pixel is fixed through the burst, but
        // everything derived from it is re-read per step: an accepted
        // step reassembles the scene synchronously, and a field change
        // can re-cap the paper height and move the letterbox offset -
        // stale geometry would anchor the next notch against a page
        // that no longer exists (PR #129 review, P1). A step that
        // shrinks the paper out from under the pointer ends the burst:
        // chrome anchors nothing.
        while (Math.abs(accumulated) >= 1.0) {
            boolean zoomIn = accumulated < 0.0;
            accumulated -= Math.copySign(1.0, accumulated);
            if (!chart.isOnPaper(event.getPoint())) {
                // Defence in depth: unreachable in practice, because
                // any pointer close enough to the window edge to be
                // stranded by a re-capped paper anchors sky at plane
                // offsets the acceptance contract already refuses as
                // ambiguous (measured while testing PR #129's P1) -
                // but a burst must never anchor into chrome even if a
                // future policy loosens that.
                accumulated = 0.0;
                return;
            }
            var viewport = chart.scene().viewport();
            PixelPoint pixel = new PixelPoint(event.getPoint().x,
                    event.getPoint().y - chart.pageOffsetY());
            // The state's own projection, not the default one. Built
            // without it, this asked where the pointer was on a
            // gnomonic page while the reader was looking at another,
            // and the chart zoomed towards the wrong star.
            PlanePoint pointer = PanSolver.planeFromPixel(new ChartViewport(
                    controller.state().centre(),
                    controller.state().fieldWidthDegrees(),
                    viewport.widthPx(), viewport.heightPx(),
                    controller.state().projection()), pixel);
            if (hold.alongTheLine()) {
                // Kept on a line (#770, M-7): the step is about the page
                // centre, so the centre cannot leave the line.
                pointer = new PlanePoint(0.0, 0.0);
            }
            controller.zoomAt(pointer, zoomIn, viewport.widthPx(),
                    viewport.heightPx());
            // A refusal (bound, infeasible pointer, coverage) consumes
            // the notch like any other: the wheel visibly does nothing
            // rather than banking movement for a surprise later.
        }
    }

    /** The accumulated fractional rotation; for tests. */
    double accumulatedRotation() {
        return accumulated;
    }
}
