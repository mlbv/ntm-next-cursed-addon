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

package com.leafia.world.gen;

import com.hbm.blocks.ModBlocks;
import com.hbm.registration.Registrar;
import com.leafia.blockentity.machine.pwr.PWRContentConfig;
import com.leafia.blocks.CursedBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class PWRSpaceshipProcessor implements StructureProcessor {
    public static final PWRSpaceshipProcessor INSTANCE = new PWRSpaceshipProcessor();
    public static final MapCodec<PWRSpaceshipProcessor> CODEC = MapCodec.unit(INSTANCE);

    private PWRSpaceshipProcessor() {}

    public static void register() {
        Registrar.registerStructureProcessorType("leafia:pwr_spaceship_palette", CODEC);
    }

    @Override
    public MapCodec<PWRSpaceshipProcessor> codec() {
        return CODEC;
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(
            LevelReader level,
            BlockPos target,
            BlockPos reference,
            BlockPos relative,
            StructureTemplate.StructureBlockInfo original,
            StructurePlaceSettings settings) {
        if (!PWRContentConfig.enabled() || !original.state().is(ModBlocks.PWR_FUEL.get()))
            return original;
        return new StructureTemplate.StructureBlockInfo(
                original.pos(), CursedBlocks.LWR_ELEMENT.get().defaultBlockState(), original.nbt());
    }
}
