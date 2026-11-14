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

package com.leafia.blockentity.machine.rbmk;

import com.hbm.blockentity.machine.rbmk.RBMKRodReaSimBlockEntity;
import com.hbm.handler.neutron.NeutronHandler;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class CursedRealerSimBlockEntity extends RBMKRodReaSimBlockEntity {
    public CursedRealerSimBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.RBMK_REALERSIM.get(), position, state);
    }

    @Override
    public void spreadFlux(double flux, double ratio) {
        if (flux == 0) return;
        if (isRemoved() || ChunkUtil.blockEntityIfLoaded(level, worldPosition) != this) return;
        var server = (ServerLevel) level;
        for (int i = 0, count = CursedRBMKData.streamCount(); i < count; i++) {
            float angle = (float) (Math.PI * 2D * level.getRandom().nextDouble());
            NeutronHandler.enqueue(
                    server,
                    new RealerSimRay(this, new Vec3(1, 0, 0).yRot(angle), flux * .75D, ratio));
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.leafia.rbmk_rod_realersim");
    }
}
