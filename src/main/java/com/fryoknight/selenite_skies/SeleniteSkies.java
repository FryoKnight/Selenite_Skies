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

package com.fryoknight.selenite_skies;

import com.fryoknight.selenite_skies.config.SeleniteSkiesConfig;
import com.fryoknight.selenite_skies.commands.SeleniteSkiesCommands;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

import org.slf4j.Logger;

@Mod(SeleniteSkies.MOD_ID)
public class SeleniteSkies {

    // The unique identifier for this mod.
    public static final String MOD_ID = "selenite_skies";

    // Logger used for messages in the Minecraft console.
    public static final Logger LOGGER = LogUtils.getLogger();

    public SeleniteSkies(ModContainer modContainer) {

        // Register the server-side configuration.
        modContainer.registerConfig(
                ModConfig.Type.SERVER,
                SeleniteSkiesConfig.SPEC
        );

        NeoForge.EVENT_BUS.addListener(
                SeleniteSkiesCommands::registerCommands
        );

        LOGGER.info("Selenite Skies has been initialized!");
    }
}