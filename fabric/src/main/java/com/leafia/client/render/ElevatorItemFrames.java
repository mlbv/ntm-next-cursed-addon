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

public final class ElevatorItemFrames {
    public enum Surface {
        WALL,
        FLOOR,
        CEILING
    }

    private ElevatorItemFrames() {}

    public static Map<ItemDisplayContext, Matrix4f> style(Surface surface) {
        var result = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        for (var context : ItemDisplayContext.values()) {
            if (context == ItemDisplayContext.ON_SHELF) continue;
            var body = new Matrix4f().rotateY((float) Math.toRadians(-90));
            if (context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                grip(body, surface, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
            if (context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                grip(body, surface, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
            grip(body, surface, context);
            result.put(context, LeafiaItemFrames.perspectiveFrame(context).mul(body));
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

    private static void grip(Matrix4f pose, Surface surface, ItemDisplayContext context) {
        switch (context) {
            case NONE, THIRD_PERSON_LEFT_HAND -> {}
            case HEAD -> pose.scale(.25F);
            case FIRST_PERSON_RIGHT_HAND -> {
                switch (surface) {
                    case WALL -> offset(pose, .25F, -4.25F, 4.75F, .75F, -105, -65, 65);
                    case FLOOR -> offset(pose, .25F, -4, 4.25F, -.75F, -15, 0, -15);
                    case CEILING -> offset(pose, .25F, -3.5F, 6.25F, -1, -190, 0, 15);
                }
            }
            case FIRST_PERSON_LEFT_HAND -> {
                switch (surface) {
                    case WALL -> offset(pose, 1, 4.25F, 0, .75F, 0, -50, 0);
                    case FLOOR -> offset(pose, 1, 3.75F, 1.25F, 0, 0, 0, 50);
                    case CEILING -> offset(pose, 1, 2.75F, 0, 0, 0, 0, -55);
                }
            }
            case THIRD_PERSON_RIGHT_HAND -> {
                switch (surface) {
                    case WALL -> offset(pose, .15F, -2.25F, 1.5F, -3.25F, 0, 90, 0);
                    case FLOOR -> offset(pose, .15F, -3.25F, 2.5F, -3.35F, 0, 0, 90);
                    case CEILING -> offset(pose, .15F, -5.5F, 2.5F, -3.35F, 0, 0, -90);
                }
            }
            case FIXED -> {
                switch (surface) {
                    case WALL -> offset(pose, .4F, -1.25F, 2.25F, -.1F, -90, 0, 0);
                    case FLOOR -> offset(pose, .4F, -1.25F, 1.25F, -1.25F, 0, 0, 0);
                    case CEILING -> offset(pose, .4F, -1.25F, 3.5F, -1.25F, 0, 0, -180);
                }
            }
            case GUI -> {
                if (surface == Surface.WALL) offset(pose, .35F, -1.85F, 0, 0, -60, -40, 35);
                else grip(pose, surface, ItemDisplayContext.FIXED);
            }
            case GROUND -> {
                switch (surface) {
                    case WALL -> offset(pose, .19F, -2.6F, 2.25F, -1.5F, 0, 0, 0);
                    case FLOOR -> offset(pose, .2F, -2.5F, 3, -2.5F, -90, 0, 0);
                    case CEILING -> offset(pose, .2F, -2, 3, -4.25F, -270, 0, 0);
                }
            }
            default ->
                    throw new IllegalArgumentException(
                            "Unsupported elevator source item context " + context);
        }
    }

    private static void offset(
            Matrix4f pose, float scale, float x, float y, float z, float rx, float ry, float rz) {
        pose.scale(scale)
                .translate(-x, y, z)
                .rotateY((float) Math.toRadians(-ry))
                .rotateX((float) Math.toRadians(rx))
                .rotateZ((float) Math.toRadians(-rz));
    }
}
