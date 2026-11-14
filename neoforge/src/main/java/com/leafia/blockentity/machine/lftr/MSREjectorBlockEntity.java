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

import com.leafia.blockentity.network.FFNetwork;
import com.leafia.blockentity.network.FFProvider;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.lftr.MSRDirectionalBlock;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.inventory.fluid.TaggedFluidTank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

public final class MSREjectorBlockEntity extends MSRBlockEntity implements FFProvider {
    private final ResourceHandler<FluidResource> nativeStore;

    public MSREjectorBlockEntity(BlockPos position, BlockState state) {
        super(
                CursedBlockEntities.MSR_EJECTOR.get(),
                position,
                state,
                1000,
                TaggedFluidTank.FillMode.EXACT);
        nativeStore = CursedTaggedFluidCapabilities.create(tank, false, true, fluid -> true);
    }

    public Direction direction() {
        return getBlockState().getValue(MSRDirectionalBlock.FACING);
    }

    public ResourceHandler<FluidResource> nativeStore() {
        return nativeStore;
    }

    @Override
    public boolean canConnectFF(@Nullable Direction side) {
        return side == null || side == direction();
    }

    @Override
    public TaggedFluidTank sending(Fluid fluid) {
        return tank;
    }

    @Override
    public void tickServer() {
        super.tickServer();
        if (!isRemoved())
            FFNetwork.provide(
                    (ServerLevel) level,
                    this,
                    tank,
                    worldPosition.relative(direction()),
                    direction());
    }
}
