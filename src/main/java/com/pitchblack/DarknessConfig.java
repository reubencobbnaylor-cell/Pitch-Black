package com.pitchblack;

import net.minecraftforge.common.ForgeConfigSpec;

public class DarknessConfig {
    public static final ForgeConfigSpec SPEC;

    /** 0 = vanilla, 1 = total darkness (ambient glow removed completely). */
    public static final ForgeConfigSpec.DoubleValue DARKNESS;
    /** Fraction of vanilla moon/sky light kept at night (also scaled by moon phase). */
    public static final ForgeConfigSpec.DoubleValue NIGHT_SKY;
    /** Fog distance in blocks during the day. 512 = off. */
    /** How much the night sky (stars, moon, blue glow) is blacked out. */
    public static final ForgeConfigSpec.DoubleValue SKY_BLACK;
    public static final ForgeConfigSpec.IntValue DAY_FOG;
    /** Fog distance in blocks at night. 512 = off. */
    public static final ForgeConfigSpec.IntValue NIGHT_FOG;
    public static final ForgeConfigSpec.BooleanValue OVERWORLD;
    public static final ForgeConfigSpec.BooleanValue NETHER;
    public static final ForgeConfigSpec.BooleanValue END;
    public static final ForgeConfigSpec.BooleanValue MOON_PHASES;
    public static final ForgeConfigSpec.BooleanValue BLACK_NIGHT_FOG;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        DARKNESS = b.comment("Darkness strength (0 = vanilla, 1 = pitch black)").defineInRange("darkness", 1.0D, 0.0D, 1.0D);
        NIGHT_SKY = b.comment("Moon/sky light kept at night (0 = none)").defineInRange("nightSkyLight", 0.5D, 0.0D, 1.0D);
        SKY_BLACK = b.comment("Night sky blackout (1 = fully black sky, hides tree silhouettes)").defineInRange("nightSkyBlackout", 0.9D, 0.0D, 1.0D);
        DAY_FOG = b.comment("Daytime fog distance in blocks (512 = off)").defineInRange("dayFogDistance", 512, 16, 512);
        NIGHT_FOG = b.comment("Night fog distance in blocks (512 = off)").defineInRange("nightFogDistance", 48, 16, 512);
        OVERWORLD = b.comment("Darkness in the Overworld and modded sky dimensions").define("overworld", true);
        NETHER = b.comment("Darkness in the Nether").define("nether", true);
        END = b.comment("Darkness in the End").define("end", true);
        MOON_PHASES = b.comment("Moonlight depends on moon phase (new moon = pitch black)").define("moonPhases", true);
        BLACK_NIGHT_FOG = b.comment("Fog colour fades to black at night").define("blackNightFog", true);
        SPEC = b.build();
    }
}
