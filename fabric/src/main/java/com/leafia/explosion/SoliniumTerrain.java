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

package com.leafia.explosion;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.bomb.BalefireBlock;
import com.hbm.blocks.fluid.FiniteCoriumBlock;
import com.hbm.blocks.gas.DenseRadonGasBlock;
import com.hbm.blocks.gas.MeltdownGasBlock;
import com.hbm.blocks.gas.RadonGasBlock;
import com.hbm.blocks.gas.TombRadonGasBlock;
import com.hbm.blocks.generic.FalloutBlock;
import com.leafia.blockentity.machine.pwr.PWRWreckBlockEntity;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.bomb.ThermonuclearAshBlock;
import com.leafia.blocks.fluid.CursedBalecoriumBlock;
import com.leafia.blocks.generic.BaleoniteBlock;
import com.leafia.blocks.machine.pwr.PWRWreckBlock;
import com.leafia.data.CursedExplosionData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class SoliniumTerrain {
    private SoliniumTerrain() {}

    public static boolean transmute(Level level, BlockPos pos, BlockState original) {
        Block block = original.getBlock();
        Block result = null;
        if (block == CursedBlocks.WASTE_DIRT.get() || block == CursedBlocks.SCORCHED_EARTH.get())
            result = soil(level);
        else if (block == CursedBlocks.WASTE_GRAVEL.get()) result = Blocks.GRAVEL;
        else if (block == CursedBlocks.WASTE_ICE.get()) result = Blocks.ICE;
        else if (block == CursedBlocks.WASTE_SAND.get()) result = Blocks.SAND;
        else if (block == CursedBlocks.WASTE_SANDSTONE.get()) result = Blocks.SANDSTONE;
        else if (block == CursedBlocks.WASTE_SAND_RED.get()) result = Blocks.RED_SAND;
        else if (block == CursedBlocks.WASTE_RED_SANDSTONE.get()) result = Blocks.RED_SANDSTONE;
        else if (block == CursedBlocks.WASTE_SNOW.get()) result = Blocks.SNOW;
        else if (block == CursedBlocks.WASTE_SNOW_BLOCK.get()) result = Blocks.SNOW_BLOCK;
        else if (block == CursedBlocks.WASTE_TERRACOTTA.get()) result = Blocks.TERRACOTTA;
        else if (block instanceof FiniteCoriumBlock
                || block instanceof CursedBalecoriumBlock
                || block == ModBlocks.BLOCK_CORIUM.get()
                || block == ModBlocks.BLOCK_CORIUM_COBBLE.get()
                || block == ModBlocks.SELLAFIELD.get()) result = ModBlocks.SELLAFIELD_SLAKED.get();
        else if (block instanceof RadonGasBlock
                || block instanceof DenseRadonGasBlock
                || block instanceof TombRadonGasBlock
                || block instanceof MeltdownGasBlock) result = Blocks.AIR;
        else if (block == ModBlocks.RBMK_DEBRIS_BURNING.get()
                || block == ModBlocks.RBMK_DEBRIS_RADIATING.get())
            result = ModBlocks.RBMK_DEBRIS.get();
        if (result != null) {
            level.setBlock(pos, result.defaultBlockState(), Block.UPDATE_ALL);
            return true;
        }

        boolean handled = false;
        if (block instanceof PWRWreckBlock
                && level.getBlockEntity(pos) instanceof PWRWreckBlockEntity wreck) {
            wreck.initialise(wreck.display().original(), 0);
            handled = true;
        }
        if (block instanceof FalloutBlock || block instanceof ThermonuclearAshBlock) {
            result = Blocks.AIR;
            handled = true;
        }
        if (block instanceof BalefireBlock) {
            result = Blocks.FIRE;
            handled = true;
        }
        if (block instanceof BaleoniteBlock) {
            result = ModBlocks.SELLAFIELD_SLAKED.get();
            handled = true;
        }
        if (result != null) level.setBlock(pos, result.defaultBlockState(), Block.UPDATE_ALL);

        Block configured = CursedExplosionData.SOLINIUM_TRANSMUTATIONS.get().get(block);
        if (configured != null) {
            level.setBlock(pos, configured.defaultBlockState(), Block.UPDATE_ALL);
            return true;
        }
        if (block == Blocks.GRASS_BLOCK
                || block == Blocks.MYCELIUM
                || block == ModBlocks.WASTE_EARTH.get()
                || block == ModBlocks.WASTE_MYCELIUM.get()
                || block == CursedBlocks.WASTE_EARTH.get()
                || block == CursedBlocks.WASTE_MYCELIUM.get()) result = soil(level);
        else if (block == ModBlocks.SELLAFIELD_SLAKED.get()) result = Blocks.STONE;
        else if (block == ModBlocks.WASTE_TRINITITE.get()) result = Blocks.SAND;
        else if (block == ModBlocks.WASTE_TRINITITE_RED.get()) result = Blocks.RED_SAND;
        else if (block == ModBlocks.TAINT.get()) result = ModBlocks.STONE_GNEISS.get();
        else return handled;
        level.setBlock(pos, result.defaultBlockState(), Block.UPDATE_ALL);
        return true;
    }

    private static Block soil(Level level) {
        return level.getRandom().nextInt(5) < 2 ? Blocks.COARSE_DIRT : Blocks.DIRT;
    }
}
