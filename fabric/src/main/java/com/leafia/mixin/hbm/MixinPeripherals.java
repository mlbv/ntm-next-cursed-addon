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

import com.hbm.blockentity.machine.ReactorZirnoxBlockEntity;
import com.leafia.blockentity.machine.CursedZirnoxPeripheral;
import com.leafia.blockentity.machine.ZirnoxMode;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Function;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.hbm.compat.computercraft.Peripherals", remap = false)
public abstract class MixinPeripherals {
    @WrapOperation(
            method = "of",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object cursed$peripheral(
            Function<Object, Object> factory, Object machine, Operation<Object> original) {
        return machine instanceof ReactorZirnoxBlockEntity zirnox && ZirnoxMode.enabled()
                ? new CursedZirnoxPeripheral(zirnox)
                : original.call(factory, machine);
    }
}
