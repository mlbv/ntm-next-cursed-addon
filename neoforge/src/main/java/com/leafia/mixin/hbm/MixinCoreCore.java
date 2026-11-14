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

import com.hbm.blocks.machine.CoreCoreBlock;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = CoreCoreBlock.class, remap = false)
public abstract class MixinCoreCore extends Block {
    protected MixinCoreCore(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasDynamicShape() {
        return true;
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return DfcRuntimeData.enabled()
                ? Shapes.empty()
                : super.getCollisionShape(state, level, position, context);
    }

    @Override
    public float getExplosionResistance() {
        return DfcRuntimeData.enabled() ? 65000000F : super.getExplosionResistance();
    }
}
