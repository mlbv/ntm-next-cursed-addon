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

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.leafia.blocks.machine.turbine.TurbineComponentBlock;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiblockCoreBlock.class)
public abstract class MixinBlockMultiblockCore {
    @ModifyExpressionValue(
            method = "setPlacedBy",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F"))
    private float leafia$sneakReverses(float yaw, @Local(argsOnly = true) LivingEntity placer) {
        return (Object) this instanceof TurbineComponentBlock && placer.isShiftKeyDown()
                ? yaw + 180F
                : yaw;
    }

    @ModifyExpressionValue(
            method = "setPlacedBy",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;",
                            ordinal = 1))
    private BlockPos leafia$sneakAnchorsFarEnd(
            BlockPos core, @Local(argsOnly = true) LivingEntity placer, @Local Direction facing) {
        return (Object) this instanceof TurbineComponentBlock turbine && placer.isShiftKeyDown()
                ? core.relative(facing, turbine.part().dimensions()[2] + turbine.part().offset())
                : core;
    }
}
