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

import com.hbm.capability.NtmCapabilities;
import com.leafia.blocks.machine.pwr.PWRFuelContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NtmCapabilities.class, remap = false)
public abstract class MixinNtmCapabilities {
    @Inject(
            method = "declareAll",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/capability/NtmContracts;registerAll(Ljava/util/List;)V"))
    private static void leafia$inventoryProxyDeclarations(
            boolean bakedLayouts, CallbackInfo callback) {
        PWRFuelContent.declareProxies();
    }
}
