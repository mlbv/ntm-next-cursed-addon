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

import com.hbm.capability.FluidContainerRows;
import com.hbm.inventory.fluid.FluidStackNTM;
import com.leafia.items.CursedItems;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FluidContainerRows.class, remap = false)
public abstract class MixinFluidContainerRows {
    @Unique
    private static boolean leafia$bottles(ItemStack stack, Fluid fluid) {
        return stack.is(Items.GLASS_BOTTLE) && CursedItems.NTMFBOTTLE.get().canStore(fluid);
    }

    @Unique
    private static int leafia$capacity() {
        var bottle = CursedItems.NTMFBOTTLE.get();
        return bottle.capacity(new ItemStack(bottle));
    }

    @ModifyReturnValue(method = "fillAmount", at = @At("RETURN"))
    private static int leafia$bottleAmount(
            int amount,
            @Local(argsOnly = true) ItemStack stack,
            @Local(argsOnly = true) Fluid fluid) {
        return amount == 0 && leafia$bottles(stack, fluid) ? leafia$capacity() : amount;
    }

    @Inject(
            method = "filled",
            at = @At(value = "NEW", target = "java/lang/IllegalArgumentException"),
            cancellable = true)
    private static void leafia$bottleFill(
            ItemStack stack, Fluid fluid, CallbackInfoReturnable<ItemStack> callback) {
        if (!leafia$bottles(stack, fluid)) return;
        var bottle = CursedItems.NTMFBOTTLE.get();
        callback.setReturnValue(
                bottle.filledContainer(
                        new ItemStack(bottle), new FluidStackNTM(fluid, leafia$capacity())));
    }
}
