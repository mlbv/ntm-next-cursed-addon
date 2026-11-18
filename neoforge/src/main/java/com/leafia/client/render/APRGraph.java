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

import com.hbm.render.util.Vertices;
import com.leafia.blockentity.machine.apr.APRCoreBlockEntity;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

public final class APRGraph {
    private APRGraph() {}

    public static void draw(GuiGraphicsExtractor graphics, Font font, APRCoreBlockEntity core) {
        graphics.enableScissor(9, 84, 59, 109);
        graphics.pose().pushMatrix();
        graphics.pose().translate(9, 84).scale(.25F, .25F);
        int segments = 9 + core.chamberCount() * 15;
        float[] points = new float[segments * 4];
        int[] colors = new int[segments];
        int line = 0;
        for (int division = 0; division <= 8; division++) {
            float y = 92 * (1 - division / 8F) + 4;
            String value = Integer.toString(8192 * division / 8);
            int at = line * 4;
            points[at] = font.width(value) + 1;
            points[at + 1] = y;
            points[at + 2] = 200;
            points[at + 3] = y;
            colors[line++] = 0xFF202020;
            graphics.pose().pushMatrix();
            graphics.pose().translate(0, y - 3.5F);
            graphics.text(font, value, 0, 0, 0xFF3F3F3F, false);
            graphics.pose().popMatrix();
        }
        for (int chamber = 0; chamber < core.chamberCount(); chamber++)
            for (int sample = 1; sample < 16; sample++) {
                int at = line * 4;
                points[at] = (sample - 1) / 15F * 200;
                points[at + 1] = (float) ((1 - core.graph(chamber, sample - 1) / 8192D) * 92 + 4);
                points[at + 2] = sample / 15F * 200;
                points[at + 3] = (float) ((1 - core.graph(chamber, sample) / 8192D) * 92 + 4);
                colors[line++] = chamber == core.page() ? 0xFF00FF00 : 0x6600FF00;
            }
        float halfWidth = 2F / Minecraft.getInstance().getWindow().getGuiScale();
        var pose = new Matrix3x2f(graphics.pose());
        var scissor = graphics.scissorStack.peek();
        graphics.guiRenderState.addGuiElement(
                new Lines(pose, points, colors, halfWidth, scissor, scissor));
        graphics.pose().popMatrix();
        graphics.disableScissor();
    }

    private record Lines(
            Matrix3x2fc pose,
            float[] points,
            int[] colors,
            float halfWidth,
            @Nullable ScreenRectangle scissorArea,
            @Nullable ScreenRectangle bounds)
            implements GuiElementRenderState {
        @Override
        public void buildVertices(VertexConsumer vertices) {
            for (int line = 0; line < colors.length; line++) {
                int at = line * 4;
                float x0 = points[at],
                        y0 = points[at + 1],
                        x1 = points[at + 2],
                        y1 = points[at + 3],
                        dx = x1 - x0,
                        dy = y1 - y0,
                        length = (float) Math.sqrt(dx * dx + dy * dy);
                float nx = -dy / length * halfWidth, ny = dx / length * halfWidth;
                Vertices.emit(vertices, pose, x0 - nx, y0 - ny, colors[line]);
                Vertices.emit(vertices, pose, x0 + nx, y0 + ny, colors[line]);
                Vertices.emit(vertices, pose, x1 + nx, y1 + ny, colors[line]);
                Vertices.emit(vertices, pose, x1 - nx, y1 - ny, colors[line]);
            }
        }

        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }
    }
}
