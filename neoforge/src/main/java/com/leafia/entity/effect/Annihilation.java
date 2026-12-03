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

package com.leafia.entity.effect;

import com.hbm.platform.ServerEvents;
import com.hbm.util.ChunkUtil;
import com.hbm.util.Frame;
import com.leafia.entity.CursedEntities;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.entity.PartEntity;

public final class Annihilation {
    @Frame private static final ArrayList<Entity> PENDING = new ArrayList<>();
    private static final ArrayList<DamageSource> CAUSES = new ArrayList<>();
    private static final IntOpenHashSet PENDING_IDS = new IntOpenHashSet();

    private Annihilation() {}

    public static void register() {
        final Consumer<MinecraftServer> callback = server -> finish();
        ServerEvents.TICK_POST.add(callback);
        final Consumer<MinecraftServer> callback2 =
                server -> {
                    PENDING.clear();
                    CAUSES.clear();
                    PENDING_IDS.clear();
                };
        ServerEvents.STOPPING.add(callback2);
    }

    public static AnnihilationCubeEntity startCube(
            ServerLevel server, BlockPos center, int radius) {
        var job = new AnnihilationCubeEntity(CursedEntities.ANNIHILATION_CUBE.get(), server);
        job.setPos(center.getX() + .5, center.getY(), center.getZ() + .5);
        job.arm(radius);
        ChunkUtil.holdOwnChunk(job);
        if (!server.addFreshEntity(job)) {
            job.discard();
            throw new IllegalStateException("Annihilation admission refused at " + center);
        }
        return job;
    }

    public static Entity parent(Entity entity) {
        if (entity instanceof EnderDragonPart part) return parent(part.parentMob);
        if (entity instanceof PartEntity<?> part) return parent(part.getParent());
        return entity;
    }

    public static void kill(ServerLevel server, Entity target, DamageSource cause) {
        var entity = parent(target);
        if (entity.isRemoved() || PENDING_IDS.contains(entity.getId())) return;
        entity.ejectPassengers();
        entity.stopRiding();
        if (entity instanceof LivingEntity living) {
            if (living instanceof ServerPlayer player
                    && player.getHealth() <= 0
                    && !player.connection.hasClientLoaded()) return;
            PENDING_IDS.add(entity.getId());
            PENDING.add(entity);
            CAUSES.add(cause);
            living.setHealth(0);
            if (living instanceof ServerPlayer) living.die(cause);
        } else entity.discard();
    }

    private static void finish() {
        for (int index = 0; index < PENDING.size(); index++) {
            var entity = PENDING.get(index);
            if (entity.isRemoved() || !entity.isAlive()) continue;
            entity.ejectPassengers();
            entity.stopRiding();
            if (entity instanceof LivingEntity living) {
                living.setHealth(0);
                if (living instanceof ServerPlayer player && player.connection.hasClientLoaded())
                    living.die(CAUSES.get(index));
            }
            if (!(entity instanceof ServerPlayer) && entity.isAlive())
                entity.remove(Entity.RemovalReason.KILLED);
        }
        PENDING.clear();
        CAUSES.clear();
        PENDING_IDS.clear();
    }

    public static final class Cube implements AutoCloseable {
        private final ServerLevel server;
        private final BlockPos center;
        private final int radius;
        private final long[] chunks;
        private boolean closed, erased;

        public Cube(ServerLevel server, BlockPos center, int radius) {
            this.server = server;
            this.center = center.immutable();
            this.radius = radius;
            int x0 = (center.getX() - radius - 1) >> 4,
                    x1 = (center.getX() + radius + 1) >> 4,
                    z0 = (center.getZ() - radius - 1) >> 4,
                    z1 = (center.getZ() + radius + 1) >> 4;
            chunks = new long[(x1 - x0 + 1) * (z1 - z0 + 1)];
            int index = 0;
            for (int x = x0; x <= x1; x++)
                for (int z = z0; z <= z1; z++) {
                    long chunk = ChunkPos.pack(x, z);
                    chunks[index++] = chunk;
                    ChunkUtil.addBlastTicket(server, chunk);
                }
            ChunkUtil.flushChunkTickets(server);
        }

        public boolean ready() {
            if (closed) throw new IllegalStateException("Closed annihilation cube");
            for (long chunk : chunks)
                if (ChunkUtil.liveChunkNow(server, chunk) == null) return false;
            return true;
        }

        public void erase() {
            if (erased || !ready())
                throw new IllegalStateException("Annihilation cube is not admitted");
            erased = true;
            for (var position :
                    BlockPos.betweenClosed(
                            center.offset(-radius, -radius, -radius),
                            center.offset(radius, radius, radius)))
                server.setBlock(position, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            var bounds =
                    new AABB(
                            center.getX() - radius,
                            center.getY() - radius,
                            center.getZ() - radius,
                            center.getX() + radius + 1,
                            center.getY() + radius + 1,
                            center.getZ() + radius + 1);
            var cause = server.damageSources().genericKill();
            for (var entity : server.getEntities((Entity) null, bounds))
                if (!(entity instanceof AnnihilationCubeEntity)) kill(server, entity, cause);
        }

        @Override
        public void close() {
            if (closed) return;
            closed = true;
            for (long chunk : chunks) ChunkUtil.releaseChunkAsync(server, chunk);
        }
    }
}
