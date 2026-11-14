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

package com.leafia.blockentity.machine.lftr;

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.capability.NtmCapabilities.CapRole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

final class TaggedMachineFaces {
    private TaggedMachineFaces() {}

    static boolean open(
            BlockEntity owner, BlockPos position, @Nullable Direction side, CapRole role) {
        var block = (MultiblockCoreBlock) owner.getBlockState().getBlock();
        var facing = owner.getBlockState().getValue(MultiblockCoreBlock.FACING);
        var core = owner.getBlockPos();
        int dx = position.getX() - core.getX(),
                dy = position.getY() - core.getY(),
                dz = position.getZ() - core.getZ();
        if (side != null) return block.isOpenAt(facing, dx, dy, dz, side, role.passivePlane, role);
        for (var face : Direction.VALUES)
            if (block.isOpenAt(facing, dx, dy, dz, face, role.passivePlane, role)) return true;
        return false;
    }
}
