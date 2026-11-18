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

public final class DfcCoreEffectInstance extends AbstractInstance {
    public static final InstanceType<DfcCoreEffectInstance> FLARE = type("dfc_flare"),
            TUBE = type("dfc_tube");

    private static InstanceType<DfcCoreEffectInstance> type(String name) {
        return SimpleInstanceType.builder(DfcCoreEffectInstance::new)
                .layout(
                        LayoutBuilder.create()
                                .vector("color", FloatRepr.NORMALIZED_UNSIGNED_BYTE, 4)
                                .matrix("pose", FloatRepr.FLOAT, 4)
                                .vector("parameters", FloatRepr.FLOAT, 4)
                                .build())
                .seed(p -> MemoryUtil.memSet(p, 0, 84))
                .vertexShader(Identifier.parse("leafia:instance/" + name + ".vert"))
                .cullShader(Identifier.parse("leafia:instance/cull/" + name + ".glsl"))
                .build();
    }

    DfcCoreEffectInstance(
            InstanceType<? extends DfcCoreEffectInstance> type, InstanceHandle handle) {
        super(type, handle);
    }

    public void updatePose(Matrix4fc pose, int argb, float a, float b, float c, float d) {
        setVisible(true);
        long p = slabPtr();
        MemoryUtil.memPutInt(
                p,
                (argb >>> 16 & 255) | (argb & 0xFF00) | (argb & 255) << 16 | (argb & 0xFF000000));
        ExtraMemoryOps.putMatrix4f(p + 4, pose);
        MemoryUtil.memPutFloat(p + 68, a);
        MemoryUtil.memPutFloat(p + 72, b);
        MemoryUtil.memPutFloat(p + 76, c);
        MemoryUtil.memPutFloat(p + 80, d);
        setChanged();
    }

    public static void initTypes() {}
}
