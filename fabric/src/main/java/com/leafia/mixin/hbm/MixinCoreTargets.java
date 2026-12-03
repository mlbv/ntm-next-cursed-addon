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

package com.leafia.mixin.hbm;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.*;
import com.hbm.blockentity.machine.dfc.*;
import com.hbm.blocks.machine.CoreComponentBlock;
import com.hbm.sound.SoundHandle;
import com.leafia.blockentity.PeerLink;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.blockentity.machine.dfc.DfcAudioOwner;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.machine.dfc.DfcTarget;
import com.leafia.client.DfcClientComponentTick;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {
            DfcEmitterBlockEntity.class,
            DfcReceiverBlockEntity.class,
            DfcStabilizerBlockEntity.class,
            DfcInjectorBlockEntity.class
        },
        remap = false)
abstract class MixinCoreTargets extends MachineBlockEntity implements DfcTarget, DfcAudioOwner {
    @Unique private static final int LEAFIA_TARGET_UNIT = 17;
    @Unique private BlockPos leafia$target = BlockPos.ZERO;
    @Unique private final PeerLink<DfcChamberBlockEntity> leafia$targetCore = new PeerLink<>();
    @Unique private volatile CoreSample leafia$coreSample = CoreSample.NONE;

    protected MixinCoreTargets(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void leafia$initialTarget(CallbackInfo callback) {
        leafia$target = worldPosition.relative(getBlockState().getValue(CoreComponentBlock.FACING));
    }

    @Override
    public BlockPos dfc$target() {
        return leafia$target;
    }

    @Override
    public void dfc$target(BlockPos target) {
        if (worldPosition.equals(target))
            throw new IllegalArgumentException("DFC component cannot target itself");
        if (leafia$target.equals(target)) return;
        leafia$target = target.immutable();
        markChanged();
        if (level != null) {
            var state = getBlockState();
            var facing = DfcAiming.front(worldPosition, target);
            if (state.getValue(CoreComponentBlock.FACING) != facing)
                level.setBlock(
                        worldPosition,
                        state.setValue(CoreComponentBlock.FACING, facing),
                        Block.UPDATE_CLIENTS);
        }
        syncUnitsChanged(-1, 1L << LEAFIA_TARGET_UNIT);
        networkPackNTTracking();
    }

    @Override
    public @Nullable DfcChamberBlockEntity dfc$lastCore() {
        return leafia$targetCore.get();
    }

    @Override
    public void dfc$lastCore(@Nullable DfcChamberBlockEntity core) {
        leafia$targetCore.set(core);
    }

    @Override
    public CoreSample dfc$coreSample() {
        return leafia$coreSample;
    }

    @Override
    public void dfc$coreSample(CoreSample sample) {
        leafia$coreSample = sample;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void leafia$saveTarget(ValueOutput output, CallbackInfo callback) {
        output.putLong("leafia_target", leafia$target.asLong());
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$loadTarget(ValueInput input, CallbackInfo callback) {
        leafia$target =
                BlockPos.of(
                        input.getLongOr(
                                "leafia_target",
                                worldPosition
                                        .relative(
                                                getBlockState().getValue(CoreComponentBlock.FACING))
                                        .asLong()));
        if (leafia$target.equals(worldPosition))
            throw new IllegalArgumentException("Saved DFC target is its own component");
    }

    @ModifyReturnValue(method = "syncUnitMask", at = @At("RETURN"), remap = false)
    private long leafia$targetMask(long original) {
        return original | 1L << LEAFIA_TARGET_UNIT;
    }

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$writeTarget(int unit, ByteBuf output, CallbackInfo callback) {
        if (unit == LEAFIA_TARGET_UNIT) {
            output.writeLong(leafia$target.asLong());
            callback.cancel();
        }
    }

    @Inject(method = "readSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$readTarget(int unit, ByteBuf input, CallbackInfo callback) {
        if (unit == LEAFIA_TARGET_UNIT) {
            leafia$target = BlockPos.of(input.readLong());
            if (level != null)
                level.sendBlockUpdated(
                        worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            callback.cancel();
        }
    }

    @Unique private SoundHandle leafia$sound;
    @Unique private int leafia$soundKind = -1;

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
        leafia$targetCore.set(null);
        if (leafia$sound != null) leafia$sound.stop();
        super.setRemoved();
    }
}
