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

import com.hbm.inventory.fluid.FluidStackNTM;
import com.hbm.items.machine.FluidIconItem;
import com.leafia.inventory.fluid.FluidIconOverlays;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FluidIconItem.class)
public abstract class MixinItemFluidIcon {
    @WrapOperation(
            method = "patch",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/core/component/DataComponentPatch$Builder;build()Lnet/minecraft/core/component/DataComponentPatch;"))
    private static DataComponentPatch leafia$isotopeModel(
            DataComponentPatch.Builder patch,
            Operation<DataComponentPatch> original,
            @Local(argsOnly = true) FluidStackNTM content) {
        var model = FluidIconOverlays.model(content.type());
        if (model != null) patch.set(DataComponents.ITEM_MODEL, model);
        return original.call(patch);
    }
}
