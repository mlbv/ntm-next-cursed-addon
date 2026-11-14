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

package com.leafia.explosion;

import com.hbm.explosion.vanillant.ComposableExplosion;
import com.hbm.explosion.vanillant.standard.ExplosionEntityProcessor;
import com.hbm.util.ChunkUtil;
import com.leafia.data.CursedExplosionData;
import java.util.HashSet;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class PWRPressureExplosion extends ComposableExplosion {

    private static final BiConsumer<ItemStack, BlockPos> NO_DROPS = (stack, pos) -> {};

    private final ServerLevel level;

    private final RandomSource fireRandom = RandomSource.create();

    private final BlockGetter loaded;

    private PWRPressureExplosion(ServerLevel level, Vec3 center, float strength) {

        super(level, center.x, center.y, center.z, strength);
        this.level = level;

        if (!Float.isFinite(strength) || strength < 0)
            throw new IllegalArgumentException("Invalid PWR pressure strength " + strength);

        loaded =
                new BlockGetter() {

                    @Override
                    public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
                        return ChunkUtil.blockEntityIfLoaded(level, pos);
                    }

                    @Override
                    public BlockState getBlockState(BlockPos pos) {

                        if (level.isOutsideBuildHeight(pos)) return Blocks.AIR.defaultBlockState();

                        var state = ChunkUtil.blockStateIfLoaded(level, pos);

                        return state == null ? Blocks.BEDROCK.defaultBlockState() : state;
                    }

                    @Override
                    public FluidState getFluidState(BlockPos pos) {
                        return getBlockState(pos).getFluidState();
                    }

                    @Override
                    public int getHeight() {
                        return level.getHeight();
                    }

                    @Override
                    public int getMinY() {
                        return level.getMinY();
                    }
                };
    }

    public static PWRPressureExplosion create(ServerLevel level, Vec3 center, float strength) {
        return new PWRPressureExplosion(level, center, strength);
    }

    @Override
    public int explode() {

        if (!CursedExplosionData.allowsDestruction(level)) return 0;

        adopt(allocate());

        hurtEntities();

        var random = level.getRandom();

        level.playSound(
                null,
                getX(),
                getY(),
                getZ(),
                SoundEvents.GENERIC_EXPLODE,
                SoundSource.BLOCKS,
                4,
                (1 + (random.nextFloat() - random.nextFloat()) * .2F) * .7F);

        var particles = new PWRPressureParticles(level, center(), radius());

        for (BlockPos pos : cells) {

            var state = ChunkUtil.blockStateIfLoaded(level, pos);
            if (state == null) continue;

            particles.cell(pos, radius());

            if (!state.isAir()) state.onExplosionHit(level, pos, this, NO_DROPS);
        }

        particles.flush();

        for (BlockPos pos : cells) {

            var state = ChunkUtil.blockStateIfLoaded(level, pos);

            var below = ChunkUtil.blockStateIfLoaded(level, pos.below());

            boolean place = fireRandom.nextInt(3) == 0;

            if (state != null && below != null && state.isAir() && below.isSolidRender() && place)
                level.setBlock(pos, BaseFireBlock.getState(level, pos), 3);
        }

        return snapshot.size();
    }

    private HashSet<BlockPos> allocate() {

        var affected = new HashSet<BlockPos>();
        var random = level.getRandom();

        for (int i = 0; i < 32; i++)
            for (int j = 0; j < 32; j++)
                for (int k = 0; k < 32; k++) {

                    if (i != 0 && i != 31 && j != 0 && j != 31 && k != 0 && k != 31) continue;

                    double dx = (float) i / (32F - 1) * 2F - 1,
                            dy = (float) j / (32F - 1) * 2F - 1,
                            dz = (float) k / (32F - 1) * 2F - 1;

                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    dx /= distance;
                    dy /= distance;
                    dz /= distance;

                    float power = radius() * (.7F + random.nextFloat() * .6F);
                    double x = getX(), y = getY(), z = getZ();

                    for (float step = .3F; power > 0; power -= step * .75F) {

                        BlockPos pos = BlockPos.containing(x, y, z);
                        var state = ChunkUtil.blockStateIfLoaded(level, pos);

                        if (state == null) break;

                        if (!state.isAir()) power -= (resistance(level, pos, state) + .3F) * step;

                        if (!state.isAir()
                                && power > 0
                                && shouldExplodeBlock(level, pos, state, power)) affected.add(pos);

                        x += dx * (double) step;
                        y += dy * (double) step;
                        z += dz * (double) step;
                    }
                }

        return affected;
    }

    private void hurtEntities() {

        float range = radius() * 2;
        if (range == 0) return;

        var box =
                new AABB(
                        Mth.floor(getX() - range - 1),
                        Mth.floor(getY() - range - 1),
                        Mth.floor(getZ() - range - 1),
                        Mth.floor(getX() + range + 1),
                        Mth.floor(getY() + range + 1),
                        Mth.floor(getZ() + range + 1));

        Vec3 center = center();

        for (Entity entity : level.getEntities(null, box)) {

            if (entity.ignoreExplosion(this)) continue;

            double scaled =
                    (double) (float) Math.sqrt(entity.distanceToSqr(getX(), getY(), getZ()))
                            / range;
            if (!(scaled <= 1)) continue;

            double dx = entity.getX() - getX(),
                    dy = entity.getY() + entity.getEyeHeight() - getY(),
                    dz = entity.getZ() - getZ();

            double distance = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance == 0) continue;

            dx /= distance;
            dy /= distance;
            dz /= distance;

            double force = (1 - scaled) * density(center, entity);

            float damage = (float) (int) ((force * force + force) / 2D * 8D * (double) range + 1D);

            entity.hurtServer(level, level.damageSources().explosion(null, null), damage);

            double push = force * ExplosionEntityProcessor.knockbackDamping(entity);

            entity.setDeltaMovement(entity.getDeltaMovement().add(dx * push, dy * push, dz * push));

            if (entity instanceof ServerPlayer player
                    && !player.isSpectator()
                    && (!player.isCreative() || !player.getAbilities().flying))
                ((Entity) player).syncVelocity = true;
        }
    }

    private float density(Vec3 center, Entity entity) {

        AABB box = entity.getBoundingBox();

        double xs = 1 / ((box.maxX - box.minX) * 2 + 1),
                ys = 1 / ((box.maxY - box.minY) * 2 + 1),
                zs = 1 / ((box.maxZ - box.minZ) * 2 + 1);

        double xo = (1 - Math.floor(1 / xs) * xs) / 2, zo = (1 - Math.floor(1 / zs) * zs) / 2;

        if (xs < 0 || ys < 0 || zs < 0) return 0;

        int hits = 0, count = 0;

        for (float x = 0; x <= 1; x = (float) ((double) x + xs))
            for (float y = 0; y <= 1; y = (float) ((double) y + ys))
                for (float z = 0; z <= 1; z = (float) ((double) z + zs)) {

                    Vec3 from =
                            new Vec3(
                                    box.minX + (box.maxX - box.minX) * (double) x + xo,
                                    box.minY + (box.maxY - box.minY) * (double) y,
                                    box.minZ + (box.maxZ - box.minZ) * (double) z + zo);

                    if (loaded.clip(
                                            new ClipContext(
                                                    from,
                                                    center,
                                                    ClipContext.Block.COLLIDER,
                                                    ClipContext.Fluid.NONE,
                                                    entity))
                                    .getType()
                            == HitResult.Type.MISS) hits++;

                    count++;
                }

        return (float) hits / (float) count;
    }
}
