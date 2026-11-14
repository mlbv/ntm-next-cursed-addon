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

import com.hbm.items.tool.RodOfDiscordItem;
import com.leafia.items.tool.CursedDiscordTrace;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = RodOfDiscordItem.class, remap = false)
public abstract class MixinItemRodOfDiscord {
    @WrapOperation(
            method = "use",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private BlockHitResult leafia$nativeRay(
            Level level,
            ClipContext context,
            Operation<BlockHitResult> original,
            @Local(argsOnly = true) Player player) {
        return player.isCreative()
                ? BlockHitResult.miss(
                        context.getTo(), Direction.UP, BlockPos.containing(context.getTo()))
                : original.call(level, context);
    }

    @ModifyVariable(method = "use", at = @At("STORE"), name = "blockHit")
    private @Nullable BlockHitResult leafia$creative(
            @Nullable BlockHitResult blockHit,
            @Local(argsOnly = true) Level level,
            @Local(argsOnly = true) Player player) {
        return player.isCreative() ? CursedDiscordTrace.creative(level, player) : blockHit;
    }
}
