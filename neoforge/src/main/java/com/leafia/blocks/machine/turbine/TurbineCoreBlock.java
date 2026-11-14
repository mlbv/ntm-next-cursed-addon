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

package com.leafia.blocks.machine.turbine;

import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.interfaces.ToolType;
import com.hbm.items.ModItems;
import com.hbm.items.machine.upgrade.MachineUpgradeItem;
import com.hbm.items.machine.upgrade.UpgradeType;
import com.hbm.items.tool.ToolingItem;
import com.hbm.sound.ModSounds;
import com.leafia.blockentity.machine.turbine.TurbineCoreBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbineEffects;
import com.leafia.blockentity.machine.turbine.TurbinePart;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class TurbineCoreBlock extends TurbineComponentBlock implements CapabilityBlock {
    public TurbineCoreBlock(Properties properties) {
        super(TurbinePart.core(), properties);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.NONE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TurbineCoreBlockEntity(pos, state);
    }

    public static Item overdriveItem(int tier) {
        return switch (tier) {
            case 1 -> ModItems.UPGRADE_OVERDRIVE_1.get();
            case 2 -> ModItems.UPGRADE_OVERDRIVE_2.get();
            case 3 -> ModItems.UPGRADE_OVERDRIVE_3.get();
            default -> throw new IllegalArgumentException("Invalid overdrive tier " + tier);
        };
    }

    @Override
    protected InteractionResult useItemOnAtCore(
            ItemStack held,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        var core = (TurbineCoreBlockEntity) level.getBlockEntity(pos);
        if (held.getItem() instanceof MachineUpgradeItem upgrade
                && upgrade.type == UpgradeType.OVERDRIVE) {
            if (!level.isClientSide() && core.overdrive() == 0) {
                core.installOverdrive(upgrade.tier);
                held.shrink(1);
                player.containerMenu.broadcastChanges();
                level.playSound(null, pos, ModSounds.UPGRADE_PLUG.get(), SoundSource.BLOCKS, 1, 1);
            }
            return InteractionResult.SUCCESS;
        }
        if (held.getItem() instanceof ToolingItem tool
                && tool.getToolType() == ToolType.SCREWDRIVER) {
            if (!level.isClientSide()) {
                int tier = core.removeOverdrive();
                if (tier != 0) {
                    Containers.dropItemStack(
                            level,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            new ItemStack(overdriveItem(tier)));
                    level.playSound(
                            null, pos, ModSounds.LOCK_HANG.get(), SoundSource.BLOCKS, .85F, 1);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return useAtCore(state, level, pos, player, hit);
    }

    @Override
    protected InteractionResult useAtCore(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        var core = (TurbineCoreBlockEntity) level.getBlockEntity(pos);
        if (core.length() != 0) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            var error = core.assemble();
            if (error != null) {
                player.sendSystemMessage(
                        Component.translatable(
                                        "chat.turbine.error."
                                                + error.reason().name().toLowerCase(Locale.ROOT))
                                .withStyle(ChatFormatting.RED));
                TurbineEffects.highlight((ServerPlayer) player, error.first(), error.second());
            }
        }
        return InteractionResult.SUCCESS;
    }
}
