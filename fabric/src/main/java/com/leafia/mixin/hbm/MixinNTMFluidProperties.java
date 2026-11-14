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

import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluidProperty;
import com.leafia.blocks.fluid.CursedFiniteFluid;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = NTMFluidProperties.class, remap = false)
public abstract class MixinNTMFluidProperties {
    @Inject(
            method = "compileEquivalents",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/inventory/fluid/NTMFluids;displayOrder()Ljava/util/List;"))
    private static void leafia$finitePlacedForms(
            Map<Fluid, NTMFluidProperty> own,
            CallbackInfoReturnable<?> callback,
            @Local Reference2ReferenceOpenHashMap<Fluid, Fluid> kinds,
            @Local(ordinal = 1) Reference2ObjectOpenHashMap<Fluid, List<Fluid>> placed) {
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (!(fluid instanceof CursedFiniteFluid finite)) continue;
            Fluid kind = finite.ntmKind();
            if (kind == null) continue;
            kinds.put(fluid, kind);
            if (!fluid.isSource(fluid.defaultFluidState())) continue;
            List<Fluid> sources = placed.computeIfAbsent(kind, k -> new ArrayList<>(1));
            sources.add(fluid);
            sources.sort(Comparator.comparingInt(BuiltInRegistries.FLUID::getId));
        }
    }
}
