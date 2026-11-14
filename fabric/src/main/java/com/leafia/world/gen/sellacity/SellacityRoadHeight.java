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

package com.leafia.world.gen.sellacity;

import com.hbm.registration.Registrar;
import com.hbm.world.gen.WorldgenHeight;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class SellacityRoadHeight implements StructureProcessor {
    public static final SellacityRoadHeight INSTANCE = new SellacityRoadHeight();
    public static final MapCodec<SellacityRoadHeight> CODEC = MapCodec.unit(INSTANCE);

    private SellacityRoadHeight() {}

    public static void register() {
        Registrar.registerStructureProcessorType("leafia:sellacity_road_height", CODEC);
    }

    @Override
    public MapCodec<SellacityRoadHeight> codec() {
        return CODEC;
    }

    @Override
    public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(
            ServerLevelAccessor level,
            BlockPos position,
            BlockPos reference,
            List<StructureTemplate.StructureBlockInfo> originals,
            List<StructureTemplate.StructureBlockInfo> blocks,
            StructurePlaceSettings settings) {
        var clip = settings.getBoundingBox();
        for (int i = 0; i < blocks.size(); i++) {
            var info = blocks.get(i);
            var pos = info.pos();
            if (clip != null
                    && (pos.getX() < clip.minX()
                            || pos.getX() > clip.maxX()
                            || pos.getZ() < clip.minZ()
                            || pos.getZ() > clip.maxZ())) continue;
            blocks.set(
                    i,
                    new StructureTemplate.StructureBlockInfo(
                            new BlockPos(
                                    pos.getX(),
                                    WorldgenHeight.lightBlocking(level, pos.getX(), pos.getZ()) - 1,
                                    pos.getZ()),
                            info.state(),
                            info.nbt()));
        }
        return blocks;
    }
}
