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

package com.leafia.blockentity.machine.lftr;

import com.hbm.interfaces.ToolTypeProvider;
import com.hbm.platform.Platform;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.inventory.fluid.TaggedFluidTank;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Containers;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class MSRArbitraryBlockEntity extends MSRBlockEntity {
    private volatile ItemStack display = ItemStack.EMPTY;

    public MSRArbitraryBlockEntity(BlockPos position, BlockState state) {
        super(
                CursedBlockEntities.MSR_ARBITRARY.get(),
                position,
                state,
                1000,
                TaggedFluidTank.FillMode.EXACT);
    }

    public ItemStack display() {
        return display.copy();
    }

    public BlockState displayState() {
        return display.getItem() instanceof BlockItem item
                ? item.getBlock().defaultBlockState()
                : getBlockState();
    }

    public static boolean canDisplay(ItemStack stack) {
        return Platform.canFitInsideContainerItems(stack)
                && stack.getItem() instanceof BlockItem item
                && !(stack.getItem() instanceof ToolTypeProvider)
                && item.getBlock().defaultBlockState().getRenderShape() == RenderShape.MODEL;
    }

    private static void validateDisplay(ItemStack stack) {
        if (!stack.isEmpty() && !canDisplay(stack))
            throw new IllegalArgumentException(
                    "MSR arbitrary display requires a non-container block model");
    }

    public void display(ItemStack replacement) {
        validateDisplay(replacement);
        if (ItemStack.matches(display, replacement)) return;
        display = replacement.copyWithCount(replacement.isEmpty() ? 0 : 1);
        markChanged();
        syncUnitsChanged(-1, 2L);
        networkPackNTTracking();
    }

    @Override
    public void preRemoveSideEffects(BlockPos position, BlockState state) {
        if (!display.isEmpty())
            Containers.dropItemStack(
                    level, position.getX(), position.getY(), position.getZ(), display);
        super.preRemoveSideEffects(position, state);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("display", ItemStack.OPTIONAL_CODEC, display);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        var restored = input.read("display", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        validateDisplay(restored);
        display = restored;
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 2L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == 1)
            ItemStack.OPTIONAL_STREAM_CODEC.encode(
                    new RegistryFriendlyByteBuf(output, level.registryAccess()), display);
        else super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 1) {
            var restored =
                    ItemStack.OPTIONAL_STREAM_CODEC.decode(
                            new RegistryFriendlyByteBuf(input, level.registryAccess()));
            validateDisplay(restored);
            display = restored;
            level.sendBlockUpdated(
                    worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        } else super.readSyncUnit(unit, input);
    }
}
