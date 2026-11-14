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

public final class AdvisorItemFrames {
    private AdvisorItemFrames() {}

    public static Map<ItemDisplayContext, Matrix4f> local() {
        var result = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        for (var context : ItemDisplayContext.values()) {
            if (context == ItemDisplayContext.ON_SHELF) continue;
            var pose =
                    LeafiaItemFrames.perspectiveFrame(context)
                            .translate(-.5F, 0, .5F)
                            .rotateY((float) Math.toRadians(-90));
            if (context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                grip(pose, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
            if (context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                grip(pose, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
            grip(pose, context);
            result.put(context, pose);
        }
        result.put(
                ItemDisplayContext.ON_SHELF,
                new Matrix4f()
                        .translation(.5F, .5F, .5F)
                        .rotateY((float) Math.PI)
                        .scale(2)
                        .translate(-.5F, -.5F, -.5F)
                        .mul(result.get(ItemDisplayContext.FIXED)));
        return Map.copyOf(result);
    }

    private static void grip(Matrix4f pose, ItemDisplayContext context) {
        switch (context) {
            case GUI -> offset(pose, 1.15F, .5F, 0, -.275F, 0, 0, 0);
            case GROUND -> offset(pose, .5F, .5F, .7F, -2.05F, 85, 0, 0);
            case FIRST_PERSON_RIGHT_HAND -> offset(pose, 1, -.35F, .5F, -.05F, -10, 0, -30);
            case FIRST_PERSON_LEFT_HAND -> offset(pose, 1, 1.15F, 1.35F, .05F, 0, -5, 75);
            case THIRD_PERSON_RIGHT_HAND -> offset(pose, .5F, 0, .55F, -1.5F, 55, -90, 0);
            case FIXED -> offset(pose, 1, .5F, .45F, -.4F, -5, 0, 0);
            case NONE, THIRD_PERSON_LEFT_HAND -> {}
            default -> pose.scale(.25F);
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

    public static Matrix4f cover(Matrix4f pose) {
        return pose.translate(.6875F, .0625F, 0)
                .rotateZ((float) Math.PI)
                .translate(-.6875F, -.0625F, 0);
    }
}
