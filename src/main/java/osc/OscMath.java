package osc;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Port of the OSC CE MK3 web calculator. No Minecraft code in here. */
public final class OscMath {
    private static final double CONST_XZ = 2.62106391490762;
    private static final double CONST_Z = 2.62466021524172;
    private static final Pattern NUMBER =
            Pattern.compile("^\\s*[+-]?(\\d+(\\.\\d*)?|\\.\\d+)([eE][+-]?\\d+)?");

    /** Each row is {count, stacks, single items}. */
    public record Result(double[] payload, double[] propellant, double[] yAccel, double[] xAccel,
                         double[] zAccel, double ticks, double minutes, List<String> warnings) {}

    public static double parse(String s) {
        Matcher m = NUMBER.matcher(s);
        return m.find() ? Double.parseDouble(m.group()) : 0;
    }

    public static String format(double v) {
        return v == Math.rint(v) && Math.abs(v) < 1e15 ? Long.toString((long) v) : Double.toString(v);
    }

    /** Same as Excel ROUND(x, 0): half away from zero. */
    private static double round(double x) {
        return x >= 0 ? Math.floor(x + 0.5) : Math.ceil(x - 0.5);
    }

    private static double[] row(double count, boolean roundSingle) {
        double stacks = count / 64 < 0 ? Math.ceil(count / 64) : Math.floor(count / 64);
        double single = (count / 64 - stacks) * 64;
        return new double[] {count, stacks, roundSingle ? round(single) : single};
    }

    public static Result calculate(double ox, double oy, double oz, int rotation,
                                   double tx, double ty, double tz,
                                   String payload, double depthOrSize, double density) {
        boolean nuke = payload.equals("nuke");
        boolean nukeTiming = nuke || payload.equals("flare");
        double dX = Math.abs(tx - ox);
        double dZ = Math.abs(tz - oz);

        double z = switch (rotation) {
            case 90 -> round((dX / CONST_Z) / 0.9) - 7;
            case 180 -> round((dZ / CONST_Z) / 0.9) - 5;
            case 270 -> round((dX / CONST_Z) / 0.9) - 5;
            default -> round((dZ / CONST_Z) / 0.9) - 5;
        };

        double primary = rotation == 90 ? dZ : dX;
        double cross = rotation == 90 ? dX : dZ;
        double y = round(
                (Math.abs(ty - oy + 124) / 1.5436468807107) / 1.5
                - (((primary / CONST_XZ) - ((z * 0.0262465520910017) / CONST_XZ)) * 0.0291949662627057) / 1.5436468807107
                - ((cross / CONST_Z) * 0.0295273742311964) / 1.5436468807107);

        double along = (rotation == 90 || rotation == 270) ? dZ : dX;
        double offset = switch (rotation) {
            case 90 -> 10;
            case 180, 270 -> 13;
            default -> 8;
        };
        double x = round((along / CONST_XZ) / 0.9 + offset
                - (z * 0.0262465520909831) / CONST_XZ - (y * 1.55713695987425) / CONST_XZ);

        double load = nuke ? depthOrSize : round(Math.abs(ty - depthOrSize) / 3);
        double prop = nuke ? 3 : round((Math.abs(ty - depthOrSize) / 0.248) / 3);

        double ticks = nukeTiming
                ? 6 * (prop + x + z + y + 40) + (load * (density + 5) * 6)
                : 6 * (prop + load + x + z + y + 40);
        double minutes = Math.ceil(ticks / 1200);

        List<String> warnings = new ArrayList<>();
        if (x > 1728 || z > 1728) warnings.add("Target Out of Range.");
        if (nuke && depthOrSize > 32) warnings.add("Nuke Size >32 may Lag your Game.");
        if (nukeTiming && density < 2) warnings.add("Payload Density Too Low.");
        if (load < 0 || prop < 0 || y < 0 || x < 0 || z < 0) warnings.add("Invalid Inputs.");

        return new Result(row(load, true), row(prop, true), row(y, false), row(x, false), row(z, false),
                ticks, minutes, warnings);
    }
}
