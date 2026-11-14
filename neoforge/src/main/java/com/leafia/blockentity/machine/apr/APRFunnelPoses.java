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

package com.leafia.blockentity.machine.apr;

import org.joml.Matrix4f;

public final class APRFunnelPoses {
    public static final int COUNT = 12;
    private static final float FIRST = (float) Math.toRadians(15),
            STEP = (float) Math.toRadians(30);

    private APRFunnelPoses() {}

    public static float angle(double previous, double current, float partialTick) {
        double from = Math.pow((previous - 10) / 90D, 1.25),
                to = Math.pow((current - 10) / 90D, 1.25);
        return (float) (60 * (from + (to - from) * partialTick));
    }

    public static void write(
            Matrix4f heading,
            Matrix4f[] funnels,
            double previous,
            double current,
            float partialTick) {
        float pitch = (float) Math.toRadians(-angle(previous, current, partialTick));
        heading.translation(.5F, 0, .5F).rotateY(FIRST);
        for (int i = 0; i < COUNT; i++) {
            heading.rotateY(STEP);
            funnels[i]
                    .set(heading)
                    .translate(0, -.25F, -1.44889F)
                    .rotateX(pitch)
                    .translate(0, .25F, 1.44889F);
        }
    }

    public static void writeItem(Matrix4f heading, Matrix4f[] funnels) {
        heading.identity().rotateY(FIRST);
        for (int i = 0; i < COUNT; i++) {
            heading.rotateY(STEP);
            funnels[i].set(heading);
        }
    }
}
