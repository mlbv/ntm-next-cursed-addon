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

public final class PWRFragmentItemFrames {
    private PWRFragmentItemFrames() {}

    public static Map<ItemDisplayContext, Matrix4f> local() {
        var result = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        float axis = (float) (1 / Math.sqrt(2));
        for (var context : ItemDisplayContext.values())
            result.put(
                    context,
                    new Matrix4f()
                            .translation(.5F, .5F, .5F)
                            .rotateY((float) Math.toRadians(225))
                            .rotate((float) Math.toRadians(30), axis, 0, axis)
                            .scale(
                                    context == ItemDisplayContext.GUI
                                                    || context == ItemDisplayContext.FIXED
                                            ? 1.5F
                                            : .75F));
        return result;
    }
}
