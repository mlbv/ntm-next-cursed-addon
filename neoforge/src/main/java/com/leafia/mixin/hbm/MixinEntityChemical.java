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

import com.hbm.entity.projectile.ChemicalEntity;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChemicalEntity.class)
public abstract class MixinEntityChemical {
    @Inject(method = "onImpact", at = @At("TAIL"), remap = false)
    private void leafia$concrete(HitResult hit, CallbackInfo callback) {
        var chemical = (ChemicalEntity) (Object) this;
        if (!(chemical.level() instanceof ServerLevel level)
                || hit.getType() != HitResult.Type.BLOCK
                || chemical.getChemType() != NTMFluids.LIQUID_CONCRETE) return;
        var pos = chemical.blockPosition();
        var state = ChunkUtil.blockStateIfLoaded(level, pos);
        if (state != null && state.canBeReplaced()) {
            level.setBlock(
                    pos,
                    CursedBlocks.LEAFIA_CONCRETE_FLUID.get().defaultBlockState(),
                    Block.UPDATE_ALL);
            chemical.discard();
        }
    }
}
