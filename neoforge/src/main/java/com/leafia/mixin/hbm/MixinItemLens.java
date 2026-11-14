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

import com.hbm.items.machine.LensItem;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.items.machine.DfcLens;
import com.leafia.items.machine.DfcLensTooltip;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LensItem.class, remap = false)
public abstract class MixinItemLens extends Item implements DfcLens {
    protected MixinItemLens(Properties properties) {
        super(properties);
    }

    @Override
    public long dfc$maximumWear() {
        return 432000000L;
    }

    @Override
    public float dfc$fieldModifier() {
        return 1;
    }

    @Override
    public float dfc$drainModifier() {
        return 1;
    }

    @Override
    public float dfc$energyModifier() {
        return 1;
    }

    @Override
    public int dfc$outerColor() {
        return 0x0C222C;
    }

    @Override
    public int dfc$innerColor() {
        return 0x7F7F7F;
    }

    @Inject(method = "appendHoverText", at = @At("HEAD"), cancellable = true)
    private void leafia$tooltip(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> adder,
            TooltipFlag flag,
            CallbackInfo callback) {
        if (DfcRuntimeData.enabled()) {
            DfcLensTooltip.append(stack, adder);
            callback.cancel();
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return DfcRuntimeData.enabled()
                ? DfcLensTooltip.wear(stack) != 0
                : super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return DfcRuntimeData.enabled() ? DfcLensTooltip.width(stack) : super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return DfcRuntimeData.enabled() ? DfcLensTooltip.color(stack) : super.getBarColor(stack);
    }
}
