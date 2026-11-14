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

public final class FuzzyItemFrames {
    private FuzzyItemFrames() {}

    public static Map<ItemDisplayContext, Matrix4f> local() {
        var result = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        for (var display : ItemDisplayContext.values()) {
            if (display == ItemDisplayContext.ON_SHELF) continue;
            float tx = 0, ty = 0, tz = 0, rx = 0, ry = 0, rz = 0, scale = 1;
            switch (display) {
                case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                    ty = 3 / 16F;
                    tz = 1 / 16F;
                    scale = .55F;
                }
                case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                    tx = 1.13F / 16;
                    ty = 3.2F / 16;
                    tz = 1.13F / 16;
                    ry = -90;
                    rz = 25;
                    scale = .68F;
                }
                case GROUND -> {
                    ty = 2 / 16F;
                    scale = .5F;
                }
                case HEAD -> {
                    ty = 13 / 16F;
                    tz = 7 / 16F;
                    ry = 180;
                }
                case FIXED -> ry = 180;
                case GUI, NONE -> {}
                default ->
                        throw new IllegalStateException(
                                "Unknown fuzzy identifier context " + display);
            }
            if (display.leftHand()) {
                tx = -tx;
                ry = -ry;
                rz = -rz;
            }
            result.put(
                    display,
                    new Matrix4f()
                            .translation(.5F, .5F, .5F)
                            .translate(tx, ty, tz)
                            .rotate(
                                    new Quaternionf()
                                            .rotationXYZ(
                                                    (float) Math.toRadians(rx),
                                                    (float) Math.toRadians(ry),
                                                    (float) Math.toRadians(rz)))
                            .scale(scale)
                            .translate(-.5F, -.5F, -.5F));
        }
        var fixed =
                new Matrix4f()
                        .translation(-.5F, -.5F, -.5F)
                        .mul(result.get(ItemDisplayContext.FIXED));
        result.put(
                ItemDisplayContext.ON_SHELF,
                new Matrix4f()
                        .translation(.5F, .5F, .5F)
                        .rotateY((float) Math.PI)
                        .scale(2)
                        .mul(fixed));
        return Map.copyOf(result);
    }
}
