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

import com.hbm.api.fluidmk2.PipeData;
import com.hbm.blocks.network.FluidPipeBlock;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.network.AmatDuctOperations;
import com.leafia.blockentity.network.AmatGraph;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FluidPipeBlock.class)
public abstract class MixinFluidPipeBlock {
    @WrapOperation(
            method = "pipeFluidAt",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/api/fluidmk2/FluidPipeGraph;dataAt(Lnet/minecraft/server/level/ServerLevel;J)Lcom/hbm/api/fluidmk2/PipeData;"))
    private static @Nullable PipeData leafia$chargedData(
            ServerLevel level, long key, Operation<PipeData> original) {
        var position = BlockPos.of(key);
        var state = ChunkUtil.blockStateIfLoaded(level, position);
        return state != null && AmatGraph.isCharged(state.getBlock())
                ? AmatDuctOperations.data(level, position)
                : original.call(level, key);
    }

    @WrapOperation(
            method = "setPlacedBy",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/blocks/network/FluidPipeBlock;retypeNode(Lnet/minecraft/server/level/ServerLevel;JLnet/minecraft/world/level/material/Fluid;)Z"))
    private boolean leafia$chargedPlacement(
            ServerLevel level, long key, Fluid fluid, Operation<Boolean> original) {
        return AmatGraph.isCharged((Block) (Object) this)
                ? AmatDuctOperations.type(level, BlockPos.of(key), fluid, false)
                : original.call(level, key, fluid);
    }
}
