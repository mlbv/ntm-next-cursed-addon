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

import com.hbm.blocks.fluid.ClassicFluid;
import com.leafia.inventory.fluid.CursedFluidDensities;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

public class CursedFiniteFluid extends FlowingFluid {
    public record Spec(
            ClassicFluid.Physics physics,
            int density,
            int viscosity,
            int temperature,
            int delay,
            Identifier still,
            Identifier flowing,
            Supplier<? extends CursedFiniteBlock> block,
            Supplier<ItemStack> bucket,
            @Nullable Supplier<? extends Fluid> kind,
            String languageKey) {}

    private final Spec spec;

    public CursedFiniteFluid(Spec spec) {
        this.spec = spec;
        registerDefaultState(
                getStateDefinition().any().setValue(LEVEL, 8).setValue(FALLING, false));
    }

    public Spec spec() {
        return spec;
    }

    public @Nullable Fluid ntmKind() {
        return spec.kind() == null ? null : spec.kind().get();
    }

    @Override
    public Fluid getSource() {
        return this;
    }

    @Override
    public Fluid getFlowing() {
        return this;
    }

    @Override
    public boolean isSame(Fluid other) {
        return other == this;
    }

    @Override
    public Item getBucket() {
        return spec.bucket().get().getItem();
    }

    @Override
    public int getAmount(FluidState state) {
        return state.getValue(LEVEL);
    }

    @Override
    public boolean isSource(FluidState state) {
        return getAmount(state) == 8;
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return spec.delay();
    }

    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        return false;
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return 4;
    }

    @Override
    protected int getDropOff(LevelReader level) {
        return 1;
    }

    @Override
    protected float getExplosionResistance() {
        return spec.block().get().getExplosionResistance();
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {}

    @Override
    protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
        super.createFluidStateDefinition(builder);
        builder.add(LEVEL);
    }

    @Override
    protected BlockState createLegacyBlock(FluidState state) {
        return spec.block().get().withQuanta(getAmount(state));
    }

    @Override
    public void tick(
            ServerLevel level, BlockPos pos, BlockState blockState, FluidState fluidState) {}

    @Override
    protected boolean canBeReplacedWith(
            FluidState state, BlockGetter level, BlockPos pos, Fluid other, Direction direction) {
        int density = CursedFluidDensities.of(other);
        return other != this && density != CursedFluidDensities.UNKNOWN && density > spec.density();
    }

    @Override
    protected void entityInside(
            Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects) {
        switch (spec.physics()) {
            case WATER -> effects.apply(InsideBlockEffectType.EXTINGUISH);
            case LAVA -> {
                effects.apply(InsideBlockEffectType.CLEAR_FREEZE);
                effects.apply(InsideBlockEffectType.LAVA_IGNITE);
                effects.runAfter(InsideBlockEffectType.LAVA_IGNITE, Entity::lavaHurt);
            }
            case NONE -> {}
        }
    }
}
