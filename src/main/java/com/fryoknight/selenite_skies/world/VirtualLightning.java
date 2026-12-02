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

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;

import org.jetbrains.annotations.Nullable;

public final class VirtualLightning {

    /**
     * Creates a real lightning strike above a target block.
     *
     * The target block should normally be the surface block underneath the desired lightning strike.
     */
    public static boolean strikeBlock(
            ServerLevel level,
            BlockPos targetBlock
    ) {

        return strikeBlock(level, targetBlock, null);
    }

    /*
     * Creates a real lightning strike above a target block.
     *
     * An optional player can be supplied as the cause of the strike.
     */
    public static boolean strikeBlock(
            ServerLevel level,
            BlockPos targetBlock,
            @Nullable ServerPlayer cause
    ) {

        // Lightning appears in the space immediately above the block.
        BlockPos strikePosition = targetBlock.above();

        if (!canStrikeAt(level, strikePosition)) {
            return false;
        }

        if (VirtualSky.isSkyBlockingBlock(level, strikePosition)) {
            return false;
        }

        return spawnLightning(
                level,
                strikePosition.getX() + 0.5D,
                strikePosition.getY(),
                strikePosition.getZ() + 0.5D,
                cause
        );
    }

    /*
     * Creates a real lightning strike directly at an entity.
     */
    public static boolean strikeEntity(
            ServerLevel level,
            Entity target
    ) {

        return strikeEntity(level, target, null);
    }

    /*
     * Creates a real lightning strike directly at an entity.
     *
     * An optional player can be supplied as the cause of the strike.
     */
    public static boolean strikeEntity(
            ServerLevel level,
            Entity target,
            @Nullable ServerPlayer cause
    ) {

        if (target.level() != level || target.isRemoved()) {
            return false;
        }

        BlockPos strikePosition = target.blockPosition();

        if (!canStrikeAt(level, strikePosition)) {
            return false;
        }

        return spawnLightning(
                level,
                target.getX(),
                target.getY(),
                target.getZ(),
                cause
        );
    }

    /*
     * Checks whether lightning can be created at a position.
     */
    private static boolean canStrikeAt(
            ServerLevel level,
            BlockPos position
    ) {

        return level.hasChunkAt(position)
                && VirtualSky.hasSkyAccess(level, position);
    }

    /*
     * Creates and adds an actual Minecraft lightning bolt.
     */
    private static boolean spawnLightning(
            ServerLevel level,
            double x,
            double y,
            double z,
            @Nullable ServerPlayer cause
    ) {

        LightningBolt lightning =
                EntityType.LIGHTNING_BOLT.create(level);

        if (lightning == null) {
            return false;
        }

        lightning.moveTo(x, y, z);

        // Ensure this is a gameplay-affecting lightning bolt.
        lightning.setVisualOnly(false);

        if (cause != null) {
            lightning.setCause(cause);
        }

        return level.addFreshEntity(lightning);
    }

    private VirtualLightning() {
    }
}