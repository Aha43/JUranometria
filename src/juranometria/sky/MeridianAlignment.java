package juranometria.sky;

import java.util.Optional;

import juranometria.chart.SkyPosition;

/**
 * Where a page centre stands on a reader's meridian, and how to keep it
 * there (issue #770, ruled on #764 in
 * {@code docs/decisions/meridian-clock.md}).
 *
 * <p>The meridian is the <strong>drawn meridian of date</strong>: the
 * great circle {@link LocalSky#meridian()} returns, through the pole of
 * date and the zenith, expressed in the chart's J2000 frame. It is not
 * the hour circle at the local sidereal time - the study measured the
 * two 0.43 degrees of right ascension apart at declination +30 in 2027 -
 * so nothing here reasons from the sidereal time.
 *
 * <p>A point of the meridian is named by its <em>angle along</em> it:
 * degrees from the zenith, positive towards the north point of the
 * horizon, from -180 to 180. Altitude alone would not do: it names two
 * points, one on each side of the zenith, and the half of the meridian
 * below the horizon is a place a page centre may stand too.
 *
 * <p>Nothing here draws, moves a chart or reads a clock.
 */
public final class MeridianAlignment {

    /** A centre this close to the meridian's plane, in degrees, is on it. */
    public static final double ON_THE_LINE_DEGREES = 1e-6;

    private MeridianAlignment() {
    }

    /**
     * The point of the meridian at this centre's declination, the nearer
     * of the two where the meridian crosses that parallel; empty where
     * the meridian does not reach the declination at all, which is only
     * within the pole of date's distance from the J2000 pole.
     */
    public static Optional<SkyPosition> slideOnto(LocalSky sky, SkyPosition centre) {
        double[] p = unit(sky.meridian().pole());
        double dec = Math.toRadians(centre.decDegrees());
        double reach = Math.cos(dec) * Math.hypot(p[0], p[1]);
        if (reach <= 0.0) {
            return Optional.empty();
        }
        double ratio = -p[2] * Math.sin(dec) / reach;
        if (Math.abs(ratio) > 1.0) {
            return Optional.empty();
        }
        double phase = Math.toDegrees(Math.atan2(p[1], p[0]));
        double half = Math.toDegrees(Math.acos(ratio));
        double one = SkyFrame.normalise(phase + half);
        double other = SkyFrame.normalise(phase - half);
        double ra = turn(one - centre.raDegrees()) <= turn(other - centre.raDegrees())
                ? one : other;
        return Optional.of(new SkyPosition(ra, centre.decDegrees()));
    }

    /**
     * How far this position is from the meridian's plane, in degrees:
     * zero on the line, signed towards the meridian's pole (east of it
     * above the horizon).
     */
    public static double offDegrees(LocalSky sky, SkyPosition position) {
        double[] p = unit(sky.meridian().pole());
        double[] c = unit(position);
        double dot = c[0] * p[0] + c[1] * p[1] + c[2] * p[2];
        return Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, dot))));
    }

    /** Whether this position is on the meridian, to {@link #ON_THE_LINE_DEGREES}. */
    public static boolean on(LocalSky sky, SkyPosition position) {
        return Math.abs(offDegrees(sky, position)) <= ON_THE_LINE_DEGREES;
    }

    /**
     * The angle along the meridian of this position's foot on it: degrees
     * from the zenith, positive towards the north point of the horizon.
     */
    public static double alongDegrees(LocalSky sky, SkyPosition position) {
        double[] z = unit(sky.zenith());
        double[] n = north(sky, z);
        double[] c = unit(position);
        return Math.toDegrees(Math.atan2(
                c[0] * n[0] + c[1] * n[1] + c[2] * n[2],
                c[0] * z[0] + c[1] * z[1] + c[2] * z[2]));
    }

    /** The point of the meridian at this angle along it. */
    public static SkyPosition at(LocalSky sky, double alongDegrees) {
        double[] z = unit(sky.zenith());
        double[] n = north(sky, z);
        double cos = Math.cos(Math.toRadians(alongDegrees));
        double sin = Math.sin(Math.toRadians(alongDegrees));
        double x = cos * z[0] + sin * n[0];
        double y = cos * z[1] + sin * n[1];
        double w = cos * z[2] + sin * n[2];
        double length = Math.sqrt(x * x + y * y + w * w);
        return new SkyPosition(
                SkyFrame.normalise(Math.toDegrees(Math.atan2(y, x))),
                Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, w / length)))));
    }

    /**
     * The north point of the horizon: the zenith crossed with the
     * meridian's pole, which is the east point. Never chosen by a sign
     * test, so it cannot flip between two instants.
     */
    private static double[] north(LocalSky sky, double[] z) {
        double[] m = unit(sky.meridian().pole());
        double[] n = {
            z[1] * m[2] - z[2] * m[1],
            z[2] * m[0] - z[0] * m[2],
            z[0] * m[1] - z[1] * m[0]};
        double length = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
        return new double[] {n[0] / length, n[1] / length, n[2] / length};
    }

    private static double turn(double degrees) {
        double d = Math.abs(degrees) % 360.0;
        return d > 180.0 ? 360.0 - d : d;
    }

    private static double[] unit(SkyPosition position) {
        double ra = Math.toRadians(position.raDegrees());
        double dec = Math.toRadians(position.decDegrees());
        return new double[] {Math.cos(dec) * Math.cos(ra),
            Math.cos(dec) * Math.sin(ra), Math.sin(dec)};
    }
}
