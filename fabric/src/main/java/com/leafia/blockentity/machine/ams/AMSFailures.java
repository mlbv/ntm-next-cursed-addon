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

package com.leafia.blockentity.machine.ams;

import com.hbm.entity.effect.CloudFleijaRainbowEntity;
import com.hbm.entity.logic.NukeExplosionMK5Entity;
import com.hbm.explosion.BlastSmoke;
import com.hbm.handler.threading.TargetPoint;
import com.hbm.packet.ClientEventConstants;
import com.hbm.packet.PacketWire;
import com.hbm.packet.layout.GasFlameLayout;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

final class AMSFailures {
    private AMSFailures() {}

    static void base(ServerLevel server, AMSBaseBlockEntity base) {
        var position = base.getBlockPos();
        int radius = AMSPhysics.explosionRadius(base.tanks[2].getFill(), base.tanks[3].getFill());
        for (int index = 0; index < 10; index++)
            server.addFreshEntity(
                    CloudFleijaRainbowEntity.statFac(
                            server,
                            100,
                            position.getX() + server.getRandom().nextInt(201) - 100,
                            position.getY() + server.getRandom().nextInt(201) - 100,
                            position.getZ() + server.getRandom().nextInt(201) - 100));
        server.addFreshEntity(
                NukeExplosionMK5Entity.statFac(
                        server, radius, position.getX(), position.getY(), position.getZ()));
        server.removeBlock(position, false);
    }

    static void driverSmoke(ServerLevel server, AMSDriverBlockEntity driver) {
        var position = driver.getBlockPos();
        if (driver.emitter) {
            BlastSmoke.flameRing(
                    server,
                    position.getX() + .5,
                    position.getY() - .5,
                    position.getZ() + .5,
                    server.getRandom().nextInt(10),
                    1);
            return;
        }
        var direction = driver.beamDirection();
        double distance = server.getRandom().nextDouble() * 2.5,
                x = position.getX() + .5,
                z = position.getZ() + .5;
        if (direction == Direction.NORTH) {
            x += .25;
            z -= distance;
        } else if (direction == Direction.SOUTH) {
            x -= .25;
            z += distance;
        } else if (direction == Direction.WEST) {
            x -= distance;
            z -= .25;
        } else {
            x += distance;
            z += .25;
        }
        PacketWire.sendToAllAround(
                GasFlameLayout.encode(
                        x,
                        position.getY() + 5.5,
                        z,
                        0,
                        0,
                        0,
                        ClientEventConstants.GAS_FLAME_DEFAULT_SCALE),
                new TargetPoint(server, x, position.getY() + 5.5, z, 150));
    }
}
