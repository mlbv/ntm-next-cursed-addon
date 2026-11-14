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

import dev.engine_room.flywheel.api.instance.InstanceHandle;
import dev.engine_room.flywheel.api.instance.InstanceType;
import dev.engine_room.flywheel.api.layout.FloatRepr;
import dev.engine_room.flywheel.api.layout.LayoutBuilder;
import dev.engine_room.flywheel.lib.instance.AbstractInstance;
import dev.engine_room.flywheel.lib.instance.SimpleInstanceType;
import dev.engine_room.flywheel.lib.util.ExtraMemoryOps;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryUtil;

public final class DfcBeamSegmentInstance extends AbstractInstance {
    public static final InstanceType<DfcBeamSegmentInstance> TYPE =
            SimpleInstanceType.builder(DfcBeamSegmentInstance::new)
                    .layout(
                            LayoutBuilder.create()
                                    .vector("outerColor", FloatRepr.NORMALIZED_UNSIGNED_BYTE, 4)
                                    .vector("innerColor", FloatRepr.NORMALIZED_UNSIGNED_BYTE, 4)
                                    .matrix("pose", FloatRepr.FLOAT, 4)
                                    .vector("pointA", FloatRepr.FLOAT, 3)
                                    .vector("pointB", FloatRepr.FLOAT, 3)
                                    .scalar("thickness", FloatRepr.FLOAT)
                                    .build())
                    .seed(pointer -> MemoryUtil.memSet(pointer, 0, 100))
                    .vertexShader(Identifier.parse("leafia:instance/dfc_beam_segment.vert"))
                    .cullShader(Identifier.parse("leafia:instance/cull/dfc_beam_segment.glsl"))
                    .build();

    public DfcBeamSegmentInstance(
            InstanceType<? extends DfcBeamSegmentInstance> type, InstanceHandle handle) {
        super(type, handle);
    }

    public static void initType() {}

    private static int rgba(int rgb) {
        return (rgb >>> 16 & 255) | (rgb & 0xFF00) | (rgb & 255) << 16 | 0xFF000000;
    }

    public void update(
            Matrix4fc pose,
            double ax,
            double ay,
            double az,
            double bx,
            double by,
            double bz,
            float thickness,
            int outer,
            int inner) {
        setVisible(true);
        long pointer = slabPtr();
        MemoryUtil.memPutInt(pointer, rgba(outer));
        MemoryUtil.memPutInt(pointer + 4, rgba(inner));
        ExtraMemoryOps.putMatrix4f(pointer + 8, pose);
        MemoryUtil.memPutFloat(pointer + 72, (float) ax);
        MemoryUtil.memPutFloat(pointer + 76, (float) ay);
        MemoryUtil.memPutFloat(pointer + 80, (float) az);
        MemoryUtil.memPutFloat(pointer + 84, (float) bx);
        MemoryUtil.memPutFloat(pointer + 88, (float) by);
        MemoryUtil.memPutFloat(pointer + 92, (float) bz);
        MemoryUtil.memPutFloat(pointer + 96, thickness);
        setChanged();
    }
}
