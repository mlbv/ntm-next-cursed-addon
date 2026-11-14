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

import com.hbm.blockentity.machine.LargeTurbineBlockEntity;
import com.hbm.inventory.fluid.trait.CoolableTrait;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LargeTurbineBlockEntity.class)
public abstract class MixinBlockEntityMachineLargeTurbine implements BlockEntityControllable {
    @Unique private final long[] leafia$generation = new long[20];
    @Unique private int leafia$generationIndex;

    @Inject(method = "tickServer", at = @At("HEAD"))
    private void leafia$sampleStart(CallbackInfo ci) {
        leafia$generationIndex = (leafia$generationIndex + 1) % 20;
        leafia$generation[leafia$generationIndex] = 0;
    }

    @Inject(
            method = "tickServer",
            remap = false,
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lcom/hbm/inventory/fluid/tank/FluidTankNTM;setFill(I)V",
                            ordinal = 1,
                            shift = At.Shift.AFTER))
    private void leafia$sampleGeneration(
            CallbackInfo ci,
            @Local(name = "ops") int operations,
            @Local CoolableTrait trait,
            @Local(name = "eff") double efficiency) {
        leafia$generation[leafia$generationIndex] =
                (long) ((double) (operations * trait.heat()) * efficiency);
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        float generated = 0;
        for (long value : leafia$generation) generated += value;
        return Map.of("generated", new DataValueFloat(generated / 20F));
    }
}
