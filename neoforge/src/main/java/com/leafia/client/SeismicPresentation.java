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

package com.leafia.client;

import com.hbm.util.GameTime;
import com.leafia.handler.seismic.StructuralIntegrity;
import java.util.Random;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.state.BlockState;

public final class SeismicPresentation {
    public static final class LevelState {
        private long lastTick = Long.MIN_VALUE;
        private float fov = 1, shakeX, shakeY;
    }

    private static final Random RANDOM = new Random();

    private SeismicPresentation() {}

    public static void tick() {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null || client.player == null || client.isPaused()) return;
        var state = CursedClientLevel.of(level).leafia$seismic();
        long tick = GameTime.ticks();
        if (tick == state.lastTick) return;
        state.lastTick = tick;
        if (SeismicClientState.value() > 0 && client.player.onGround()) {
            state.fov = 1 - RANDOM.nextInt(2) * .02F;
            state.shakeX = RANDOM.nextFloat() - .5F;
            state.shakeY = RANDOM.nextFloat() - .5F;
        } else {
            state.fov = 1;
            state.shakeX = state.shakeY = 0;
        }
    }

    public static float fov(ClientLevel level) {
        return CursedClientLevel.of(level).leafia$seismic().fov;
    }

    public static float cameraX() {
        return current().shakeX * .05F;
    }

    public static float cameraY() {
        return current().shakeY * .005F;
    }

    private static LevelState current() {
        return CursedClientLevel.of(Minecraft.getInstance().level).leafia$seismic();
    }

    public static BlockState heldState(ItemStack stack) {
        var block = ((BlockItem) stack.getItem()).getBlock();
        return stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY)
                .apply(block.defaultBlockState());
    }

    public static void tooltip(ItemStack stack, Consumer<Component> output) {
        if (!SeismicClientState.automatic() || !(stack.getItem() instanceof BlockItem)) return;
        var state = heldState(stack);
        int mass = StructuralIntegrity.mass(state), glue = StructuralIntegrity.glue(state);
        output.accept(
                Component.translatable("gui.leafia.structural_integrity.title")
                        .withStyle(ChatFormatting.RED));
        output.accept(
                Component.translatable(
                                "gui.leafia.structural_integrity.mass", mass == -1 ? "?" : mass)
                        .withStyle(ChatFormatting.DARK_RED));
        output.accept(
                Component.translatable(
                                "gui.leafia.structural_integrity.glue", glue == -1 ? "?" : glue)
                        .withStyle(ChatFormatting.DARK_RED));
    }
}
