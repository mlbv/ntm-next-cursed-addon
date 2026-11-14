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

package com.leafia.blocks.machine;

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.interfaces.injected.BlockEntityLifecycle;
import com.leafia.blockentity.machine.MeteorDiverterBlockEntity;
import com.leafia.blockentity.machine.MeteorDiverters;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class MeteorDiverterBlock extends Block
        implements TickingEntityBlock, BlockEntityLifecycle, LookOverlayProvider {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Shapes.box(.4F, 0, .4F, .6F, .6F, .6F);

    public MeteorDiverterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new MeteorDiverterBlockEntity(position, state);
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos position,
            BlockState state,
            @Nullable LivingEntity by,
            ItemStack stack) {
        if (!level.isClientSide()
                && by instanceof Player player
                && level.getBlockEntity(position) instanceof MeteorDiverterBlockEntity diverter)
            diverter.placer(player);
    }

    @Override
    public void hbm$blockEntityLoaded(ServerLevel level, BlockEntity entity) {
        MeteorDiverters.loaded(level, (MeteorDiverterBlockEntity) entity);
    }

    @Override
    public void hbm$blockEntityRemoved(ServerLevel level, BlockEntity entity) {
        MeteorDiverters.removed(level, (MeteorDiverterBlockEntity) entity);
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        if (!(level.getBlockEntity(position) instanceof MeteorDiverterBlockEntity diverter)) return;
        info.title(getName(), 0x00FFFF, 0x004040);
        if (diverter.placerName().isEmpty()) {
            info.row(Component.translatable("overlay.leafia.meteor_diverter.error"), 0xFF0000);
        } else {
            long remaining = diverter.activation() - level.getGameTime();
            if (remaining > 0) {
                long seconds = remaining / 20;
                info.row(
                        Component.translatable("block.leafia.meteor_diverter.message.inactive"),
                        0xFF0000);
                info.row(
                        Component.translatable(
                                "block.leafia.meteor_diverter.message.time",
                                String.format(
                                        Locale.ROOT,
                                        "%01d:%02d:%02d",
                                        seconds / 3600,
                                        seconds / 60 % 60,
                                        seconds % 60)));
            } else {
                info.row(
                        Component.translatable("block.leafia.meteor_diverter.message.active"),
                        0x55FF55);
            }
        }
        info.row(
                Component.translatable(
                        "block.leafia.meteor_diverter.placer", diverter.placerName()));
    }
}
