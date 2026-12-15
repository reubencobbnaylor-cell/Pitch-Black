package com.pitchblack.client;

import com.pitchblack.DarknessConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

final class Darkness {
    private static final float[] MOON = {1.0F, 0.75F, 0.5F, 0.25F, 0.0F, 0.25F, 0.5F, 0.75F};

    private Darkness() {
    }

    static boolean active(ClientLevel level) {
        ResourceKey<Level> d = level.dimension();
        if (d == Level.NETHER) {
            return DarknessConfig.NETHER.get();
        }
        if (d == Level.END) {
            return DarknessConfig.END.get();
        }
        return DarknessConfig.OVERWORLD.get();
    }

    /** 0 in full daylight, 1 at deep night (follows the vanilla sky-darkness curve, so rain dims it too). */
    static float night(ClientLevel level) {
        if (!level.dimensionType().hasSkyLight()) {
            return 0.0F;
        }
        float t = (level.getSkyDarken(1.0F) - 0.2F) / 0.8F;
        return 1.0F - Math.max(0.0F, Math.min(1.0F, t));
    }

    static float moon(ClientLevel level) {
        if (!DarknessConfig.MOON_PHASES.get()) {
            return 1.0F;
        }
        return MOON[Math.floorMod(level.getMoonPhase(), 8)];
    }
}
