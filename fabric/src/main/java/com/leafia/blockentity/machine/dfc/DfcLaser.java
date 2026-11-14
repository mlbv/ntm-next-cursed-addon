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
import com.hbm.blocks.fluid.FiniteFluidBlock;
import com.hbm.explosion.vanillant.ComposableExplosion;
import com.hbm.lib.ModDamageTypes;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.network.SPKReceiver;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class DfcLaser {
    public record Delivery(BlockHitResult hit, long accepted, long dissipated) {}

    private DfcLaser() {}

    public static Delivery fire(Level level, BlockPos origin, BlockPos target, long out) {
        if (out < 0) throw new IllegalArgumentException("Negative DFC beam");
        var hit = DfcAiming.ray(level, origin, target, DfcRuntimeData.COMPONENT_RANGE.get());
        if (level.isClientSide()) return new Delivery(hit, 0, out);
        ServerLevel server = (ServerLevel) level;
        harm(server, origin, target, hit, out);
        if (hit.getType() == HitResult.Type.MISS) return new Delivery(hit, 0, out);
        BlockPos at = hit.getBlockPos();
        var entity = ChunkUtil.blockEntityIfLoaded(level, at);
        if (entity instanceof SPKReceiver receiver) {
            if (receiver.isInputPreferrable(hit.getDirection())) {
                long refused = receiver.transferSPK(out, false);
                if (refused < 0 || refused > out)
                    throw new IllegalStateException("DFC target returned invalid SPK remainder");
                return new Delivery(hit, out - refused, refused);
            }
            if (entity instanceof DfcAbsorber absorber) {
                absorber.dfc$explode();
                return new Delivery(hit, 0, out);
            }
        }
        if (entity instanceof DfcChamberBlockEntity core) {
            var producer = (DfcCore) ((java.lang.Object) (core));
            producer.dfc$incomingSPK(out);
            producer.dfc$component(origin.asLong());
            return new Delivery(
                    new BlockHitResult(Vec3.atCenterOf(at), hit.getDirection(), at, false), out, 0);
        }
        var state = ChunkUtil.blockStateIfLoaded(level, at);
        if (state == null) return new Delivery(hit, 0, out);
        boolean liquid = state.liquid() || state.getBlock() instanceof FiniteFluidBlock;
        boolean remove = liquid;
        if (!remove) {
            float resistance = state.getBlock().getExplosionResistance();
            remove =
                    resistance < 10000
                            && level.getRandom().nextDouble() / 20
                                    < (out * .00000001F) / resistance;
        }
        if (remove) {
            level.playSound(null, at, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1, 1);
            if (liquid) level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            else
                state.onExplosionHit(
                        server,
                        at,
                        new ComposableExplosion(level, at.getX(), at.getY(), at.getZ(), 5F),
                        (stack, position) -> {});
        }
        return new Delivery(hit, 0, out);
    }

    private static void harm(
            ServerLevel level, BlockPos origin, BlockPos target, BlockHitResult hit, long out) {
        Vec3 start = Vec3.atCenterOf(origin),
                direction = DfcAiming.direction(origin, target),
                distance = hit.getLocation().subtract(start);
        double ax = Math.abs(direction.x), ay = Math.abs(direction.y), az = Math.abs(direction.z);
        Direction.Axis pivot =
                ax >= ay && ax >= az
                        ? Direction.Axis.X
                        : ay >= ax && ay >= az ? Direction.Axis.Y : Direction.Axis.Z;
        double largest = pivot.choose(ax, ay, az),
                signed = pivot.choose(direction.x, direction.y, direction.z);
        if (largest == 0) return;
        Vec3 main = Vec3.ZERO.with(pivot, Math.signum(signed));
        Vec3 secondary = direction.scale(1 / largest).subtract(main);
        double finalPivot = Math.abs(pivot.choose(distance.x, distance.y, distance.z));
        int steps =
                (int)
                        (hit.getType() == HitResult.Type.BLOCK
                                ? Math.ceil(finalPivot)
                                : Math.floor(finalPivot));
        var damage = level.damageSources().source(ModDamageTypes.AMS_CORE);
        for (int step = 0; step <= steps; step++) {
            Vec3 center =
                    start.add(main.add(secondary).scale(step)).add(main.add(secondary).scale(.5));
            AABB box = new AABB(center.subtract(.5, .5, .5), center.add(.5, .5, .5));
            for (Entity entity : level.getEntities((Entity) null, box)) {
                entity.hurtServer(level, damage, out * .000001F);
                entity.igniteForSeconds(10);
            }
        }
    }
}
