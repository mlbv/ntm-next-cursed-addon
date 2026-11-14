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

import com.hbm.client.ClientRegistry;
import com.leafia.client.CursedClientRegistration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientRegistry.class)
public abstract class MixinClientRegistry {
    @Inject(method = "registerFlywheelVisualizers", at = @At("TAIL"))
    private static void leafia$flywheelVisualizers(CallbackInfo callback) {
        for (var registration : CursedClientRegistration.ALL)
            registration.registerFlywheelVisualizers();
    }

    @Inject(method = "registerEntityRenderers", at = @At("TAIL"))
    private static void leafia$entityRenderers(
            ClientRegistry.EntityRendererRegistrar registrar, CallbackInfo callback) {
        for (var registration : CursedClientRegistration.ALL)
            registration.registerEntityRenderers(registrar);
    }

    @Inject(method = "registerBlockEntityRenderers", at = @At("TAIL"))
    private static void leafia$blockEntityRenderers(
            ClientRegistry.BlockEntityRendererRegistrar registrar, CallbackInfo callback) {
        for (var registration : CursedClientRegistration.ALL)
            registration.registerBlockEntityRenderers(registrar);
    }
}
