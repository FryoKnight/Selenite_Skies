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

import com.fryoknight.selenite_skies.world.VirtualThunder;

import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Level.class, remap = false)
public abstract class LevelMixin {

    @Inject(
        method = "isThundering",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void selenite_skies$isThundering(
        CallbackInfoReturnable<Boolean> cir
    ) {
        // Get the Level instance being checked.
        Level level = (Level) (Object) this;

        // Only apply virtual thunder to configured dimensions.
        if (!VirtualThunder.isVirtualThunderEnabled(level)) {
            return;
        }

        // Treat configured dimensions as thundering.
        cir.setReturnValue(true);
    }
}
