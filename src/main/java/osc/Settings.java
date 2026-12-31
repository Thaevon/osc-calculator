package osc;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Saved inputs, kept in config/osc-calculator.json. Defaults match the web calculator. */
public final class Settings {
    public String ox = "-127", oy = "-8", oz = "128";
    public String tx = "-2468", ty = "89", tz = "1559";
    public int rotation = 0;
    public String payload = "stab";
    public String stabDepth = "-64", nukeSize = "20", flareDepth = "-64";
    public String nukeDensity = "31", flareDensity = "2";

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("osc-calculator.json");
    private static Settings instance;

    public static Settings get() {
        if (instance == null) {
            try {
                instance = new Gson().fromJson(Files.readString(FILE), Settings.class);
            } catch (IOException | RuntimeException e) {
                // Missing or unreadable file: fall back to defaults.
            }
            if (instance == null) instance = new Settings();
        }
        return instance;
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (IOException e) {
            System.err.println("[osc-calculator] Could not save settings: " + e);
        }
    }

    public String depthOrSize() {
        return switch (payload) {
            case "nuke" -> nukeSize;
            case "flare" -> flareDepth;
            default -> stabDepth;
        };
    }

    public void setDepthOrSize(String v) {
        switch (payload) {
            case "nuke" -> nukeSize = v;
            case "flare" -> flareDepth = v;
            default -> stabDepth = v;
        }
    }

    public String density() {
        return payload.equals("flare") ? flareDensity : nukeDensity;
    }

    public void setDensity(String v) {
        if (payload.equals("flare")) flareDensity = v;
        else if (payload.equals("nuke")) nukeDensity = v;
    }

    public OscMath.Result calculate() {
        return OscMath.calculate(OscMath.parse(ox), OscMath.parse(oy), OscMath.parse(oz), rotation,
                OscMath.parse(tx), OscMath.parse(ty), OscMath.parse(tz),
                payload, OscMath.parse(depthOrSize()), OscMath.parse(density()));
    }
}
