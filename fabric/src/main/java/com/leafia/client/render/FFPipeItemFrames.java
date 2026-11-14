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

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class FFPipeItemFrames {
    private FFPipeItemFrames() {}

    public static Map<ItemDisplayContext, Matrix4f> local() {
        var poses = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        for (var display : ItemDisplayContext.values()) {
            if (display == ItemDisplayContext.ON_SHELF) continue;
            float x = 0, y = 0, z = 0, rx = 0, ry = 0, rz = 0, scale = 1;
            switch (display) {
                case GUI -> {
                    rx = 30;
                    ry = -45;
                    scale = .625F;
                }
                case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                    y = 2 / 16F;
                    rx = 70;
                    ry = -45;
                    scale = .375F;
                }
                case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                    ry = 45;
                    scale = .4F;
                }
                case HEAD -> ry = 90;
                case GROUND -> {
                    y = -.25F;
                    scale = .25F;
                }
                case FIXED -> {
                    y = -.035F;
                    z = .03125F;
                    ry = 90;
                    scale = .625F;
                }
                case NONE -> {}
                default ->
                        throw new IllegalStateException("Unknown FF pipe item context " + display);
            }
            if (display.leftHand()) {
                x = -x;
                ry = -ry;
                rz = -rz;
            }
            poses.put(
                    display,
                    new Matrix4f()
                            .translation(.5F, .5F, .5F)
                            .translate(x, y, z)
                            .rotate(
                                    new Quaternionf()
                                            .rotationXYZ(
                                                    (float) Math.toRadians(rx),
                                                    (float) Math.toRadians(ry),
                                                    (float) Math.toRadians(rz)))
                            .scale(scale)
                            .rotateY((float) Math.PI)
                            .scale(1.25F));
        }
        var fixed =
                new Matrix4f()
                        .translation(-.5F, -.5F, -.5F)
                        .mul(poses.get(ItemDisplayContext.FIXED));
        poses.put(
                ItemDisplayContext.ON_SHELF,
                new Matrix4f()
                        .translation(.5F, .5F, .5F)
                        .rotateY((float) Math.PI)
                        .scale(2)
                        .mul(fixed));
        return Map.copyOf(poses);
    }
}
