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

import com.hbm.blockentity.ChunkPublication;
import com.leafia.blockentity.machine.SlopAssembly;
import com.leafia.blockentity.machine.WelderWetness;
import com.leafia.blockentity.machine.apr.APRAssembly;
import com.leafia.blockentity.machine.pwr.PWRGeometryIndex;
import com.leafia.blockentity.machine.turbine.TurbineShafts;
import com.leafia.capability.CellFaces;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlProvider;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkPublication.class)
public abstract class MixinChunkPublication {
    @Inject(method = "graphLoad", at = @At("TAIL"))
    private static void leafia$publishControl(
            ServerLevel level, BlockEntity entity, CallbackInfo ci) {
        if (entity instanceof ControlProvider endpoint)
            ControlEventSystem.get(level).addControllable(endpoint);
    }

    @Inject(method = "promoteNow", at = @At("TAIL"), remap = false)
    private static void leafia$reactorReadable(
            ServerLevel server, LevelChunk chunk, CallbackInfo callback) {
        APRAssembly.chunkReadabilityChanged(server, chunk.getPos().pack(), true);
        SlopAssembly.chunkReadabilityChanged(server, chunk.getPos().pack(), true);
        PWRGeometryIndex.residency(server, chunk.getPos(), true);
        WelderWetness.residency(server, chunk.getPos(), true);
        CellFaces.published(server, chunk.getPos().pack());
        TurbineShafts.readable(server, chunk.getPos().pack());
    }

    @Inject(method = "demote", at = @At("TAIL"), remap = false)
    private static void leafia$reactorUnreadable(
            ServerLevel server, ChunkPos position, CallbackInfo callback) {
        APRAssembly.chunkReadabilityChanged(server, position.pack(), false);
        SlopAssembly.chunkReadabilityChanged(server, position.pack(), false);
        PWRGeometryIndex.residency(server, position, false);
        WelderWetness.residency(server, position, false);
    }
}
