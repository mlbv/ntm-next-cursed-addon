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

package com.leafia.items.machine;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public final class DfcFocusLensItem extends Item implements DfcLens {
    private final long maximum;
    private final float field, drain, energy;
    private final int outer, inner;

    public DfcFocusLensItem(
            long maximum,
            float field,
            float drain,
            float energy,
            int outer,
            int inner,
            Properties properties) {
        super(properties);
        this.maximum = maximum;
        this.field = field;
        this.drain = drain;
        this.energy = energy;
        this.outer = outer;
        this.inner = inner;
    }

    @Override
    public long dfc$maximumWear() {
        return maximum;
    }

    @Override
    public float dfc$fieldModifier() {
        return field;
    }

    @Override
    public float dfc$drainModifier() {
        return drain;
    }

    @Override
    public float dfc$energyModifier() {
        return energy;
    }

    @Override
    public int dfc$outerColor() {
        return outer;
    }

    @Override
    public int dfc$innerColor() {
        return inner;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> adder,
            TooltipFlag flag) {
        DfcLensTooltip.append(stack, adder);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return DfcLensTooltip.wear(stack) != 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return DfcLensTooltip.width(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return DfcLensTooltip.color(stack);
    }
}
