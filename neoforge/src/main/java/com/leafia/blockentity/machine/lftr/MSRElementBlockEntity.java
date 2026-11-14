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

import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.CursedBlocks;
import com.leafia.inventory.fluid.TaggedFluidTank;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class MSRElementBlockEntity extends MSRBlockEntity {
    private @Nullable BlockPos control;
    private volatile double restriction;

    public MSRElementBlockEntity(BlockPos position, BlockState state) {
        super(
                CursedBlockEntities.MSR_ELEMENT.get(),
                position,
                state,
                1000,
                TaggedFluidTank.FillMode.EXACT);
    }

    public @Nullable BlockPos controller() {
        return control;
    }

    public double restriction() {
        return restriction;
    }

    public void restrict(@Nullable BlockPos owner, double value) {
        if (!Double.isFinite(value) || value < 0 || value > 1)
            throw new IllegalArgumentException("Invalid MSR restriction " + value);
        if (Objects.equals(control, owner) && restriction == value) return;
        control = owner;
        restriction = value;
        markChanged();
        syncUnitsChanged(-1, 2L);
    }

    private @Nullable BlockState effectiveState(BlockPos position) {
        BlockState state = ChunkUtil.blockStateIfLoaded(level, position);
        if (state == null) return null;
        BlockEntity entity = ChunkUtil.blockEntityIfLoaded(level, position);
        return entity instanceof MSRArbitraryBlockEntity arbitrary
                ? arbitrary.displayState()
                : state;
    }

    private static boolean moderator(BlockState state) {
        String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        for (int at = path.indexOf("graphite"); at >= 0; at = path.indexOf("graphite", at + 1)) {
            int end = at + 8;
            char before = at == 0 ? '_' : path.charAt(at - 1),
                    after = end == path.length() ? '_' : path.charAt(end);
            if (!(before >= 'a' && before <= 'z') && !(after >= 'a' && after <= 'z')) return true;
        }
        return false;
    }

    private @Nullable MSRElementBlockEntity target(BlockPos position, BlockState state) {
        if (state.is(CursedBlocks.LWR_REFLECTOR.get())) return this;
        BlockEntity entity = ChunkUtil.blockEntityIfLoaded(level, position);
        return entity instanceof MSRElementBlockEntity element ? element : null;
    }

    private void react(MSRElementBlockEntity other, double distance, double multiplier) {
        MSRReactions.react(
                tank,
                other.tank,
                baseTemperature(tank.contents()),
                restriction,
                other.restriction,
                distance,
                multiplier);
    }

    private void line(Direction direction) {
        boolean moderated = false;
        for (int distance = 1; distance <= 4; distance++) {
            BlockPos position = worldPosition.relative(direction, distance);
            BlockState state = effectiveState(position);
            if (state == null) return;
            if (moderator(state)) moderated = true;
            MSRElementBlockEntity other = target(position, state);
            if (other != null) {
                react(other, distance, moderated ? 2 : .5);
                return;
            }
            if (RadiationSystemNT.isRadResistant(state)) return;
        }
    }

    private void corners(Direction first, Direction second) {
        for (int a : new int[] {-1, 1})
            for (int b : new int[] {-1, 1}) {
                BlockState stateA = effectiveState(worldPosition.relative(first, a)),
                        stateB = effectiveState(worldPosition.relative(second, b));
                if (stateA == null || stateB == null) continue;
                BlockPos corner = worldPosition.relative(first, a).relative(second, b);
                if (RadiationSystemNT.isRadResistant(stateA)
                        || RadiationSystemNT.isRadResistant(stateB)) continue;
                BlockState state = effectiveState(corner);
                if (state == null) continue;
                MSRElementBlockEntity other = target(corner, state);
                if (other != null) react(other, 2, moderator(stateA) || moderator(stateB) ? 2 : .5);
            }
    }

    private void validateController() {
        if (control == null) return;
        BlockState state = ChunkUtil.blockStateIfLoaded(level, control);
        if (state == null) return;
        BlockEntity entity = ChunkUtil.blockEntityIfLoaded(level, control);
        if (!(entity instanceof MSRControlBlockEntity owner) || !owner.controls(worldPosition))
            restrict(null, 0);
    }

    @Override
    public void tickServer() {
        super.tickServer();
        if (isRemoved()) return;
        validateController();
        MSRReactions.decay(tank);
        corners(Direction.EAST, Direction.UP);
        corners(Direction.NORTH, Direction.UP);
        corners(Direction.EAST, Direction.SOUTH);
        for (Direction direction : Direction.VALUES) line(direction);
        networkPackNTTracking();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putDouble("restriction", restriction);
        if (control != null) output.putLong("controller", control.asLong());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        restriction = input.getDoubleOr("restriction", 0);
        control = input.getLong("controller").map(BlockPos::of).orElse(null);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 2L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == 1) output.writeDouble(restriction);
        else super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 1) restriction = input.readDouble();
        else super.readSyncUnit(unit, input);
    }

    @Override
    public void preRemoveSideEffects(BlockPos position, BlockState state) {
        if (control != null
                && ChunkUtil.blockEntityIfLoaded(level, control)
                        instanceof MSRControlBlockEntity owner) owner.geometryChanged();
        super.preRemoveSideEffects(position, state);
    }
}
