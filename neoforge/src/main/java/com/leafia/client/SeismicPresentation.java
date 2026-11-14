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
    private static final Random RANDOM = new Random();
    private static ClientLevel world;
    private static long lastTick = Long.MIN_VALUE;
    private static float fov = 1, shakeX, shakeY;

    private SeismicPresentation() {}

    public static void tick() {
        var client = Minecraft.getInstance();
        if (client.level != world) {
            clear();
            world = client.level;
        }
        if (world == null || client.player == null || client.isPaused()) return;
        long tick = GameTime.ticks();
        if (tick == lastTick) return;
        lastTick = tick;
        if (SeismicClientState.value() > 0 && client.player.onGround()) {
            fov = 1 - RANDOM.nextInt(2) * .02F;
            shakeX = RANDOM.nextFloat() - .5F;
            shakeY = RANDOM.nextFloat() - .5F;
        } else {
            fov = 1;
            shakeX = shakeY = 0;
        }
    }

    public static float fov() {
        return fov;
    }

    public static float cameraX() {
        return shakeX * .05F;
    }

    public static float cameraY() {
        return shakeY * .005F;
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

    public static void clear() {
        world = null;
        lastTick = Long.MIN_VALUE;
        fov = 1;
        shakeX = shakeY = 0;
    }
}
