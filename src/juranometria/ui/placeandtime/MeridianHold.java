package juranometria.ui.placeandtime;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import juranometria.chart.ChartViewState;
import juranometria.chart.SkyPosition;
import juranometria.meridian.MeridianModule;
import juranometria.sky.LocalSky;
import juranometria.sky.MeridianAlignment;
import juranometria.ui.ChartViewController;
import juranometria.ui.ViewHold;

/**
 * <em>Keep meridian fixed</em> and <em>Clock mode</em> (issue #770, the
 * rulings M-3 to M-15 on #764 in
 * {@code docs/decisions/meridian-clock.md}).
 *
 * <p><strong>Keep meridian fixed.</strong> The session's alone: off at
 * every launch, never stored. Turning it on slides the page centre onto
 * the drawn meridian of date at the centre's own declination. From then
 * on the centre's place <em>along the meridian</em> is held: whenever the
 * chart's time or place changes, the centre is put back on the meridian
 * at that same angle from the zenith, so the meridian, the zenith and the
 * horizon keep their places on the page and the sky moves through them.
 * The line crosses the page centre and is nearly vertical - the page is
 * north up in J2000 and the meridian aims at the pole of date, so it
 * leans by a fraction of a degree; nothing here rotates the page.
 *
 * <p>A change of view this did not make is read by where it leaves the
 * centre. Still on the meridian - a drag along it, a zoom about the
 * centre, <em>Centre on zenith</em> - and the new place is the one held.
 * Off it - any explicit navigation - and the switch turns off, because a
 * reader who asked for an object should end up looking at it. The whole
 * sky turns it off too: the local meridian is a curve there.
 *
 * <p><strong>Clock mode.</strong> Offered only while the meridian is kept
 * fixed. Turning it on reads the clock at once and then every thirty
 * seconds. Each firing reads the actual clock - never the last instant
 * plus thirty seconds - so a firing after the computer slept shows the
 * present. A firing that falls while a paint or an export holds the
 * chart's context is skipped. While it runs the page is held against
 * dragging and zooming. It stops when either switch is turned off, when
 * the chart's instant is set by anything but a clock read, when a
 * bookmark is opened, on an explicit navigation and on the whole sky;
 * the chart then shows the last instant read and nothing moves again
 * until asked.
 *
 * <p>The timer is here, beside <em>Update to now</em>, and not in the
 * meridian module: the module still holds one frozen instant at a time
 * and nothing in it ticks.
 */
public final class MeridianHold implements ViewHold {

    /** How often Clock mode reads the clock. */
    public static final Duration PERIOD = Duration.ofSeconds(30);

    /** A centre asked for this close to the page's own, in degrees, is no movement. */
    private static final double STILL_DEGREES = 1e-9;

    /** Something that calls back on a period until told to stop. */
    public interface Ticking {

        /** Starts calling {@code tick} every {@code period}; the returned action stops it. */
        Runnable every(Duration period, Runnable tick);
    }

    /** Why the switch or the clock last turned off by itself, for the words that say so. */
    public enum Released {
        /** Nothing turned off by itself since a reader last chose. */
        NOT,
        /** An explicit navigation moved the centre off the meridian. */
        NAVIGATION,
        /** The chart entered the whole sky. */
        WHOLE_SKY,
        /** A bookmark was opened. */
        BOOKMARK,
        /** The chart's instant was set by something other than a clock read. */
        TIME_EDIT,
        /** The page could not be put on the meridian at this field. */
        OUT_OF_REACH
    }

    private final ChartViewController controller;
    private final MeridianModule module;
    private final Supplier<Instant> clock;
    private final Ticking ticking;
    private final BooleanSupplier busy;
    private final UpdateToNow read;
    private final List<Runnable> listeners = new ArrayList<>();
    private final List<Runnable> offerListeners = new ArrayList<>();
    private boolean wasOffered;

