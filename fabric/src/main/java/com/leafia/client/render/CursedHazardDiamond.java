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

import com.hbm.client.render.FlatCutout;
import com.hbm.inventory.fluid.HazardSymbol;
import com.hbm.render.util.Vertices;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class CursedHazardDiamond {
    public static final Identifier NUMBERS = Identifier.parse("leafia:textures/numbers.png");
    public static final Identifier DIAMOND =
            Identifier.parse("hbm:textures/models/misc/danger_diamond.png");
    public static final RenderType DIAMOND_TYPE = FlatCutout.culled(DIAMOND);
    private static final RenderType NUMBER_TYPE = FlatCutout.culled(NUMBERS);
    public static final float PIXEL = 1F / 64F, SCALE = 1F / 139F;
    public static final float WIDTH = 11.2F * SCALE, HEIGHT = 14F * SCALE;

    private CursedHazardDiamond() {}

    public static int length(int value) {
        return value > 0 ? (int) Math.log10(value) + 1 : 1;
    }

    public static int digit(int value, int index) {
        return value / (int) Math.pow(10, index) % 10;
    }

    public static float offset(int length, int index) {
        return -WIDTH * (length - 1) + index * WIDTH * 2;
    }

    public static void submit(
            PoseStack pose,
            SubmitNodeCollector collector,
            int light,
            int health,
            int flame,
            int react,
            HazardSymbol symbol) {
        collector.submitCustomGeometry(
                pose,
                DIAMOND_TYPE,
                (matrix, buffer) -> {
                    float pixel = 1F / 256F;
                    quad(
                            matrix,
                            buffer,
                            light,
                            -1,
                            0,
                            .5F,
                            -.5F,
                            .5F,
                            .5F,
                            -.5F,
                            .5F,
                            -.5F,
                            -.5F,
                            144 * pixel,
                            45 * pixel,
                            5 * pixel,
                            184 * pixel);
                    if (symbol != HazardSymbol.NONE) {
                        float size = 59F / 2F * SCALE, y = -33 * SCALE;
                        quad(
                                matrix,
                                buffer,
                                light,
                                -1,
                                .002F,
                                size + y,
                                -size,
                                size + y,
                                size,
                                -size + y,
                                size,
                                -size + y,
                                -size,
                                (symbol.cellX + 59) * pixel,
                                symbol.cellY * pixel,
                                symbol.cellX * pixel,
                                (symbol.cellY + 59) * pixel);
                    }
                });
        if (health < 0 && flame < 0 && react < 0) return;
        collector.submitCustomGeometry(
                pose,
                NUMBER_TYPE,
                (matrix, buffer) -> {
                    number(matrix, buffer, light, health, 33 * SCALE, 0);
                    number(matrix, buffer, light, flame, 0, 33 * SCALE);
                    number(matrix, buffer, light, react, -33 * SCALE, 0);
                });
    }

    private static void number(
            PoseStack.Pose pose, VertexConsumer output, int light, int value, float z, float y) {
        if (value < 0) return;
        int length = length(value);
        for (int index = 0; index < length; index++) {
            int x = digit(value, index) * 5;
            float offset = offset(length, index);
            quad(
                    pose,
                    output,
                    light,
                    0xff000000,
                    .002F,
                    HEIGHT + y,
                    -WIDTH + z + offset,
                    HEIGHT + y,
                    WIDTH + z + offset,
                    -HEIGHT + y,
                    WIDTH + z + offset,
                    -HEIGHT + y,
                    -WIDTH + z + offset,
                    (x + 4) * PIXEL,
                    0,
                    x * PIXEL,
                    5 * PIXEL);
        }
    }

    private static void quad(
            PoseStack.Pose pose,
            VertexConsumer output,
            int light,
            int color,
            float x,
            float y0,
            float z0,
            float y1,
            float z1,
            float y2,
            float z2,
            float y3,
            float z3,
            float right,
            float top,
            float left,
            float bottom) {
        vertex(pose, output, light, color, x, y0, z0, right, top);
        vertex(pose, output, light, color, x, y1, z1, left, top);
        vertex(pose, output, light, color, x, y2, z2, left, bottom);
        vertex(pose, output, light, color, x, y3, z3, right, bottom);
    }

    private static void vertex(
            PoseStack.Pose pose,
            VertexConsumer output,
            int light,
            int color,
            float x,
            float y,
            float z,
            float u,
            float v) {
        Vertices.emit(output, pose, x, y, z, color, u, v, light, 1, 0, 0);
    }
}
