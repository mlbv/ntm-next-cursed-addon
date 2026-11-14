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

package com.leafia.client.render;

import com.hbm.packet.PacketWire;
import com.leafia.client.particle.LaserGlowParticle;
import com.leafia.items.tool.CursedLaserDetonator;
import com.leafia.packet.LaserGlowPayload;
import com.leafia.packet.LaserPointRequest;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class LaserClient {
    public static final KeyMapping POINT =
            new KeyMapping(
                    "key.leafia.laser_point",
                    InputConstants.KEY_R,
                    KeyMapping.Category.register(Identifier.parse("leafia:controls")));
    private static boolean pressed;

    private LaserClient() {}

    public static void tick() {
        var client = Minecraft.getInstance();
        boolean down =
                client.player != null
                        && client.gui.screen() == null
                        && client.isWindowActive()
                        && POINT.isDown()
                        && CursedLaserDetonator.owns(client.player);
        if (down && !pressed) PacketWire.sendToServer(new LaserPointRequest());
        pressed = down;
        while (POINT.consumeClick()) {}
    }

    public static void clear() {
        pressed = false;
    }

    public static void receive(LaserGlowPayload payload) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.dimension().identifier().equals(payload.dimension))
            glow(level, payload.origin, payload.direction);
    }

    public static void glow(ClientLevel level, Vec3 origin, Vec3 direction) {
        double length = direction.length();
        Vec3 unit = direction.normalize();
        for (int end = 0; end <= 1; end++) {
            for (double p = 0; p < length / 2; ) {
                p += (Math.pow(p / 30, 1.5) + 1) * .2;
                double distance = (length - p) * end + p * (1 - end);
                var random = level.getRandom();
                Minecraft.getInstance()
                        .particleEngine
                        .add(
                                new LaserGlowParticle(
                                        level,
                                        origin.add(unit.scale(distance)),
                                        new Vec3(
                                                (random.nextDouble() - .5) * .05,
                                                (random.nextDouble() - .5) * .05,
                                                (random.nextDouble() - .5) * .05)));
            }
        }
    }
}