    private boolean fixed;
    private boolean running;
    private double along;
    private boolean applying;
    private Instant lastRead;
    private Instant lastInstant;
    private Runnable stop;
    private Released released = Released.NOT;
    private long reads;
    private long skipped;

    /**
     * @param clock the application's one clock; every <em>Update to
     *     now</em> reads it through {@link #readClock()}, so a change of
     *     instant can be told from a clock read
     * @param ticking what fires Clock mode's reads - passed in, because a
     *     timer this owned could not be driven by a test
     * @param busy whether a paint or an export holds the chart's context
     */
    public MeridianHold(ChartViewController controller, MeridianModule module,
                        Supplier<Instant> clock, Ticking ticking, BooleanSupplier busy) {
        if (controller == null || module == null || clock == null || ticking == null
                || busy == null) {
            throw new IllegalArgumentException(
                    "a hold needs a chart, a module, a clock, a ticker and the"
                            + " context's own busy answer");
        }
        this.controller = controller;
        this.module = module;
        this.clock = clock;
        this.ticking = ticking;
        this.busy = busy;
        this.read = new UpdateToNow(module, this::readClock);
        this.lastInstant = module.observer().instant();
        module.onChange(this::contextChanged);
        controller.onChange(this::viewChanged);
        controller.holdViewWhile(this::held);
    }

    /**
     * Reads the application's clock, and remembers what it read: the
     * supplier every <em>Update to now</em> is built over.
     */
    public Instant readClock() {
        lastRead = clock.get();
        return lastRead;
    }

    /** Whether the meridian is kept fixed. */
    public boolean fixed() {
        return fixed;
    }

    /** Whether Clock mode is running. */
    public boolean running() {
        return running;
    }

    /** Whether the meridian can be kept fixed on this page: never on the whole sky. */
    public boolean offered() {
        return module.attached() && !controller.state().wholeSky();
    }

    /** Why the switch or the clock last turned off by itself. */
    public Released released() {
        return released;
    }

    /** The instant Clock mode last read, if it has read one. */
    public Optional<Instant> lastRead() {
        return Optional.ofNullable(lastRead);
    }

    /** How many times Clock mode's own firings read the clock; for tests. */
    public long reads() {
        return reads;
    }

    /** How many firings were skipped because the context was held; for tests. */
    public long skipped() {
        return skipped;
    }

    /**
     * Told whenever the page changes between one that can keep the
     * meridian fixed and one that cannot - entering and leaving the
     * whole sky - so a control offering the switch asks again.
     */
    public Runnable onOfferChange(Runnable listener) {
        offerListeners.add(listener);
        return () -> offerListeners.remove(listener);
    }

