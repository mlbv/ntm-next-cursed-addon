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
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.handler.ArmorModHandler;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.items.machine.FluidContainerInfiniteItem;
import com.hbm.items.machine.FluidContainerItem;
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.WindTurbineBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.saveddata.WindTurbineSites;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class WindTurbineBlock extends MultiblockCoreBlock
        implements TickingEntityBlock, CapabilityBlock, LookOverlayProvider {
    public WindTurbineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WindTurbineBlockEntity(pos, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.WIND_TURBINE_MEDIUM)
                .powerOut()
                .fe()
                .faces(WindTurbineBlockEntity.class, (entity, side) -> side == Direction.DOWN);
    }

    @Override
    public boolean placementClear(Level level, BlockPos core, Direction facing) {
        return (!(level instanceof ServerLevel server) || !WindTurbineSites.get(server).near(core))
                && super.placementClear(level, core, facing);
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (old.getBlock() != this && level instanceof ServerLevel server)
            WindTurbineSites.get(server).add(pos);
    }

    @Override
    protected void removedAt(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
        WindTurbineSites.get(level).remove(pos);
        super.removedAt(state, level, pos, moved);
    }

    @Override
    public void hbm$blockEntityLoaded(ServerLevel level, BlockEntity entity) {
        super.hbm$blockEntityLoaded(level, entity);
        WindTurbineSites.get(level).add(entity.getBlockPos());
    }

    @Override
    public void hbm$blockEntityRemoved(ServerLevel level, BlockEntity entity) {
        ((WindTurbineBlockEntity) entity).cancelQuery();
        super.hbm$blockEntityRemoved(level, entity);
    }

    @Override
    protected InteractionResult useAtCore(
            BlockState state, Level level, BlockPos core, Player player, BlockHitResult hit) {
        return refill(level, core, player);
    }

    @Override
    protected InteractionResult useItemOnAtCore(
            ItemStack held,
            BlockState state,
            Level level,
            BlockPos core,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        return refill(level, core, player);
    }

    private static InteractionResult refill(Level level, BlockPos core, Player player) {
        WindTurbineBlockEntity turbine = (WindTurbineBlockEntity) level.getBlockEntity(core);
        ItemStack held = player.getMainHandItem();
        if (turbine.lube.getFill() == turbine.lube.getMaxFill()) return InteractionResult.PASS;
        boolean usable;
        if (held.getItem() instanceof FluidContainerInfiniteItem infinite)
            usable =
                    infinite.operates(held)
                            && (infinite.fluid() == null || turbine.lube.accepts(infinite.fluid()));
        else if (held.getItem() instanceof FluidContainerItem container
                && container.machineFillable()) {
            var fluid = container.getContent(held);
            usable = fluid.amount() > 0 && turbine.lube.accepts(fluid.type());
        } else usable = turbine.lube.containerContent(held) > 0;
        if (!usable && ArmorModHandler.hasMods(held)) {
            var mods = ArmorModHandler.mods(held);
            for (int socket = 0; socket < ArmorModHandler.MOD_SLOTS; socket++)
                if (mods.item(socket) instanceof FluidContainerItem container
                        && container.machineFillable()) {
                    var fluid = container.getContent(mods.copy(socket));
                    if (fluid.amount() > 0 && turbine.lube.accepts(fluid.type())) {
                        usable = true;
                        break;
                    }
                }
        }
        if (!usable) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        var inventory = player.getInventory();
        for (int output = 0; output < 36; output++)
            if (turbine.lube.loadTank(
                    inventory.getSelectedSlot(), output, inventory.getNonEquipmentItems())) {
                turbine.markChanged();
                inventory.setChanged();
                player.inventoryMenu.broadcastChanges();
                turbine.networkPackNTTracking();
                return InteractionResult.SUCCESS;
            }
        return InteractionResult.PASS;
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos pos, LookOverlay info) {
        info.title(getName());
        if (!(level.getBlockEntity(pos) instanceof WindTurbineBlockEntity turbine)) return;
        info.row(
                Component.literal("-- ")
                        .withStyle(ChatFormatting.YELLOW)
                        .append(
                                Component.translatable(
                                                "desc.leafia.wind.lubricant",
                                                NTMFluidProperties.getDisplayName(
                                                        turbine.lube.getTankType()),
                                                turbine.lube.getFill(),
                                                turbine.lube.getMaxFill())
                                        .withStyle(ChatFormatting.WHITE)));
        info.row(
                Component.literal("<- ")
                        .withStyle(ChatFormatting.RED)
                        .append(
                                Component.translatable(
                                                "desc.leafia.wind.power",
                                                Double.toString((double) turbine.generated))
                                        .withStyle(ChatFormatting.WHITE)));
        if (turbine.obstructed)
            info.row(
                    Component.translatable("tile.wind_turbine.obstructed"),
                    GameTime.ticks() % 20 < 10 ? 0xff0000 : 0xffff00);
    }
}
