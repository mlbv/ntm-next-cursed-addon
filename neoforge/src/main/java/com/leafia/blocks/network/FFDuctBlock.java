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

package com.leafia.blocks.network;

import com.hbm.api.fluidmk2.FluidPipeTintData;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.interfaces.injected.BlockEntityLifecycle;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.uninos.graph.PhysicalGraph;
import com.hbm.util.TooltipStyle;
import com.leafia.blockentity.network.FFDuctBlockEntity;
import com.leafia.blockentity.network.FFGraph;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FFDuctBlock extends Block
        implements EntityBlock, BlockEntityLifecycle, LookOverlayProvider {
    public FFDuctBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new FFDuctBlockEntity(position, state);
    }

    @Override
    public void hbm$blockEntityLoaded(ServerLevel level, BlockEntity entity) {
        ((FFDuctBlockEntity) entity).attach(level);
        PhysicalGraph.redraw(entity.getBlockState(), level, entity.getBlockPos());
        PhysicalGraph.refreshAround(level, entity.getBlockPos());
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos position, BlockState previous, boolean moved) {
        super.onPlace(state, level, position, previous, moved);
        if (level instanceof ServerLevel server && !previous.is(this)) {
            PhysicalGraph.redraw(state, server, position);
            PhysicalGraph.refreshAround(server, position);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(
            BlockState state, ServerLevel level, BlockPos position, boolean moved) {
        super.affectNeighborsAfterRemoval(state, level, position, moved);
        var graph = FFGraph.TYPE.loaded(level);
        if (graph != null) graph.removeNode(position.asLong());
        PhysicalGraph.refreshAround(level, position);
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        var duct = (FFDuctBlockEntity) level.getBlockEntity(position);
        var type = duct.fluidType();
        info.title(getName(), 0x00FF00, 0x004000);
        for (var line : TooltipStyle.lines(Component.translatable("tile.ff_duct.desc")))
            info.row(line, 0xAAAAAA);
        info.row(
                NTMFluidProperties.getDisplayName(type),
                FluidPipeTintData.colorFor(type) & 0xFFFFFF);
    }
}
