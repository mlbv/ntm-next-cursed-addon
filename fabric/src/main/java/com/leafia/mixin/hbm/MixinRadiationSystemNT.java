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

import com.hbm.handler.radiation.RadiationSystemNT;
import com.leafia.blocks.generic.CursedWasteGrassBlock;
import com.leafia.items.armor.RadGlassesItem;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RadiationSystemNT.class, remap = false)
public abstract class MixinRadiationSystemNT {
    @WrapWithCondition(
            method = "decayLocal",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/handler/radiation/RadiationWorldHandler;decayBlock(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private static boolean leafia$witherGrass(ServerLevel level, BlockPos pos, BlockState state) {
        return !CursedWasteGrassBlock.wither(level, pos, state);
    }

    @Inject(
            method =
                    "incrementRad(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;D)V",
            at = @At("HEAD"))
    private static void leafia$locateAdded(
            ServerLevel level, BlockPos pos, double amount, CallbackInfo ci) {
        RadGlassesItem.locate(level, pos, amount);
    }

    @Inject(
            method =
                    "incrementRad(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;DD)V",
            at = @At("HEAD"))
    private static void leafia$locateEmitted(
            ServerLevel level, BlockPos pos, double emission, double saturation, CallbackInfo ci) {
        RadGlassesItem.locate(level, pos, emission);
    }
}
