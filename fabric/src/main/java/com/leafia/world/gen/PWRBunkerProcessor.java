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

import com.hbm.registration.Registrar;
import com.leafia.blocks.machine.pwr.PWRGeneratedContent;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

public final class PWRBunkerProcessor implements StructureProcessor {
    public static final PWRBunkerProcessor INSTANCE = new PWRBunkerProcessor();
    public static final MapCodec<PWRBunkerProcessor> CODEC = MapCodec.unit(INSTANCE);

    private PWRBunkerProcessor() {}

    public static void register() {
        Registrar.registerStructureProcessorType("leafia:pwr_bunker_palette", CODEC);
    }

    @Override
    public MapCodec<PWRBunkerProcessor> codec() {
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
        var replacement = PWRGeneratedContent.palette(original.state());
        return replacement == original.state()
                ? original
                : new StructureTemplate.StructureBlockInfo(
                        original.pos(), replacement, original.nbt());
    }
}
