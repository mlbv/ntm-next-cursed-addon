/*
 * SPDX-FileCopyrightText: 2026 Leafia
 * SPDX-FileCopyrightText: 2026 movblock <admin@movblock.mov>
 * SPDX-License-Identifier: LicenseRef-PolyForm-Shield-1.0.0
 *
 * Copyright (C) 2026 movblock. All rights reserved.
 * Copyright (C) 2026 Leafia. All rights reserved.
 *
 * Licensed under the PolyForm Shield License 1.0.0.
 * You may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://polyformproject.org/licenses/shield/1.0.0/
 *
 * or in the LICENSE file in this repository.
 *
 * Required Notice: Copyright 2026 Leafia (https://github.com/ntmleafia)
 * Required Notice: Copyright 2026 movblock <admin@movblock.mov> (https://github.com/mlbv)
 */

package com.leafia.command;

import com.hbm.packet.PacketWire;
import com.leafia.entity.effect.LeafiaTorexCurves;
import com.leafia.entity.effect.LeafiaTorexes;
import com.leafia.packet.OperatorShakePayload;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public final class OperatorEffectCommands {
    private OperatorEffectCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        var root =
                Commands.literal("hbmleaf")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        root.then(
                Commands.literal("eases")
                        .executes(
                                context -> {
                                    context.getSource()
                                            .sendSuccess(
                                                    () -> header("commands.leafia.eases.header"),
                                                    false);
                                    for (String ease : LeafiaTorexCurves.commandNames())
                                        context.getSource()
                                                .sendSuccess(
                                                        () -> Component.literal("  " + ease),
                                                        false);
                                    return LeafiaTorexCurves.commandNames().size();
                                }));
        var torex = Commands.literal("torex");
        for (String mode : new String[] {"statFac", "statFacBale", "statFacEndo"})
            torex.then(torex(mode));
        root.then(torex);
        root.then(
                Commands.literal("shake")
                        .then(Commands.literal("?").executes(context -> help(context.getSource())))
                        .then(
                                Commands.argument("players", EntityArgument.players())
                                        .executes(context -> shake(context, null, ""))
                                        .then(
                                                Commands.argument(
                                                                "position",
                                                                BlockPosArgument.blockPos())
                                                        .executes(
                                                                context ->
                                                                        shake(
                                                                                context,
                                                                                BlockPosArgument
                                                                                        .getBlockPos(
                                                                                                context,
                                                                                                "position"),
                                                                                ""))
                                                        .then(
                                                                Commands.argument(
                                                                                "parameters",
                                                                                StringArgumentType
                                                                                        .greedyString())
                                                                        .suggests(
                                                                                (context,
                                                                                        builder) ->
                                                                                        parameters(
                                                                                                builder))
                                                                        .executes(
                                                                                context ->
                                                                                        shake(
                                                                                                context,
                                                                                                BlockPosArgument
                                                                                                        .getBlockPos(
                                                                                                                context,
                                                                                                                "position"),
                                                                                                StringArgumentType
                                                                                                        .getString(
                                                                                                                context,
                                                                                                                "parameters")))))
                                        .then(
                                                Commands.argument(
                                                                "parameters",
                                                                StringArgumentType.greedyString())
                                                        .suggests(
                                                                (context, builder) ->
                                                                        parameters(builder))
                                                        .executes(
                                                                context ->
                                                                        shake(
                                                                                context,
                                                                                null,
                                                                                StringArgumentType
                                                                                        .getString(
                                                                                                context,
                                                                                                "parameters"))))));
        dispatcher.register(root);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> torex(String mode) {
        return Commands.literal(mode)
                .then(
                        Commands.argument("position", BlockPosArgument.blockPos())
                                .then(
                                        Commands.argument("scale", FloatArgumentType.floatArg())
                                                .executes(context -> spawn(context, mode, true))
                                                .then(
                                                        Commands.argument(
                                                                        "sound",
                                                                        BoolArgumentType.bool())
                                                                .executes(
                                                                        context ->
                                                                                spawn(
                                                                                        context,
                                                                                        mode,
                                                                                        BoolArgumentType
                                                                                                .getBool(
                                                                                                        context,
                                                                                                        "sound"))))));
    }

    private static int spawn(
            CommandContext<CommandSourceStack> context, String mode, boolean sound) {
        float scale = FloatArgumentType.getFloat(context, "scale");
        if (!Float.isFinite(scale) || (mode.equals("statFac") && scale < 0)) {
            context.getSource()
                    .sendFailure(Component.translatable("commands.leafia.torex.invalid_scale"));
            return 0;
        }
        BlockPos position = BlockPosArgument.getBlockPos(context, "position");
        var level = context.getSource().getLevel();
        var entity =
                switch (mode) {
                    case "statFac" ->
                            LeafiaTorexes.normal(
                                    level,
                                    position.getX(),
                                    position.getY(),
                                    position.getZ(),
                                    scale,
                                    sound);
                    case "statFacBale" ->
                            LeafiaTorexes.balefire(
                                    level,
                                    position.getX(),
                                    position.getY(),
                                    position.getZ(),
                                    scale,
                                    sound);
                    case "statFacEndo" ->
                            LeafiaTorexes.endothermic(
                                    level,
                                    position.getX(),
                                    position.getY(),
                                    position.getZ(),
                                    scale,
                                    sound);
                    default -> throw new IllegalArgumentException("Unknown Torex mode " + mode);
                };
        context.getSource()
                .sendSuccess(
                        () ->
                                Component.translatable(
                                        "commands.summon.success", entity.getDisplayName()),
                        true);
        return 1;
    }

    private static int shake(
            CommandContext<CommandSourceStack> context, BlockPos position, String parameters)
            throws CommandSyntaxException {
        OperatorShakeSettings settings;
        try {
            settings = OperatorShakeSettings.parse(parameters);
        } catch (IllegalArgumentException refused) {
            context.getSource()
                    .sendFailure(Component.translatable("commands.leafia.shake.invalid"));
            return 0;
        }
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "players");
        for (ServerPlayer player : players)
            PacketWire.sendTo(new OperatorShakePayload(position, settings), player);
        return players.size();
    }

    private static int help(CommandSourceStack source) {
        source.sendSuccess(() -> header("commands.leafia.shake.examples"), false);
        int row = 0;
        for (String example :
                new String[] {
                    "/hbmleaf shake @a",
                    "/hbmleaf shake @a ~ ~ ~",
                    "/hbmleaf shake @a ~ ~ ~ duration*2",
                    "/hbmleaf shake @a intensity=9 range=30 duration=15",
                    "/hbmleaf shake @a type=smooth",
                    "/hbmleaf shake @a type=smooth preset=RUPTURE",
                    "/hbmleaf shake @a type=smooth preset=RUPTURE intensity*2",
                    "/hbmleaf shake @a ~ ~ ~ type=smooth curve=60 intensity=20 duration=30"
                }) {
            boolean dark = row++ % 2 == 1;
            source.sendSuccess(
                    () ->
                            Component.literal("  " + example)
                                    .withStyle(
                                            style ->
                                                    style.withColor(
                                                                    dark
                                                                            ? ChatFormatting
                                                                                    .DARK_GRAY
                                                                            : ChatFormatting.GRAY)
                                                            .withHoverEvent(
                                                                    new HoverEvent.ShowText(
                                                                            Component.translatable(
                                                                                    "commands.leafia.shake.try_example")))
                                                            .withClickEvent(
                                                                    new ClickEvent.SuggestCommand(
                                                                            example))),
                    false);
        }
        source.sendSuccess(Component::empty, false);
        source.sendSuccess(() -> header("commands.leafia.shake.types"), false);
        source.sendSuccess(() -> Component.literal("  simple | smooth"), false);
        source.sendSuccess(Component::empty, false);
        source.sendSuccess(() -> header("commands.leafia.shake.presets"), false);
        row = 0;
        for (String preset :
                new String[] {
                    "RUPTURE (r=25.0 i=8.0 c=2.0 s=8.0)",
                    "EXPLOSION (r=62.5 i=12.0 c=3.0 s=8.0)",
                    "QUAKE (r=350.0 i=4.0 c=3.0 s=4.0)",
                    "PWR_NEAR (i*2 s*2 d/1.5 bloomD*0.75)",
                    "PWR_FAR (i/2 s/2 blurD*2)"
                }) {
            int split = preset.indexOf(' ');
            boolean dark = row++ % 2 == 0;
            source.sendSuccess(
                    () ->
                            Component.literal("  " + preset.substring(0, split))
                                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC)
                                    .append(
                                            Component.literal(preset.substring(split))
                                                    .withStyle(
                                                            dark
                                                                    ? ChatFormatting.DARK_GRAY
                                                                    : ChatFormatting.GRAY)),
                    false);
        }
        source.sendSuccess(Component::empty, false);
        source.sendSuccess(() -> header("commands.leafia.shake.defaults"), false);
        source.sendSuccess(
                () ->
                        Component.literal(
                                "  range=25 intensity=4 curve=2 speed=4 duration=5 ease=expoOut"),
                false);
        source.sendSuccess(
                () ->
                        Component.literal(
                                "  blurExponent=2 blurDulling=16 bloomExponent=6 bloomDulling=16"),
                false);
        source.sendSuccess(Component::empty, false);
        source.sendSuccess(
                () ->
                        Component.translatable("commands.leafia.shake.eases_hint")
                                .withStyle(ChatFormatting.GREEN),
                false);
        return 1;
    }

    private static MutableComponent header(String key) {
        return Component.translatable(key).withStyle(ChatFormatting.LIGHT_PURPLE);
    }

    private static CompletableFuture<Suggestions> parameters(SuggestionsBuilder builder) {
        var values = new ArrayList<String>();
        values.add("type=simple");
        values.add("type=smooth");
        for (String preset : new String[] {"RUPTURE", "EXPLOSION", "QUAKE", "PWR_NEAR", "PWR_FAR"})
            values.add("preset=" + preset);
        for (String numeric : OperatorShakeSettings.numericNames())
            for (char operator : new char[] {'=', '+', '-', '*', '/'})
                values.add(numeric + operator);
        for (String ease : LeafiaTorexCurves.commandNames()) values.add("ease=" + ease);
        values.add("ease=none");
        return SharedSuggestionProvider.suggest(
                values, builder.createOffset(builder.getInput().lastIndexOf(' ') + 1));
    }
}
