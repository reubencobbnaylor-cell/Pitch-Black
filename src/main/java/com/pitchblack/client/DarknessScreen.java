package com.pitchblack.client;

import com.pitchblack.DarknessConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class DarknessScreen extends Screen {
    private final Screen parent;

    public DarknessScreen(Screen parent) {
        super(Component.literal("Pitch Black"));
        this.parent = parent;
    }

    private static Component fogLabel(String name, double v) {
        return Component.literal(name + ": " + (v >= 512 ? "Off" : (int) v + " blocks"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = Math.max(34, this.height / 2 - 112);
        int step = 24;

        this.addRenderableWidget(new ConfigSlider(cx - 100, y, 200, 20, 0, 100, 1,
                DarknessConfig.DARKNESS.get() * 100.0D,
                v -> DarknessConfig.DARKNESS.set(v / 100.0D),
                v -> Component.literal("Darkness strength: " + (int) v + "%")));
        y += step;
        this.addRenderableWidget(new ConfigSlider(cx - 100, y, 200, 20, 0, 100, 1,
                DarknessConfig.NIGHT_SKY.get() * 100.0D,
                v -> DarknessConfig.NIGHT_SKY.set(v / 100.0D),
                v -> Component.literal("Night moonlight: " + (int) v + "%")));
        y += step;
        this.addRenderableWidget(new ConfigSlider(cx - 100, y, 200, 20, 0, 100, 1,
                DarknessConfig.SKY_BLACK.get() * 100.0D,
                v -> DarknessConfig.SKY_BLACK.set(v / 100.0D),
                v -> Component.literal("Night sky blackout: " + (int) v + "%")));
        y += step;
        this.addRenderableWidget(new ConfigSlider(cx - 100, y, 200, 20, 16, 512, 8,
                DarknessConfig.DAY_FOG.get(),
                v -> DarknessConfig.DAY_FOG.set((int) Math.round(v)),
                v -> fogLabel("Day fog", v)));
        y += step;
        this.addRenderableWidget(new ConfigSlider(cx - 100, y, 200, 20, 16, 512, 8,
                DarknessConfig.NIGHT_FOG.get(),
                v -> DarknessConfig.NIGHT_FOG.set((int) Math.round(v)),
                v -> fogLabel("Night fog", v)));
        y += step;

        this.addRenderableWidget(CycleButton.onOffBuilder(DarknessConfig.OVERWORLD.get())
                .create(cx - 100, y, 98, 20, Component.literal("Overworld"), (b, val) -> DarknessConfig.OVERWORLD.set(val)));
        this.addRenderableWidget(CycleButton.onOffBuilder(DarknessConfig.NETHER.get())
                .create(cx + 2, y, 98, 20, Component.literal("Nether"), (b, val) -> DarknessConfig.NETHER.set(val)));
        y += step;
        this.addRenderableWidget(CycleButton.onOffBuilder(DarknessConfig.END.get())
                .create(cx - 100, y, 98, 20, Component.literal("End"), (b, val) -> DarknessConfig.END.set(val)));
        this.addRenderableWidget(CycleButton.onOffBuilder(DarknessConfig.MOON_PHASES.get())
                .create(cx + 2, y, 98, 20, Component.literal("Moon phases"), (b, val) -> DarknessConfig.MOON_PHASES.set(val)));
        y += step;
        this.addRenderableWidget(CycleButton.onOffBuilder(DarknessConfig.BLACK_NIGHT_FOG.get())
                .create(cx - 100, y, 200, 20, Component.literal("Black fog at night"), (b, val) -> DarknessConfig.BLACK_NIGHT_FOG.set(val)));
        y += step + 8;

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(cx - 100, y, 200, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        g.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        g.drawCenteredString(this.font, "Changes apply instantly", this.width / 2, 25, 0xA0A0A0);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public void removed() {
        DarknessConfig.SPEC.save();
    }
}
