package com.fryoknight.selenite_skies.config;

import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class SeleniteSkiesConfig {

    private static final ModConfigSpec.Builder BUILDER =
            new ModConfigSpec.Builder();


    // ==================================================
    // Virtual Sky Configuration
    // ==================================================

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            VIRTUAL_SKY_DIMENSIONS;

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            VIRTUAL_SKY_SOURCE_BLOCKS;


    // ==================================================
    // Fluid Obstruction Configuration
    // ==================================================

    public static final ModConfigSpec.BooleanValue
            FLUIDS_AND_POWDERED_SNOW_BLOCK_SKY_ACCESS;

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            FLUID_OBSTRUCTION_DIMENSIONS;

    public static final ModConfigSpec.ConfigValue<String>
            FLUID_OBSTRUCTION_DIMENSION_MODE;


    // ==================================================
    // Virtual Thunder Configuration
    // ==================================================

    public static final ModConfigSpec.ConfigValue<List<? extends String>>
            VIRTUAL_THUNDER_DIMENSIONS;


    public static final ModConfigSpec SPEC;


    static {

        // ----------------------------------------------
        // Virtual Sky
        // ----------------------------------------------

        BUILDER.comment(
                "Controls which dimensions receive virtual sky access."
        ).translation(
                "selenite_skies.config.section.virtual_sky"
        ).push("virtual_sky");

        VIRTUAL_SKY_DIMENSIONS = BUILDER
                .comment(
                        "Dimensions that should have virtual sky access.",
                        "Use complete dimension IDs, such as:",
                        "minecraft:the_nether",
                        "examplemod:some_dimension",
                        "An empty list disables virtual sky access."
                )
                .translation(
                        "selenite_skies.config.virtual_sky.dimensions"
                )
                .defineListAllowEmpty(
                        "dimensions",
                        List.of(
                                "minecraft:the_end"
                                ),
                        () -> "minecraft:overworld",
                        SeleniteSkiesConfig::isValidResourceLocation
                );

        VIRTUAL_SKY_SOURCE_BLOCKS = BUILDER
                .comment(
                        "Blocks that act as virtual openings to the sky.",
                        "A position below one of these blocks will have virtual sky access.",
                        "These blocks override normal block obstruction checks.",
                        "Use complete block IDs, such as examplemod:sky_block.",
                        "An empty list disables virtual sky source blocks."
                )
                .translation(
                        "selenite_skies.config.virtual_sky.source_blocks"
                )
                .defineListAllowEmpty(
                        "source_blocks",
                        List.of(),
                        () -> "examplemod:sky_block",
                        SeleniteSkiesConfig::isValidResourceLocation
                );

        BUILDER.pop();


        // ----------------------------------------------
        // Fluid Obstruction
        // ----------------------------------------------

        BUILDER.comment(
                "Controls whether fluids and powdered snow obstruct sky access."
        ).translation(
                "selenite_skies.config.section.fluid_obstruction"
        ).push("fluid_obstruction");

        FLUIDS_AND_POWDERED_SNOW_BLOCK_SKY_ACCESS = BUILDER
                .comment(
                        "Whether fluids and powdered snow count as sky obstructions.",
                        "When disabled, fluids and powdered snow are ignored by sky access checks.",
                        "Other blocks retain their normal obstruction behavior.",
                        "Dimensions outside the configured dimension filter retain vanilla fluid obstruction behavior."
                )
                .translation(
                        "selenite_skies.config.fluid_obstruction.enabled"
                )
                .define(
                        "fluids_and_powdered_snow_block_sky_access",
                        true
                );

        FLUID_OBSTRUCTION_DIMENSIONS = BUILDER
                .comment(
                        "Dimensions affected by the fluid obstruction setting.",
                        "Use complete dimension IDs, such as:",
                        "minecraft:the_nether",
                        "examplemod:some_dimension",
                        "An empty list affects all dimensions in blacklist mode.",
                        "An empty list affects no dimensions in whitelist mode."
                )
                .translation(
                        "selenite_skies.config.fluid_obstruction.dimensions"
                )
                .defineListAllowEmpty(
                        "dimensions",
                        List.of(),
                        () -> "minecraft:overworld",
                        SeleniteSkiesConfig::isValidResourceLocation
                );

        FLUID_OBSTRUCTION_DIMENSION_MODE = BUILDER
                .comment(
                        "How the dimension list is interpreted.",
                        "blacklist: Apply the setting to every dimension except those listed.",
                        "whitelist: Apply the setting only to the listed dimensions.",
                        "Dimensions outside the filter retain vanilla fluid obstruction behavior."
                )
                .translation(
                        "selenite_skies.config.fluid_obstruction.dimension_mode"
                )
                .define(
                        "dimension_mode",
                        "blacklist",
                        SeleniteSkiesConfig::isValidFluidObstructionDimensionMode
                );

        BUILDER.pop();


        // ----------------------------------------------
        // Virtual Thunder
        // ----------------------------------------------

        BUILDER.comment(
                "Controls which dimensions are considered to have thunder."
        ).translation(
                "selenite_skies.config.section.virtual_thunder"
        ).push("virtual_thunder");

        VIRTUAL_THUNDER_DIMENSIONS = BUILDER
                .comment(
                        "Dimensions that should always be considered thundering.",
                        "This does not create actual thunderstorms or weather.",
                        "An empty list disables virtual thunder."
                )
                .translation(
                        "selenite_skies.config.virtual_thunder.dimensions"
                )
                .defineListAllowEmpty(
                        "dimensions",
                        List.of(
                                "minecraft:the_end"
                        ),
                        () -> "minecraft:overworld",
                        SeleniteSkiesConfig::isValidResourceLocation
                );

        BUILDER.pop();


        SPEC = BUILDER.build();
    }


    private static boolean isValidResourceLocation(Object value) {

        if (!(value instanceof String resourceId)) {
            return false;
        }

        return ResourceLocation.tryParse(resourceId) != null;
    }


    private static boolean isValidFluidObstructionDimensionMode(
            Object value
    ) {

        return value instanceof String mode
                && (
                        mode.equals("blacklist")
                        || mode.equals("whitelist")
                );
    }


    private SeleniteSkiesConfig() {}
}