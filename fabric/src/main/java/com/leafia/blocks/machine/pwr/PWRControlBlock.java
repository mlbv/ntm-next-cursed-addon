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

package com.leafia.blocks.machine.pwr;

import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.ToolInteractionHandler;
import com.hbm.interfaces.ToolType;
import com.hbm.sound.ModSounds;
import com.hbm.util.ChunkUtil;
import com.hbm.util.TooltipStyle;
import com.leafia.blockentity.machine.pwr.PWRControlBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class PWRControlBlock extends PWRColumnBlock implements ToolInteractionHandler {
    public PWRControlBlock(Properties properties, boolean modern) {
        super(properties, Kind.CONTROL, modern);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        if (state.getValue(STACKED)) return null;
        return new PWRControlBlockEntity(CursedBlockEntities.LWR_CONTROL.get(), position, state);
    }

    private @Nullable PWRControlBlockEntity owner(Level level, BlockPos position) {
        var top = top(level, position);
        if (top == null) return null;
        return ChunkUtil.blockEntityIfLoaded(level, top) instanceof PWRControlBlockEntity control
                ? control
                : null;
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos position,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!stack.is(Items.NAME_TAG)) return InteractionResult.PASS;
        var owner = owner(level, position);
        if (owner == null) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            Component custom = stack.get(DataComponents.CUSTOM_NAME);
            owner.rename(custom == null ? PWRControlBlockEntity.DEFAULT_NAME : custom.getString());
            level.playSound(
                    null,
                    owner.getBlockPos(),
                    ModSounds.TECH_BLEEP.get(),
                    SoundSource.BLOCKS,
                    1,
                    1);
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
        var owner = owner(level, position);
        if (owner == null) return true;
        if (level.isClientSide()) return true;
        int height = height(level, owner.getBlockPos());
        if (height == 0) return false;
        double target =
                Math.clamp(
                        owner.targetPosition() + (player.isShiftKeyDown() ? -.25 : .25) / height,
                        0,
                        1);
        if (target == owner.targetPosition()) return false;
        owner.target(target);
        level.playSound(
                null, owner.getBlockPos(), ModSounds.LOCK_OPEN.get(), SoundSource.BLOCKS, .5F, 1);
        return true;
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        var owner = owner(level, position);
        if (owner == null) return;
        info.title(getName(), 0xFF55FF, 0x3F153F);
        info.row(
                Component.translatable(
                        "leafia.pwr.control.metres",
                        String.format(
                                Locale.ROOT, "%.2f", owner.pwrControlPosition() * owner.height())),
                0xFFFF55);
        for (var line :
                TooltipStyle.lines(Component.translatable("tile.lwr_control.overlay.desc1")))
            info.row(line);
        info.row(Component.literal(owner.rodName()), 0x555555);
        for (var line :
                TooltipStyle.lines(Component.translatable("tile.lwr_control.overlay.desc2")))
            info.row(line);
        info.row(owner.statusText());
        if (owner.rescueAvailable())
            info.row(Component.translatable("leafia.pwr.recovery.drain"), 0xFFAA00);
    }
}
