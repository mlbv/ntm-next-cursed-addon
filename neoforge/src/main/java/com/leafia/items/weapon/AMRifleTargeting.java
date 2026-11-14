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

package com.leafia.items.weapon;

import com.hbm.items.weapon.sedna.GunBaseNTItem;
import com.leafia.sound.CursedSounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class AMRifleTargeting {
    private AMRifleTargeting() {}

    public static Vec3 relative(Vec3 origin, Vec3 look, Vec3 point) {
        double yaw = Math.atan2(-look.x, -look.z),
                pitch = Math.atan2(look.y, Math.sqrt(look.x * look.x + look.z * look.z));
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        Vec3 right = new Vec3(cy, 0, -sy),
                up = new Vec3(sy * sp, cp, cy * sp),
                forward = new Vec3(-sy * cp, sp, -cy * cp);
        Vec3 delta = point.subtract(origin);
        return new Vec3(delta.dot(right), delta.dot(up), delta.dot(forward));
    }

    public static boolean within(Vec3 point, double inclination) {
        return point.z > 0
                && Math.abs(point.x / point.z) <= inclination
                && Math.abs(point.y / point.z) <= inclination;
    }

    public static boolean visible(ServerPlayer player, Entity target) {
        return AMRifleRay.clip(
                                player.level(),
                                new ClipContext(
                                        player.getEyePosition(),
                                        target.getEyePosition(),
                                        ClipContext.Block.COLLIDER,
                                        ClipContext.Fluid.NONE,
                                        player))
                        .getType()
                == HitResult.Type.MISS;
    }

    public static @Nullable Entity committed(ServerPlayer player, ItemStack stack) {
        var lock = AMRifleTicks.lock(stack);
        if (!lock.locked()) return null;
        Entity[] target = {null};
        player.level()
                .getChunkSource()
                .chunkMap
                .forEachEntityTrackedBy(
                        player,
                        candidate -> {
                            if (candidate.getId() == lock.targetId()) target[0] = candidate;
                        });
        return target[0] != null && !target[0].isRemoved() && visible(player, target[0])
                ? target[0]
                : null;
    }

    public static void tick(ServerPlayer player, ItemStack stack) {
        var state = AMRifleContent.state(stack);
        if (state.phase() == 1) return;
        var old = AMRifleTicks.lock(stack);
        int aim =
                GunBaseNTItem.getIsAiming(stack)
                        ? Math.min(4, old.aimTicks() + 1)
                        : Math.max(0, old.aimTicks() - 1);
        if (state.phase() == 2 || !AMRifleItem.hasRefractor(stack)) {
            set(stack, new AMRifleLock(-1, 0, aim));
            return;
        }
        Vec3 origin = player.getEyePosition(), look = player.getLookAngle();
        Entity previous = old.targetId() < 0 ? null : player.level().getEntity(old.targetId());
        Vec3 pivot = relative(origin, look, previous == null ? origin : previous.getEyePosition());
        double inclination = aim == 4 ? .1 : .45;
        Entity[] chosen = {null};
        boolean[] retained = {false};
        double[] distance = {Double.POSITIVE_INFINITY};
        player.level()
                .getChunkSource()
                .chunkMap
                .forEachEntityTrackedBy(
                        player,
                        candidate -> {
                            if (candidate == player || candidate.isRemoved()) return;
                            Vec3 point = relative(origin, look, candidate.getEyePosition());
                            if (!within(point, inclination) || !visible(player, candidate)) return;
                            if (candidate == previous) retained[0] = true;
                            double dx = point.x - pivot.x,
                                    dy = point.y - pivot.y,
                                    score = dx * dx + dy * dy;
                            if (score < distance[0]) {
                                distance[0] = score;
                                chosen[0] = candidate;
                            }
                        });
        Entity target = retained[0] ? previous : chosen[0];
        int timer = retained[0] ? old.ticks() : 0;
        if (target == null) {
            set(stack, new AMRifleLock(-1, 0, aim));
            return;
        }
        var next = new AMRifleLock(target.getId(), timer, aim);
        int beep = next.beep();
        if (beep >= 0)
            player.connection.send(
                    new ClientboundSoundEntityPacket(
                            BuiltInRegistries.SOUND_EVENT.wrapAsHolder(
                                    CursedSounds.LOCK_SOUNDS.get(beep).get()),
                            SoundSource.MASTER,
                            player,
                            .5F,
                            1,
                            player.level().getRandom().nextLong()));
        set(stack, new AMRifleLock(target.getId(), Math.min(33, timer + 1), aim));
    }

    private static void set(ItemStack stack, AMRifleLock state) {
        AMRifleTicks.lock(stack, state);
    }
}
