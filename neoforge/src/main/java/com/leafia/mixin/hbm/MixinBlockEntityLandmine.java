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

import com.hbm.blockentity.bomb.LandmineBlockEntity;
import com.leafia.blocks.bomb.CursedLandmineState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LandmineBlockEntity.class)
public abstract class MixinBlockEntityLandmine extends BlockEntity implements CursedLandmineState {
    @Unique private boolean leafia$playerPlaced;

    protected MixinBlockEntityLandmine(
            BlockEntityType<?> type, BlockPos position, BlockState state) {
        super(type, position, state);
    }

    @Override
    public boolean leafia$playerPlaced() {
        return leafia$playerPlaced;
    }

    @Override
    public void leafia$markPlayerPlaced() {
        if (leafia$playerPlaced) return;
        leafia$playerPlaced = true;
        setChanged();
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void leafia$save(ValueOutput output, CallbackInfo callback) {
        output.putBoolean("leafiaPlayerPlaced", leafia$playerPlaced);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$load(ValueInput input, CallbackInfo callback) {
        leafia$playerPlaced = input.getBooleanOr("leafiaPlayerPlaced", false);
    }

    @ModifyConstant(
            method =
                    "playArmingCue(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V",
            constant = @Constant(floatValue = 3F))
    private static float leafia$primingVolume(float volume) {
        return .5F;
    }
}
