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

import com.hbm.blocks.multiblock.MultiblockCellShapes;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockLayout;
import com.leafia.blocks.generic.FluorescentLightBlock;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.Map;
import java.util.Set;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MultiblockCellShapes.class, remap = false)
public abstract class MixinMultiblockCellShapes {
    @Shadow @Final private static Map<MultiblockCoreBlock, Long2IntOpenHashMap> BY_BLOCK;
    @Shadow @Final private static Set<MultiblockCoreBlock> SHAPED;

    @Inject(method = "install", at = @At("HEAD"), cancellable = true)
    private static void leafia$ownCells(
            MultiblockCoreBlock block,
            MultiblockLayout.CellGeometry geometry,
            CallbackInfo callback) {
        if (!(block instanceof FluorescentLightBlock)) return;
        if (geometry.shaped()) SHAPED.add(block);
        else SHAPED.remove(block);
        BY_BLOCK.remove(block);
        callback.cancel();
    }
}