    /** Told whenever either switch changes, by a reader or by itself. */
    public Runnable onChange(Runnable listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    /**
     * Turns <em>Keep meridian fixed</em> on or off. Turning it on slides
     * the centre onto the meridian at its own declination; where the page
     * cannot go there it stays off and this answers false.
     */
    public boolean fix(boolean on) {
        if (on == fixed) {
            return true;
        }
        if (!on) {
            stopClock();
            fixed = false;
            released = Released.NOT;
            changed();
            return true;
        }
        if (!offered()) {
            return false;
        }
        LocalSky sky = new LocalSky(module.observer());
        Optional<SkyPosition> onto =
                MeridianAlignment.slideOnto(sky, controller.state().centre());
        if (onto.isEmpty() || !moveTo(onto.get())) {
            return false;
        }
        along = MeridianAlignment.alongDegrees(sky, controller.state().centre());
        lastInstant = module.observer().instant();
        fixed = true;
        released = Released.NOT;
        changed();
        return true;
    }

    /**
     * Turns <em>Clock mode</em> on or off. On needs the meridian kept
     * fixed; it reads the clock at once and then every {@link #PERIOD}.
     */
    public boolean clock(boolean on) {
        if (on == running) {
            return true;
        }
        if (!on) {
            stopClock();
            released = Released.NOT;
            changed();
            return true;
        }
        if (!fixed) {
            return false;
        }
        running = true;
        released = Released.NOT;
        read.run();
        if (!running) {
            // The read could not be followed; the release said why.
            return false;
        }
        stop = ticking.every(PERIOD, this::tick);
        controller.viewHoldChanged();
        changed();
        return true;
    }

    /**
     * A bookmark is about to be opened (ruling M-12): the clock stops
     * and the switch turns off first, and then the bookmark is applied.
     */
    public void bookmarkOpening() {
        release(Released.BOOKMARK);
    }

    /** One firing of Clock mode: one read of the actual clock, unless the context is held. */
    void tick() {
        if (!running) {
            return;
        }
        if (busy.getAsBoolean()) {
            skipped++;
            return;
        }
        reads++;
        read.run();
    }

    // ---- what holds the page -------------------------------------------

    @Override
    public boolean alongTheLine() {
        return fixed && !running;
    }

    @Override
    public boolean held() {
        return running;
    }

    @Override
    public void dragTo(SkyPosition centre) {
        if (!alongTheLine()) {
            return;
        }
        LocalSky sky = new LocalSky(module.observer());
        MeridianAlignment.slideOnto(sky, centre).ifPresent(onto -> {
            // A drag with no up-and-down part asks for the place the page
            // already has, to the last bit or nearly: no movement at all.
            if (onto.separationDegrees(controller.state().centre()) < STILL_DEGREES) {
                return;
            }
            if (moveTo(onto)) {
                along = MeridianAlignment.alongDegrees(sky, controller.state().centre());
            }
        });
    }

    // ---- what it follows -----------------------------------------------

    /** The chart's time or place changed, or one of the module's switches. */
    private void contextChanged() {
        Instant now = module.observer().instant();
        boolean instantChanged = !now.equals(lastInstant);
        lastInstant = now;
        if (!fixed) {
            return;
        }
        if (running && instantChanged && !now.equals(lastRead)) {
            // Set by something other than a clock read: an explicit edit.
            stopClock();
            released = Released.TIME_EDIT;
            changed();
        }
        SkyPosition held = MeridianAlignment.at(new LocalSky(module.observer()), along);
        if (held.equals(controller.state().centre())) {
            return;
        }
        if (!moveTo(held)) {
            release(Released.OUT_OF_REACH);
        }
    }

    /** The view changed; by this, or by a reader. */
    private void viewChanged(ChartViewState state) {
        boolean offeredNow = !state.wholeSky();
        if (offeredNow != wasOffered) {
            wasOffered = offeredNow;
            for (Runnable listener : List.copyOf(offerListeners)) {
                listener.run();
            }
        }
        if (applying || !fixed) {
            return;
        }
        if (state.wholeSky()) {
            release(Released.WHOLE_SKY);
            return;
        }
        LocalSky sky = new LocalSky(module.observer());
        if (MeridianAlignment.on(sky, state.centre())) {
            along = MeridianAlignment.alongDegrees(sky, state.centre());
        } else {
            release(Released.NAVIGATION);
        }
    }

    /** Recentres the page on a point of the meridian; whether the page is there afterwards. */
    private boolean moveTo(SkyPosition onto) {
        applying = true;
        try {
            if (!onto.equals(controller.state().centre())) {
                controller.recenter(onto);
            }
        } finally {
            applying = false;
        }
        return !controller.state().wholeSky()
                && MeridianAlignment.on(new LocalSky(module.observer()),
                        controller.state().centre());
    }

    private void release(Released why) {
        if (!fixed && !running) {
            return;
        }
        stopClock();
        fixed = false;
        released = why;
        changed();
    }

    private void stopClock() {
        if (stop != null) {
            stop.run();
            stop = null;
        }
        if (running) {
            running = false;
            controller.viewHoldChanged();
        }
    }

    private void changed() {
        for (Runnable listener : List.copyOf(listeners)) {
            listener.run();
        }
    }
}
