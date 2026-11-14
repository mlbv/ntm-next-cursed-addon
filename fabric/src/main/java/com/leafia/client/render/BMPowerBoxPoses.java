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

import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.BMPowerBoxBlockEntity;
import com.leafia.blocks.machine.BMPowerBoxBlock;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class BMPowerBoxPoses {
    private BMPowerBoxPoses() {}

    static float yaw(Direction facing) {
        return switch (facing) {
            case NORTH -> 90;
            case SOUTH -> 270;
            case WEST -> 180;
            case EAST -> 0;
            default -> throw new IllegalArgumentException("Vertical power-box facing");
        };
    }

    public static float angle(BMPowerBoxBlockEntity box) {
        float progress = (float) Math.clamp((GameTime.now() / 50D - box.ticksPlaced) * .1, 0, 1);
        return (box.getBlockState().getValue(BMPowerBoxBlock.IS_ON) ? progress : 1 - progress)
                * 180;
    }

    public static Matrix4f lever(Matrix4f result, Direction facing, float angle) {
        return result.identity()
                .translate(.5F, 0, .5F)
                .rotateY(yaw(facing) * Mth.DEG_TO_RAD)
                .translate(-.5F, 0, 0)
                .translate(.077964F, .456887F, .104706F)
                .rotateZ(angle * Mth.DEG_TO_RAD)
                .translate(-.077964F, -.456887F, -.104706F);
    }
}
