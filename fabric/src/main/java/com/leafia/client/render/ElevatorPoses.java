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

import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class ElevatorPoses {
    public static final double BUFFER_SCALE = 6 / 8.375;

    private ElevatorPoses() {}

    public static float yaw(Direction facing) {
        return switch (facing) {
            case NORTH -> 180;
            case SOUTH -> 0;
            case WEST -> 270;
            case EAST -> 90;
            default -> throw new IllegalArgumentException("Vertical elevator facing " + facing);
        };
    }

    public static Matrix4f block(Matrix4f pose, Direction facing) {
        return pose.translation(.5F, 0, .5F).rotateY((float) Math.toRadians(yaw(facing)));
    }

    public static Matrix4f entity(Matrix4f pose, float yaw) {
        return pose.identity().rotateY((float) Math.toRadians(-yaw));
    }

    public static Matrix4f wall(Matrix4f pose, int side) {
        if (side < 0 || side > 3) throw new IllegalArgumentException("Elevator side " + side);
        return pose.identity().rotateY((float) Math.toRadians(90 * side));
    }

    public static float bufferLength(double blockY, double cabinY, boolean attached) {
        double shrink =
                attached
                        ? Math.max(
                                (blockY + 8.375 * BUFFER_SCALE - (cabinY - .25)) / BUFFER_SCALE, 0)
                        : 0;
        return (float) Math.max(4 - shrink, -.375 * BUFFER_SCALE);
    }

    public static Matrix4f bufferMove(Matrix4f pose, float length) {
        return pose.identity().translate(0, length - 4, 0);
    }

    public static Matrix4f bufferSpring(Matrix4f pose, float length) {
        float scale = (length + .375F) / 4.375F;
        return pose.identity().translate(0, 3.625F * (1 - scale), 0).scale(1, scale, 1);
    }

    public static Matrix4f cable(Matrix4f pose, Vector3f difference, float anchorY, int index) {
        if (index < -2 || index > 2)
            throw new IllegalArgumentException("Elevator rope index " + index);
        return pose.identity()
                .m10(difference.x)
                .m11(difference.y)
                .m12(difference.z)
                .m00(.0625F)
                .m22(.0625F)
                .m31(anchorY)
                .m32(index * .125F);
    }

    public static Matrix4f panelLabel(Matrix4f pose, int x, int y) {
        return pose.identity()
                .translate((-11 + x - 1) / 16F, (y + 1) / 16F, -.9365F + .001F)
                .scale(1 / 208F);
    }

    public static Matrix4f labelWidth(Matrix4f pose, int width) {
        return pose.translate(6.5F - width / 2F, 0, 0).rotateX((float) Math.PI);
    }
}
