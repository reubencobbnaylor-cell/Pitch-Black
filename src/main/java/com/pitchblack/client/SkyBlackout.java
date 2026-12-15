package com.pitchblack.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.pitchblack.DarknessConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Paints a black box around the camera right after the sky is drawn (and before terrain is),
 * so at night the sky, stars and moon fade to black and the horizon no longer outlines trees.
 */
final class SkyBlackout {
    private static final float R = 64.0F;

    // 6 faces x 4 corners, as signed unit offsets
    private static final float[][] FACES = {
            {1, -1, -1, 1, 1, -1, 1, 1, 1, 1, -1, 1},
            {-1, -1, -1, -1, -1, 1, -1, 1, 1, -1, 1, -1},
            {-1, 1, -1, -1, 1, 1, 1, 1, 1, 1, 1, -1},
            {-1, -1, -1, 1, -1, -1, 1, -1, 1, -1, -1, 1},
            {-1, -1, 1, 1, -1, 1, 1, 1, 1, -1, 1, 1},
            {-1, -1, -1, -1, 1, -1, 1, 1, -1, 1, -1, -1}
    };

    private SkyBlackout() {
    }

    static void draw(RenderLevelStageEvent e) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || !level.dimensionType().hasSkyLight() || !Darkness.active(level)) {
            return;
        }
        if (mc.gameRenderer.getMainCamera().getFluidInCamera() != FogType.NONE) {
            return;
        }
        float a = Darkness.night(level) * DarknessConfig.SKY_BLACK.get().floatValue();
        if (a <= 0.01F) {
            return;
        }
        Matrix4f m = e.getPoseStack().last().pose();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (float[] f : FACES) {
            for (int i = 0; i < 4; i++) {
                bb.vertex(m, f[i * 3] * R, f[i * 3 + 1] * R, f[i * 3 + 2] * R).color(0.0F, 0.0F, 0.0F, a).endVertex();
            }
        }
        BufferUploader.drawWithShader(bb.end());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }
}
