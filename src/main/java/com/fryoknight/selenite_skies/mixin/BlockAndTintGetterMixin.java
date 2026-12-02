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

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockAndTintGetter.class, remap = false)
public interface BlockAndTintGetterMixin {

    @Inject(
        method = "canSeeSky",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void selenite_skies$canSeeSky(
            BlockPos position,
            CallbackInfoReturnable<Boolean> cir
    ) {

        if (!(this instanceof Level level)) {
            return;
        }

        if (!VirtualSky.shouldOverrideVanillaSkyCheck(level)) {
            return;
        }

        cir.setReturnValue(
                VirtualSky.hasConfiguredSkyAccess(level, position)
        );
    }
}