package osc;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class OscScreen extends Screen {
    private static final int WIDTH = 408, HEIGHT = 214;
    private static final int AMBER = 0xFFFFB347, GREY = 0xFF93A396, WHITE = 0xFFE9EFE7;
    private static final int GREEN = 0xFF7FDC8F, BLUE = 0xFF6FB3FF, RED = 0xFFFF5B5B;

    private final Settings settings = Settings.get();
    private Button timerButton;
    private int left, top;

    public OscScreen() {
        super(Component.literal("Orbital Strike Cannon - Compact Edition MK3"));
    }

    /** Must not pause, or a singleplayer cannon would stop loading while this is open. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = Math.max(4, (height - HEIGHT) / 2);

        field(0, 26, 56, settings.ox, v -> settings.ox = v);
        field(60, 26, 56, settings.oy, v -> settings.oy = v);
        field(120, 26, 56, settings.oz, v -> settings.oz = v);

        addRenderableWidget(Button.builder(rotationLabel(), button -> {
            settings.rotation = (settings.rotation + 90) % 360;
            button.setMessage(rotationLabel());
        }).bounds(left, top + 46, 176, 18).build());

        field(0, 80, 56, settings.tx, v -> settings.tx = v);
        field(60, 80, 56, settings.ty, v -> settings.ty = v);
        field(120, 80, 56, settings.tz, v -> settings.tz = v);

        addRenderableWidget(Button.builder(Component.literal("Payload: " + settings.payload), button -> {
            settings.payload = switch (settings.payload) {
                case "stab" -> "nuke";
                case "nuke" -> "flare";
                default -> "stab";
            };
            rebuildWidgets();
        }).bounds(left, top + 102, 176, 18).build());

        field(0, 136, 86, settings.depthOrSize(), settings::setDepthOrSize);
        if (!settings.payload.equals("stab")) {
            field(90, 136, 86, settings.density(), settings::setDensity);
        }

        timerButton = addRenderableWidget(Button.builder(Component.literal("Start timer"), button -> {
            if (StrikeTimer.started()) StrikeTimer.reset();
            else StrikeTimer.start(settings.calculate().minutes());
        }).bounds(left + 194, top + 134, 214, 18).build());
    }

    private void field(int x, int y, int w, String value, Consumer<String> setter) {
        EditBox box = new EditBox(font, left + x, top + y, w, 16, Component.empty());
        box.setMaxLength(12);
        box.setValue(value);
        box.setResponder(setter);
        addRenderableWidget(box);
    }

    private Component rotationLabel() {
        String name = switch (settings.rotation) {
            case 90 -> "CW_90";
            case 180 -> "CW_180";
            case 270 -> "CCW_90";
            default -> "NONE";
        };
        return Component.literal("Rotation: " + settings.rotation + " (" + name + ")");
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(left - 6, top - 4, left + WIDTH + 6, top + HEIGHT + 4, 0xE0101512);
        timerButton.setMessage(Component.literal(StrikeTimer.started() ? "Reset timer" : "Start timer"));
        super.render(g, mouseX, mouseY, delta);

        boolean nuke = settings.payload.equals("nuke");
        boolean flare = settings.payload.equals("flare");

        text(g, title.getString(), 0, 2, AMBER);
        text(g, "Cannon origin  X / Y / Z", 0, 16, GREY);
        text(g, "Target  X / Y / Z", 0, 70, GREY);
        text(g, nuke ? "Nuke Size" : flare ? "Flare Depth" : "Stab Depth", 0, 126, GREY);
        if (nuke || flare) text(g, "Density", 90, 126, GREY);

        OscMath.Result r = settings.calculate();
        text(g, "Item", 194, 16, AMBER);
        right(g, "Count", 326, 16, AMBER);
        right(g, "Stack", 366, 16, AMBER);
        right(g, "Single", 408, 16, AMBER);
        itemRow(g, "Payload", r.payload(), 30);
        itemRow(g, "Propellant / Swing Kill", r.propellant(), 44);
        itemRow(g, "Y Accel", r.yAccel(), 58);
        itemRow(g, "X Accel", r.xAccel(), 72);
        itemRow(g, "Z Accel", r.zAccel(), 86);

        text(g, "Game ticks: " + OscMath.format(r.ticks()), 194, 108, WHITE);
        String time = StrikeTimer.started()
                ? "Time left: " + StrikeTimer.clock()
                : "Wait time: " + OscMath.format(r.minutes()) + " min";
        text(g, time, 194, 120, WHITE);

        int y = 160;
        for (String warning : r.warnings()) {
            text(g, warning, 194, y, RED);
            y += 10;
        }
        if (r.warnings().isEmpty()) {
            text(g, StrikeTimer.done() ? "Ready to Fire." : "All Good.", 194, y, StrikeTimer.done() ? BLUE : GREEN);
        }

        if (!flare) text(g, "Payload switch: " + (nuke ? "ON (nuke)" : "OFF (stab)"), 0, 162, WHITE);
        text(g, "Use the items in the barrels", 0, 174, GREY);
        text(g, "under the droppers.", 0, 184, GREY);
    }

    private void itemRow(GuiGraphics g, String name, double[] values, int y) {
        text(g, name, 194, y, WHITE);
        right(g, OscMath.format(values[0]), 326, y, GREEN);
        right(g, OscMath.format(values[1]), 366, y, GREEN);
        right(g, OscMath.format(values[2]), 408, y, GREEN);
    }

    private void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font, s, left + x, top + y, color);
    }

    private void right(GuiGraphics g, String s, int x, int y, int color) {
        text(g, s, x - font.width(s), y, color);
    }

    @Override
    public void removed() {
        settings.save();
    }
}
