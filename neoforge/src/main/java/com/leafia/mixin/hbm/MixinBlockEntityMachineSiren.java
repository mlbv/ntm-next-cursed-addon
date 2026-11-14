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
import com.hbm.blockentity.machine.SirenBlockEntity;
import com.hbm.items.machine.CassetteItem.SoundType;
import com.hbm.items.machine.CassetteItem.TrackType;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SirenBlockEntity.class, remap = false)
abstract class MixinBlockEntityMachineSiren extends MachineBlockEntity
        implements BlockEntityControllable {
    @Unique private boolean leafia$controlActive;

    protected MixinBlockEntityMachineSiren(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Override
    public List<String> getInEvents() {
        return List.of("siren_set_state");
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (!event.name.equals("siren_set_state")) return;
        boolean active = event.get(ControlEvents.IS_ON).value();
        if (leafia$controlActive == active) return;
        leafia$controlActive = active;
        markChanged();
        ((SirenBlockEntity) (Object) this).refreshState();
    }

    @ModifyExpressionValue(
            method = "refreshState(Lnet/minecraft/world/level/SignalGetter;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/SignalGetter;hasNeighborSignal(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean leafia$controlPower(boolean redstone) {
        return redstone || leafia$controlActive;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        leafia$controlActive = input.getBooleanOr("leafiaControlActive", false);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("leafiaControlActive", leafia$controlActive);
    }

    @Inject(
            method = "refreshState(Lnet/minecraft/world/level/SignalGetter;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/blockentity/machine/SirenBlockEntity;publishState(I)V"))
    private void leafia$oneShotLevel(SignalGetter signals, CallbackInfo callback) {
        var siren = (SirenBlockEntity) (Object) this;
        TrackType track = siren.selectedTrack();
        if (track != TrackType.NULL && track.getType() != SoundType.LOOP)
            siren.hbm$syncSet$SirenBlockEntity$playingLevel(siren.edgeHeld);
    }

    @ModifyArg(
            method = "refreshState(Lnet/minecraft/world/level/SignalGetter;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/blockentity/machine/SirenBlockEntity;publishState(I)V"),
            index = 0)
    private int leafia$syncReach(int nativeRange) {
        return 8192;
    }
}
