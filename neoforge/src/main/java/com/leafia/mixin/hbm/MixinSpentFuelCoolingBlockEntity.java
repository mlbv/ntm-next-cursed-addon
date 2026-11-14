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

import com.hbm.blockentity.machine.SpentFuelCoolingBlockEntity;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.LeafiaFuelItem;
import com.leafia.items.machine.LeafiaFuelState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SpentFuelCoolingBlockEntity.class, remap = false)
public abstract class MixinSpentFuelCoolingBlockEntity {
    @Inject(method = "beforeCoolingStack", at = @At("HEAD"), require = 1)
    private void leafia$cool(ItemStack stack, int interval, CallbackInfo ci) {
        if (stack.getItem() instanceof LeafiaFuelItem rod) {
            var before = stack.copy();
            var state = rod.heat(stack, 0, interval / 18000F, 20, 100, 0, 1);
            double decay = Math.max(state.decay() - interval / 2160000D, 0);
            if (decay != state.decay())
                stack.set(
                        CursedDataComponents.THERMAL.get(),
                        new LeafiaFuelState(
                                state.heat(),
                                state.depletion(),
                                state.melting(),
                                state.generosityTimer(),
                                state.spillage(),
                                decay,
                                state.incoming(),
                                state.cooled(),
                                state.nuclear()));
            if (!ItemStack.matches(before, stack))
                ((SpentFuelCoolingBlockEntity) (Object) this).markChanged();
        }
    }
}
