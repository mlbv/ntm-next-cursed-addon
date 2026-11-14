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

package com.leafia.blocks;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.multiblock.CellBuckets;
import com.hbm.blocks.multiblock.GeometryCellPartition;
import com.leafia.Cursed;
import java.util.List;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.material.MapColor;

public final class CursedCellBuckets {
    public static final CellBuckets.Plain SOL_BLASTER =
            CellBuckets.Plain.of(15F, 96F, MapColor.STONE);
    public static final CellBuckets.Plain REACTOR_DOOR =
            CellBuckets.Plain.of(150, 8100, MapColor.TERRACOTTA_LIGHT_GRAY);
    public static final CellBuckets.Plain CRIMSON_DOOR =
            CellBuckets.Plain.of(150, 81000, MapColor.TERRACOTTA_CYAN);

    private CursedCellBuckets() {}

    public static void register() {
        ModBlocks.addonPlainCell(
                Cursed.REG,
                "multiblock_cell_broof",
                CellBuckets.Plain.anyTool(
                        .1F, .1F, MapColor.TERRACOTTA_CYAN, BlockTags.MINEABLE_WITH_AXE));
        for (CellBuckets.Plain key :
                List.of(
                        CellBuckets.Plain.of(25F, 36F, MapColor.STONE),
                        CellBuckets.Plain.of(25F, 36F, MapColor.TERRACOTTA_CYAN),
                        CellBuckets.Plain.of(5F, 30F, MapColor.STONE),
                        CellBuckets.Plain.of(5F, 30F, MapColor.TERRACOTTA_CYAN),
                        CellBuckets.Plain.of(5F, 30F, MapColor.DEEPSLATE),
                        CellBuckets.Plain.of(5F, 60F, MapColor.COLOR_GRAY),
                        CellBuckets.Plain.of(5F, 60F, MapColor.TERRACOTTA_ORANGE),
                        CellBuckets.Plain.of(15F, 15F, MapColor.COLOR_CYAN),
                        CellBuckets.Plain.of(15F, 15F, MapColor.COLOR_LIGHT_GRAY),
                        CellBuckets.Plain.of(15F, 15F, MapColor.METAL),
                        CellBuckets.Plain.of(15F, 15F, MapColor.TERRACOTTA_CYAN),
                        CellBuckets.Plain.of(15F, 60F, MapColor.COLOR_LIGHT_GRAY))) {
            ModBlocks.addonPlainCell(Cursed.REG, key.name(), key);
        }
        ModBlocks.sharedPlainCell(Cursed.REG, 0, CellBuckets.Plain.of(5F, 60F, MapColor.DIRT));
        ModBlocks.addonGeometryCell(
                Cursed.REG,
                CellBuckets.addAddonGeometry(
                        GeometryCellPartition.STATIC,
                        CellBuckets.Plain.of(5F, 30F, MapColor.COLOR_GRAY),
                        2));
        ModBlocks.addonGeometryCell(
                Cursed.REG,
                CellBuckets.addAddonGeometry(
                        GeometryCellPartition.STATIC,
                        CellBuckets.Plain.of(15F, 15F, MapColor.COLOR_CYAN),
                        2));
        ModBlocks.addonGeometryCell(
                Cursed.REG,
                CellBuckets.addAddonGeometry(
                        GeometryCellPartition.DOOR,
                        CellBuckets.Plain.of(15F, 15F, MapColor.COLOR_LIGHT_GRAY),
                        8));
        ModBlocks.addonGeometryCell(
                Cursed.REG,
                CellBuckets.addAddonGeometry(
                        GeometryCellPartition.DOOR,
                        CellBuckets.Plain.of(15F, 15F, MapColor.METAL),
                        8));
    }
}
