package com.pitchblack.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.pitchblack.DarknessConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.effect.MobEffects;
import org.apache.logging.log4j.LogManager;

import java.lang.reflect.Field;
import java.util.Arrays;

/**
 * Re-colours the vanilla 16x16 lightmap right after vanilla has rebuilt it.
 * Only the mapping (block level, sky level) -> colour changes, so anything that feeds the
 * game normal light levels (torches, dynamic light mods, etc.) keeps working.
 *
 * Maths per channel, with b = colour at (block level, sky 0) and a = colour at (0,0):
 *   v   = b + (vanilla - b) * skyScale     (night / moon phase dims sky light)
 *   out = (v - a*s) / (1 - a*s)            (removes the ambient floor, keeps full brightness)
 */
final class LightmapDarkener {
    private static Field pixelsField;
    private static Field textureField;
    private static boolean failed;
    private static int[] last;

    private LightmapDarkener() {
    }

    private static void init() throws Exception {
        for (Field f : LightTexture.class.getDeclaredFields()) {
            if (f.getType() == NativeImage.class) {
                f.setAccessible(true);
                pixelsField = f;
            } else if (f.getType() == DynamicTexture.class) {
                f.setAccessible(true);
                textureField = f;
            }
        }
        if (pixelsField == null || textureField == null) {
            throw new IllegalStateException("LightTexture fields not found");
        }
    }

    static void apply(Minecraft mc) {
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (failed || level == null || player == null) {
            return;
        }
        try {
            if (pixelsField == null) {
                init();
            }
            LightTexture lt = mc.gameRenderer.lightTexture();
            NativeImage img = (NativeImage) pixelsField.get(lt);
            DynamicTexture tex = (DynamicTexture) textureField.get(lt);
            if (img == null || tex == null) {
                return;
            }
            int[] cur = new int[256];
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    cur[y * 16 + x] = img.getPixelRGBA(x, y);
                }
            }
            if (last != null && Arrays.equals(cur, last)) {
                return; // already processed; vanilla has not rebuilt it yet
            }
            int[] out = process(level, player, cur);
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    img.setPixelRGBA(x, y, out[y * 16 + x]);
                }
            }
            tex.upload();
            last = out;
        } catch (Throwable t) {
            failed = true;
            LogManager.getLogger("pitchblack").error("Could not patch the lightmap; Pitch Black is disabled", t);
        }
    }

    private static int[] process(ClientLevel level, LocalPlayer player, int[] v) {
        float s = DarknessConfig.DARKNESS.get().floatValue();
        if (s <= 0.0F || !Darkness.active(level) || player.hasEffect(MobEffects.NIGHT_VISION)) {
            return v.clone();
        }
        float night = Darkness.night(level);
        float moon = Darkness.moon(level);
        float nightSky = DarknessConfig.NIGHT_SKY.get().floatValue() * moon;
        float skyScale = 1.0F + (nightSky - 1.0F) * night;

        float[] amb = new float[3];
        for (int c = 0; c < 3; c++) {
            amb[c] = ((v[0] >> (8 * c)) & 255) / 255.0F * s;
        }
        int[] out = new int[256];
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int base = v[x];
                int p = v[y * 16 + x];
                int rgba = 0xFF000000;
                for (int c = 0; c < 3; c++) {
                    float b = ((base >> (8 * c)) & 255) / 255.0F;
                    float pc = ((p >> (8 * c)) & 255) / 255.0F;
                    float val = b + (pc - b) * skyScale;
                    float fl = Math.min(amb[c], 0.995F);
                    val = (val - fl) / (1.0F - fl);
                    val = Math.max(0.0F, Math.min(1.0F, val));
                    rgba |= Math.round(val * 255.0F) << (8 * c);
                }
                out[y * 16 + x] = rgba;
            }
        }
        return out;
    }
}
