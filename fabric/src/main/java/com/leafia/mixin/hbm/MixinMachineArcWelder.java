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

import com.hbm.blockentity.processing.ArcWelderBlockEntity;
import com.hbm.blocks.machine.ArcWelderBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.leafia.blockentity.machine.WelderWetness;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ArcWelderBlock.class, remap = false)
abstract class MixinMachineArcWelder extends MultiblockCoreBlock {
    protected MixinMachineArcWelder(Properties properties) {
        super(properties);
    }

    @Override
    public void hbm$blockEntityLoaded(ServerLevel level, BlockEntity entity) {
        super.hbm$blockEntityLoaded(level, entity);
        WelderWetness.register(level, (ArcWelderBlockEntity) entity);
    }

    @Override
    public void hbm$blockEntityRemoved(ServerLevel level, BlockEntity entity) {
        WelderWetness.remove(level, (ArcWelderBlockEntity) entity);
        super.hbm$blockEntityRemoved(level, entity);
    }
}
