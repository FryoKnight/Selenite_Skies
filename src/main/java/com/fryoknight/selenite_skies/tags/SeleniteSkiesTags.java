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

package com.fryoknight.selenite_skies.tags;

import com.fryoknight.selenite_skies.SeleniteSkies;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class SeleniteSkiesTags {

    public static final TagKey<Block> VIRTUAL_SKY_PASSABLE =
            TagKey.create(
                    Registries.BLOCK,
                    ResourceLocation.fromNamespaceAndPath(
                            SeleniteSkies.MOD_ID,
                            "virtual_sky_passable"
                    )
            );

    private SeleniteSkiesTags() {
    }
}