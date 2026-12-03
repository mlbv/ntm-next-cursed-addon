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

package com.leafia.blockentity.machine;

import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import com.hbm.entity.projectile.MeteorEntity;
import com.leafia.data.CursedWorldData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class MeteorDiverters {
    private MeteorDiverters() {}

    public static void loaded(ServerLevel level, MeteorDiverterBlockEntity diverter) {
        ((com.leafia.extprop.CursedLevelState) (level))
                .leafia$meteorDiverters()
                .put(diverter.getBlockPos().asLong(), diverter);
        ForeignBridges.of(diverter).bind(new Indexed(diverter));
    }

    private record Indexed(MeteorDiverterBlockEntity diverter) implements Binding {
        @Override
        public void sever() {
            ((com.leafia.extprop.CursedLevelState) (((ServerLevel) diverter.getLevel())))
                    .leafia$meteorDiverters()
                    .remove(diverter.getBlockPos().asLong(), diverter);
        }

        @Override
        public void rearm(BlockEntity be) {
            ((com.leafia.extprop.CursedLevelState) (((ServerLevel) diverter.getLevel())))
                    .leafia$meteorDiverters()
                    .put(diverter.getBlockPos().asLong(), diverter);
        }
    }

    public static boolean protects(ServerLevel level, double x, double z) {
        var loaded = ((com.leafia.extprop.CursedLevelState) (level)).leafia$meteorDiverters();
        if (loaded.isEmpty()) return false;
        long radius = CursedWorldData.DIVERTER_RADIUS_CHUNKS.get();
        int chunkX = chunk(x), chunkZ = chunk(z);
        for (var diverter : loaded.values()) {
            BlockPos at = diverter.getBlockPos();
            if (Math.abs((long) SectionPos.blockToSectionCoord(at.getX()) - chunkX) <= radius
                    && Math.abs((long) SectionPos.blockToSectionCoord(at.getZ()) - chunkZ) <= radius
                    && diverter.active(level)) return true;
        }
        return false;
    }

    private static int chunk(double coordinate) {
        return SectionPos.blockToSectionCoord(Mth.floor(coordinate));
    }

    public static boolean divert(ServerLevel level, MeteorEntity meteor) {
        double x = meteor.getX(), z = meteor.getZ();
        if (!protects(level, x, z)) return false;
        double angle = meteor.getRandom().nextDouble() * Math.PI * 2;
        double step = Math.max(CursedWorldData.DIVERTER_RADIUS_CHUNKS.get(), 1) * 16D;
        double stepX = Math.cos(angle) * step, stepZ = Math.sin(angle) * step;
        var border = level.getWorldBorder();
        do {
            x += stepX;
            z += stepZ;
        } while (border.isWithinBounds(x, z) && protects(level, x, z));
        meteor.discard();
        if (!border.isWithinBounds(x, z)
                || !level.hasChunkAt(BlockPos.containing(x, meteor.getY(), z))) return true;
        var moved = new MeteorEntity(level);
        moved.safe = meteor.safe;
        moved.snapTo(x, meteor.getY(), z, 0F, 0F);
        moved.setDeltaMovement(meteor.getDeltaMovement());
        level.addFreshEntity(moved);
        return true;
    }
}
