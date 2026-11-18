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

import dev.engine_room.flywheel.api.instance.*;
import dev.engine_room.flywheel.api.layout.*;
import dev.engine_room.flywheel.lib.instance.*;
import dev.engine_room.flywheel.lib.util.ExtraMemoryOps;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryUtil;

public final class DfcFloatColorInstance extends AbstractInstance {
    public static final InstanceType<DfcFloatColorInstance> TYPE =
            SimpleInstanceType.builder(DfcFloatColorInstance::new)
                    .layout(
                            LayoutBuilder.create()
                                    .vector("color", FloatRepr.FLOAT, 4)
                                    .matrix("pose", FloatRepr.FLOAT, 4)
                                    .build())
                    .seed(p -> MemoryUtil.memSet(p, 0, 80))
                    .vertexShader(Identifier.parse("leafia:instance/dfc_float_color.vert"))
                    .cullShader(Identifier.parse("leafia:instance/cull/dfc_flare.glsl"))
                    .build();

    DfcFloatColorInstance(
            InstanceType<? extends DfcFloatColorInstance> type, InstanceHandle handle) {
        super(type, handle);
    }

    public void updatePose(Matrix4fc pose, float r, float g, float b, float a) {
        setVisible(true);
        long p = slabPtr();
        MemoryUtil.memPutFloat(p, r);
        MemoryUtil.memPutFloat(p + 4, g);
        MemoryUtil.memPutFloat(p + 8, b);
        MemoryUtil.memPutFloat(p + 12, a);
        ExtraMemoryOps.putMatrix4f(p + 16, pose);
        setChanged();
    }

    public static void initTypes() {}
}
