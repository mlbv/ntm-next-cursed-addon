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

package com.leafia.items.tool;

import com.hbm.NuclearTech;
import com.hbm.capability.NtmContracts;
import com.hbm.config.HbmConfig;
import com.hbm.config.RuntimeConfig;
import com.hbm.handler.threading.TargetPoint;
import com.hbm.interfaces.TriggerResult;
import com.hbm.items.ModItems;
import com.hbm.packet.PacketWire;
import com.hbm.sound.ModSounds;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.packet.LaserGlowPayload;
import com.leafia.packet.LaserPointRequest;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class CursedLaserDetonator {
    public record Trace(Vec3 origin, BlockHitResult hit, int range) {}

    private CursedLaserDetonator() {}

    public static void register() {
        LaserGlowPayload.register();
        LaserPointRequest.register();
    }

    public static int range(Player player) {
        return player.isShiftKeyDown()
                        && player.getMainHandItem().isEmpty() != player.getOffhandItem().isEmpty()
                ? 512
                : 128;
    }

    public static boolean owns(Player player) {
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++)
            if (player.getInventory().getItem(slot).is(ModItems.LASER_DETONATOR.get())) return true;
        return player.getOffhandItem().is(ModItems.LASER_DETONATOR.get());
    }

    public static Vec3 origin(Player player, InteractionHand hand) {
        int range = range(player);
        boolean right = player.getMainArm() == HumanoidArm.RIGHT;
        if (hand == InteractionHand.OFF_HAND) right = !right;
        Vec3 forward = player.getViewVector(1),
                side = Vec3.directionFromRotation(0, player.getYHeadRot()).cross(new Vec3(0, 1, 0)),
                up = forward.cross(side.scale(-1));
        return player.getEyePosition()
                .add(forward.scale(.5))
                .add(side.scale(range < 200 ? (right ? .1 : -.1) : 0))
                .add(up.scale(-.16));
    }

    public static @Nullable Trace trace(Level level, Player player, InteractionHand hand) {
        int range = range(player);
        Vec3 from = origin(player, hand),
                to = player.getEyePosition().add(player.getViewVector(1).scale(range));
        var hit =
                DfcAiming.segment(
                        level, from, to, null, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE);
        if (ChunkUtil.chunkIfLoaded(level, hit.getBlockPos()) == null) return null;
        if (hit.getType() == HitResult.Type.MISS) {
            hit = CursedItemAiming.lastAir(from, to);
            if (ChunkUtil.chunkIfLoaded(level, hit.getBlockPos()) == null) return null;
        }
        return new Trace(from, hit, range);
    }

    public static TriggerResult fire(
            ServerLevel level, Player player, InteractionHand hand, boolean detonate) {
        Trace trace = trace(level, player, hand);
        TriggerResult result = TriggerResult.NO_DEVICE;
        boolean found = false;
        if (trace != null) {
            BlockPos hit = trace.hit().getBlockPos();
            PacketWire.sendToAllTracking(
                    new LaserGlowPayload(
                            level.dimension().identifier(),
                            trace.origin(),
                            Vec3.atCenterOf(hit).subtract(trace.origin())),
                    new TargetPoint(level, hit.getX(), hit.getY(), hit.getZ(), trace.range() * 2));
            if (detonate) {
                if (ChunkUtil.chunkIfLoaded(level, hit) != null) {
                    var bomb = NtmContracts.BOMB.target(level, hit);
                    if (bomb != null) {
                        found = true;
                        BlockPos at = bomb.pos();
                        result = bomb.handler().trigger(level, at, player);
                        if (((RuntimeConfig) HbmConfig.RUNTIME).extendedLogging())
                            NuclearTech.LOGGER.info(
                                    "[DET] Tried to detonate block at {} / {} / {} by {}!",
                                    at.getX(),
                                    at.getY(),
                                    at.getZ(),
                                    player.getDisplayName().getString());
                    }
                }
            }
        }
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                ModSounds.TECH_BLEEP.get(),
                SoundSource.AMBIENT,
                1,
                1);
        if (detonate) {
            Component message =
                    found
                            ? Component.literal("[").append(result.message()).append("]")
                            : Component.translatable(
                                    trace == null
                                            ? "chat.leafia.laser.out_of_range"
                                            : "chat.leafia.laser.no_target");
            player.sendSystemMessage(
                    message.copy()
                            .withStyle(
                                    result.success()
                                            ? ChatFormatting.DARK_GREEN
                                            : ChatFormatting.RED));
        }
        return result;
    }
}
