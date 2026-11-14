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
import dev.engine_room.flywheel.lib.instance.AbstractInstance;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.instance.SimpleInstanceType;
import dev.engine_room.flywheel.lib.util.ExtraMemoryOps;
import dev.engine_room.flywheel.lib.util.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryUtil;

public final class SourceFloatTintInstance extends AbstractInstance implements FlatLit {
    private static final int COLOR = 0, OVERLAY = 16, LIGHT = 20, POSE = 24, SIZE = 88;
    public static final InstanceType<SourceFloatTintInstance> TYPE =
            SimpleInstanceType.builder(SourceFloatTintInstance::new)
                    .layout(
                            LayoutBuilder.create()
                                    .vector("color", FloatRepr.FLOAT, 4)
                                    .vector("overlay", IntegerRepr.SHORT, 2)
                                    .vector("light", FloatRepr.UNSIGNED_SHORT, 2)
                                    .matrix("pose", FloatRepr.FLOAT, 4)
                                    .build())
                    .seed(SourceFloatTintInstance::seed)
                    .vertexShader(Identifier.parse("flywheel:instance/transformed.vert"))
                    .cullShader(Identifier.parse("flywheel:instance/cull/transformed.glsl"))
                    .build();

    public SourceFloatTintInstance(
            InstanceType<? extends SourceFloatTintInstance> type, InstanceHandle handle) {
        super(type, handle);
    }

    private static void seed(long pointer) {
        MemoryUtil.memSet(pointer, 0, SIZE);
        for (int channel = 0; channel < 4; channel++)
            MemoryUtil.memPutFloat(pointer + COLOR + channel * 4, 1);
        ExtraMemoryOps.put2x16(pointer + OVERLAY, OverlayTexture.NO_OVERLAY);
        for (int diagonal = 0; diagonal < 4; diagonal++)
            MemoryUtil.memPutFloat(pointer + POSE + diagonal * 20, 1);
    }

    public SourceFloatTintInstance setTransform(Matrix4fc pose) {
        ExtraMemoryOps.putMatrix4f(slabPtr() + POSE, pose);
        return this;
    }

    public SourceFloatTintInstance color(float red, float green, float blue, float alpha) {
        long pointer = slabPtr() + COLOR;
        MemoryUtil.memPutFloat(pointer, red);
        MemoryUtil.memPutFloat(pointer + 4, green);
        MemoryUtil.memPutFloat(pointer + 8, blue);
        MemoryUtil.memPutFloat(pointer + 12, alpha);
        return this;
    }

    @Override
    public SourceFloatTintInstance light(int packed) {
        ExtraMemoryOps.put2x16(slabPtr() + LIGHT, packed);
        return this;
    }

    public static void initTypes() {}
}
