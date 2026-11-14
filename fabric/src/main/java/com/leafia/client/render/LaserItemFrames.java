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
import org.joml.Matrix4fc;

public final class LaserItemFrames {
    private static final Matrix4fc ADS =
            offset(
                    frame(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND),
                    1.01F,
                    -3.35F,
                    1,
                    -.9F,
                    -14,
                    1,
                    -5);

    private LaserItemFrames() {}

    public static Map<ItemDisplayContext, Matrix4f> local() {
        var poses = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        for (var context : ItemDisplayContext.values())
            if (context != ItemDisplayContext.ON_SHELF) poses.put(context, frame(context));
        poses.put(
                ItemDisplayContext.ON_SHELF,
                new Matrix4f()
                        .translation(.5F, .5F, .5F)
                        .rotateY((float) Math.PI)
                        .scale(2)
                        .translate(-.5F, -.5F, -.5F)
                        .mul(poses.get(ItemDisplayContext.FIXED)));
        return Map.copyOf(poses);
    }

    public static Matrix4fc ads() {
        return ADS;
    }

    private static Matrix4f frame(ItemDisplayContext context) {
        var pose = new Matrix4f().rotateY((float) Math.toRadians(-90));
        if (context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
            grip(pose, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
        if (context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
            grip(pose, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
        return grip(pose, context);
    }

    private static Matrix4f grip(Matrix4f pose, ItemDisplayContext context) {
        return switch (context) {
            case GUI, FIXED -> offset(pose, .25F, -2.25F, 1.45F, -1.25F, -40, 0, 0);
            case FIRST_PERSON_RIGHT_HAND -> offset(pose, .25F, -1.30F, 1.05F, -3.25F, 14, 91, 5);
            case FIRST_PERSON_LEFT_HAND -> offset(pose, .25F, 1.75F, 6.25F, -12.75F, -5, -5, -10);
            case THIRD_PERSON_RIGHT_HAND -> offset(pose, .25F, -2.10F, 1.60F, -1.35F, 7, 92, -2);
            case THIRD_PERSON_LEFT_HAND -> offset(pose, 1, 1.25F, 0, 0, 0, -9, 0);
            case GROUND -> offset(pose, .25F, -2, .25F, -1.75F, 0, 0, 0);
            case NONE -> pose;
            default -> pose.scale(.25F);
        };
    }

    private static Matrix4f offset(
            Matrix4f pose, float scale, float x, float y, float z, float rx, float ry, float rz) {
        return pose.scale(scale)
                .translate(-x, y, z)
                .rotateY((float) Math.toRadians(-ry))
                .rotateX((float) Math.toRadians(rx))
                .rotateZ((float) Math.toRadians(-rz));
    }
}
