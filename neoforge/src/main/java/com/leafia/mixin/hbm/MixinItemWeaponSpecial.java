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

import com.hbm.items.tool.WeaponSpecialItem;
import com.leafia.blocks.machine.ControlPanelBlock;
import com.leafia.packet.DigammaEffectPayload;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = WeaponSpecialItem.class, remap = false)
public abstract class MixinItemWeaponSpecial {
    @WrapOperation(
            method = {"launch", "cleave"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/server/level/ServerLevel;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private static boolean leafia$brokenPanel(
            ServerLevel level,
            BlockPos position,
            boolean drops,
            Operation<Boolean> original,
            @Local(argsOnly = true) UseOnContext context) {
        boolean panel =
                position.equals(context.getClickedPos())
                        && level.getBlockState(position).getBlock() instanceof ControlPanelBlock;
        boolean removed = original.call(level, position, drops);
        if (removed && panel && context.getPlayer() instanceof ServerPlayer player)
            DigammaEffectPayload.brokenPanel(player);
        return removed;
    }
}
