package com.pitchblack.client;

import com.pitchblack.DarknessConfig;
import com.pitchblack.PitchBlack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PitchBlack.MODID, value = Dist.CLIENT)
public class ClientEvents {

    /** Runs after vanilla has (maybe) rebuilt the lightmap for this frame and before terrain is drawn. */
    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent e) {
        if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            LightmapDarkener.apply(Minecraft.getInstance());
            SkyBlackout.draw(e);
        }
    }

    private static boolean fogApplies(Camera cam) {
        ClientLevel level = Minecraft.getInstance().level;
        return level != null
                && cam.getFluidInCamera() == FogType.NONE
                && level.dimensionType().hasSkyLight()
                && Darkness.active(level);
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog e) {
        if (e.getMode() != FogRenderer.FogMode.FOG_TERRAIN || !fogApplies(e.getCamera())) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        double day = DarknessConfig.DAY_FOG.get() >= 512 ? 100000.0D : DarknessConfig.DAY_FOG.get();
        double night = DarknessConfig.NIGHT_FOG.get() >= 512 ? 100000.0D : DarknessConfig.NIGHT_FOG.get();
        float n = Darkness.night(level);
        float dist = (float) Math.exp(Math.log(day) + (Math.log(night) - Math.log(day)) * n);
        float vanillaFar = e.getFarPlaneDistance();
        if (dist >= vanillaFar - 0.5F) {
            return;
        }
        e.setNearPlaneDistance(Math.min(e.getNearPlaneDistance(), dist * 0.3F));
        e.setFarPlaneDistance(dist);
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor e) {
        if (!DarknessConfig.BLACK_NIGHT_FOG.get() || !fogApplies(e.getCamera())) {
            return;
        }
        float n = Darkness.night(Minecraft.getInstance().level);
        float k = 1.0F - 0.97F * n * DarknessConfig.DARKNESS.get().floatValue();
        e.setRed(e.getRed() * k);
        e.setGreen(e.getGreen() * k);
        e.setBlue(e.getBlue() * k);
    }

    /** Settings button in the bottom-right corner of the Esc menu. */
    @SubscribeEvent
    public static void onPauseInit(ScreenEvent.Init.Post e) {
        if (e.getScreen() instanceof PauseScreen screen) {
            e.addListener(Button.builder(Component.literal("Darkness"),
                            b -> Minecraft.getInstance().setScreen(new DarknessScreen(screen)))
                    .bounds(screen.width - 106, screen.height - 26, 100, 20).build());
        }
    }
}
