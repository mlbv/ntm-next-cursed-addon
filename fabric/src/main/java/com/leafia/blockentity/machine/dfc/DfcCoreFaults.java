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

package com.leafia.blockentity.machine.dfc;

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.blocks.ModBlocks;
import com.hbm.entity.ModEntities;
import com.hbm.entity.effect.CloudFleijaRainbowEntity;
import com.hbm.entity.logic.BalefireEntity;
import com.hbm.entity.logic.NukeExplosionMK3Entity;
import com.hbm.entity.logic.NukeExplosionMK5Entity;
import com.hbm.handler.ArmorUtil;
import com.hbm.items.ModItems;
import com.hbm.util.ChunkUtil;
import com.leafia.data.CursedExplosionData;
import com.leafia.entity.CursedEntities;
import com.leafia.entity.effect.DfcFaultBlast;
import com.leafia.entity.effect.FolkvangrEntity;
import com.leafia.items.CursedItems;
import com.leafia.items.machine.DfcCrucifixItem;
import com.leafia.lib.DfcDamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class DfcCoreFaults {
    private DfcCoreFaults() {}

    public static boolean isJammer(ServerLevel level, BlockPos position) {
        var state = ChunkUtil.blockStateIfLoaded(level, position);
        return state != null && state.is(ModBlocks.FIELD_DISTURBER.get());
    }

    public static @Nullable BlockPos findJammer(ServerLevel level, BlockPos position) {
        var iterator = NukeExplosionMK3Entity.at.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            if (entry.getValue() < level.getGameTime()) {
                iterator.remove();
                continue;
            }
            var field = entry.getKey();
            if (field.dim() != level.dimension()) continue;
            var at = new BlockPos(field.x(), field.y(), field.z());
            if (position.distSqr(at) < 90000) return at;
        }
        return null;
    }

    public static void folkvangr(ServerLevel level, BlockPos position, int radius) {
        if (!CursedExplosionData.allowsDestruction(level)) return;
        var cloud =
                CloudFleijaRainbowEntity.statFac(
                        level, radius, position.getX(), position.getY(), position.getZ());
        var blast = new FolkvangrEntity(CursedEntities.ENTITY_NUKE_FOLKVANGR.get(), level);
        blast.setPos(position.getX(), position.getY(), position.getZ());
        blast.bind(cloud);
        level.addFreshEntity(cloud);
        level.addFreshEntity(blast);
    }

    public static void preCollapseBlast(
            ServerLevel level,
            BlockPos position,
            float size,
            int resolution,
            int iterations,
            boolean fall) {
        DfcFaultBlast.explode(level, position, size, resolution, iterations, fall ? -1 : 28, fall);
    }

    public static void detonatePulsers(ServerLevel level, BlockPos position, int count) {
        if (count <= 1) {
            DfcCoreEffects.machineExplosion(level, position, 30);
            preCollapseBlast(level, position, 150, 24, -1, true);
            return;
        }
        int radius = Math.multiplyExact(130, count - 1);
        if (count <= 4) {
            DfcCoreEffects.nuke(level, position, radius, count);
            level.addFreshEntity(
                    NukeExplosionMK5Entity.statFac(
                            level,
                            radius,
                            position.getX() + .5,
                            position.getY() + .5,
                            position.getZ() + .5));
        } else if (count <= 7) {
            radius += 30 * (count - 8);
            DfcCoreEffects.nuke(level, position, radius, count);
            var blast = new BalefireEntity(ModEntities.BALEFIRE.get(), level);
            blast.setPos(position.getX() + .5, position.getY() + .5, position.getZ() + .5);
            blast.destructionRange = radius;
            level.addFreshEntity(blast);
        } else {
            radius += 130 * (count - 8);
            DfcCoreEffects.detonation(level, position);
            folkvangr(level, position, radius);
        }
    }

    public static void vaporize(ServerLevel level, DfcChamberBlockEntity core) {
        DfcCore producer = ((com.leafia.blockentity.machine.dfc.DfcCore) (core));
        Vec3 center = Vec3.atCenterOf(core.getBlockPos());
        double scale = (int) Math.log(producer.dfc$temperature() / 50 + 1) * 1.25 / 4 + .5;
        int range = (int) (scale * 4);
        for (Entity entity :
                level.getEntities((Entity) null, new AABB(center, center).inflate(range))) {
            if (entity instanceof FallingBlockEntity) continue;
            boolean protectedPlayer =
                    entity instanceof Player player
                            && (ArmorUtil.checkForHazmat(player) || hev(player));
            if (!protectedPlayer) {
                Vec3 eye = new Vec3(entity.getX(), entity.getEyeY(), entity.getZ());
                var sight =
                        DfcAiming.segment(
                                level, center.add(0, 6, 0), eye, null, ClipContext.Fluid.NONE);
                if (sight.getType() == HitResult.Type.MISS) {
                    if (!(entity instanceof Player player) || !player.isCreative())
                        entity.hurtServer(
                                level,
                                level.damageSources().source(DfcDamageTypes.DFC),
                                (int) (producer.dfc$temperature() / 100));
                    entity.igniteForSeconds(3);
                    if (producer.dfc$collapsing() > 0
                            && entity instanceof ItemEntity item
                            && item.getItem().getItem() instanceof DfcCrucifixItem) {
                        boolean survival = item.getItem().is(CursedItems.FIX_SURVIVAL.get());
                        ((Entity) item).setPermanentlyInvulnerable(false);
                        item.discard();
                        level.explode(
                                null,
                                center.x,
                                center.y,
                                center.z,
                                20,
                                Level.ExplosionInteraction.BLOCK);
                        boolean failed =
                                producer.dfc$finalPhase()
                                        || producer.dfc$wasBoosted()
                                        || survival
                                                && level.getRandom().nextInt(100)
                                                        < 80 - producer.dfc$lastStabilizers() * 10;
                        DfcCoreEffects.crucifix(level, core.getBlockPos(), failed);
                        if (!failed) producer.dfc$recover();
                    }
                }
            }
        }
        if (producer.dfc$collapsing() > 0)
            for (Entity entity :
                    level.getEntities((Entity) null, new AABB(center, center).inflate(.1))) {
                entity.hurtServer(
                        level,
                        level.damageSources().source(DfcDamageTypes.MELTDOWN),
                        (int) (producer.dfc$temperature() / 10));
                if (!(entity instanceof LivingEntity)) entity.discard();
            }
    }

    private static boolean hev(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.HEV_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.HEV_PLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.HEV_LEGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.HEV_BOOTS.get());
    }

    public static void pull(ServerLevel level, DfcChamberBlockEntity core) {
        DfcCore producer = ((com.leafia.blockentity.machine.dfc.DfcCore) (core));
        Vec3 center = Vec3.atCenterOf(core.getBlockPos());
        for (Entity entity :
                level.getEntities(
                        (Entity) null,
                        new AABB(center, center).inflate(150),
                        e -> !e.isSpectator() && !(e instanceof FallingBlockEntity))) {
            double distance = entity.position().distanceTo(center);
            if (distance > 150) continue;
            double force =
                    Math.pow(Math.clamp(1 - distance / 150, 0, 1), 1.5)
                            * .1
                            * Math.sqrt(Math.max(0, producer.dfc$collapsing() / .666 - 1) * 2);
            if (force > 0) {
                entity.setDeltaMovement(
                        entity.getDeltaMovement()
                                .add(center.subtract(entity.position()).normalize().scale(force)));
                entity.syncVelocity = true;
            }
        }
    }
}
