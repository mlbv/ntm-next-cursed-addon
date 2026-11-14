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

import com.hbm.blocks.network.ChunkDuctNodes;
import com.hbm.blocks.network.FluidDuctBlock;
import com.leafia.blockentity.network.AmatDuctOperations;
import com.leafia.blockentity.network.AmatGraph;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkDuctNodes.class)
public abstract class MixinChunkDuctNodes {
    @WrapOperation(
            method = "typeFromRecord",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/blocks/network/FluidPipeBlock;retypeNode(Lnet/minecraft/server/level/ServerLevel;JLnet/minecraft/world/level/material/Fluid;)Z"))
    private static boolean leafia$chargedRecord(
            ServerLevel level,
            long key,
            Fluid fluid,
            Operation<Boolean> original,
            @Local(argsOnly = true) FluidDuctBlock duct) {
        return AmatGraph.isCharged(duct)
                ? AmatDuctOperations.type(level, BlockPos.of(key), fluid, false)
                : original.call(level, key, fluid);
    }
}
