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

package com.leafia.blocks.machine.lftr;

import com.hbm.blocks.SectionGeometryProvider;
import com.hbm.interfaces.ToolInteractionHandler;
import com.hbm.interfaces.ToolType;
import com.hbm.sound.ModSounds;
import com.leafia.blockentity.machine.lftr.MSRArbitraryBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class MSRArbitraryBlock extends MSRBlock
        implements ToolInteractionHandler, SectionGeometryProvider {
    public MSRArbitraryBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean contextualGeometry() {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new MSRArbitraryBlockEntity(position, state);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack held,
            BlockState state,
            Level level,
            BlockPos position,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!MSRArbitraryBlockEntity.canDisplay(held)) return InteractionResult.PASS;
        MSRArbitraryBlockEntity entity = (MSRArbitraryBlockEntity) level.getBlockEntity(position);
        if (!entity.display().isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            entity.display(held.copyWithCount(1));
            if (!player.hasInfiniteMaterials()) held.shrink(1);
            level.playSound(null, position, ModSounds.UPGRADE_PLUG.get(), SoundSource.BLOCKS, 1, 1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean onToolUse(
            Level level,
            Player player,
            BlockPos position,
            @Nullable Direction side,
            Vec3 hit,
            ToolType tool) {
        if (tool != ToolType.SCREWDRIVER) return false;
        MSRArbitraryBlockEntity entity = (MSRArbitraryBlockEntity) level.getBlockEntity(position);
        if (entity.display().isEmpty()) return false;
        if (!level.isClientSide()) {
            ItemStack returned = entity.display();
            entity.display(ItemStack.EMPTY);
            player.getInventory().placeItemBackInInventory(returned, Prediction.SERVER_ONLY);
            level.playSound(null, position, ModSounds.LOCK_HANG.get(), SoundSource.BLOCKS, .85F, 1);
            level.playSound(
                    null, position, ModSounds.PIPE_PLACED.get(), SoundSource.BLOCKS, .65F, .8F);
        }
        return true;
    }
}
