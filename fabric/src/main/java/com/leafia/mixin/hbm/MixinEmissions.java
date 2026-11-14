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

import com.hbm.handler.pollution.PollutionType;
import com.hbm.inventory.fluid.trait.PollutingTrait;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PollutingTrait.class, remap = false)
public abstract class MixinEmissions {
    @Inject(method = "describeDetails", at = @At("HEAD"), cancellable = true)
    private void leafia$bucketUnits(Consumer<Component> info, CallbackInfo callback) {
        callback.cancel();
        var trait = (PollutingTrait) (Object) this;
        append(info, trait.spilled(), false);
        append(info, trait.burned(), true);
    }

    private static void append(
            Consumer<Component> info, Map<PollutionType, Float> amounts, boolean burning) {
        if (amounts.isEmpty()) return;
        info.accept(
                Component.literal("-::")
                        .withStyle(ChatFormatting.GOLD)
                        .append(
                                Component.translatable(
                                        burning
                                                ? "trait.leafia.pollution.burn"
                                                : "trait.leafia.pollution.spill")));
        for (var entry : amounts.entrySet())
            info.accept(
                    Component.literal("-::")
                            .withStyle(ChatFormatting.GOLD)
                            .append(
                                    Component.translatable(
                                                    "gui.leafia.pollution.per_bucket",
                                                    Float.toString(entry.getValue() * 1000),
                                                    Component.translatable(
                                                            entry.getKey().traitKey()))
                                            .withStyle(
                                                    burning
                                                            ? ChatFormatting.RED
                                                            : ChatFormatting.GREEN)));
    }
}
