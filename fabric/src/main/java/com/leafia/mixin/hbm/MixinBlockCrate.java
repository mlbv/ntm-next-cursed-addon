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

import com.hbm.blockentity.machine.storage.CrateBlockEntity;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.storage.CrateBlock;
import com.hbm.interfaces.ToolInteractionHandler;
import com.hbm.interfaces.ToolType;
import com.hbm.inventory.BlockMenus;
import com.leafia.blockentity.machine.storage.CrateLabels;
import com.leafia.inventory.container.CursedMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CrateBlock.class, remap = false)
public abstract class MixinBlockCrate implements ToolInteractionHandler {
    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void leafia$openTungsten(
            BlockState state,
            Level level,
            BlockPos position,
            Player player,
            BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> callback) {
        if (!state.is(ModBlocks.CRATE_TUNGSTEN.get()) || player.isShiftKeyDown()) return;
        if (!level.isClientSide()
                && level.getBlockEntity(position) instanceof CrateBlockEntity crate
                && crate.canAccess(player)) {
            BlockMenus.open(player, crate);
            crate.releaseSpiders(player);
        }
        callback.setReturnValue(InteractionResult.SUCCESS);
    }

    @Override
    public boolean onToolUse(
            Level level,
            Player player,
            BlockPos position,
            @Nullable Direction side,
            Vec3 hit,
            ToolType tool) {
        if (side == null || !side.getAxis().isHorizontal() || tool != ToolType.SCREWDRIVER)
            return false;
        if (!(level.getBlockEntity(position) instanceof CrateBlockEntity crate)
                || !CrateLabels.supported(crate)) return false;
        if (!level.isClientSide()) CursedMenus.CRATE_LABEL.open(player, crate, side);
        return true;
    }
}
