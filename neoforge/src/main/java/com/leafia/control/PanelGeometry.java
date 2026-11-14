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

package com.leafia.control;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4d;
import org.joml.Vector3d;
import org.jspecify.annotations.Nullable;

public final class PanelGeometry {
    private PanelGeometry() {}

    public static Matrix4d instruments(ControlPanel panel, BlockState state) {
        Matrix4d matrix = new Matrix4d();
        AttachFace mount = state.getValue(BlockStateProperties.ATTACH_FACE);
        if (mount == AttachFace.FLOOR) {
            matrix.translate(0.5, panel.height(), 0.5);
            rotateFacing(matrix, state);
            matrix.rotateZ(-panel.angle()).rotateY(Math.PI / 2);
        } else if (mount == AttachFace.CEILING) {
            matrix.translate(0.5, 1 - panel.height(), 0.5);
            rotateFacing(matrix, state);
            matrix.rotateX(Math.PI).rotateZ(-panel.angle()).rotateY(Math.PI / 2);
        } else {
            matrix.translate(0.5, 0, 0.5);
            rotateFacing(matrix, state);
            matrix.rotateX(-Math.PI / 2).rotateZ(-Math.PI / 2);
            matrix.translate(0, panel.height() - 0.5, 0.5);
            matrix.rotateY(-Math.PI).rotateX(panel.angle());
        }
        return matrix.scale(0.1).translate(0.5, 0, 0.5);
    }

    private static void rotateFacing(Matrix4d matrix, BlockState state) {
        double rotation =
                switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
                    case WEST -> Math.PI;
                    case NORTH -> Math.PI / 2;
                    case SOUTH -> Math.PI * 1.5;
                    case EAST -> 0;
                    default -> throw new IllegalArgumentException("Vertical panel facing");
                };
        matrix.rotateY(rotation);
    }

    public static Matrix4d casing(BlockState state) {
        Matrix4d matrix = new Matrix4d().translate(0.5, 0, 0.5).rotateZ(-Math.PI / 2);
        double rotation =
                switch (state.getValue(BlockStateProperties.HORIZONTAL_FACING)) {
                    case WEST -> -Math.PI;
                    case NORTH -> -Math.PI / 2;
                    case SOUTH -> -Math.PI * 1.5;
                    case EAST -> 0;
                    default -> throw new IllegalArgumentException("Vertical panel facing");
                };
        matrix.rotateX(rotation);
        AttachFace mount = state.getValue(BlockStateProperties.ATTACH_FACE);
        if (mount == AttachFace.CEILING) {
            matrix.rotateX(-Math.PI).rotateZ(-Math.PI / 2).translate(0, -1, 0);
        } else if (mount == AttachFace.FLOOR) {
            matrix.rotateZ(Math.PI / 2);
        } else {
            matrix.translate(-0.5, -0.5, 0);
        }
        return matrix.translate(-0.5, 0, -0.5);
    }

    public static AABB bounds(ControlPanel panel, BlockState state) {
        Matrix4d matrix = casing(state);
        double x0 = panel.aOffset();
        double x1 = 1 - panel.cOffset();
        double z0 = panel.bOffset();
        double z1 = 1 - panel.dOffset();
        double h0 = ControlPanel.getSlopeHeightFromZ((float) x0, panel.height(), -panel.angle());
        double h1 = ControlPanel.getSlopeHeightFromZ((float) x1, panel.height(), -panel.angle());
        double minX = Double.POSITIVE_INFINITY, minY = minX, minZ = minX;
        double maxX = Double.NEGATIVE_INFINITY, maxY = maxX, maxZ = maxX;
        for (int i = 0; i < 8; i++) {
            boolean right = (i & 1) != 0;
            Vector3d point =
                    matrix.transformPosition(
                            new Vector3d(
                                    right ? x1 : x0,
                                    (i & 2) == 0 ? 0 : right ? h1 : h0,
                                    (i & 4) == 0 ? z0 : z1));
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            minZ = Math.min(minZ, point.z);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
            maxZ = Math.max(maxZ, point.z);
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static AABB instrumentBounds(AABB bounds, Matrix4d transform) {
        double minX = Double.POSITIVE_INFINITY, minY = minX, minZ = minX;
        double maxX = Double.NEGATIVE_INFINITY, maxY = maxX, maxZ = maxX;
        for (int index = 0; index < 8; index++) {
            Vector3d point =
                    transform.transformPosition(
                            new Vector3d(
                                    (index & 1) == 0 ? bounds.minX : bounds.maxX,
                                    (index & 2) == 0 ? bounds.minY : bounds.maxY,
                                    (index & 4) == 0 ? bounds.minZ : bounds.maxZ));
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            minZ = Math.min(minZ, point.z);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
            maxZ = Math.max(maxZ, point.z);
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static @Nullable Control selected(
            ControlPanel panel, BlockState state, Vec3 eye, Vec3 direction, double reach) {
        BlockPos position = panel.parent.getControlPos();
        Matrix4d inverse = instruments(panel, state).invert();
        Vector3d start =
                inverse.transformPosition(
                        new Vector3d(
                                eye.x - position.getX(),
                                eye.y - position.getY(),
                                eye.z - position.getZ()));
        Vector3d ray =
                inverse.transformDirection(new Vector3d(direction.x, direction.y, direction.z))
                        .mul(reach);
        Vec3 from = new Vec3(start.x, start.y, start.z);
        Vec3 to = from.add(ray.x, ray.y, ray.z);
        double nearest = Double.POSITIVE_INFINITY;
        Control selected = null;
        for (Control control : panel.controls) {
            AABB bounds = control.getBoundingBox();
            if (bounds == null) continue;
            var hit = bounds.clip(from, to);
            if (hit.isPresent()) {
                double distance = hit.get().distanceToSqr(from);
                if (distance < nearest) {
                    nearest = distance;
                    selected = control;
                }
            }
        }
        return selected;
    }
}
