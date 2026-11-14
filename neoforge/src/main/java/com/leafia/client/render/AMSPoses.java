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

import it.unimi.dsi.fastutil.HashCommon;
import java.util.Random;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

public final class AMSPoses {
    private AMSPoses() {}

    public static int rotation(long millis) {
        return (int) (millis / 100 % 360) * 3;
    }

    public static float bodyYaw(Direction facing) {
        return switch (facing) {
            case NORTH -> 90;
            case SOUTH -> 270;
            case WEST -> 180;
            case EAST -> 0;
            default -> throw new IllegalArgumentException("Vertical AMS facing " + facing);
        };
    }

    public static void sphereFrames(Matrix4f heading, Matrix4f[] frames, long millis, float scale) {
        int rotation = rotation(millis);
        heading.translation(.5F, 5.5F, .5F)
                .rotateY((float) Math.PI)
                .scale(scale)
                .rotateY((float) Math.toRadians(rotation));
        frames[0].set(heading).scale(1.1F);
        heading.scale(.5F);
        frames[1].set(heading);
        heading.scale(1 / .5F);
        for (int index = 2; index < 7; index++) {
            heading.rotateY((float) Math.toRadians((index % 2 == 0 ? -2 : 2) * rotation));
            if (index == 6) frames[index].set(heading);
            else {
                float factor =
                        switch (index) {
                            case 2 -> .6F;
                            case 3 -> .7F;
                            case 4 -> .8F;
                            case 5 -> .9F;
                            default -> throw new AssertionError();
                        };
                heading.scale(factor);
                frames[index].set(heading);
                heading.scale(1 / factor);
            }
        }
    }

    public static void stabilizer(Matrix4f pose, Direction facing, float radius) {
        pose.translation(.5F, 0, .5F)
                .rotateY((float) Math.toRadians(bodyYaw(facing)))
                .rotateY(-(float) Math.PI / 2)
                .translate(2.5F, 5.5F, 0)
                .scale(4, radius, radius);
    }

    public static void emitter(Matrix4f pose, int segment, float radius, double[] points) {
        int bottom = segment * 2, top = bottom - 2;
        float lowerX = (float) points[bottom], lowerZ = (float) points[bottom + 1];
        float upperX = top < 0 ? 0 : (float) points[top],
                upperZ = top < 0 ? 0 : (float) points[top + 1];
        pose.identity()
                .m00(radius)
                .m11(1)
                .m22(radius)
                .m10(upperX - lowerX)
                .m12(upperZ - lowerZ)
                .m30(.5F + lowerX)
                .m31(-segment - 1)
                .m32(.5F + lowerZ);
    }

    public static void emitterStraight(Matrix4f pose, float radius) {
        pose.translation(.5F, -7, .5F).scale(radius, 7, radius);
    }

    public static long frameSeed(long position, long tick) {
        return HashCommon.mix(position ^ tick);
    }

    public static void noise(Random random, double[] points, long seed) {
        random.setSeed(seed);
        for (int index = 0; index < points.length; index++)
            points[index] = random.nextDouble() - .5;
    }
}
