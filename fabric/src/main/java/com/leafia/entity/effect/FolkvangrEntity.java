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

import com.hbm.entity.logic.ExplosionChunkloadingEntity;
import com.leafia.blockentity.machine.dfc.DfcCoreEffects;
import com.leafia.lib.DfcDamageTypes;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class FolkvangrEntity extends ExplosionChunkloadingEntity {
    private @Nullable UUID cloudId;
    private @Nullable Entity cloud;
    public int row, column, postEffect = -1;
    public double vacuumStart, vacuumEnd, vacuumForce;
    private boolean played;

    public FolkvangrEntity(EntityType<? extends FolkvangrEntity> type, Level level) {
        super(type, level);
    }

    public void bind(Entity entity) {
        if (cloudId != null && !cloudId.equals(entity.getUUID()))
            throw new IllegalStateException("Folkvangr binding changed its source cloud");
        if (!(entity instanceof FolkvangrCloud bound))
            throw new IllegalArgumentException("Folkvangr requires its physical cloud");
        if (bound.dfc$bound() != null && bound.dfc$bound() != this)
            throw new IllegalStateException("Folkvangr cloud already owned");
        cloud = entity;
        cloudId = entity.getUUID();
        bound.dfc$bind(this);
    }

    public void restoreCloud(Entity entity) {
        if (cloudId == null || !cloudId.equals(entity.getUUID()))
            throw new IllegalStateException(
                    "Saved Folkvangr owner does not name this source cloud");
        bind(entity);
    }

    public boolean bound() {
        return cloud != null;
    }

    public static int sideLength(int row) {
        return row + Math.max(0, row - 1) + 1;
    }

    public static int rowTotal(int row) {
        return row == 0 ? 1 : sideLength(row) * 4;
    }

    public static double preferredSpeed(int row) {
        return Math.min(16D / (rowTotal(row) / 2F), 1);
    }

    public static double vacuumFalloff(double distance, double start, double end) {
        double t = Math.clamp((distance - start) / (end - start), 0, 1);
        return t == 1 ? 0 : Math.pow(2, -10 * t);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) return;
        if (postEffect >= 0) {
            if (--postEffect <= 0) {
                discard();
                return;
            }
            for (Entity entity :
                    server.getEntities(this, new AABB(position(), position()).inflate(vacuumEnd))) {
                double distance = entity.position().distanceTo(position());
                if (distance > vacuumEnd) continue;
                Vec3 pull =
                        position()
                                .subtract(entity.position())
                                .normalize()
                                .scale(
                                        vacuumForce
                                                * 1.75
                                                * vacuumFalloff(distance, vacuumStart, vacuumEnd));
                entity.setDeltaMovement(entity.getDeltaMovement().add(pull));
                entity.syncVelocity = true;
                if (distance <= vacuumStart && !(entity instanceof Ocelot))
                    entity.hurtServer(
                            server, server.damageSources().source(DfcDamageTypes.FLEIJA), 3);
            }
            return;
        }
        if (cloud == null) {
            if (cloudId != null) {
                Entity loaded = server.getEntity(cloudId);
                if (loaded instanceof FolkvangrCloud) bind(loaded);
            } else
                for (Entity candidate :
                        server.getEntities(
                                this,
                                new AABB(position(), position()).inflate(1.5),
                                e -> e instanceof FolkvangrCloud)) {
                    if (candidate.position().distanceTo(position()) <= 1.5
                            && candidate.tickCount < 5
                            && ((FolkvangrCloud) candidate).dfc$bound() == null) {
                        bind(candidate);
                        break;
                    }
                }
            if (cloud == null) {
                if (tickCount > 10)
                    throw new IllegalStateException("Folkvangr did not receive its source cloud");
                return;
            }
        }
        FolkvangrCloud shape = (FolkvangrCloud) cloud;
        int radius = shape.dfc$radius();
        if (!played) {
            DfcCoreEffects.folkvangr(server, position(), radius, shape.dfc$antischrab());
            played = true;
        }
        double scale = shape.dfc$scale(), chunks = scale / 16D;
        int targetRow = (int) Math.floor(chunks),
                targetColumn = (int) Math.floor((chunks - targetRow) * rowTotal(targetRow));
        if (cloud.isRemoved() || scale > radius) {
            targetRow = (int) Math.ceil(radius / 16D);
            targetColumn = rowTotal(targetRow);
            postEffect = (int) (Math.min(Math.pow(radius / 50D + 1, 1.25) - 1, 400) * 20);
            vacuumStart = radius;
            vacuumEnd = radius * 3D;
            vacuumForce = Math.pow(radius / 4D, .75) / 30;
            DfcCoreEffects.vacuum(
                    server, position(), postEffect, vacuumStart, vacuumEnd, vacuumForce);
        }
        for (Entity entity :
                server.getEntities(this, new AABB(position(), position()).inflate(scale))) {
            if (entity instanceof Ocelot || entity.position().distanceTo(position()) > scale)
                continue;
            entity.hurtServer(
                    server, server.damageSources().source(DfcDamageTypes.BACK), Integer.MAX_VALUE);
        }
        int chunkX = getBlockX() >> 4, chunkZ = getBlockZ() >> 4;
        while (row < targetRow || row == targetRow && column < targetColumn) {
            int length = sideLength(row),
                    side = column / length,
                    offset = column - side * length,
                    start = -Math.max(0, row - 1);
            int x, z;
            switch (side) {
                case 0 -> {
                    x = start + offset;
                    z = row;
                }
                case 1 -> {
                    x = row;
                    z = -start - offset;
                }
                case 2 -> {
                    x = -start - offset;
                    z = -row;
                }
                case 3 -> {
                    x = -row;
                    z = start + offset;
                }
                default -> throw new IllegalStateException("Invalid Folkvangr ring cursor");
            }
            FolkvangrCarver.carve(server, blockPosition(), radius, chunkX + x, chunkZ + z);
            if (++column >= rowTotal(row)) {
                row++;
                column = 0;
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        cloudId = input.read("cloud", UUIDUtil.CODEC).orElse(null);
        row = input.getIntOr("row", 0);
        column = input.getIntOr("column", 0);
        postEffect = input.getIntOr("post", -1);
        vacuumStart = input.getDoubleOr("vacuum_start", 0);
        vacuumEnd = input.getDoubleOr("vacuum_end", 0);
        vacuumForce = input.getDoubleOr("vacuum_force", 0);
        played = input.getBooleanOr("played", false);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (cloudId != null) output.store("cloud", UUIDUtil.CODEC, cloudId);
        output.putInt("row", row);
        output.putInt("column", column);
        output.putInt("post", postEffect);
        output.putDouble("vacuum_start", vacuumStart);
        output.putDouble("vacuum_end", vacuumEnd);
        output.putDouble("vacuum_force", vacuumForce);
        output.putBoolean("played", played);
    }
}
