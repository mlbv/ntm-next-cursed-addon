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

import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardSystem;
import com.leafia.hazard.CursedHazardBindings;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import net.minecraft.core.RegistryAccess;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HazardSystem.class, remap = false)
public abstract class MixinHazardSystem {
    @Inject(
            method = "applyDataPack",
            at =
                    @At(
                            value = "FIELD",
                            target = "Lcom/hbm/hazard/HazardSystem;tagMap:Ljava/util/Map;",
                            opcode = Opcodes.PUTSTATIC))
    private static void leafia$bindings(
            RegistryAccess registries,
            CallbackInfo ci,
            @Local(ordinal = 0) Map<Item, HazardData> items,
            @Local(ordinal = 1) Map<TagKey<Item>, HazardData> tags) {
        CursedHazardBindings.transform(registries, items, tags);
    }
}
