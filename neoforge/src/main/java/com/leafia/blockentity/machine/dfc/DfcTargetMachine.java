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

package com.leafia.blockentity.machine.dfc;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.blocks.machine.CoreComponentBlock;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.sound.SoundHandle;
import com.leafia.blockentity.PeerLink;
import com.leafia.client.DfcClientComponentTick;
import com.leafia.control.endpoint.BlockEntityControllable;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public abstract class DfcTargetMachine extends MachineBlockEntity
        implements DfcTarget, MenuProvider, SyncUnitSchema, DfcAudioOwner, BlockEntityControllable {
    private BlockPos target;
    private final PeerLink<DfcChamberBlockEntity> core = new PeerLink<>();
    private volatile CoreSample coreSample = CoreSample.NONE;

    protected DfcTargetMachine(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
        target = position.relative(state.getValue(CoreComponentBlock.FACING));
    }

    protected @Nullable DfcChamberBlockEntity resolveCore() {
        var found =
                DfcRuntimeData.enabled()
                        ? DfcAiming.core(
                                level, worldPosition, target, DfcRuntimeData.COMPONENT_RANGE.get())
                        : null;
        core.set(found);
        if (found != null)
            ((com.leafia.blockentity.machine.dfc.DfcCore) (found))
                    .dfc$component(worldPosition.asLong());
        return found;
    }

    @Override
    public BlockPos dfc$target() {
        return target;
    }

    @Override
    public void dfc$target(BlockPos value) {
        if (worldPosition.equals(value))
            throw new IllegalArgumentException("DFC component cannot target itself");
        if (target.equals(value)) return;
        target = value.immutable();
        markChanged();
        if (level != null) {
            var facing = DfcAiming.front(worldPosition, value);
            if (getBlockState().getValue(CoreComponentBlock.FACING) != facing)
                level.setBlock(
                        worldPosition,
                        getBlockState().setValue(CoreComponentBlock.FACING, facing),
                        Block.UPDATE_CLIENTS);
        }
        syncUnitsChanged(-1, 1L << 17);
        networkPackNTTracking();
    }

    @Override
    public @Nullable DfcChamberBlockEntity dfc$lastCore() {
        return core.get();
    }

    @Override
    public void dfc$lastCore(@Nullable DfcChamberBlockEntity value) {
        core.set(value);
    }

    @Override
    public CoreSample dfc$coreSample() {
        return coreSample;
    }

    @Override
    public void dfc$coreSample(CoreSample sample) {
        coreSample = sample;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("target", target.asLong());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        target = BlockPos.of(input.getLongOr("target", target.asLong()));
        if (target.equals(worldPosition))
            throw new IllegalArgumentException("Invalid saved DFC target");
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 1L << 17;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == 17) output.writeLong(target.asLong());
        else super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 17) {
            target = BlockPos.of(input.readLong());
            if (level != null)
                level.sendBlockUpdated(
                        worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        } else super.readSyncUnit(unit, input);
    }

    private SoundHandle leafia$sound;
    private int leafia$soundKind = -1;

    @Override
    public SoundHandle dfc$sound() {
        return leafia$sound;
    }

    @Override
    public void dfc$sound(SoundHandle sound) {
        leafia$sound = sound;
    }

    @Override
    public int dfc$soundKind() {
        return leafia$soundKind;
    }

    @Override
    public void dfc$soundKind(int kind) {
        leafia$soundKind = kind;
    }

    @Override
    public void tickClient() {
        if (DfcRuntimeData.enabled()) DfcClientComponentTick.tick(this);
    }

    @Override
    public void setRemoved() {
        core.set(null);
        if (leafia$sound != null) leafia$sound.stop();
        super.setRemoved();
    }
}
