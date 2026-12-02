/*
 * Selenite Skies
 * Copyright (C) 2026 FryoKnight
 *
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package com.fryoknight.selenite_skies.world;

import java.util.List;

import com.fryoknight.selenite_skies.config.SeleniteSkiesConfig;
import com.fryoknight.selenite_skies.tags.SeleniteSkiesTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;


public final class VirtualSky {


    // ==================================================
    // Sky Access Results
    // ==================================================

    /*
     * Possible outcomes when checking virtual sky access.
     */
    public enum SkyAccessStatus {
        NOT_ENABLED,
        OUTSIDE_BUILD_HEIGHT,
        OPEN_SKY,
        SOURCE_BLOCK,
        OBSTRUCTED
    }


    /*
     * Information returned by a virtual sky check.
     *
     * relevantBlock is the source or obstruction block, if applicable.
     */
    public record SkyAccessReport(
            SkyAccessStatus status,
            BlockPos relevantBlock,
            int ignoredPassableBlocks
    ) {

        public boolean hasAccess() {
            return status == SkyAccessStatus.OPEN_SKY
                    || status == SkyAccessStatus.SOURCE_BLOCK;
        }
    }


    // ==================================================
    // Virtual Sky Configuration
    // ==================================================

    /*
     * Checks whether the current dimension has virtual sky enabled.
     */
    public static boolean isVirtualSkyEnabled(Level level) {

        String dimensionId = level.dimension()
                .location()
                .toString();

        return SeleniteSkiesConfig.VIRTUAL_SKY_DIMENSIONS
                .get()
                .contains(dimensionId);
    }


    // ==================================================
    // Fluid Obstruction Configuration
    // ==================================================

    /*
     * Determines whether the fluid obstruction configuration applies to the supplied dimension.
     */
    private static boolean isFluidObstructionSettingApplied(Level level) {

        String dimensionId = level.dimension()
                .location()
                .toString();

        List<? extends String> dimensions =
                SeleniteSkiesConfig.FLUID_OBSTRUCTION_DIMENSIONS.get();

        boolean isListed = dimensions.contains(dimensionId);

        String mode =
                SeleniteSkiesConfig.FLUID_OBSTRUCTION_DIMENSION_MODE.get();

        if (mode.equals("whitelist")) {
            return isListed;
        }

        // Blacklist mode.
        return !isListed;
    }


    /**
     * Determines whether fluids and powdered snow should obstruct sky access in the supplied dimension.
     *
     * Dimensions outside the configured filter retain vanilla behavior.
     */
    public static boolean shouldTreatFluidsAsSkyObstructions(Level level) {

        if (!isFluidObstructionSettingApplied(level)) {
            return true;
        }

        return SeleniteSkiesConfig
                .FLUIDS_AND_POWDERED_SNOW_BLOCK_SKY_ACCESS
                .get();
    }


    /**
     * Determines whether Selenite Skies needs to override the normal vanilla sky visibility check.
     */
    public static boolean shouldOverrideVanillaSkyCheck(Level level) {

        return isVirtualSkyEnabled(level)
                || !shouldTreatFluidsAsSkyObstructions(level);
    }


    // ==================================================
    // General Sky Access
    // ==================================================

    /*
     * Checks whether a position has sky access.
     *
     * Configured dimensions use the virtual sky calculation.
     * Other dimensions retain their normal Minecraft behavior.
     */
    public static boolean hasSkyAccess(
            Level level,
            BlockPos position
    ) {

        if (shouldOverrideVanillaSkyCheck(level)) {
            return hasConfiguredSkyAccess(level, position);
        }

        return level.canSeeSky(position);
    }


    /*
     * Performs the appropriate Selenite Skies sky access check.
     *
     * This method deliberately avoids calling Level.canSeeSky(), preventing recursion through BlockAndTintGetterMixin.
     */
    public static boolean hasConfiguredSkyAccess(
            Level level,
            BlockPos position
    ) {

        if (isVirtualSkyEnabled(level)) {
            return hasVirtualSkyAccess(level, position);
        }

        return hasVanillaSkyAccessIgnoringFluidObstructions(
                level,
                position
        );
    }


    /*
     * Checks whether a position has virtual sky access.
     */
    public static boolean hasVirtualSkyAccess(
            Level level,
            BlockPos position
    ) {

        return getVirtualSkyReport(level, position).hasAccess();
    }


    /*
     * Checks sky access using vanilla-style motion blocking, while ignoring fluids and powdered snow.
     *
     * This is only used when the fluid obstruction setting explicitly disables those obstructions for the current dimension.
     */
    private static boolean hasVanillaSkyAccessIgnoringFluidObstructions(
            Level level,
            BlockPos position
    ) {

        if (position.getY() < level.getMinBuildHeight()
                || position.getY() >= level.getMaxBuildHeight()) {

            return false;
        }

        BlockPos.MutableBlockPos cursor =
                new BlockPos.MutableBlockPos(
                        position.getX(),
                        position.getY() + 1,
                        position.getZ()
                );

        for (
                int y = position.getY() + 1;
                y < level.getMaxBuildHeight();
                y++
        ) {

            cursor.set(
                    position.getX(),
                    y,
                    position.getZ()
            );

            BlockState state = level.getBlockState(cursor);

            // Powdered snow is explicitly ignored.
            if (state.is(Blocks.POWDER_SNOW)) {
                continue;
            }

            /*
             * A fluid normally contributes to vanilla's sky obstruction check even when it does not block physical movement.
             *
             * When fluid obstruction is disabled, ignore that contribution.
             * Blocks that independently block motion remain obstructions.
             */
            if (!state.getFluidState().isEmpty()
                    && !state.blocksMotion()) {

                continue;
            }

            // Preserve normal block obstruction behavior.
            if (state.blocksMotion()) {
                return false;
            }
        }

        return true;
    }


    // ==================================================
    // Virtual Sky Report
    // ==================================================

    /*
     * Examines a position and explains whether it has virtual sky access.
     */
    public static SkyAccessReport getVirtualSkyReport(
            Level level,
            BlockPos position
    ) {

        if (!isVirtualSkyEnabled(level)) {

            return new SkyAccessReport(
                    SkyAccessStatus.NOT_ENABLED,
                    null,
                    0
            );
        }

        if (level.isOutsideBuildHeight(position)) {

            return new SkyAccessReport(
                    SkyAccessStatus.OUTSIDE_BUILD_HEIGHT,
                    null,
                    0
            );
        }

        int ignoredBlocks = 0;

        BlockPos.MutableBlockPos cursor =
                new BlockPos.MutableBlockPos(
                        position.getX(),
                        position.getY(),
                        position.getZ()
                );

        // Scan every block above the requested position.
        for (
                int y = position.getY() + 1;
                y < level.getMaxBuildHeight();
                y++
        ) {

            cursor.setY(y);

            BlockState state = level.getBlockState(cursor);


            // ------------------------------------------
            // Virtual Sky Source Blocks
            // ------------------------------------------

            // Virtual sky source blocks immediately grant access.
            if (isVirtualSkySourceBlock(level, cursor)) {

                return new SkyAccessReport(
                        SkyAccessStatus.SOURCE_BLOCK,
                        cursor.immutable(),
                        ignoredBlocks
                );
            }


            // ------------------------------------------
            // Explicitly Passable Blocks
            // ------------------------------------------

            // Explicitly passable blocks do not obstruct access.
            if (state.is(SeleniteSkiesTags.VIRTUAL_SKY_PASSABLE)) {

                ignoredBlocks++;
                continue;
            }


            // ------------------------------------------
            // Powdered Snow
            // ------------------------------------------

            if (state.is(Blocks.POWDER_SNOW)) {

                if (shouldTreatFluidsAsSkyObstructions(level)) {

                    return new SkyAccessReport(
                            SkyAccessStatus.OBSTRUCTED,
                            cursor.immutable(),
                            ignoredBlocks
                    );
                }

                ignoredBlocks++;
                continue;
            }


            // ------------------------------------------
            // Fluids
            // ------------------------------------------

            if (!state.getFluidState().isEmpty()) {

                if (shouldTreatFluidsAsSkyObstructions(level)) {

                    return new SkyAccessReport(
                            SkyAccessStatus.OBSTRUCTED,
                            cursor.immutable(),
                            ignoredBlocks
                    );
                }

                /*
                 * When fluid obstruction is disabled, ignore the fluid contribution if the block itself does not block motion.
                 *
                 * A solid waterlogged block can still obstruct through the normal block obstruction check below.
                 */
                if (!state.blocksMotion()) {

                    ignoredBlocks++;
                    continue;
                }
            }


            // ------------------------------------------
            // Normal Block Obstruction
            // ------------------------------------------

            if (isSkyBlockingBlock(level, cursor)) {

                return new SkyAccessReport(
                        SkyAccessStatus.OBSTRUCTED,
                        cursor.immutable(),
                        ignoredBlocks
                );
            }
        }


        // No obstruction was found.
        return new SkyAccessReport(
                SkyAccessStatus.OPEN_SKY,
                null,
                ignoredBlocks
        );
    }


    // ==================================================
    // Virtual Sky Source Blocks
    // ==================================================

    /*
     * Checks whether a block is configured as a virtual sky source.
     */
    public static boolean isVirtualSkySourceBlock(
            Level level,
            BlockPos position
    ) {

        BlockState state = level.getBlockState(position);

        String blockId = BuiltInRegistries.BLOCK
                .getKey(state.getBlock())
                .toString();

        return SeleniteSkiesConfig.VIRTUAL_SKY_SOURCE_BLOCKS
                .get()
                .contains(blockId);
    }


    // ==================================================
    // Normal Block Obstruction
    // ==================================================

    /*
     * Determines whether a block obstructs virtual sky access.
     */
    public static boolean isSkyBlockingBlock(
            Level level,
            BlockPos position
    ) {

        BlockState state = level.getBlockState(position);

        // Bedrock does not obstruct virtual sky access.
        if (state.is(Blocks.BEDROCK)) {
            return false;
        }

        // Explicitly passable blocks do not obstruct virtual sky.
        if (state.is(SeleniteSkiesTags.VIRTUAL_SKY_PASSABLE)) {
            return false;
        }

        // Fully light-blocking blocks obstruct virtual sky.
        return state.getLightBlock(level, position) >= 15;
    }


    // ==================================================
    // Lightning Rod Clearance
    // ==================================================

    /*
     * Checks whether a lightning rod has the clearance required to receive lightning particles.
     *
     * Virtual sky dimensions use Selenite Skies' sky rules.
     * Ordinary dimensions preserve vanilla's WORLD_SURFACE behavior unless fluid obstruction has been disabled for that dimension.
     */
    public static boolean hasLightningRodClearance(
            Level level,
            BlockPos position
    ) {

        // Virtual sky dimensions use Selenite Skies' sky rules.
        if (isVirtualSkyEnabled(level)) {

            return hasVirtualSkyAccess(level, position);
        }


        // Preserve vanilla behavior when fluid obstruction is enabled.
        if (shouldTreatFluidsAsSkyObstructions(level)) {

            return level.getHeight(
                    Heightmap.Types.WORLD_SURFACE,
                    position.getX(),
                    position.getZ()
            ) == position.getY() + 1;
        }


        // ----------------------------------------------
        // Custom Fluid-Aware World Surface Check
        // ----------------------------------------------

        BlockPos.MutableBlockPos cursor =
                new BlockPos.MutableBlockPos(
                        position.getX(),
                        position.getY() + 1,
                        position.getZ()
                );

        for (
                int y = position.getY() + 1;
                y < level.getMaxBuildHeight();
                y++
        ) {

            cursor.set(
                    position.getX(),
                    y,
                    position.getZ()
            );

            BlockState state = level.getBlockState(cursor);


            // Empty positions never obstruct the rod.
            if (state.isAir()) {
                continue;
            }


            // Powdered snow is ignored when the setting is disabled.
            if (state.is(Blocks.POWDER_SNOW)) {
                continue;
            }


            /*
             * Ignore fluid-only blocks, including flowing fluids.
             * A solid waterlogged block remains a normal obstruction.
             */
            if (!state.getFluidState().isEmpty()
                    && !state.blocksMotion()) {

                continue;
            }


            // Any other non-air block obstructs lightning rod clearance.
            return false;
        }

        return true;
    }

    private VirtualSky() {
    }
}