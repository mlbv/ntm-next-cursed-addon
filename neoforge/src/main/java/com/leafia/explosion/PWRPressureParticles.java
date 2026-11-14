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

import com.hbm.packet.PacketWire;
import com.leafia.packet.PWRPressurePayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

final class PWRPressureParticles {
    private final ServerLevel level;
    private final Vec3 center;
    private final ArrayList<PWRPressurePayload.Sample> batch =
            new ArrayList<>(PWRPressurePayload.LIMIT);

    PWRPressureParticles(ServerLevel level, Vec3 center, float strength) {
        this.level = level;
        this.center = center;
        for (ServerPlayer player : level.players())
            if (player.blockPosition().closerToCenterThan(center, 512))
                PacketWire.sendTo(
                        new PWRPressurePayload(center, strength, true, List.of()), player);
    }

    void cell(BlockPos pos, float strength) {
        var random = level.getRandom();
        double x = (float) pos.getX() + random.nextFloat(),
                y = (float) pos.getY() + random.nextFloat(),
                z = (float) pos.getZ() + random.nextFloat();
        double dx = x - center.x, dy = y - center.y, dz = z - center.z;
        double distance = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance != 0) {
            dx /= distance;
            dy /= distance;
            dz /= distance;
        }
        double speed = .5D / (distance / strength + .1D);
        speed *= random.nextFloat() * random.nextFloat() + .3F;
        dx *= speed;
        dy *= speed;
        dz *= speed;
        batch.add(new PWRPressurePayload.Sample(new Vec3(x, y, z), new Vec3(dx, dy, dz), 3));
        if (batch.size() == PWRPressurePayload.LIMIT) flush();
    }

    void flush() {
        if (batch.isEmpty()) return;
        for (ServerPlayer player : level.players()) {
            var selected = new ArrayList<PWRPressurePayload.Sample>();
            var origin = player.blockPosition();
            for (var sample : batch) {
                Vec3 point = sample.position();
                Vec3 poof =
                        new Vec3(
                                (point.x + center.x) / 2,
                                (point.y + center.y) / 2,
                                (point.z + center.z) / 2);
                int mask =
                        (origin.closerToCenterThan(poof, 512) ? 1 : 0)
                                | (origin.closerToCenterThan(point, 32) ? 2 : 0);
                if (mask != 0)
                    selected.add(new PWRPressurePayload.Sample(point, sample.velocity(), mask));
            }
            if (!selected.isEmpty())
                PacketWire.sendTo(new PWRPressurePayload(center, 0, false, selected), player);
        }
        batch.clear();
    }
}
