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

package com.leafia.items.machine;

import com.hbm.util.TooltipStyle;
import com.leafia.blockentity.machine.elevator.ElevatorCabinData;
import com.leafia.blockentity.machine.elevator.ElevatorLinks;
import com.leafia.blocks.machine.elevator.ElevatorPulleyBlock;
import com.leafia.blocks.machine.elevator.ElevatorShaftBlock;
import com.leafia.entity.CursedEntities;
import com.leafia.entity.logic.ElevatorCabinEntity;
import com.leafia.entity.logic.ElevatorWeightEntity;
import com.leafia.items.CursedDataComponents;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class ElevatorSpawnItem extends Item {
    private final boolean weight;

    public ElevatorSpawnItem(boolean weight, Properties properties) {
        super(properties);
        this.weight = weight;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return weight;
    }

    private static void error(Player player, String kind) {
        player.sendSystemMessage(
                Component.translatable("item.leafia.ev_spawn.error." + kind)
                        .withStyle(ChatFormatting.RED));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (weight) return InteractionResult.PASS;
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot()).scale(1.5);
        BlockPos position =
                BlockPos.containing(
                        player.position().add(forward).add(0, .5 + player.getLookAngle().y, 0));
        var pulley = ElevatorLinks.above(level, position);
        if (pulley == null) {
            error(player, "pulley");
            return InteractionResult.FAIL;
        }
        var facing = player.getDirection();
        if (facing != pulley.getBlockState().getValue(ElevatorPulleyBlock.FACING)) {
            error(player, "direction");
            return InteractionResult.FAIL;
        }
        var stack = player.getItemInHand(hand);
        var cabin = new ElevatorCabinEntity(CursedEntities.ENTITY_ELEVATOR.get(), level);
        cabin.setPos(position.getX() + .5, position.getY() + .1, position.getZ() + .5);
        cabin.setYRot(facing.toYRot() + 180);
        cabin.configuration(
                stack.getOrDefault(CursedDataComponents.CABIN.get(), ElevatorCabinData.EMPTY));
        if (!cabin.attach(pulley)) return InteractionResult.FAIL;
        if (!server.addFreshEntity(cabin)) {
            pulley.releaseCabin(cabin.getUUID());
            cabin.discard();
            return InteractionResult.FAIL;
        }
        if (!player.hasInfiniteMaterials()) stack.shrink(1);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!weight) return InteractionResult.PASS;
        var level = context.getLevel();
        var player = context.getPlayer();
        var position = context.getClickedPos();
        var state = level.getBlockState(position);
        if (!(state.getBlock() instanceof ElevatorShaftBlock)) {
            if (!level.isClientSide()) error(player, "pulley");
            return InteractionResult.FAIL;
        }
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        var facing = state.getValue(ElevatorShaftBlock.FACING);
        var pulley = ElevatorLinks.above(level, position.relative(facing));
        if (pulley == null) {
            error(player, "pulley");
            return InteractionResult.FAIL;
        }
        var entity = new ElevatorWeightEntity(CursedEntities.ENTITY_COUNTERWEIGHT.get(), level);
        entity.setPos(
                position.getX() + .5 - facing.getStepX() * .4,
                position.getY(),
                position.getZ() + .5 - facing.getStepZ() * .4);
        entity.setYRot(facing.toYRot() - 90);
        if (!entity.attach(pulley)) return InteractionResult.FAIL;
        if (!server.addFreshEntity(entity)) {
            pulley.releaseWeight(entity.getUUID());
            entity.discard();
            return InteractionResult.FAIL;
        }
        if (!player.hasInfiniteMaterials()) context.getItemInHand().shrink(1);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        lines.accept(
                Component.translatable("trait.leafia.machine.beta")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
        if (!weight)
            for (var line :
                    TooltipStyle.lines(Component.translatable(getDescriptionId() + ".desc")))
                lines.accept(line);
    }
}
