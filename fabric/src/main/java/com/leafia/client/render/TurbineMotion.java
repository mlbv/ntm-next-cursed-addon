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

import com.hbm.util.Facing;
import com.leafia.blockentity.machine.turbine.TurbinePart;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

public final class TurbineMotion {
    public static final float LIGHT = .539F, DARK = .195F;

    private TurbineMotion() {}

    public static Matrix4f body(Matrix4f out, Direction metadataFacing) {
        return out.identity()
                .translate(.5F, 0, .5F)
                .rotateY((float) Math.toRadians(Facing.yaw(metadataFacing, 180)));
    }

    public static Matrix4f rotor(
            Matrix4f out, TurbinePart part, Direction metadataFacing, double angle) {
        Direction forward = metadataFacing.getOpposite();
        double signed = forward == Direction.SOUTH || forward == Direction.WEST ? angle : -angle;
        return body(out, metadataFacing)
                .translate(0, part.shaftHeight() + .5F, 0)
                .rotateZ((float) Math.toRadians((float) signed));
    }

    public static Matrix4f shaft(Matrix4f out, TurbinePart part) {
        int front = part.dimensions()[2], back = part.dimensions()[3];
        return out.translate(0, 0, -(front - back) / 2F)
                .scale(1, 1, (float) (1 + front + back + .01D / (1 + front / 2D + back / 2D)));
    }

    public static Matrix4f blade(
            Matrix4f out, Direction metadataFacing, double diameter, int copy) {
        out.scale((float) (diameter / 3D), (float) (diameter / 3D), 2);
        Direction forward = metadataFacing.getOpposite();
        if (forward == Direction.SOUTH || forward == Direction.WEST) out.scale(-1, 1, 1);
        if (copy == 0) return out.translate(0, 0, -.125F);
        if (copy != 1) throw new IllegalArgumentException("Invalid turbine blade copy " + copy);
        float taper = (float) Math.pow(.9D, .5D);
        return out.scale(taper, taper, 1)
                .rotateZ((float) Math.toRadians(7.5F))
                .translate(0, 0, .125F);
    }

    public static Matrix4f flywheel(Matrix4f out, int size, int copy) {
        if (size == 2 || size == 3) {
            if (copy < 0 || copy > 1)
                throw new IllegalArgumentException("Invalid split flywheel copy " + copy);
            return out.translate(0, 0, copy == 0 ? -.25F : .25F);
        }
        if (copy != 0) throw new IllegalArgumentException("Invalid flywheel copy " + copy);
        return out;
    }
}
