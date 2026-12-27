package de.cooldownhud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class EditScreen extends Screen {
    private boolean dragging;
    private double grabX, grabY;

    public EditScreen() {
        super(Component.literal("Cooldown HUD"));
    }

    @Override
    protected void init() {
        Config c = Config.INSTANCE;
        int cx = width / 2;
        addRenderableWidget(Button.builder(Component.literal("Kleiner"), b -> resize(-0.1f))
                .bounds(cx - 102, height - 56, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Größer"), b -> resize(0.1f))
                .bounds(cx + 2, height - 56, 100, 20).build());
        addRenderableWidget(Button.builder(modeText(), b -> {
            c.onlyShield = !c.onlyShield;
            b.setMessage(modeText());
        }).bounds(cx - 102, height - 32, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(cx + 2, height - 32, 100, 20).build());
    }

    private Component modeText() {
        return Component.literal(Config.INSTANCE.onlyShield ? "Nur Schild" : "Alle Items");
    }

    private void resize(float delta) {
        Config.INSTANCE.scale = Mth.clamp(Config.INSTANCE.scale + delta, 0.5f, 4.0f);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, "Anzeige mit der Maus ziehen, Mausrad ändert die Größe",
                width / 2, 12, 0xFFFFFFFF);
        g.drawCenteredString(font, Math.round(Config.INSTANCE.scale * 100) + " %",
                width / 2, 26, 0xFFAAAAAA);
        HudRenderer.drawEntry(g, new ItemStack(Items.SHIELD), 0, 60, 100);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        float s = Config.INSTANCE.scale;
        int left = HudRenderer.left(width);
        int top = HudRenderer.top(height);
        if (event.button() == 0
                && event.x() >= left && event.x() <= left + HudRenderer.WIDTH * s
                && event.y() >= top && event.y() <= top + HudRenderer.ROW * s) {
            dragging = true;
            grabX = event.x() - left;
            grabY = event.y() - top;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.mouseDragged(event, dx, dy);
        float s = Config.INSTANCE.scale;
        float freeW = Math.max(1, width - HudRenderer.WIDTH * s);
        float freeH = Math.max(1, height - HudRenderer.ROW * s);
        Config.INSTANCE.x = Mth.clamp((float) (event.x() - grabX) / freeW, 0f, 1f);
        Config.INSTANCE.y = Mth.clamp((float) (event.y() - grabY) / freeH, 0f, 1f);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        resize((float) Math.signum(scrollY) * 0.1f);
        return true;
    }

    @Override
    public void removed() {
        Config.INSTANCE.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
