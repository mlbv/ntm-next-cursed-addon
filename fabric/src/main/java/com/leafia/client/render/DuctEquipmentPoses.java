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

import com.leafia.blocks.network.DuctEquipmentBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

public final class DuctEquipmentPoses {
    private DuctEquipmentPoses() {}

    public static Matrix4f rotation(Matrix4f pose, BlockState state) {
        pose.rotateY(
                (float)
                        Math.toRadians(
                                180
                                        - state.getValue(DuctEquipmentBlock.FACING).get2DDataValue()
                                                * 90));
        pose.rotateX((float) Math.toRadians(-90 * state.getValue(DuctEquipmentBlock.FACE).source));
        if (state.getValue(DuctEquipmentBlock.VERTICAL)) pose.rotateZ((float) Math.toRadians(-90));
        return pose;
    }

    public static Matrix4f local(Matrix4f pose, BlockState state) {
        return rotation(pose.translate(.5F, .5F, .5F), state);
    }

    public static float channel(int value) {
        return value / 255F * (240 / 255F);
    }
}
