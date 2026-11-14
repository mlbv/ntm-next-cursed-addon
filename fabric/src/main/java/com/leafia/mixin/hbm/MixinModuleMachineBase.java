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
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.inventory.recipes.ChemicalPlantRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.modules.machine.ModuleMachineBase;
import com.leafia.Cursed;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ModuleMachineBase.class, remap = false)
public abstract class MixinModuleMachineBase {
    @Shadow @Final protected FluidTankNTM[] inputTanks;
    @Shadow @Final protected FluidTankNTM[] outputTanks;
    @Shadow public boolean markDirty;

    @Inject(method = "setupTanks", at = @At("TAIL"))
    private void leafia$declaredChemicalBatch(
            @Nullable GenericRecipe recipe, CallbackInfo callback) {
        if (!(recipe instanceof ChemicalPlantRecipe)) return;
        var id = recipe.recipeId();
        if (id == null || !id.identifier().getNamespace().equals(Cursed.MOD_ID)) return;
        markDirty |= leafia$grow(inputTanks, recipe.inputFluid);
        markDirty |= leafia$grow(outputTanks, recipe.outputFluid);
    }

    @Unique
    private static boolean leafia$grow(FluidTankNTM[] tanks, FluidStackNTM[] fluids) {
        boolean changed = false;
        for (int index = 0; index < fluids.length; index++)
            if (fluids[index].amount() > tanks[index].getMaxFill()) {
                tanks[index].changeTankSize(Math.toIntExact(fluids[index].amount()));
                changed = true;
            }
        return changed;
    }
}
