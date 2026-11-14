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

package com.leafia.inventory.fluid.trait;

import com.hbm.inventory.fluid.trait.FluidTrait;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class FT_DFCFuel implements FluidTrait {
    private final float modifier;

    public FT_DFCFuel(float modifier) {
        this.modifier = modifier;
    }

    public float getModifier() {
        return modifier;
    }

    @Override
    public void describe(Consumer<Component> info) {
        info.accept(
                Component.literal("[")
                        .append(Component.translatable("trait._hazardfluid.dfcFuel"))
                        .append("]")
                        .withStyle(ChatFormatting.DARK_PURPLE));
        float difference = modifier - 1F;
        float rounded = (float) (Math.round(difference * 10000D) / 100F);
        String percentage =
                (difference >= 0 ? "+" : "") + String.format(Locale.ROOT, "%.2f", rounded);
        info.accept(Component.translatable("trait._hazardfluid.dfcFuel.desc", percentage));
    }
}
