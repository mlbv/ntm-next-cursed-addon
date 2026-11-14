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

package com.leafia.blocks.machine.ams;

import com.hbm.capability.MachineCaps;
import com.leafia.blockentity.machine.ams.AMSDriverBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public final class AMSDriverBlock extends AMSBlock {
    public enum Skin implements StringRepresentable {
        NORMAL("normal"),
        BALEFIRE("balefire"),
        DESTROYED("destroyed");
        private final String name;

        Skin(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<Skin> SKIN = EnumProperty.create("skin", Skin.class);
    public final boolean emitter;

    public AMSDriverBlock(boolean emitter, Properties properties) {
        super(properties);
        this.emitter = emitter;
        registerDefaultState(defaultBlockState().setValue(SKIN, Skin.NORMAL));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SKIN);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new AMSDriverBlockEntity(emitter, position, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(
                        emitter ? CursedBlockEntities.AMS_EMITTER : CursedBlockEntities.AMS_LIMITER)
                .powerIn()
                .fluidIn()
                .itemsAtCells()
                .fe();
    }
}
