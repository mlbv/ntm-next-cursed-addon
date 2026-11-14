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

package com.leafia.fabric.mixin;

import com.hbm.fabric.NuclearTechFabric;
import com.leafia.fabric.CursedFabric;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NuclearTechFabric.class)
public abstract class MixinNuclearTechFabric {
    @WrapOperation(
            method = "onInitialize",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/fabricmc/loader/api/FabricLoader;invokeEntrypoints(Ljava/lang/String;Ljava/lang/Class;Ljava/util/function/Consumer;)V"))
    private void leafia$registerLast(
            FabricLoader loader,
            String key,
            Class<Object> type,
            Consumer<Object> invoker,
            Operation<Void> original) {
        original.call(
                loader,
                key,
                type,
                (Consumer<Object>)
                        addon -> {
                            if (!(addon instanceof CursedFabric)) invoker.accept(addon);
                        });
        original.call(
                loader,
                key,
                type,
                (Consumer<Object>)
                        addon -> {
                            if (addon instanceof CursedFabric) invoker.accept(addon);
                        });
    }
}
