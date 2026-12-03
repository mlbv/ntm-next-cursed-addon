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

import com.hbm.util.ChunkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

public final class RainbowEntity extends Entity {
    private static final EntityDataAccessor<Byte> COLOR =
            SynchedEntityData.defineId(RainbowEntity.class, EntityDataSerializers.BYTE);
    private @Nullable BlockPos hitBlock;

    public RainbowEntity(EntityType<? extends RainbowEntity> type, Level level) {
        super(type, level);
    }

    public void initialize() {
        double x =
                random.nextGaussian()
                        * (random.nextBoolean() ? -1 : 1)
                        * .054499999832361937D
                        * 1.5;
        double y =
                random.nextGaussian()
                        * (random.nextBoolean() ? -1 : 1)
                        * .054499999832361937D
                        * 1.5;
        double z =
                (1 + random.nextGaussian() * (random.nextBoolean() ? -1 : 1) * .054499999832361937D)
                        * 1.5;
        setYRot((float) (Math.atan2(x, z) * 180 / Math.PI));
        setXRot((float) (Math.atan2(y, Math.sqrt(x * x + z * z)) * 180 / Math.PI));
        yRotO = getYRot();
        xRotO = getXRot();
        randomizeColor();
        var rng = level().getRandom();
        x = rng.nextDouble();
        y = rng.nextDouble();
        z = rng.nextDouble();
        if (rng.nextInt(2) == 0) x = -x;
        if (rng.nextInt(2) == 0) y = -y;
        if (rng.nextInt(2) == 0) z = -z;
        setDeltaMovement(x, y, z);
    }

    public int colorFlags() {
        return entityData.get(COLOR);
    }

    private void randomizeColor() {
        entityData.set(
                COLOR,
                (byte) (random.nextInt(2) | random.nextInt(2) << 1 | random.nextInt(2) << 2));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COLOR, (byte) 0);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 320 * 320;
    }

    @Override
    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount > 100) {
            discard();
            return;
        }
        if (yRotO == 0 && xRotO == 0) {
            setYRot(
                    (float)
                            (Math.atan2(getDeltaMovement().x, getDeltaMovement().z)
                                    * 180
                                    / Math.PI));
            yRotO = getYRot();
        }
        if (level() instanceof ServerLevel server) {
            if (hitBlock != null) {
                var state = ChunkUtil.blockStateIfLoaded(server, hitBlock);
                if (state != null && !state.isAir()) tunnel(server);
            }
            var start = position();
            var end = start.add(getDeltaMovement());
            var block =
                    level().clip(
                                    new ClipContext(
                                            start,
                                            end,
                                            ClipContext.Block.COLLIDER,
                                            ClipContext.Fluid.NONE,
                                            this));
            if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
            Entity target = null;
            double nearest = Double.POSITIVE_INFINITY;
            for (var candidate :
                    server.getEntities(
                            this,
                            getBoundingBox().expandTowards(getDeltaMovement()).inflate(1),
                            Entity::isPickable)) {
                var intercept = candidate.getBoundingBox().inflate(.3F).clip(start, end);
                if (intercept.isPresent()) {
                    double distance = start.distanceToSqr(intercept.get());
                    if (distance < nearest) {
                        nearest = distance;
                        target = candidate;
                    }
                }
            }
            if (target != null) {
                if (!(target instanceof Player player && player.getAbilities().invulnerable)) {
                    var damage = damageSources().generic();
                    if (isOnFire() && !(target instanceof Enderman)) target.igniteForSeconds(5F);
                    if (target.hurtServer(
                                    server,
                                    damage,
                                    Mth.ceil((float) getDeltaMovement().length() * 2D))
                            && target instanceof LivingEntity
                            && !(target instanceof Enderman)) {
                        target.hurtServer(server, damage, 100000);
                        tunnel(server);
                    }
                }
            } else if (block.getType() != HitResult.Type.MISS)
                hitBlock = block.getBlockPos().immutable();
        }
        var motion = getDeltaMovement();
        if (isInWater())
            for (int i = 0; i < 4; i++) {
                var at = position().subtract(motion.scale(.25));
                level().addParticle(
                                ParticleTypes.BUBBLE,
                                at.x,
                                at.y,
                                at.z,
                                motion.x,
                                motion.y,
                                motion.z);
            }
        setPos(position().add(motion));
        setYRot((float) (Math.atan2(motion.x, motion.z) * 180 / Math.PI));
        if (isInWaterOrRain()) clearFire();
        applyEffectsFromBlocks(position(), position());
    }

    private void tunnel(ServerLevel level) {
        int x = (int) getX(), y = (int) getY(), z = (int) getZ();
        var pos = new BlockPos.MutableBlockPos();
        for (int dy = -5; dy < 5; dy++) {
            int yy = y + dy, squareY = dy * dy;
            if (yy < level.getMinY() || yy > level.getMaxY() || squareY >= 12) continue;
            int radiusX = (int) Math.sqrt(12 - squareY);
            for (int dx = -radiusX; dx <= radiusX; dx++) {
                int squareXY = squareY + dx * dx;
                if (squareXY >= 12) continue;
                int radiusZ = (int) Math.sqrt(12 - squareXY);
                for (int dz = -radiusZ; dz <= radiusZ; dz++) {
                    pos.set(x + dx, yy, z + dz);
                    var state = ChunkUtil.blockStateIfLoaded(level, pos);
                    if (state != null
                            && !(state.getBlock().getExplosionResistance() > 2000000
                                    && yy <= level.getMinY()))
                        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        hitBlock = input.read("hit", BlockPos.CODEC).orElse(null);
        randomizeColor();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        if (hitBlock != null) output.store("hit", BlockPos.CODEC, hitBlock);
    }
}
