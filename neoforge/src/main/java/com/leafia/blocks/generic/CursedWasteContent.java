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

package com.leafia.blocks.generic;

import com.hbm.registration.Reg;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

public final class CursedWasteContent {

    public enum Kind {
        TERRACOTTA(
                "waste_terracotta",
                "terracotta",
                4,
                4.8F,
                SoundType.STONE,
                MapColor.STONE,
                0,
                true,
                false,
                false),

        RED_SAND(
                "waste_sand_red",
                "red_sand",
                .5F,
                .6F,
                SoundType.SAND,
                MapColor.SAND,
                0,
                false,
                true,
                false),

        RED_SANDSTONE(
                "waste_red_sandstone",
                "red_sandstone",
                3,
                3.6F,
                SoundType.STONE,
                MapColor.STONE,
                0,
                true,
                false,
                true),

        SAND("waste_sand", "sand", .5F, .6F, SoundType.SAND, MapColor.SAND, 0, false, true, false),

        SANDSTONE(
                "waste_sandstone",
                "sandstone",
                3,
                3.6F,
                SoundType.STONE,
                MapColor.STONE,
                0,
                true,
                false,
                true),

        GRAVEL(
                "waste_gravel",
                "gravel",
                .5F,
                .6F,
                SoundType.GRAVEL,
                MapColor.DIRT,
                0,
                false,
                true,
                false),

        DIRT(
                "waste_dirt",
                "dirt",
                .5F,
                .6F,
                SoundType.GRAVEL,
                MapColor.DIRT,
                0,
                false,
                false,
                false),

        SNOW_LAYER(
                "waste_snow",
                "snow",
                .1F,
                .1F,
                SoundType.SNOW,
                MapColor.SNOW,
                0,
                false,
                false,
                false),

        SNOW_BLOCK(
                "waste_snow_block",
                "snow",
                .2F,
                .2F,
                SoundType.SNOW,
                MapColor.SNOW,
                0,
                true,
                false,
                false),

        ICE("waste_ice", "", .2F, .2F, SoundType.GLASS, MapColor.ICE, 0, false, false, false),

        SCORCHED(
                "scorched_earth",
                "grass_scorched",
                .5F,
                .6F,
                SoundType.GRAVEL,
                MapColor.DIRT,
                2,
                false,
                false,
                true);
        public final String id, folder;
        public final float hardness, resistance;

        public final SoundType sound;

        public final MapColor mapColor;

        public final int minimum;

        public final boolean metaItem, falling, bottomTop;

        Kind(
                String id,
                String folder,
                float hardness,
                float resistance,
                SoundType sound,
                MapColor mapColor,
                int minimum,
                boolean metaItem,
                boolean falling,
                boolean bottomTop) {

            this.id = id;
            this.folder = folder;
            this.hardness = hardness;
            this.resistance = resistance;
            this.sound = sound;
            this.mapColor = mapColor;
            this.minimum = minimum;
            this.metaItem = metaItem;
            this.falling = falling;
            this.bottomTop = bottomTop;
        }

        public int maximum() {
            return this == ICE ? 0 : 6;
        }

        public String languageKey() {
            return "tile." + id + (metaItem ? "_0" : "") + ".name";
        }

        public String sprite(int grade, String face) {

            if (this == ICE) return "leafia:block/contamination/waste_ice";
            if (this == RED_SAND)
                return "leafia:block/contamination/red_sand/waste_red_sand_" + grade;
            if (this == SNOW_BLOCK) return "leafia:block/contamination/snow/waste_snow_" + grade;

            if (this == SCORCHED)
                return "leafia:block/contamination/"
                        + (face.equals("bottom")
                                ? "dirt/waste_dirt_"
                                : "grass_scorched/waste_grass_" + face + "_")
                        + grade;

            return "leafia:block/contamination/"
                    + folder
                    + "/"
                    + id
                    + (bottomTop ? "_" + face : "")
                    + "_"
                    + grade;
        }
    }

    private CursedWasteContent() {}

    public static BlockState state(Reg.Handle<? extends Block> handle, int grade) {

        BlockState state = handle.get().defaultBlockState();

        if (state.getBlock() instanceof CursedWasteIceBlock) {
            if (grade != 0)
                throw new IllegalArgumentException("Contaminated ice has no source metadata");
            return state;
        }

        return state.setValue(
                state.getBlock() instanceof CursedScorchedBlock
                        ? CursedScorchedBlock.CONTAMINATION
                        : CursedWasteBlock.CONTAMINATION,
                grade);
    }
}
