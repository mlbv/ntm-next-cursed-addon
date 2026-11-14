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

import com.hbm.blocks.gas.ExplosiveGasBlock;
import com.hbm.blocks.gas.FlammableGasBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExplosiveGasBlock.class)
public abstract class MixinBlockGasExplosive extends FlammableGasBlock {
    protected MixinBlockGasExplosive(Properties properties) {
        super(properties);
    }

    @Inject(method = "combust", at = @At("HEAD"), cancellable = true, remap = false)
    private void leafia$combust(ServerLevel level, BlockPos pos, CallbackInfo callback) {
        super.combust(level, pos);
        level.explode(
                null,
                pos.getX() + .5,
                pos.getY() + .5,
                pos.getZ() + .5,
                2F,
                true,
                Level.ExplosionInteraction.BLOCK);
        callback.cancel();
    }
}
