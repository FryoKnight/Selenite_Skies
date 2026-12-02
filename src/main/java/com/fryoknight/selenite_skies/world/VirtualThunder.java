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

import com.fryoknight.selenite_skies.config.SeleniteSkiesConfig;

import net.minecraft.world.level.Level;

public final class VirtualThunder {

    /*
     * Checks whether virtual thunder is enabled in this dimension.
     */
    public static boolean isVirtualThunderEnabled(Level level) {

        String dimensionId = level.dimension().location().toString();

        return SeleniteSkiesConfig.VIRTUAL_THUNDER_DIMENSIONS
                .get()
                .contains(dimensionId);
    }

    /*
     * Checks whether the dimension is currently considered thundering.
     *
     * Natural thunderstorms remain recognized in dimensions that are not configured for virtual thunder.
     */
    public static boolean hasThunder(Level level) {

        return isVirtualThunderEnabled(level)
                || level.isThundering();
    }

    private VirtualThunder() {
    }
}