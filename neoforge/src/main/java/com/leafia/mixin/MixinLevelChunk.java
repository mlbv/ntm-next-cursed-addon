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

package com.leafia.mixin;

import com.leafia.blockentity.FluorescentLightColumns;
import com.leafia.blockentity.machine.SlopAssembly;
import com.leafia.blockentity.machine.WelderWetness;
import com.leafia.blockentity.machine.ams.AMSLinks;
import com.leafia.blockentity.machine.apr.APRAssembly;
import com.leafia.blockentity.machine.pwr.PWRGeometryIndex;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public abstract class MixinLevelChunk {
    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void leafia$reactorGeometry(
            BlockPos position,
            BlockState state,
            int flags,
            CallbackInfoReturnable<BlockState> result) {
        if (result.getReturnValue() != null
                && result.getReturnValue() != state
                && ((LevelChunk) (Object) this).getLevel() instanceof ServerLevel server) {
            APRAssembly.changed(server, position);
            AMSLinks.changed(server, position);
            SlopAssembly.changed(server, position);
            PWRGeometryIndex.changed(server, position);
            WelderWetness.changed(server, position, result.getReturnValue(), state);
        }
    }

    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void leafia$lightColumn(
            BlockPos pos, BlockState state, int flags, CallbackInfoReturnable<BlockState> result) {
        BlockState old = result.getReturnValue();
        if (old != null
                && old.isAir() != state.isAir()
                && ((LevelChunk) (Object) this).getLevel() instanceof ServerLevel server)
            FluorescentLightColumns.changed(server, pos);
    }
}
