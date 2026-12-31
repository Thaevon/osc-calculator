package osc;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;

public final class OscClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("osc-calculator", "main"));
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.osc-calculator.open", InputConstants.Type.KEYSYM, InputConstants.KEY_O, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) {
                client.setScreen(new OscScreen());
            }
            // Waits for a player, so a timer that ends on the title screen still reports later.
            if (client.player != null && StrikeTimer.takeNotification()) {
                Component message = Component.literal("Orbital Strike Cannon: Ready to Fire.")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD);
                client.player.displayClientMessage(message, false);
                client.player.displayClientMessage(message, true);
                client.player.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 1.0F);
            }
        });
    }
}
