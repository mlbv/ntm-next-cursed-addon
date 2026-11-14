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

package com.leafia.blockentity.machine.rbmk;

import com.hbm.blockentity.machine.rbmk.FluxAbsorber;
import com.hbm.blockentity.machine.rbmk.FluxRole;
import com.hbm.blockentity.machine.rbmk.RBMKBaseBlockEntity;
import com.hbm.blockentity.machine.rbmk.RBMKControlBlockEntity;
import com.hbm.blockentity.machine.rbmk.RBMKIrradiationColumnBlockEntity;
import com.hbm.blockentity.machine.rbmk.RBMKRodBlockEntity;
import com.hbm.blockentity.machine.rbmk.RbmkParams;
import com.hbm.data.MachineData;
import com.hbm.handler.neutron.NeutronRay;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.util.ChunkUtil;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class RealerSimRay implements NeutronRay {
    private static final LongOpenHashSet SAMPLED = new LongOpenHashSet();

    private final RBMKRodBlockEntity source;
    public Vec3 vector;
    public double fluxQuantity;
    public double fluxRatio;

    public RealerSimRay(RBMKRodBlockEntity source, Vec3 direction, double flux, double ratio) {
        this.source = source;
        this.vector = direction;
        this.fluxQuantity = flux;
        this.fluxRatio = ratio;
    }

    public RBMKRodBlockEntity source() {
        return source;
    }

    public Iterator<BlockPos> getBlocks(int range) {
        SAMPLED.clear();
        return new Iterator<>() {
            private BlockPos base = source.getBlockPos();
            private int sample = 1, step;

            @Override
            public boolean hasNext() {
                return sample <= range * 2;
            }

            @Override
            public BlockPos next() {
                double previousX = vector.x * step, previousZ = vector.z * step;
                int x0 = (int) Math.floor(.5 + previousX), z0 = (int) Math.floor(.5 + previousZ);
                step++;
                sample++;
                int x1 = (int) Math.floor(.5 + vector.x * step),
                        z1 = (int) Math.floor(.5 + vector.z * step);
                BlockPos point = base.offset(x1, 0, z1);
                for (int x = -1; x <= 1; x++)
                    for (int z = -1; z <= 1; z++) {
                        BlockPos nearby = point.offset(x, 0, z);
                        if (!SAMPLED.add(nearby.asLong())) continue;
                        BlockEntity column =
                                ChunkUtil.blockEntityIfLoaded(source.getLevel(), nearby);
                        if (column instanceof RBMKBaseBlockEntity rbmk
                                && (rbmk.fluxRole() == FluxRole.ABSORBER
                                        || rbmk.fluxRole() == FluxRole.CONTROL)) {
                            var towards =
                                    new Vec3(
                                            (nearby.getX() + .5D) - (base.getX() + .5D + previousX),
                                            0,
                                            (nearby.getZ() + .5D)
                                                    - (base.getZ() + .5D + previousZ));
                            vector = towards.length() > 0 ? towards.normalize() : Vec3.ZERO;
                            base = base.offset(x0, 0, z0);
                            step = 1;
                            return base.offset(
                                    (int) Math.floor(.5 + vector.x),
                                    0,
                                    (int) Math.floor(.5 + vector.z));
                        }
                    }
                return point;
            }
        };
    }

    private static @Nullable RBMKBaseBlockEntity column(Level level, BlockPos position) {
        return ChunkUtil.blockEntityIfLoaded(level, position) instanceof RBMKBaseBlockEntity column
                ? column
                : null;
    }

    public int getHits(BlockPos position) {
        Level level = source.getLevel();
        int height = RbmkParams.heightAboveCore() + 1, hits = 0;
        for (int y = 0; y < height; y++) {
            var state = ChunkUtil.blockStateIfLoaded(level, position.above(y));
            if (state == null) return height;
            if (state.isSolidRender()) hits++;
        }
        return hits;
    }

    private void moderateStream() {
        fluxRatio *= 1 - MachineData.RBMK_MODERATOR_EFFICIENCY.get();
    }

    private void irradiate(ServerLevel level, BlockPos position, int hits, int height) {
        float amount = (float) (fluxQuantity * .05F * (1 - (double) hits / height));
        RadiationSystemNT.incrementRad(
                level, position, amount, Math.abs((double) amount) * 1024D + 1D);
    }

    @Override
    public void travel(ServerLevel level) {
        if (fluxQuantity == 0) return;
        BlockPos start = source.getBlockPos();
        if (source.isRemoved() || ChunkUtil.blockEntityIfLoaded(level, start) != source) return;
        int moderated = 0,
                height = RbmkParams.heightAboveCore() + 1,
                range = MachineData.RBMK_FLUX_RANGE.get();
        double reflector = MachineData.RBMK_REFLECTOR_EFFICIENCY.get(),
                absorber = MachineData.RBMK_ABSORBER_EFFICIENCY.get(),
                absorberHeat = MachineData.RBMK_ABSORBER_HEAT_CONVERSION.get();
        var path = getBlocks(range);
        while (path.hasNext()) {
            BlockPos position = path.next();
            if (fluxQuantity == 0) return;
            var target = column(level, position);
            if (target == null) {
                int hits = getHits(position);
                if (hits == height) return;
                irradiate(level, start, hits, height);
                if (hits > 0) fluxQuantity *= 1 - (double) hits / height;
                continue;
            }
            var role = target.fluxRole();
            if (role == FluxRole.INERT) continue;
            if (!target.hasLid()) {
                float amount = (float) (fluxQuantity * .05F);
                RadiationSystemNT.incrementRad(
                        level, position, amount, Math.abs((double) amount) * 1024D + 1D);
            }
            if ((role == FluxRole.MODERATOR || target.isModerated())
                    && level.getRandom().nextInt(4) == 0) {
                moderated++;
                moderateStream();
            }
            if (target instanceof FluxAbsorber receiver) {
                if (moderated == 0 && fluxRatio != 0) continue;
                if (role == FluxRole.FUEL && ((RBMKRodBlockEntity) receiver).hasRod) {
                    receiver.absorbFlux(fluxQuantity, fluxRatio);
                    target.markChanged();
                    return;
                }
                if (role == FluxRole.OUTGASSER
                        && ((RBMKIrradiationColumnBlockEntity) receiver).isReady()) {
                    receiver.absorbFlux(fluxQuantity, fluxRatio);
                    target.markChanged();
                    return;
                }
            } else if (role == FluxRole.CONTROL) {
                var control = (RBMKControlBlockEntity) target;
                if (control.extraction <= 0) return;
                fluxQuantity *= control.fluxMultiplier();
            } else if (role == FluxRole.REFLECTOR) {
                if (source.isModerated()) moderated++;
                if (fluxRatio > 0 && moderated > 0)
                    for (int i = 0; i < moderated; i++) moderateStream();
                if (moderated > 0 || fluxRatio == 0) {
                    if (reflector != 1) {
                        fluxQuantity *= reflector;
                        continue;
                    }
                    source.absorbFlux(fluxQuantity, fluxRatio);
                    source.markChanged();
                }
                return;
            } else if (role == FluxRole.ABSORBER) {
                double next = target.heat + absorberHeat * fluxQuantity;
                if (next != target.heat) {
                    target.hbm$syncSet$RBMKBaseBlockEntity$heat(next);
                    target.markChanged();
                }
                if (absorber == 1) return;
                fluxQuantity *= absorber;
            }
        }
    }
}
