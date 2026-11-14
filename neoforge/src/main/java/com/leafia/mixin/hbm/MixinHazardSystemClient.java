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

import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardKind;
import com.hbm.hazard.type.HazardTypeRadiation;
import com.leafia.hazard.CursedHazardTooltip;
import com.leafia.hazard.type.CursedRadiationHazard;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HazardSystem.class, remap = false)
public abstract class MixinHazardSystemClient {
    @Inject(method = "addHazardInfo", at = @At("HEAD"))
    private static void cursed$radiation(
            ItemStack stack,
            Player player,
            List<Component> list,
            TooltipFlag flag,
            CallbackInfo ci) {
        CursedHazardTooltip.append(stack, player, list);
    }

    @Redirect(
            method = "addHazardInfo",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/hazard/type/HazardKind;appendTooltip(Lnet/minecraft/world/entity/player/Player;Ljava/util/List;FLnet/minecraft/world/item/ItemStack;Ljava/util/List;)V"))
    private static void cursed$individual(
            HazardKind type,
            Player player,
            List<Component> list,
            float level,
            ItemStack stack,
            List<HazardModifier> modifiers) {
        if (!(type instanceof HazardTypeRadiation) && !(type instanceof CursedRadiationHazard))
            type.appendTooltip(player, list, level, stack, modifiers);
    }
}
