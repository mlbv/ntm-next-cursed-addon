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

package com.leafia.blockentity.machine.dfc;

import net.minecraft.world.phys.Vec3;

public record DfcFrame(
        double x,
        double y,
        double z,
        double rx,
        double ry,
        double rz,
        double ux,
        double uy,
        double uz,
        double fx,
        double fy,
        double fz) {
    public DfcFrame(Vec3 position) {
        this(position.x, position.y, position.z, 1, 0, 0, 0, 1, 0, 0, 0, -1);
    }

    public static DfcFrame looking(Vec3 position, Vec3 target) {
        Vec3 delta = target.subtract(position);
        return new DfcFrame(position)
                .rotateY(Math.toDegrees(Math.atan2(-delta.x, -delta.z)))
                .rotateX(Math.toDegrees(Math.atan2(delta.y, Math.hypot(delta.x, delta.z))));
    }

    public Vec3 position() {
        return new Vec3(x, y, z);
    }

    public Vec3 front() {
        return new Vec3(fx, fy, fz);
    }

    public Vec3 right() {
        return new Vec3(rx, ry, rz);
    }

    public Vec3 up() {
        return new Vec3(ux, uy, uz);
    }

    public DfcFrame translate(double a, double b, double c) {
        return new DfcFrame(
                x + fx * -c + rx * a + ux * b,
                y + fy * -c + ry * a + uy * b,
                z + fz * -c + rz * a + uz * b,
                rx,
                ry,
                rz,
                ux,
                uy,
                uz,
                fx,
                fy,
                fz);
    }

    public DfcFrame rotateX(double degrees) {
        double angle = Math.toRadians(degrees), c = Math.cos(angle), s = Math.sin(angle);
        return new DfcFrame(
                x,
                y,
                z,
                rx,
                ry,
                rz,
                ux * c - fx * s,
                uy * c - fy * s,
                uz * c - fz * s,
                fx * c + ux * s,
                fy * c + uy * s,
                fz * c + uz * s);
    }

    public DfcFrame rotateY(double degrees) {
        double angle = Math.toRadians(degrees), c = Math.cos(angle), s = Math.sin(angle);
        return new DfcFrame(
                x,
                y,
                z,
                rx * c + fx * s,
                ry * c + fy * s,
                rz * c + fz * s,
                ux,
                uy,
                uz,
                fx * c - rx * s,
                fy * c - ry * s,
                fz * c - rz * s);
    }

    public DfcFrame rotateZ(double degrees) {
        double angle = Math.toRadians(degrees), c = Math.cos(angle), s = Math.sin(angle);
        return new DfcFrame(
                x,
                y,
                z,
                rx * c + ux * s,
                ry * c + uy * s,
                rz * c + uz * s,
                ux * c - rx * s,
                uy * c - ry * s,
                uz * c - rz * s,
                fx,
                fy,
                fz);
    }
}
