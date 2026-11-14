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

import com.hbm.blockentity.turret.TurretBaseNTBlockEntity;
import com.hbm.blockentity.turret.TurretChekhovBlockEntity;
import com.leafia.control.endpoint.TurretFriendlyFire;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TurretChekhovBlockEntity.class, remap = false)
public abstract class MixinBlockEntityTurretChekhov {
    @Inject(
            method = "updateFiringTick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/blockentity/turret/TurretChekhovBlockEntity;getFirstConfigLoaded()Lcom/hbm/items/weapon/sedna/BulletConfig;",
                            shift = At.Shift.AFTER),
            cancellable = true,
            require = 1)
    private void leafia$chekhovLine(CallbackInfo callback) {
        if (TurretFriendlyFire.blocked((TurretBaseNTBlockEntity) (Object) this)) callback.cancel();
    }
}
