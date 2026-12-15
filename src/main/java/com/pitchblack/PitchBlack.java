package com.pitchblack;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(PitchBlack.MODID)
public class PitchBlack {
    public static final String MODID = "pitchblack";

    public PitchBlack() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, DarknessConfig.SPEC);
    }
}
