package de.cooldownhud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CooldownHudClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("cooldownhud", "main"));
        KeyMapping openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.cooldownhud.edit", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new EditScreen());
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("cooldownhud", "cooldowns"),
                (graphics, deltaTracker) -> HudRenderer.render(graphics));
    }
}
