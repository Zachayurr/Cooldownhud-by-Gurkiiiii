package de.cooldownhud;

import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class HudRenderer {
    public static final int WIDTH = 70;
    public static final int ROW = 22;

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen instanceof EditScreen) return;

        Map<Identifier, int[]> active =
                ((CooldownTracker) mc.player.getCooldowns()).cooldownhud$getActive();

        int row = 0;
        for (Map.Entry<Identifier, int[]> e : active.entrySet()) {
            ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.getValue(e.getKey()));
            if (stack.isEmpty()) continue;
            if (Config.INSTANCE.onlyShield && !stack.is(Items.SHIELD)) continue;
            drawEntry(g, stack, row++, e.getValue()[0], e.getValue()[1]);
        }
    }

    /** Linke obere Ecke des HUDs in Bildschirmkoordinaten. */
    public static int left(int screenWidth) {
        return Math.round(Config.INSTANCE.x * Math.max(0, screenWidth - WIDTH * Config.INSTANCE.scale));
    }

    public static int top(int screenHeight) {
        return Math.round(Config.INSTANCE.y * Math.max(0, screenHeight - ROW * Config.INSTANCE.scale));
    }

    public static void drawEntry(GuiGraphics g, ItemStack stack, int row, int remaining, int total) {
        float s = Config.INSTANCE.scale;
        g.pose().pushMatrix();
        g.pose().translate(left(g.guiWidth()), top(g.guiHeight()) + row * ROW * s);
        g.pose().scale(s, s);

        g.fill(0, 0, WIDTH, ROW - 2, 0x90000000);
        g.renderItem(stack, 2, 2);
        String text = String.format(Locale.ROOT, "%.1fs", remaining / 20.0f);
        g.drawString(Minecraft.getInstance().font, text, 23, 4, 0xFFFFFFFF, true);

        // Balken füllt sich, bis das Item wieder bereit ist
        float progress = 1f - (float) remaining / Math.max(1, total);
        g.fill(23, 15, WIDTH - 3, 17, 0xFF444444);
        g.fill(23, 15, 23 + Math.round((WIDTH - 26) * progress), 17, 0xFF55FF55);

        g.pose().popMatrix();
    }
}
