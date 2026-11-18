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

package com.leafia.blockentity.machine.turbine;

import com.hbm.particle.EffectKinds.GibletType;
import com.hbm.particle.helper.ParticleCreators;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.turbine.TurbineComponentBlock;
import com.leafia.lib.TurbineDamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TurbineFlywheelBlockEntity extends TurbineComponentBlockEntity {
    public TurbineFlywheelBlockEntity(BlockPos pos, BlockState state) {
        super(CursedBlockEntities.MODULAR_TURBINE_FLYWHEEL.get(), pos, state);
    }

    public AABB influence() {
        Vec3 center = Vec3.atCenterOf(worldPosition.above(part().shaftHeight()));
        Direction forward = direction();
        double radius = TurbineFlywheelMath.radius(part().size());
        int crossX = Math.abs(forward.getClockWise().getStepX()),
                crossZ = Math.abs(forward.getClockWise().getStepZ());
        var bounds =
                new AABB(
                        center.x - radius * crossX - Math.abs(forward.getStepX()) / 2D,
                        center.y - radius,
                        center.z - radius * crossZ - Math.abs(forward.getStepZ()) / 2D,
                        center.x + radius * crossX + Math.abs(forward.getStepX()) / 2D,
                        center.y + radius,
                        center.z + radius * crossZ + Math.abs(forward.getStepZ()) / 2D);
        return bounds;
    }

    @Override
    public void tickServer() {
        super.tickServer();
        var core = controller();
        if (core == null || core.rps() < .005D) return;
        for (var entity : level.getEntities(null, influence())) carryEntity(entity, true);
    }

    @Override
    public void tickClient() {
        super.tickClient();
        TurbineClientTickers.flywheel(this);
    }

    private boolean turbine(BlockPos position, BlockState state) {
        return state.getBlock() instanceof TurbineComponentBlock
                || TurbineComponentBlock.resolve(level, position, state) != null;
    }

    public void carryEntity(Entity entity, boolean damageEnabled) {
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator()))
            return;
        var core = controller();
        if (core == null || core.rps() < .005D) return;
        Vec3 center = Vec3.atCenterOf(worldPosition.above(part().shaftHeight()));
        double radius = TurbineFlywheelMath.radius(part().size());
        if (!TurbineFlywheelMath.intersects(
                entity.position(),
                entity.getBbHeight(),
                entity.getBbWidth(),
                center,
                direction(),
                radius)) return;
        Vec3 next =
                TurbineFlywheelMath.rotateFeet(
                        entity.position(),
                        center,
                        direction(),
                        TurbineRotorMath.visualDeltaAngle(core.rps()));
        BlockPos feet = BlockPos.containing(next),
                head = BlockPos.containing(next.add(0, entity.getEyeHeight(), 0));
        BlockState feetState = ChunkUtil.blockStateIfLoaded(level, feet),
                headState = ChunkUtil.blockStateIfLoaded(level, head);
        if (feetState == null || headState == null) return;
        boolean grind =
                !turbine(feet, feetState)
                        ? feetState.is(BlockTags.BLOCKS_MOTION)
                        : entity instanceof LivingEntity && headState.isSuffocating(level, head);
        if (!grind) entity.setPos(next);
        if (core.rps() > 8) grind = true;
        double damage = TurbineFlywheelMath.damage(core.weight(), core.rps());
        if (!grind || !damageEnabled || damage <= 0) return;
        ServerLevel server = (ServerLevel) level;
        if (entity instanceof LivingEntity living) {
            living.hurtServer(server, TurbineDamageTypes.source(server), (float) damage);
            if (!living.isAlive()) {
                ParticleCreators.giblets(server, living, GibletType.MEAT, 5);
                server.playSound(
                        null,
                        living.getX(),
                        living.getY(),
                        living.getZ(),
                        SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR,
                        SoundSource.BLOCKS,
                        2,
                        .95F + server.getRandom().nextFloat() * .2F);
                living.discard();
            }
        } else if (entity instanceof ItemEntity item && damage >= 5) {
            ItemStack product = TurbineShredding.product(item.getItem());
            if (product.isEmpty()) return;
            int amount = Math.multiplyExact(product.getCount(), item.getItem().getCount());
            while (amount > 0) {
                int count = Math.min(amount, product.getMaxStackSize());
                Containers.dropItemStack(
                        server,
                        item.getX(),
                        item.getY(),
                        item.getZ(),
                        product.copyWithCount(count));
                amount -= count;
            }
            item.discard();
        }
    }
}
