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

package com.leafia.blocks.machine.pwr;

import com.leafia.blockentity.machine.pwr.PWRNeutronMap;
import com.leafia.blockentity.machine.pwr.PWRPart;
import com.leafia.blockentity.machine.pwr.PWRTopology;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

public final class PWRPassiveBlock extends Block implements PWRPart {
    public enum Kind {
        CHANNEL,
        CONDUCTOR,
        EXCHANGER
    }

    public final Kind kind;

    public PWRPassiveBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public int pwrTopologyFlags(BlockState state) {
        return PWRTopology.DISPLAY
                | switch (kind) {
                    case CHANNEL -> PWRTopology.CHANNEL;
                    case CONDUCTOR -> PWRTopology.CONDUCTOR;
                    case EXCHANGER -> PWRTopology.EXCHANGER;
                };
    }

    @Override
    public int pwrNeutronFlags(BlockState state) {
        return kind == Kind.EXCHANGER ? 0 : PWRNeutronMap.MODERATOR;
    }

    private static void changed(Level level, BlockPos position) {
        if (level instanceof ServerLevel server) {
            var index =
                    ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (server))
                            .leafia$pwrGeometryIfPresent();
            if (index != null) index.changed(position);
        }
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos position, BlockState previous, boolean moved) {
        super.onPlace(state, level, position, previous, moved);
        if (!previous.is(this)) changed(level, position);
    }

    @Override
    protected void affectNeighborsAfterRemoval(
            BlockState state, ServerLevel level, BlockPos position, boolean moved) {
        super.affectNeighborsAfterRemoval(state, level, position, moved);
        changed(level, position);
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos position,
            Block block,
            @Nullable Orientation orientation,
            boolean moved) {
        super.neighborChanged(state, level, position, block, orientation, moved);
        changed(level, position);
    }
}
