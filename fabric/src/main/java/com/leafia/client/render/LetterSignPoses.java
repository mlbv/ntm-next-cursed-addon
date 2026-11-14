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
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class LetterSignPoses {
    private LetterSignPoses() {}

    public static Matrix4f centered(Matrix4f pose, int width, int pass) {
        return pose.translate(-width / 2F - .25F + pass * .5F, 0, 0);
    }

    public static Matrix4f world(Matrix4f pose, Direction facing, int width, int pass) {
        return centered(
                pose.identity()
                        .translate(.5F, .5F, .5F)
                        .rotateY((float) Math.toRadians(180 - facing.toYRot()))
                        .translate(0, .5F, .495F)
                        .scale(1 / 7F)
                        .scale(-1, -1, 1),
                width,
                pass);
    }

    public static Map<ItemDisplayContext, Matrix4f> item() {
        var poses = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        poses.putAll(LeafiaItemFrames.local(3, 0, new Matrix4f().scaling(.5F).scale(1 / 7F)));
        poses.put(
                ItemDisplayContext.GUI,
                new Matrix4f()
                        .translation(.5F, .5F, .5F)
                        .rotate(new Quaternionf(1, 1, 1, 1).normalize())
                        .translate(-.5F, -.5F, -.5F)
                        .translate(0, 0, -.01F)
                        .rotateX((float) (Math.PI / 2))
                        .rotateZ((float) (Math.PI / 2))
                        .translate(.5625F, -1, 0)
                        .translate(.5F, .5F, 0)
                        .scale(.9F)
                        .translate(-.5F, -.5F, 0)
                        .scale(1 / 7F));
        return Map.copyOf(poses);
    }
}
