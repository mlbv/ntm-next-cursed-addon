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

package com.leafia.blocks.machine.ams;

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.capability.CapabilityBlock;
import com.hbm.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class AMSBlock extends MultiblockCoreBlock
        implements TickingEntityBlock, CapabilityBlock {
    public static final BooleanProperty BALEFIRE = BooleanProperty.create("balefire");

    protected AMSBlock(Properties properties) {
        super(properties);
    }

    public static boolean destroyedSkin(BlockState state) {
        return state.hasProperty(AMSDriverBlock.SKIN)
                && state.getValue(AMSDriverBlock.SKIN) == AMSDriverBlock.Skin.DESTROYED;
    }

    public static boolean balefireSkin(BlockState state) {
        return state.hasProperty(AMSDriverBlock.SKIN)
                ? state.getValue(AMSDriverBlock.SKIN) == AMSDriverBlock.Skin.BALEFIRE
                : state.getValue(BALEFIRE);
    }

    public static void visualState(
            ServerLevel server, BlockPos position, boolean locked, boolean balefire) {
        var state = ChunkUtil.blockStateIfLoaded(server, position);
        if (state == null || !(state.getBlock() instanceof AMSBlock)) return;
        var changed =
                state.hasProperty(AMSDriverBlock.SKIN)
                        ? state.setValue(
                                AMSDriverBlock.SKIN,
                                locked
                                        ? AMSDriverBlock.Skin.DESTROYED
                                        : balefire
                                                ? AMSDriverBlock.Skin.BALEFIRE
                                                : AMSDriverBlock.Skin.NORMAL)
                        : state.setValue(BALEFIRE, balefire);
        if (changed != state) server.setBlock(position, changed, Block.UPDATE_CLIENTS);
    }
}
