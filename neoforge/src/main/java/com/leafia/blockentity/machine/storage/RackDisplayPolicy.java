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

package com.leafia.blockentity.machine.storage;

import com.hbm.blocks.bomb.CrashedBombBlock;
import com.hbm.blocks.generic.BobbleBlock;
import com.hbm.blocks.generic.DynamicSlagBlock;
import com.hbm.blocks.generic.LootBlock;
import com.hbm.blocks.generic.PlushieBlock;
import com.hbm.blocks.generic.SnowglobeBlock;
import com.hbm.blocks.machine.CoreCoreBlock;
import com.hbm.blocks.machine.HeatBoilerBlock;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.BarrierBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.ConduitBlock;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.StructureVoidBlock;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.state.BlockState;

final class RackDisplayPolicy {
    private RackDisplayPolicy() {}

    static boolean accepts(BlockState state) {
        if (state.getRenderShape() != RenderShape.MODEL) return false;
        Block block = state.getBlock();
        return !(block instanceof AbstractChestBlock<?>
                || block instanceof AbstractBannerBlock
                || block instanceof AbstractSkullBlock
                || block instanceof ShulkerBoxBlock
                || block instanceof ConduitBlock
                || block instanceof DecoratedPotBlock
                || block instanceof CopperGolemStatueBlock
                || block instanceof EndPortalBlock
                || block instanceof EndGatewayBlock
                || block instanceof BarrierBlock
                || block instanceof LightBlock
                || block instanceof StructureVoidBlock
                || block instanceof MovingPistonBlock
                || block instanceof LiquidBlock
                || block instanceof BubbleColumnBlock
                || block instanceof CoreCoreBlock
                || block instanceof HeatBoilerBlock
                || block instanceof BobbleBlock
                || block instanceof SnowglobeBlock
                || block instanceof PlushieBlock
                || block instanceof DynamicSlagBlock
                || block instanceof LootBlock
                || block instanceof CrashedBombBlock);
    }
}
