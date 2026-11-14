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
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

public final class SolBlasterMotion {
    public static final float RED = (float) Math.pow(.104514, .5);
    public static final float GREEN = (float) Math.pow(.110955F, .5);
    public static final float BLUE = (float) Math.pow(.108075F, .5);

    private SolBlasterMotion() {}

    public static float ratio(int previous, int current, float partialTick) {
        return (previous + (current - previous) * partialTick) / 50F;
    }

    public static Matrix4f body(Matrix4f target, Direction facing) {
        return target.identity()
                .translation(.5F, 0, .5F)
                .rotateY((float) Math.toRadians(Facing.yaw(facing, 180)));
    }

    public static Matrix4f door(Matrix4f target, float ratio) {
        return target.translate(-.625F, 1.125F, 1)
                .rotateY((float) Math.toRadians(-135F * ratio))
                .translate(.625F, -1.125F, -1);
    }

    public static Matrix4f handle(Matrix4f target, float ratio) {
        return target.translate(0, 1.688F, 0)
                .rotateZ((float) Math.toRadians(1080F * ratio))
                .translate(0, -1.688F, 0);
    }
}
