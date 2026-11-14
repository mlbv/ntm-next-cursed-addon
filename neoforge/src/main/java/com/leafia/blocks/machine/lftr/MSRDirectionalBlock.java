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

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.interfaces.ToolInteractionHandler;
import com.hbm.interfaces.ToolType;
import com.hbm.sound.ModSounds;
import com.leafia.blockentity.machine.lftr.MSRBlockEntity;
import com.leafia.blockentity.machine.lftr.MSRControlBlockEntity;
import com.leafia.blockentity.machine.lftr.MSREjectorBlockEntity;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class MSRDirectionalBlock extends Block
        implements TickingEntityBlock, ToolInteractionHandler, LookOverlayProvider {
    public enum Kind {
        CONTROL,
        EJECTOR
    }

    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    private final Kind kind;

    public MSRDirectionalBlock(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return kind == Kind.CONTROL
                ? new MSRControlBlockEntity(position, state)
                : new MSREjectorBlockEntity(position, state);
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos position,
            Block changed,
            @Nullable Orientation orientation,
            boolean moved) {
        super.neighborChanged(state, level, position, changed, orientation, moved);
        if (!level.isClientSide()
                && level.getBlockEntity(position) instanceof MSRControlBlockEntity control)
            control.geometryChanged();
    }

    @Override
    public boolean onToolUse(
            Level level,
            Player player,
            BlockPos position,
            @Nullable Direction side,
            Vec3 hit,
            ToolType tool) {
        if (kind != Kind.CONTROL || tool != ToolType.SCREWDRIVER) return false;
        if (!level.isClientSide()) {
            MSRControlBlockEntity control = (MSRControlBlockEntity) level.getBlockEntity(position);
            double previous = control.targetInsertion();
            control.target(previous + (player.isShiftKeyDown() ? .25 : -.25));
            if (control.targetInsertion() == previous) return false;
            level.playSound(null, position, ModSounds.LOCK_OPEN.get(), SoundSource.BLOCKS, .5F, 1);
        }
        return true;
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        info.title(getName(), 0xFF55FF, 0x3F153F);
        BlockEntity entity = level.getBlockEntity(position);
        if (entity instanceof MSRControlBlockEntity control)
            info.row(
                    Component.translatable(
                            "tile.msr_control.insertion",
                            String.format(Locale.ROOT, "%01.2f", control.insertion())));
        else if (entity instanceof MSRBlockEntity msr)
            info.row(
                    Component.translatable(
                            "tile.msr.fill",
                            msr.tank.contents().amount() + "/" + msr.tank.capacity() + "mB"));
    }
}
