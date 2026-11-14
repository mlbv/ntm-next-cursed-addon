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
import org.joml.Quaternionf;

public final class LeafiaItemFrames {
    private LeafiaItemFrames() {}

    public static Map<ItemDisplayContext, Matrix4f> local(double sizeReference, double guiOffset) {
        EnumMap<ItemDisplayContext, Matrix4f> poses = new EnumMap<>(ItemDisplayContext.class);
        for (ItemDisplayContext context : ItemDisplayContext.values()) {
            if (context == ItemDisplayContext.ON_SHELF) continue;
            Matrix4f body = new Matrix4f();
            if (context == ItemDisplayContext.GUI) body.translate((float) guiOffset, 0, -.01F);
            body.rotateY((float) Math.toRadians(-90));
            if (context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                grip(body, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND);
            if (context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                grip(body, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
            grip(body, context);
            grip(body, ItemDisplayContext.NONE);
            body.scale((float) (10 / sizeReference));
            poses.put(context, perspectiveFrame(context).mul(body));
        }
        Matrix4f fixed =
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

    public static Map<ItemDisplayContext, Matrix4f> local(
            double sizeReference, double guiOffset, Matrix4fc common) {
        var poses = local(sizeReference, guiOffset);
        poses.values().forEach(pose -> pose.mul(common));
        return poses;
    }

    public static Matrix4f perspectiveFrame(ItemDisplayContext context) {
        if (context == ItemDisplayContext.ON_SHELF)
            throw new IllegalArgumentException("Shelf frames derive from FIXED");
        Matrix4f perspective = perspective(context);
        if (context.leftHand())
            perspective = new Matrix4f().scaling(-1, 1, 1).mul(perspective).scale(-1, 1, 1);
        return new Matrix4f()
                .translation(.5F, .5F, .5F)
                .mul(perspective)
                .translate(-.5F, -.5F, -.5F);
    }

    private static Matrix4f perspective(ItemDisplayContext context) {
        return switch (context) {
            case FIRST_PERSON_LEFT_HAND ->
                    new Matrix4f()
                            .translation(-.62F, .5F, -.5F)
                            .rotate(new Quaternionf(1, -1, -1, 1).normalize());
            case FIRST_PERSON_RIGHT_HAND ->
                    new Matrix4f()
                            .translation(-.5F, .5F, -.5F)
                            .rotate(new Quaternionf(1, 1, 1, 1).normalize());
            case GUI -> new Matrix4f().rotate(new Quaternionf(1, 1, 1, 1).normalize());
            case FIXED -> new Matrix4f().rotate(new Quaternionf(-1, -1, 1, 1).normalize());
            default -> new Matrix4f();
        };
    }

    private static void grip(Matrix4f pose, ItemDisplayContext context) {
        switch (context) {
            case GUI -> offset(pose, .25F, -2.05F, 0, -1.25F, -39, 65, -54);
            case FIRST_PERSON_RIGHT_HAND -> offset(pose, .25F, -4.25F, 4.5F, 0, -115, 0, 0);
            case FIRST_PERSON_LEFT_HAND -> offset(pose, 1, 5, 0, 0, 0, 0, 0);
            case THIRD_PERSON_RIGHT_HAND -> offset(pose, .25F, -1.25F, .85F, -2, 0, 0, 0);
            case FIXED -> offset(pose, .25F, -2, 2, -1.25F, -90, 0, 0);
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
}
