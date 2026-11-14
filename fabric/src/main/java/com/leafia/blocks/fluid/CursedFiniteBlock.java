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

package com.leafia.blocks.fluid;

import com.hbm.blocks.fluid.FiniteFluidBlock;
import com.leafia.inventory.fluid.CursedFluidDensities;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public abstract class CursedFiniteBlock extends FiniteFluidBlock implements BucketPickup {
    protected CursedFiniteBlock(Properties properties) {
        super(properties);
    }

    public abstract CursedFiniteFluid fluid();

    @Override
    protected final int quantaPerBlock() {
        return 8;
    }

    @Override
    protected final int density() {
        return fluid().spec().density();
    }

    @Override
    public final int flowDelay() {
        return fluid().spec().delay();
    }

    public final int quanta(BlockState state) {
        return state.getValue(levelProperty) + 1;
    }

    public final BlockState withQuanta(int amount) {
        if (amount < 1 || amount > 8)
            throw new IllegalArgumentException("Finite-fluid volume must contain 1..8 quanta");
        return defaultBlockState().setValue(levelProperty, amount - 1);
    }

    @Override
    protected final FluidState getFluidState(BlockState state) {
        return fluid().defaultFluidState().setValue(FlowingFluid.LEVEL, quanta(state));
    }

    @Override
    public VoxelShape fluidPickShape(BlockState state, boolean sourceOnly) {
        int amount = quanta(state);
        return sourceOnly && amount != 8
                ? Shapes.empty()
                : Shapes.box(0, 0, 0, 1, amount / 9.0F, 1);
    }

    @Override
    protected int getDensityAt(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof FiniteFluidBlock) return super.getDensityAt(level, pos);
        return state.getFluidState().isEmpty()
                ? Integer.MAX_VALUE
                : CursedFluidDensities.of(state.getFluidState().getType());
    }

    @Override
    public ItemStack pickupBlock(
            @Nullable LivingEntity user, LevelAccessor level, BlockPos pos, BlockState state) {
        if (quanta(state) != 8) return ItemStack.EMPTY;
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE_ALL_IMMEDIATE);
        return fluid().spec().bucket().get();
    }

    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL);
    }

    @Override
    protected void updateTick(
            BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (!level.hasChunkAt(pos.offset(x, 0, z))) {
                    level.scheduleTick(pos, this, flowDelay());
                    return;
                }
            }
        }
        super.updateTick(state, level, pos, random);
    }
}
