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

public final class PWRWreckPose {
    private PWRWreckPose() {}

    public static Matrix4f apply(Matrix4f pose, Direction facing) {
        pose.translate(.5F, .5F, .5F);
        if (facing == Direction.DOWN) pose.rotateX((float) Math.toRadians(-180));
        else if (facing.getStepY() == 0) {
            int angle =
                    switch (facing) {
                        case SOUTH -> 0;
                        case WEST -> 90;
                        case NORTH -> 180;
                        case EAST -> 270;
                        default ->
                                throw new IllegalArgumentException(
                                        "Horizontal wreck facing " + facing);
                    };
            pose.rotateY((float) Math.toRadians(180 - angle)).rotateX((float) Math.toRadians(-90));
        }
        return pose;
    }
}
