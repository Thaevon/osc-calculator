package osc;

/** Wall-clock countdown, like the web version. Lives outside the screen so it keeps running when closed. */
public final class StrikeTimer {
    private static long end;
    private static boolean started;
    private static boolean notified;

    public static void start(double minutes) {
        end = System.currentTimeMillis() + (long) (Math.max(0, minutes) * 60000);
        started = true;
        notified = false;
    }

    public static void reset() {
        started = false;
    }

    public static boolean started() {
        return started;
    }

    public static long secondsLeft() {
        return Math.max(0, (end - System.currentTimeMillis() + 999) / 1000);
    }

    public static boolean done() {
        return started && secondsLeft() == 0;
    }

    /** True exactly once, when the countdown has finished. */
    public static boolean takeNotification() {
        if (!done() || notified) return false;
        notified = true;
        return true;
    }

    public static String clock() {
        long s = secondsLeft();
        return String.format("%02d:%02d", s / 60, s % 60);
    }
}
