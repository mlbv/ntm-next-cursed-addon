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

package com.leafia.blockentity.machine.pwr;

import com.hbm.blockentity.AudioLoop;
import com.hbm.sound.SoundHandle;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.machine.pwr.PWRColumnBlock;
import com.leafia.blocks.machine.pwr.PWRControlBlock;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlEvents;
import com.leafia.control.ControlProvider;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class PWRControlBlockEntity extends PWRComponentBlockEntity
        implements PWRControlHost, ControlProvider, AudioLoop {
    public static final String DEFAULT_NAME = "00.Unsorted";
    public static Function<PWRControlBlockEntity, SoundHandle> CLIENT_AUDIO =
            entity -> {
                throw new IllegalStateException("PWR control client audio factory not installed");
            };

    @Override
    public SoundHandle createAudioLoop() {
        return CLIENT_AUDIO.apply(this);
    }

    @Override
    public SoundHandle rebootAudio(SoundHandle wrapper) {
        wrapper.start(getBlockPos());
        return wrapper;
    }

    private volatile double position, target;
    private volatile int height = 1;
    private volatile String name = DEFAULT_NAME;
    private boolean heightDirty = true, configured, endpointActive;

    public PWRControlBlockEntity(BlockEntityType<?> type, BlockPos at, BlockState state) {
        super(type, at, state);
        endpointActive = !state.getValue(PWRColumnBlock.STACKED);
    }

    @Override
    public double pwrControlPosition() {
        return position;
    }

    public double targetPosition() {
        return target;
    }

    public int height() {
        return height;
    }

    public String rodName() {
        return name;
    }

    public boolean active() {
        return !getBlockState().getValue(PWRColumnBlock.STACKED);
    }

    public void target(double value) {
        if (!Double.isFinite(value) || value < 0 || value > 1)
            throw new IllegalArgumentException("Invalid PWR control target " + value);
        if (target == value && configured) return;
        target = value;
        configured = true;
        markChanged();
        syncUnitsChanged(-1, 2L);
    }

    public void rename(String value) {
        if (name.equals(value) && configured) return;
        name = value;
        configured = true;
        markChanged();
        syncUnitsChanged(-1, 2L);
    }

    @Override
    public boolean controlEndpointActive() {
        return endpointActive;
    }

    private void refreshEndpoint() {
        if (!(level instanceof ServerLevel)) return;
        var state = ChunkUtil.blockStateIfLoaded(level, worldPosition);
        endpointActive =
                state != null
                        && state.getBlock() instanceof PWRControlBlock
                        && !state.getValue(PWRColumnBlock.STACKED);
        var system = ControlEventSystem.get(level);
        if (endpointActive) system.addControllable(this);
        else system.removeControllable(this);
    }

    @Override
    public void loaded() {
        refreshEndpoint();
        super.loaded();
    }

    @Override
    public void geometryChanged() {
        super.geometryChanged();
        heightDirty = true;
        refreshEndpoint();
    }

    private void inherit(PWRControlBlockEntity lower) {
        if (configured) return;
        boolean changed =
                position != lower.position
                        || target != lower.target
                        || !name.equals(lower.name)
                        || lower.configured;
        position = lower.position;
        target = lower.target;
        name = lower.name;
        configured = lower.configured;
        heightDirty = true;
        int length = ((PWRColumnBlock) getBlockState().getBlock()).height(level, worldPosition);
        boolean heightChanged = length != 0 && height != length;
        if (length != 0) height = length;
        if (changed) markChanged();
        if (changed || heightChanged) syncUnitsChanged(-1, 2L);
    }

    @Override
    public void tickServer() {
        if (heightDirty) {
            var state = ChunkUtil.blockStateIfLoaded(level, worldPosition);
            if (state == null) return;
            setBlockState(state);
        }
        tickOwner();
        var block = (PWRColumnBlock) getBlockState().getBlock();
        if (!active()) {
            var top = block.top(level, worldPosition);
            if (top != null
                    && PWRComponentBlockEntity.loaded((ServerLevel) level, top)
                            instanceof PWRControlBlockEntity upper
                    && upper != this) {
                upper.inherit(this);
                if (payloads().isEmpty()) {
                    syncToTracking();
                    level.removeBlockEntity(worldPosition);
                    return;
                }
            }
            networkPackNTTracking();
            return;
        }
        if (heightDirty) {
            int next = block.height(level, worldPosition);
            if (next == 0) return;
            heightDirty = false;
            if (height != next) {
                height = next;
                syncUnitsChanged(-1, 2L);
            }
        }
        double next = PWRControlCoverage.move(position, target, height, block.modern);
        if (next != position) {
            position = next;
            markChanged();
            syncUnitsChanged(-1, 2L);
        }
        networkPackNTTracking();
    }

    @Override
    public void preRemoveSideEffects(BlockPos position, BlockState state) {
        if (level instanceof ServerLevel server && active()) {
            var below = ChunkUtil.blockStateIfLoaded(level, position.below());
            if (below != null && below.is(state.getBlock())) {
                removed();
                level.setBlock(
                        position.below(),
                        below.setValue(PWRColumnBlock.STACKED, false),
                        Block.UPDATE_ALL);
                if (PWRComponentBlockEntity.loaded(server, position.below())
                        instanceof PWRControlBlockEntity lower) lower.inherit(this);
            }
        }
        super.preRemoveSideEffects(position, state);
    }

    public void tickClient() {
        audioLoop(active() && target != position, .0175F, .75F);
        if (!active() && payloads().isEmpty()) level.removeBlockEntity(worldPosition);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putDouble("rod_position", position);
        output.putDouble("rod_target", target);
        output.putString("rod_name", name);
        output.putBoolean("rod_configured", configured);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        position = input.getDoubleOr("rod_position", 0);
        target = input.getDoubleOr("rod_target", 0);
        name = input.getStringOr("rod_name", DEFAULT_NAME);
        configured = input.getBooleanOr("rod_configured", false);
        heightDirty = true;
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 2L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit != 1) {
            super.writeSyncUnit(unit, output);
            return;
        }
        output.writeDouble(position);
        output.writeDouble(target);
        output.writeInt(height);
        ByteBufCodecs.STRING_UTF8.encode(output, name);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit != 1) {
            super.readSyncUnit(unit, input);
            return;
        }
        position = input.readDouble();
        target = input.readDouble();
        height = input.readInt();
        name = ByteBufCodecs.STRING_UTF8.decode(input);
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (event.name.equals("pwr_ctrl_set_level"))
            target(Math.clamp(event.get(ControlEvents.LEVEL).value() / 100D, 0, 1));
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        return Map.of("level", new DataValueFloat((float) (position * 100)));
    }

    @Override
    public List<String> getInEvents() {
        return List.of("pwr_ctrl_set_level");
    }

    @Override
    public BlockPos getControlPos() {
        return worldPosition;
    }

    @Override
    public Level getControlWorld() {
        return level;
    }

    private SoundHandle hbm$audio;

    public void audioLoop(boolean running, float volume) {
        hbm$audio = AudioLoop.loop(this, hbm$audio, running, volume, 0F, false);
    }

    public void audioLoop(boolean running, float volume, float pitch) {
        hbm$audio = AudioLoop.loop(this, hbm$audio, running, volume, pitch, true);
    }

    private void hbm$audioRemove() {
        audioLoop(false, 0F);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        hbm$audioRemove();
    }
}
