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

package com.leafia.entity.mob;

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.items.ModItems;
import com.hbm.util.ContaminationUtil;
import com.leafia.entity.CursedEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;

public final class GlowingOne extends Zombie {
    public GlowingOne(EntityType<? extends GlowingOne> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 250)
                .add(Attributes.ATTACK_DAMAGE, 10)
                .add(Attributes.KNOCKBACK_RESISTANCE, 2)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.ARMOR_TOUGHNESS, 5);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected int getBaseExperienceReward(ServerLevel level) {
        return 200;
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    public void aiStep() {
        if (!level().isClientSide()) {
            radiate((ServerLevel) level());
            for (var zombie :
                    level().getEntitiesOfClass(
                                    Zombie.class,
                                    new AABB(getX(), getY(), getZ(), getX(), getY(), getZ())
                                            .inflate(16))) {
                double dx = zombie.getX() - getX(),
                        dy = zombie.getY() + zombie.getEyeHeight() - getY(),
                        dz = zombie.getZ() - getZ();
                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (distance < 16) zombie.heal((float) (.02 * (16 - distance)));
            }
        }
        super.aiStep();
    }

    private void radiate(ServerLevel level) {
        var sample = new BlockPos.MutableBlockPos();
        for (var target :
                level.getEntitiesOfClass(
                        LivingEntity.class,
                        new AABB(getX(), getY(), getZ(), getX(), getY(), getZ()).inflate(16))) {
            if (target instanceof Ocelot || target instanceof Cat) continue;
            if (target instanceof Player player
                    && (player.isCreative()
                            || player.isSpectator()
                            || player.getItemBySlot(EquipmentSlot.HEAD)
                                            .is(ModItems.EUPHEMIUM_HELMET.get())
                                    && player.getItemBySlot(EquipmentSlot.CHEST)
                                            .is(ModItems.EUPHEMIUM_PLATE.get())
                                    && player.getItemBySlot(EquipmentSlot.LEGS)
                                            .is(ModItems.EUPHEMIUM_LEGS.get())
                                    && player.getItemBySlot(EquipmentSlot.FEET)
                                            .is(ModItems.EUPHEMIUM_BOOTS.get()))) continue;
            double dx = target.getX() - getX(),
                    dy = target.getY() + target.getEyeHeight() - getY(),
                    dz = target.getZ() - getZ(),
                    distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance > 16) continue;
            double nx = 0, ny = 0, nz = 0;
            if (distance >= 1e-4) {
                nx = dx / distance;
                ny = dy / distance;
                nz = dz / distance;
            }
            float resistance = 0;
            boolean readable = true;
            LevelChunk chunk = null;
            for (int step = 1; step < distance; step++) {
                sample.set(
                        Mth.floor(getX() + nx * step),
                        Mth.floor(getY() + ny * step),
                        Mth.floor(getZ() + nz * step));
                chunk =
                        chunk == null
                                ? MultiblockCoreBlock.readableChunk(
                                        level, sample.getX(), sample.getZ())
                                : MultiblockCoreBlock.readableChunk(
                                        level, sample.getX(), sample.getZ(), chunk);
                if (chunk == null) {
                    readable = false;
                    break;
                }
                resistance += chunk.getBlockState(sample).getBlock().getExplosionResistance();
            }
            if (!readable) continue;
            resistance = Math.max(resistance, 1);
            double damageDistance = Math.max(distance, 16 * .05D);
            float dose = 50F / (float) (damageDistance * damageDistance * Math.sqrt(resistance));
            ContaminationUtil.contaminate(
                    target,
                    ContaminationUtil.HazardType.RADIATION,
                    ContaminationUtil.ContaminationType.CREATIVE,
                    dose);
        }
    }

    public static void convert(ServerLevel level, Zombie original) {
        if (original instanceof GlowingOne || !original.isAlive()) return;
        if (!EventHooks.canLivingConvert(
                original, CursedEntities.ENTITY_GLOWING_ONE.get(), _ -> {}))
            return;
        original.convertTo(
                CursedEntities.ENTITY_GLOWING_ONE.get(),
                ConversionParams.single(original, false, false),
                replacement -> {
                    EventHooks.onLivingConvert(original, replacement);
                });
    }

    public static void convertInRadius(
            ServerLevel level, double x, double y, double z, double radius) {
        for (var zombie :
                level.getEntitiesOfClass(
                        Zombie.class, new AABB(x, y, z, x, y, z).inflate(radius))) {
            double dx = zombie.getX() - x,
                    dy = zombie.getY() + zombie.getEyeHeight() - y,
                    dz = zombie.getZ() - z;
            if (Math.sqrt(dx * dx + dy * dy + dz * dz) < radius) convert(level, zombie);
        }
    }
}
