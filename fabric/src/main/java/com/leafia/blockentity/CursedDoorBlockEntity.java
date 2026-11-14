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

package com.leafia.blockentity;

import com.hbm.blockentity.door.DoorBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.render.CrimsonDoors;
import com.leafia.packet.CursedDoorShakePayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public class CursedDoorBlockEntity extends DoorBlockEntity {
    public CursedDoorBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.DOOR.get(), position, state);
    }

    @Override
    public void tickServer() {
        byte previous = phase;
        super.tickServer();
        if (phase != previous
                && phase == CLOSED
                && CrimsonDoors.of(getDoorType()) instanceof CrimsonDoors.Crimson door)
            CursedDoorShakePayload.send(
                    (ServerLevel) level,
                    worldPosition,
                    door.closeShakeIntensity,
                    door.shakeRange,
                    8,
                    .75F);
    }
}
