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

package com.fryoknight.selenite_skies.commands;

import com.fryoknight.selenite_skies.world.VirtualLightning;
import com.fryoknight.selenite_skies.world.VirtualSky;
import com.fryoknight.selenite_skies.world.VirtualThunder;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class SeleniteSkiesCommands {

    /**
     * Registers all Selenite Skies commands.
     */
    public static void registerCommands(RegisterCommandsEvent event) {

        event.getDispatcher().register(
                Commands.literal("seleniteskies")

                        // Display help when no subcommand is supplied.
                        .executes(context ->
                                showHelp(context.getSource())
                        )

                        // General dimension information.
                        .then(Commands.literal("info")
                                .executes(context ->
                                        showInfo(context.getSource())
                                )
                        )

                        // Sky access diagnostics.
                        .then(Commands.literal("sky")
                                .executes(context ->
                                        checkSky(context.getSource())
                                )
                        )

                        // Real lightning diagnostics.
                        .then(Commands.literal("lightning")
                                .requires(source -> source.hasPermission(2))
                                .executes(context ->
                                        strikeLookedAtBlock(context.getSource())
                                )

                                .then(Commands.literal("entity")
                                        .then(Commands.argument(
                                                "target",
                                                EntityArgument.entity()
                                        ).executes(context ->
                                                strikeEntity(
                                                        context.getSource(),
                                                        EntityArgument.getEntity(
                                                                context,
                                                                "target"
                                                        )
                                                )
                                        ))
                                )
                        )
        );
    }


    /*
     * Displays the available commands and their usage.
     */
    private static int showHelp(CommandSourceStack source) {

        source.sendSuccess(
                () -> Component.literal("Selenite Skies Commands")
                        .withStyle(ChatFormatting.AQUA),
                false
        );

        sendHelpLine(
                source,
                "/seleniteskies",
                "Display this help page."
        );

        sendHelpLine(
                source,
                "/seleniteskies info",
                "Display information about your current dimension."
        );

        sendHelpLine(
                source,
                "/seleniteskies sky",
                "Check sky access, thunder, and nearby obstructions."
        );

        sendHelpLine(
                source,
                "/seleniteskies lightning",
                "Create a lightning bolt at the block you are looking at."
        );

        sendHelpLine(
                source,
                "/seleniteskies lightning entity <target>",
                "Create a lightning bolt at the specified entity."
        );

        source.sendSuccess(
                () -> Component.literal(
                        "The lightning commands require permission level 2."
                ).withStyle(ChatFormatting.YELLOW),
                false
        );

        return Command.SINGLE_SUCCESS;
    }


    /*
     * Displays information about the player's current dimension.
     */
    private static int showInfo(CommandSourceStack source)
            throws CommandSyntaxException {

        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = source.getLevel();

        BlockPos position = player.blockPosition();

        String dimensionId = level.dimension()
                .location()
                .toString();

        boolean virtualSkyEnabled =
                VirtualSky.isVirtualSkyEnabled(level);

        boolean skyAccess =
                VirtualSky.hasSkyAccess(level, position);

        boolean virtualThunderEnabled =
                VirtualThunder.isVirtualThunderEnabled(level);

        // Read the actual weather state, bypassing the Level Mixin.
        boolean actualThunder =
                level.getLevelData().isThundering();

        // Read Minecraft's Level method.
        boolean nativeThunder =
                level.isThundering();

        // Read Selenite Skies' own thunder calculation.
        boolean thunder =
                VirtualThunder.hasThunder(level);

        sendLine(
                source,
                "Dimension: ",
                dimensionId,
                ChatFormatting.AQUA
        );

        sendLine(
                source,
                "Position: ",
                formatPosition(position),
                ChatFormatting.GRAY
        );

        sendBoolean(
                source,
                "Virtual Sky Enabled: ",
                virtualSkyEnabled
        );

        sendBoolean(
                source,
                "Sky Access At Position: ",
                skyAccess
        );

        sendBoolean(
                source,
                "Virtual Thunder Enabled: ",
                virtualThunderEnabled
        );

        sendBoolean(
                source,
                "Actual Thunderstorm: ",
                actualThunder
        );

        sendBoolean(
                source,
                "Level.isThundering() Result: ",
                nativeThunder
        );

        sendBoolean(
                source,
                "Selenite Skies Thunder Result: ",
                thunder
        );

        return Command.SINGLE_SUCCESS;
    }


    /**
     * Checks sky access at the block space being looked at.
     *
     * The position immediately adjacent to the face of the targeted block is checked, rather than the targeted block itself.
     *
     * This avoids treating the block being looked at as an obstruction when the player is looking down at a surface.
     *
     * If the player is not looking at a block within 8 blocks, their current position is checked instead.
     */
    private static int checkSky(CommandSourceStack source)
            throws CommandSyntaxException {

        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = source.getLevel();

        HitResult hit = player.pick(8.0D, 0.0F, false);

        BlockPos position;
        BlockPos targetBlockPosition = null;
        String checkTarget;

        if (hit instanceof BlockHitResult blockHit
                && hit.getType() != HitResult.Type.MISS) {

            targetBlockPosition = blockHit.getBlockPos();

            // Check the space on the side of the block facing the player.
            position = targetBlockPosition.relative(
                    blockHit.getDirection()
            );

            checkTarget = "Space beside looked-at block";
        }
        else {

            position = player.blockPosition();
            checkTarget = "Standing position";
        }

        boolean virtualSkyEnabled =
                VirtualSky.isVirtualSkyEnabled(level);

        boolean skyAccess =
                VirtualSky.hasSkyAccess(level, position);

        boolean virtualThunderEnabled =
                VirtualThunder.isVirtualThunderEnabled(level);

        boolean actualThunder =
                level.getLevelData().isThundering();

        boolean thunder =
                VirtualThunder.hasThunder(level);

        // Determine which system provides thunder.
        String thunderSource;

        if (virtualThunderEnabled) {

            thunderSource = actualThunder
                    ? "Virtual + Natural"
                    : "Virtual";
        }
        else {

            thunderSource = "Vanilla";
        }

        // Display the position being checked.
        sendLine(
                source,
                "Checking: ",
                checkTarget,
                ChatFormatting.AQUA
        );

        sendLine(
                source,
                "Coordinates: ",
                formatPosition(position),
                ChatFormatting.GRAY
        );

        // Show the targeted block separately when applicable.
        if (targetBlockPosition != null) {

            sendLine(
                    source,
                    "Looked-at Block: ",
                    getBlockId(level, targetBlockPosition),
                    ChatFormatting.AQUA
            );

            sendLine(
                    source,
                    "Target Coordinates: ",
                    formatPosition(targetBlockPosition),
                    ChatFormatting.GRAY
            );
        }

        // Report sky access and its source.
        String skySource = virtualSkyEnabled
                ? "Selenite Skies"
                : "Vanilla";

        sendLine(
                source,
                "Sky Access: ",
                (skyAccess ? "YES" : "NO")
                        + " (" + skySource + ")",
                skyAccess
                        ? ChatFormatting.GREEN
                        : ChatFormatting.RED
        );

        // Report the current thunder state.
        sendLine(
                source,
                "Thunder / Lightning: ",
                (thunder ? "YES" : "NO")
                        + " (" + thunderSource + ")",
                thunder
                        ? ChatFormatting.GREEN
                        : ChatFormatting.RED
        );

        /*
        * Provide obstruction or source-block information.
        */
        if (virtualSkyEnabled) {

            VirtualSky.SkyAccessReport report =
                    VirtualSky.getVirtualSkyReport(level, position);

            displayVirtualSkyDetails(
                    source,
                    level,
                    report
            );
        }
        else {

            displayVanillaSkyDetails(
                    source,
                    level,
                    position,
                    skyAccess
            );
        }

        return Command.SINGLE_SUCCESS;
    }

        /*
        * Displays the detailed virtual sky report.
        */
        private static void displayVirtualSkyDetails(
                CommandSourceStack source,
                ServerLevel level,
                VirtualSky.SkyAccessReport report
        ) {

        switch (report.status()) {

                case OPEN_SKY -> sendLine(
                        source,
                        "Obstruction: ",
                        "None. Open sky detected.",
                        ChatFormatting.GREEN
                );

                case SOURCE_BLOCK -> {

                BlockPos sourcePosition = report.relevantBlock();

                String blockId = getBlockId(
                        level,
                        sourcePosition
                );

                sendLine(
                        source,
                        "Sky Source: ",
                        blockId,
                        ChatFormatting.AQUA
                );

                sendLine(
                        source,
                        "Source Position: ",
                        formatPosition(sourcePosition),
                        ChatFormatting.GRAY
                );
                }

                case OBSTRUCTED -> {

                BlockPos obstruction = report.relevantBlock();

                String blockId = getBlockId(
                        level,
                        obstruction
                );

                sendLine(
                        source,
                        "Obstruction: ",
                        blockId,
                        ChatFormatting.RED
                );

                sendLine(
                        source,
                        "Obstruction Position: ",
                        formatPosition(obstruction),
                        ChatFormatting.GRAY
                );
                }

                case OUTSIDE_BUILD_HEIGHT -> sendLine(
                        source,
                        "Obstruction: ",
                        "Position is outside build height.",
                        ChatFormatting.RED
                );

                case NOT_ENABLED -> sendLine(
                        source,
                        "Sky Details: ",
                        "Virtual sky is disabled for this dimension.",
                        ChatFormatting.YELLOW
                );
        }

        if (report.ignoredPassableBlocks() > 0) {

                sendLine(
                        source,
                        "Passable Blocks Ignored: ",
                        String.valueOf(report.ignoredPassableBlocks()),
                        ChatFormatting.GRAY
                );
        }
        }


        /*
        * Displays obstruction information using vanilla sky visibility.
        */
        private static void displayVanillaSkyDetails(
                CommandSourceStack source,
                ServerLevel level,
                BlockPos position,
                boolean skyAccess
        ) {

        if (skyAccess) {

                sendLine(
                        source,
                        "Obstruction: ",
                        "None. Open sky detected.",
                        ChatFormatting.GREEN
                );

                return;
        }

        BlockPos obstruction = findVanillaObstruction(
                level,
                position
        );

        if (obstruction != null) {

                sendLine(
                        source,
                        "Obstruction: ",
                        getBlockId(level, obstruction),
                        ChatFormatting.RED
                );

                sendLine(
                        source,
                        "Obstruction Position: ",
                        formatPosition(obstruction),
                        ChatFormatting.GRAY
                );
        }
        else {

                sendLine(
                        source,
                        "Obstruction: ",
                        "Could not identify a specific obstruction.",
                        ChatFormatting.YELLOW
                );
        }
        }


    /**
     * Finds the first vanilla sky obstruction above a position.
     *
     * This method is only used when virtual sky is disabled.
     *
     * It searches upward until vanilla reports that sky is visible.
     * The block immediately below that position is considered the obstruction.
     */
    private static BlockPos findVanillaObstruction(
            Level level,
            BlockPos position
    ) {

        BlockPos.MutableBlockPos cursor =
                new BlockPos.MutableBlockPos(
                        position.getX(),
                        position.getY(),
                        position.getZ()
                );

        for (
                int y = position.getY() + 1;
                y < level.getMaxBuildHeight();
                y++
        ) {

            cursor.setY(y);

            if (level.canSeeSky(cursor)) {

                return new BlockPos(
                        position.getX(),
                        y - 1,
                        position.getZ()
                );
            }
        }

        // Vanilla never found a position with direct sky visibility.
        return null;
    }


    /*
     * Attempts to strike the block currently being looked at.
     */
    private static int strikeLookedAtBlock(CommandSourceStack source)
            throws CommandSyntaxException {

        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = source.getLevel();

        HitResult hit = player.pick(64.0D, 0.0F, false);

        if (!(hit instanceof BlockHitResult blockHit)
                || hit.getType() == HitResult.Type.MISS) {

            source.sendFailure(
                    Component.literal(
                            "You must be looking at a block within 8 blocks."
                    )
            );

            return 0;
        }

        BlockPos targetBlock = blockHit.getBlockPos();

        boolean spawned = VirtualLightning.strikeBlock(
                level,
                targetBlock,
                player
        );

        if (!spawned) {

            source.sendFailure(
                    Component.literal(
                            "Lightning could not be created at that position. "
                                    + "Check sky access and build height."
                    )
            );

            return 0;
        }

        sendLine(
                source,
                "Lightning: ",
                "Successfully created a lightning bolt!",
                ChatFormatting.GREEN
        );

        sendLine(
                source,
                "Target Block: ",
                getBlockId(level, targetBlock),
                ChatFormatting.AQUA
        );

        sendLine(
                source,
                "Target Position: ",
                formatPosition(targetBlock),
                ChatFormatting.GRAY
        );

        return Command.SINGLE_SUCCESS;
    }


    /*
     * Attempts to strike a specified entity.
     */
    private static int strikeEntity(
            CommandSourceStack source,
            Entity target
    ) throws CommandSyntaxException {

        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = source.getLevel();

        boolean spawned = VirtualLightning.strikeEntity(
                level,
                target,
                player
        );

        if (!spawned) {

            source.sendFailure(
                    Component.literal(
                            "Lightning could not be created at the target. "
                                    + "Check sky access and target position."
                    )
            );

            return 0;
        }

        sendLine(
                source,
                "Lightning: ",
                "Successfully created a lightning bolt!",
                ChatFormatting.GREEN
        );

        sendLine(
                source,
                "Target Entity: ",
                target.getName().getString(),
                ChatFormatting.AQUA
        );

        sendLine(
                source,
                "Target Position: ",
                formatPosition(target.blockPosition()),
                ChatFormatting.GRAY
        );

        return Command.SINGLE_SUCCESS;
    }


    /*
     * Sends a help command line.
     */
    private static void sendHelpLine(
            CommandSourceStack source,
            String command,
            String description
    ) {

        source.sendSuccess(
                () -> Component.literal(command)
                        .withStyle(ChatFormatting.AQUA)
                        .append(
                                Component.literal(" - " + description)
                                        .withStyle(ChatFormatting.GRAY)
                        ),
                false
        );
    }


    /*
     * Sends a colored information line.
     */
    private static void sendLine(
            CommandSourceStack source,
            String label,
            String value,
            ChatFormatting color
    ) {

        source.sendSuccess(
                () -> Component.literal(label)
                        .withStyle(ChatFormatting.GRAY)
                        .append(
                                Component.literal(value).withStyle(color)
                        ),
                false
        );
    }


    /*
     * Sends a boolean value with appropriate coloring.
     */
    private static void sendBoolean(
            CommandSourceStack source,
            String label,
            boolean value
    ) {

        sendLine(
                source,
                label,
                value ? "Yes" : "No",
                value ? ChatFormatting.GREEN : ChatFormatting.RED
        );
    }


    /*
     * Gets the registry ID of a block at a position.
     */
    private static String getBlockId(
            ServerLevel level,
            BlockPos position
    ) {

        return BuiltInRegistries.BLOCK
                .getKey(level.getBlockState(position).getBlock())
                .toString();
    }


    /*
     * Formats a block position.
     */
    private static String formatPosition(BlockPos position) {

        return position.getX() + ", "
                + position.getY() + ", "
                + position.getZ();
    }


    private SeleniteSkiesCommands() {
    }
}