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

package com.leafia.mixin.hbm;

import com.hbm.blocks.bomb.LandmineBlock;
import com.hbm.interfaces.TriggerResult;
import com.leafia.blocks.bomb.CursedLandmineState;
import com.leafia.blocks.bomb.CursedLandmines;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LandmineBlock.class)
public abstract class MixinBlockLandmine extends Block {
    protected MixinBlockLandmine(Properties properties) {
        super(properties);
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos position,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack stack) {
        super.setPlacedBy(level, position, state, placer, stack);
        if (!level.isClientSide())
            ((CursedLandmineState) level.getBlockEntity(position)).leafia$markPlayerPlaced();
    }

    @WrapMethod(method = "trigger")
    private TriggerResult leafia$placementContext(
            Level level,
            BlockPos position,
            @Nullable Entity detonator,
            Operation<TriggerResult> original) {
        boolean previous = CursedLandmines.playerPlaced();
        var blockEntity = level.getBlockEntity(position);
        CursedLandmines.playerPlaced(
                blockEntity instanceof CursedLandmineState state && state.leafia$playerPlaced());
        try {
            return original.call(level, position, detonator);
        } finally {
            CursedLandmines.playerPlaced(previous);
        }
    }
}
