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

package com.leafia.blockentity;

import com.hbm.blockentity.door.DoorBlockEntity;
import com.hbm.blocks.ModBlocks;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.generic.ReactorDoorContent;
import com.leafia.client.render.ReactorDoor;
import com.leafia.packet.CursedDoorShakePayload;
import com.leafia.sound.CursedSounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ReactorDoorBlockEntity extends DoorBlockEntity {
    private static final int PAINT_UNIT = 5;
    private BlockState paintA;

    {
        hbm$syncSet$ReactorDoorBlockEntity$paintA(
                CursedBlocks.BRICK_CONCRETE_DARK.get().defaultBlockState());
    }

    private BlockState paintB;

    {
        hbm$syncSet$ReactorDoorBlockEntity$paintB(
                ModBlocks.CONCRETE_EXT_MACHINE.get().defaultBlockState());
    }

    public ReactorDoorBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.REACTOR_DOOR.get(), position, state);
    }

    public BlockState paintA() {
        return paintA;
    }

    public BlockState paintB() {
        return paintB;
    }

    public void paint(boolean frameA, BlockState paint) {
        if ((frameA ? paintA : paintB) == paint) return;
        if (frameA) hbm$syncSet$ReactorDoorBlockEntity$paintA(paint);
        else hbm$syncSet$ReactorDoorBlockEntity$paintB(paint);
        markChanged();
    }

    @Override
    public void tickServer() {
        int ticks = ReactorDoor.TICKS;
        if (phase == OPENING) {
            if (motionTicks == 0) play(CursedSounds.HANDLE.get(), 1);
            if (motionTicks == 43) {
                CursedDoorShakePayload.send((ServerLevel) level, worldPosition, .15F, 12, 2, .5F);
                play(ReactorDoorContent.OPEN.get(), 3);
            }
        } else if (phase == SHUTTING) {
            if (motionTicks == ticks - 23) play(ReactorDoorContent.CLOSE.get(), 3);
            if (motionTicks == ticks - 44 - 2)
                CursedDoorShakePayload.send((ServerLevel) level, worldPosition, .35F, 12, 8, .75F);
            if (motionTicks == ticks - 43 - 23) play(CursedSounds.HANDLE.get(), 3);
        }
        super.tickServer();
    }

    private void play(SoundEvent sound, float volume) {
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, volume, 1);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 1L << PAINT_UNIT;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit != PAINT_UNIT) {
            super.writeSyncUnit(unit, output);
            return;
        }
        output.writeInt(Block.getId(paintA));
        output.writeInt(Block.getId(paintB));
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit != PAINT_UNIT) {
            super.readSyncUnit(unit, input);
            return;
        }
        var previousA = paintA;
        var previousB = paintB;
        hbm$syncSet$ReactorDoorBlockEntity$paintA(Block.stateById(input.readInt()));
        hbm$syncSet$ReactorDoorBlockEntity$paintB(Block.stateById(input.readInt()));
        remesh(previousA, previousB);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("paintA", BlockState.CODEC, paintA);
        output.store("paintB", BlockState.CODEC, paintB);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        var previousA = paintA;
        var previousB = paintB;
        hbm$syncSet$ReactorDoorBlockEntity$paintA(
                input.read("paintA", BlockState.CODEC).orElse(paintA));
        hbm$syncSet$ReactorDoorBlockEntity$paintB(
                input.read("paintB", BlockState.CODEC).orElse(paintB));
        remesh(previousA, previousB);
    }

    private void remesh(BlockState previousA, BlockState previousB) {
        if (level == null || !level.isClientSide() || previousA == paintA && previousB == paintB)
            return;
        var state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, 0);
    }

    public final void hbm$syncSet$ReactorDoorBlockEntity$paintA(BlockState next) {
        if (this.paintA != next) {
            boolean bound = syncBound();
            if (bound) com.hbm.packet.SyncBindings.unbind(this, this.paintA);
            this.paintA = next;
            if (bound) bindSyncValue(next, 3, 1L << PAINT_UNIT);
            if ((1L << PAINT_UNIT) == 0L) syncChanged(3);
            else syncUnitsChanged(3, 1L << PAINT_UNIT);
        }
    }

    public final void hbm$syncSet$ReactorDoorBlockEntity$paintB(BlockState next) {
        if (this.paintB != next) {
            boolean bound = syncBound();
            if (bound) com.hbm.packet.SyncBindings.unbind(this, this.paintB);
            this.paintB = next;
            if (bound) bindSyncValue(next, 3, 1L << PAINT_UNIT);
            if ((1L << PAINT_UNIT) == 0L) syncChanged(3);
            else syncUnitsChanged(3, 1L << PAINT_UNIT);
        }
    }

    static {
        com.hbm.packet.SyncBindings.field(
                ReactorDoorBlockEntity.class, "paintA", 3, 1L << PAINT_UNIT);
        com.hbm.packet.SyncBindings.field(
                ReactorDoorBlockEntity.class, "paintB", 3, 1L << PAINT_UNIT);
    }
}
