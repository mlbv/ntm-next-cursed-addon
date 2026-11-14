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

package com.leafia.blockentity.machine.apr;

import com.hbm.packet.PacketWire;
import com.hbm.packet.layout.MarkerLayout;
import com.hbm.util.ChunkUtil;
import java.util.LinkedHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;

public final class APRStructureActions {
    private APRStructureActions() {}

    public static boolean showOrBuild(APRCoreBlockEntity core, ServerPlayer player) {
        var level = (ServerLevel) core.getLevel();
        for (var entry : core.requirements.long2ByteEntrySet()) {
            var position = core.getBlockPos().offset(BlockPos.of(entry.getLongKey()));
            if (!level.isInWorldBounds(position)
                    || !level.getWorldBorder().isWithinBounds(position)
                    || ChunkUtil.blockStateIfLoaded(level, position) == null) return false;
        }
        if (player.isCreative()) {
            for (var entry : core.requirements.long2ByteEntrySet())
                level.setBlock(
                        core.getBlockPos().offset(BlockPos.of(entry.getLongKey())),
                        APRAssembly.requiredState(entry.getByteValue()),
                        Block.UPDATE_ALL);
        } else {
            var invalid = new LinkedHashMap<BlockPos, Component>();
            for (var entry : core.requirements.long2ByteEntrySet()) {
                var position = core.getBlockPos().offset(BlockPos.of(entry.getLongKey()));
                var state = ChunkUtil.blockStateIfLoaded(level, position);
                if (!state.isAir() && !APRAssembly.matches(entry.getByteValue(), state))
                    invalid.put(position, Component.translatable("gui.leafia.apr.invalid_block"));
            }
            PacketWire.sendTo(MarkerLayout.encode(0xFF0000, 10000, 0, invalid), player);
        }
        return true;
    }
}
