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

package com.leafia.blocks.network;

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.network.FluidDuctBlock;
import com.hbm.blocks.network.FluidPipeBlock;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.interfaces.LookOverlay;
import com.leafia.blockentity.network.AmatChargerBlockEntity;
import com.leafia.blockentity.network.AmatDuctOperations;
import com.leafia.blocks.CursedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class AmatChargerBlock extends FluidDuctBlock
        implements TickingEntityBlock, CapabilityBlock {
    public AmatChargerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new AmatChargerBlockEntity(position, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.AMAT_DUCT_CHARGER).powerIn();
    }

    @Override
    public boolean hasPowerContact(
            Level level, BlockPos position, BlockState state, Direction side) {
        return true;
    }

    @Override
    protected void createNodes(ServerLevel level, BlockPos position, BlockState state) {
        AmatDuctOperations.create(level, position);
    }

    @Override
    protected void destroyNodes(ServerLevel level, BlockPos position) {
        AmatDuctOperations.destroy(level, position);
    }

    @Override
    public boolean hasFluidContact(
            Level level, BlockPos position, BlockState state, Direction side, Fluid fluid) {
        return AmatDuctOperations.contact(level, position, side, fluid);
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos position,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack stack) {
        super.setPlacedBy(level, position, state, placer, stack);
        if (level instanceof ServerLevel server) {
            createNodes(server, position, state);
            AmatDuctOperations.type(server, position, FluidPipeBlock.stampedFluid(stack), false);
        }
    }

    @Override
    public java.util.@Nullable List<Component> getDebugInfo(Level level, BlockPos position) {
        return AmatDuctOperations.debug(level, position);
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        super.buildLookOverlay(level, position, info);
        AmatDuctOperations.overlay(level, position, info);
    }
}
