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
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class FT_LFTRCoolant implements FluidTrait {
    public final float multiplier;
    public final boolean moderated;

    public FT_LFTRCoolant(float multiplier) {
        this.multiplier = multiplier;
        this.moderated = multiplier >= 2;
    }

    @Override
    public void describeDetails(Consumer<Component> info) {
        float percent = (multiplier - 1) * 100;
        String signed = (percent >= 0 ? "+" : "") + percent + "%";
        info.accept(
                Component.literal("[")
                        .append(Component.translatable("trait.leafia.lftr"))
                        .append("] ")
                        .withStyle(ChatFormatting.YELLOW)
                        .append(
                                Component.translatable("trait.leafia.lftr.multiplier", signed)
                                        .withStyle(ChatFormatting.AQUA)));
    }
}
