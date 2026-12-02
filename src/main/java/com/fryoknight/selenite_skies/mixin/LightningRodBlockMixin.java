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

package com.fryoknight.selenite_skies.mixin;

import com.fryoknight.selenite_skies.world.VirtualSky;
import com.fryoknight.selenite_skies.world.VirtualThunder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightningRodBlock.class)
public abstract class LightningRodBlockMixin {

    @Inject(
        method = "animateTick",
        at = @At("HEAD"),
        cancellable = true
    )
    private void selenite_skies$animateTick(
            BlockState state,
            Level level,
            BlockPos pos,
            RandomSource random,
            CallbackInfo ci
    ) {

        if (!VirtualSky.shouldOverrideVanillaSkyCheck(level)) {
            return;
        }

        boolean hasThunder =
                VirtualThunder.hasThunder(level);

        boolean particleTick =
                (long) level.random.nextInt(200)
                        <= level.getGameTime() % 200L;

        boolean hasSkyAccess =
                VirtualSky.hasLightningRodClearance(level, pos);

        if (hasThunder && particleTick && hasSkyAccess) {

            ParticleUtils.spawnParticlesAlongAxis(
                    state.getValue(DirectionalBlock.FACING).getAxis(),
                    level,
                    pos,
                    0.125,
                    ParticleTypes.ELECTRIC_SPARK,
                    UniformInt.of(1, 2)
            );
        }

        ci.cancel();
    }
}