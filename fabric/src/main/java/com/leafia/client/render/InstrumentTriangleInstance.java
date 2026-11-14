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
import dev.engine_room.flywheel.api.layout.IntegerRepr;
import dev.engine_room.flywheel.api.layout.LayoutBuilder;
import dev.engine_room.flywheel.lib.instance.PosedInstance;
import dev.engine_room.flywheel.lib.instance.SimpleInstanceType;
import dev.engine_room.flywheel.lib.util.ResourceUtil;
import org.lwjgl.system.MemoryUtil;

public final class InstrumentTriangleInstance extends PosedInstance {
    public static final InstanceType<InstrumentTriangleInstance> TYPE =
            SimpleInstanceType.builder(InstrumentTriangleInstance::new)
                    .layout(
                            LayoutBuilder.create()
                                    .vector("color", FloatRepr.NORMALIZED_UNSIGNED_BYTE, 4)
                                    .vector("overlay", IntegerRepr.SHORT, 2)
                                    .vector("light", FloatRepr.UNSIGNED_SHORT, 2)
                                    .matrix("pose", FloatRepr.FLOAT, 4)
                                    .matrix("normal", FloatRepr.FLOAT, 3)
                                    .vector("uvOrigin", FloatRepr.FLOAT, 2)
                                    .vector("uvU", FloatRepr.FLOAT, 2)
                                    .vector("uvV", FloatRepr.FLOAT, 2)
                                    .build())
                    .seed(pointer -> MemoryUtil.memSet(pointer, 0, 136))
                    .vertexShader(InstrumentCanvas.id("instance/instrument_triangle.vert"))
                    .cullShader(ResourceUtil.rl("instance/cull/posed.glsl"))
                    .build();

    public InstrumentTriangleInstance(
            InstanceType<? extends InstrumentTriangleInstance> type, InstanceHandle handle) {
        super(type, handle);
    }

    public void uv(float u, float v, float ux, float vx, float uy, float vy) {
        long pointer = slabPtr();
        MemoryUtil.memPutFloat(pointer + 112, u);
        MemoryUtil.memPutFloat(pointer + 116, v);
        MemoryUtil.memPutFloat(pointer + 120, ux);
        MemoryUtil.memPutFloat(pointer + 124, vx);
        MemoryUtil.memPutFloat(pointer + 128, uy);
        MemoryUtil.memPutFloat(pointer + 132, vy);
    }

    public static void initTypes() {}
}
