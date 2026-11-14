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

import org.joml.Matrix4f;

public final class CrateLabelPoses {
    private CrateLabelPoses() {}

    public static int labelIndex(int side, int kind) {
        return kind < 3 ? 4 + kind : side;
    }

    public static Matrix4f text(Matrix4f pose, int side, int kind, int width, int middleLength) {
        boolean vertical = kind >= 3;
        float offset = (.5F - (1F / 16F * .75F) / 2F) * .8F;
        float y = kind == 0 || vertical ? offset : kind == 2 ? -offset : 0;
        int alignment = kind == 0 ? 0 : kind == 1 ? 1 : 2;
        float scale = kind == 1 ? middleLength < 3 ? 5 : middleLength == 3 ? 4 : 3 : 1.25F;
        float pixel = 1F / 7F / 16F * scale;
        pose.translation(.5F, .5F, .5F).rotateY((float) Math.toRadians(side * 90));
        if (vertical) pose.rotateZ((float) Math.toRadians(kind == 3 ? 90 : -90));
        return pose.translate(.501F, y, 0)
                .scale(
                        vertical ? -pixel : pixel,
                        vertical ? pixel : -pixel,
                        vertical ? -pixel : pixel)
                .rotateY((float) Math.PI / 2)
                .translate(-width / 2, -4 * alignment, 0);
    }

    public static Matrix4f icon(Matrix4f pose, int side) {
        return pose.translation(.5F, .5F, .5F)
                .rotateY((float) Math.toRadians(side * 90))
                .translate(-.501F, 0, 0)
                .rotateY((float) Math.PI / 2)
                .scale(.5F);
    }
}
