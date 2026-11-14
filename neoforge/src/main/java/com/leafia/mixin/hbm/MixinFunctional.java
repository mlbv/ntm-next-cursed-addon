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

import com.hbm.blockentity.machine.storage.FluidBarrelBlockEntity;
import com.hbm.blocks.machine.storage.FluidBarrelBlock;
import com.hbm.capability.MachineCaps;
import com.leafia.blockentity.network.CursedBarrelFaces;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = FluidBarrelBlock.Functional.class, remap = false)
public abstract class MixinFunctional {
    @ModifyReturnValue(method = "caps", at = @At("RETURN"))
    private MachineCaps leafia$fluidFaces(MachineCaps original) {
        return original.fluidFaces(
                FluidBarrelBlockEntity.class,
                (barrel, face) ->
                        CursedBarrelFaces.allowed(face.side())
                                && (face.fluid() == null || barrel.connectsFluid(face.fluid())));
    }
}
