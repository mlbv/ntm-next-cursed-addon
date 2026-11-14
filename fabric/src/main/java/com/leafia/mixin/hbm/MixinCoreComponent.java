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

import com.hbm.blocks.SectionGeometryProvider;
import com.hbm.blocks.machine.CoreComponentBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.leafia.blockentity.machine.dfc.DfcInteractions;
import com.leafia.blockentity.machine.dfc.DfcLookInfo;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CoreComponentBlock.class, remap = false)
public abstract class MixinCoreComponent extends Block
        implements SectionGeometryProvider, LookOverlayProvider {
    @Shadow @Final private CoreComponentBlock.Kind kind;

    @Override
    public float getExplosionResistance() {
        return DfcRuntimeData.enabled() ? 30F : super.getExplosionResistance();
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        DfcLookInfo.populate(level, position, info);
    }

    @Override
    public boolean contextualGeometry() {
        return DfcRuntimeData.enabled();
    }

    protected MixinCoreComponent(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos position,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        return DfcInteractions.use(level, position, player, stack);
    }

    @Inject(method = "caps", at = @At("RETURN"), cancellable = true)
    private void leafia$exhaust(CallbackInfoReturnable<MachineCaps> callback) {
        if (DfcRuntimeData.enabled()
                && (kind == CoreComponentBlock.Kind.EMITTER
                        || kind == CoreComponentBlock.Kind.RECEIVER))
            callback.setReturnValue(callback.getReturnValue().fluidOut());
    }
}
