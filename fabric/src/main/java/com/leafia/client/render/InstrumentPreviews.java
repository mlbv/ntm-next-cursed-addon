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

import com.leafia.control.Control;
import com.leafia.control.PanelLayout;
import com.leafia.control.controls.*;
import com.leafia.control.controls.DialLarge;
import com.leafia.control.controls.DisplaySevenSeg;
import com.leafia.control.controls.DisplayText;
import com.leafia.control.controls.Drawing;
import com.leafia.control.controls.InstrumentValues;
import com.leafia.control.controls.Label;
import com.leafia.control.controls.MeterHorizontal;
import com.leafia.control.controls.MeterVertical;
import com.leafia.control.controls.NixieDisplay;
import com.leafia.control.controls.RBMKDisplay;
import com.leafia.control.controls.TextIndicator;
import com.leafia.control.graph.GraphControl;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class InstrumentPreviews {
    private static final String INTEGRATED = "textures/_integrated/control_panel/instruments/";

    private InstrumentPreviews() {}

    public static float[] box(Control control) {
        return PanelLayout.footprint(control).toArray();
    }

    public static Identifier texture(Control control) {
        String path =
                switch (control.registryName) {
                    case "button_push" -> "textures/models/control_panel/button_push_gui.png";
                    case "button_emergency_push" ->
                            "textures/models/control_panel/button_emergency_push_gui.png";
                    case "button_encased_push" ->
                            "textures/models/control_panel/button_encased_push_gui.png";
                    case "switch_toggle" -> "textures/models/control_panel/switch_toggle_gui.png";
                    case "switch_rotary_toggle" ->
                            "textures/models/control_panel/switch_rotary_toggle_gui.png";
                    case "slider_vertical" ->
                            "textures/models/control_panel/slider_vertical_gui.png";
                    case "knob_control" -> "textures/models/control_panel/knob_control_gui.png";
                    case "display_7seg", "display_text", "label" ->
                            "textures/models/control_panel/display_7seg_gui.png";
                    case "dial_square" -> "textures/models/control_panel/dial_square_gui.png";
                    case "dial_large" -> "textures/models/control_panel/dial_large_gui.png";
                    case "indicator_lamp", "indicator_lamp_rgb" ->
                            "textures/models/control_panel/indicator_lamp_gui.png";
                    case "leafia_nixie" -> INTEGRATED + "nixie.png";
                    case "leafia_sbswitch" -> INTEGRATED + "starboundswitchlol.png";
                    case "leafia_sbbutton" -> INTEGRATED + "starboundbuttonlol.png";
                    case "leafia_textindicator" -> INTEGRATED + "textindicator.png";
                    case "leafia_rbmk" -> INTEGRATED + "rbmk.png";
                    case "leafia_meter_v" ->
                            INTEGRATED
                                    + "meter_vertical_"
                                    + ((MeterVertical) control).needleOffset
                                    + ".png";
                    case "leafia_lever_h" -> INTEGRATED + "lever_horizontal.png";
                    case "leafia_lever_v" -> INTEGRATED + "lever_vertical.png";
                    case "leafia_graph", "leafia_meter_h", "leafia_drawing_box" ->
                            "textures/solid.png";
                    default ->
                            throw new IllegalArgumentException(
                                    "Unknown instrument preview: " + control.registryName);
                };
        return InstrumentCanvas.id(path);
    }

    public static void draw(
            Control control,
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height,
            boolean selected) {
        if (control instanceof Label label && label.text.isEmpty()) return;
        float tint = selected ? .8F : 1;
        int color = InstrumentCanvas.packColor(1, tint, 1, 1);
        if (control instanceof GraphControl graph) {
            graph(graph, graphics, x, y, width, height, tint);
            return;
        }
        if (control instanceof Drawing drawing) {
            procedural(
                    control,
                    graphics,
                    x,
                    y,
                    width / drawing.width(),
                    height / drawing.height(),
                    tint);
            return;
        }
        if (control instanceof MeterHorizontal meter) {
            procedural(control, graphics, x, y, width / (float) meter.length(), height, tint);
            return;
        }
        if (control instanceof Label || control instanceof DisplayText) {
            float[] box = box(control);
            float sx = width / (box[2] - box[0]), sy = height / (box[3] - box[1]);
            if (control instanceof DisplayText)
                quad(
                        graphics,
                        InstrumentCanvas.id("textures/misc/white.png"),
                        x,
                        y,
                        x + width,
                        y + height,
                        0,
                        0,
                        1,
                        1,
                        InstrumentCanvas.packColor(.2F, selected ? .1F : .2F, .2F, 1));
            String text =
                    control instanceof Label label
                            ? label.text
                            : control.getVar(InstrumentValues.TEXT).value();
            int rgb;
            if (control instanceof Label label)
                rgb =
                        InstrumentCanvas.packColor(
                                label.color[0],
                                label.color[1] * (selected ? .5F : 1),
                                label.color[2],
                                1);
            else
                rgb =
                        0xFF000000
                                | control.getVar(InstrumentValues.COLOR)
                                        .value()
                                        .getTextureDiffuseColor();
            float scale = control.getConfig(InstrumentValues.SCALE).value() / 500;
            graphics.enableScissor(x, y, x + width, y + height);
            graphics.pose().pushMatrix();
            graphics.pose()
                    .translate(
                            x + (control.posX() - box[0]) * sx, y + (control.posY() - box[1]) * sy);
            graphics.pose().scale(scale * sx, scale * sy);
            graphics.text(Minecraft.getInstance().font, text, 0, 0, rgb, false);
            graphics.pose().popMatrix();
            graphics.disableScissor();
            return;
        }
        if (control instanceof DisplaySevenSeg display) {
            for (int i = 0; i < display.digitCount(); i++)
                quad(
                        graphics,
                        texture(control),
                        x + width * i / (float) display.digitCount(),
                        y,
                        x + width * (i + 1) / (float) display.digitCount(),
                        y + height,
                        0,
                        0,
                        1,
                        1,
                        color);
        } else if (control instanceof NixieDisplay display) {
            float span = display.length() + .75F, pad = .375F / span * width, cell = width / span;
            quad(graphics, texture(control), x, y, x + pad, y + height, 0, 0, 4 / 18F, 1, color);
            quad(
                    graphics,
                    texture(control),
                    x + width - pad,
                    y,
                    x + width,
                    y + height,
                    1 - 4 / 18F,
                    0,
                    1,
                    1,
                    color);
            for (int i = 0; i < display.length(); i++) {
                float start =
                        display.length() == 1
                                ? x + pad
                                : x + pad + (width - 2 * pad - cell) * i / (display.length() - 1F);
                quad(
                        graphics,
                        texture(control),
                        start,
                        y,
                        start + cell,
                        y + height,
                        4 / 18F,
                        0,
                        1 - 4 / 18F,
                        1,
                        color);
            }
        } else if (control instanceof RBMKDisplay display) {
            quad(
                    graphics,
                    texture(control),
                    x,
                    y,
                    x + width,
                    y + height,
                    display.offsetU / 2F,
                    display.offsetV / 2F,
                    display.width() / 2F + display.offsetU / 2F,
                    display.height() / 2F + display.offsetV / 2F,
                    color);
            line(graphics, x, y, x + width, y, -1);
            line(graphics, x + width, y, x + width, y + height, -1);
            line(graphics, x + width, y + height, x, y + height, -1);
            line(graphics, x, y + height, x, y, -1);
        } else {
            quad(
                    graphics,
                    texture(control),
                    x,
                    y,
                    x + width,
                    y + height,
                    0,
                    0,
                    1,
                    control instanceof DialLarge ? .5F : 1,
                    color);
            if (control instanceof TextIndicator indicator) {
                float[] box = box(control);
                float sx = width / (box[2] - box[0]), sy = height / (box[3] - box[1]);
                graphics.enableScissor(x, y, x + width, y + height);
                graphics.pose().pushMatrix();
                graphics.pose().translate(x + width / 2F, y + height / 2F);
                graphics.pose().scale(.075F * sx, .075F * sy);
                var font = Minecraft.getInstance().font;
                graphics.text(
                        font,
                        indicator.text,
                        -font.width(indicator.text) / 2,
                        -7 / 2,
                        0xFF4A4A4A,
                        false);
                graphics.pose().popMatrix();
                graphics.disableScissor();
            }
        }
    }

    private static void procedural(
            Control control,
            GuiGraphicsExtractor graphics,
            float x,
            float y,
            float sx,
            float sy,
            float tint) {
        var frame = InstrumentDraws.preview(control, tint);
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(sx, sy);
        for (var draw : frame.meshes()) {
            float[] source = draw.vertices();
            float[] points = new float[source.length / 8 * 4];
            for (int i = 0; i < source.length; i += 8) {
                var p =
                        draw.pose()
                                .transformPosition(
                                        new Vector3f(source[i], source[i + 1], source[i + 2]));
                int at = i / 8 * 4;
                points[at] = p.x;
                points[at + 1] = p.y;
                points[at + 2] = source[i + 3];
                points[at + 3] = source[i + 4];
            }
            surface(graphics, draw.surface().texture(), points, draw.color());
        }
        for (var text : frame.texts()) {
            var m = text.pose();
            graphics.pose().pushMatrix();
            graphics.pose()
                    .mul(new Matrix3x2f(m.m00(), m.m01(), m.m10(), m.m11(), m.m30(), m.m31()));
            graphics.text(
                    Minecraft.getInstance().font,
                    text.text(),
                    (int) text.x(),
                    (int) text.y(),
                    text.color(),
                    false);
            graphics.pose().popMatrix();
        }
        graphics.pose().popMatrix();
    }

    private static void graph(
            GraphControl graph,
            GuiGraphicsExtractor graphics,
            float x,
            float y,
            float w,
            float h,
            float tint) {
        var white = InstrumentCanvas.id("textures/solid.png");
        quad(
                graphics,
                white,
                x,
                y,
                x + w,
                y + h,
                0,
                0,
                1,
                1,
                InstrumentCanvas.packColor(.25F, .25F * tint, .25F, 1));
        float insetX = w * .1F / (graph.getWidth() + .2F),
                insetY = h * .1F / (graph.getHeight() + .2F);
        x += insetX;
        y += insetY;
        w -= 2 * insetX;
        h -= 2 * insetY;
        var skin = graph.getSkin();
        quad(graphics, white, x, y, x + w, y + h, 0, 0, 1, 1, tinted(skin.bgColor, tint));
        float area = w * (graph.getWidth() - graph.getTextOffset()) / graph.getWidth();
        if (skin.hasGrid) {
            for (int i = 0; i < graph.getSegments(); i += graph.getVerticalLineSpan()) {
                float px =
                        x + (graph.getSegments() > 1 ? i / (graph.getSegments() - 1F) : 0) * area;
                line(graphics, px, y, px, y + h, tinted(skin.gridColor, tint));
            }
            for (int i = 0;
                    graph.getHorizontalLineDivision() > 0 && i <= graph.getHorizontalLineDivision();
                    i++) {
                float py = y + h * i / graph.getHorizontalLineDivision();
                line(graphics, x, py, x + area, py, tinted(skin.gridColor, tint));
            }
        }
        float[] points = {0, .5F, .2F, .5F, .4F, 1, .6F, 0, .8F, .5F, 1, .5F};
        int color =
                InstrumentCanvas.packColor(
                        graph.getRed() / 255,
                        graph.getGreen() / 255 * tint,
                        graph.getBlue() / 255,
                        1);
        for (int i = 0; i < points.length - 2; i += 2)
            line(
                    graphics,
                    x + points[i] * area,
                    y + points[i + 1] * h,
                    x + points[i + 2] * area,
                    y + points[i + 3] * h,
                    color);
    }

    private static int tinted(int color, float tint) {
        return InstrumentCanvas.packColor(
                (color >> 16 & 255) / 255F,
                (color >> 8 & 255) / 255F * tint,
                (color & 255) / 255F,
                1);
    }

    private static void quad(
            GuiGraphicsExtractor graphics,
            Identifier texture,
            float x0,
            float y0,
            float x1,
            float y1,
            float u0,
            float v0,
            float u1,
            float v1,
            int color) {
        surface(
                graphics,
                texture,
                new float[] {x0, y0, u0, v0, x0, y1, u0, v1, x1, y1, u1, v1, x1, y0, u1, v0},
                color);
    }

    private static void line(
            GuiGraphicsExtractor graphics, float x0, float y0, float x1, float y1, int color) {
        var a = graphics.pose().transformPosition(x0, y0, new Vector2f());
        var b = graphics.pose().transformPosition(x1, y1, new Vector2f());
        float dx = b.x - a.x, dy = b.y - a.y, length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length == 0) return;
        float half = .5F / (float) Minecraft.getInstance().getWindow().getGuiScale(),
                nx = -dy / length * half,
                ny = dx / length * half;
        var pose = new Matrix3x2f();
        surface(
                graphics,
                InstrumentCanvas.id("textures/solid.png"),
                new float[] {
                    a.x - nx, a.y - ny, 0, 0, a.x + nx, a.y + ny, 0, 0, b.x + nx, b.y + ny, 0, 0,
                    b.x - nx, b.y - ny, 0, 0
                },
                color,
                pose);
    }

    private static void surface(
            GuiGraphicsExtractor graphics, Identifier texture, float[] points, int color) {
        surface(graphics, texture, points, color, new Matrix3x2f(graphics.pose()));
    }

    private static void surface(
            GuiGraphicsExtractor graphics,
            Identifier texture,
            float[] points,
            int color,
            Matrix3x2fc pose) {
        var sheet = Minecraft.getInstance().getTextureManager().getTexture(texture);
        float minX = Float.POSITIVE_INFINITY,
                minY = minX,
                maxX = Float.NEGATIVE_INFINITY,
                maxY = maxX;
        for (int i = 0; i < points.length; i += 4) {
            var p = pose.transformPosition(points[i], points[i + 1], new Vector2f());
            minX = Math.min(minX, p.x);
            minY = Math.min(minY, p.y);
            maxX = Math.max(maxX, p.x);
            maxY = Math.max(maxY, p.y);
        }
        var bounds =
                new ScreenRectangle(
                        (int) Math.floor(minX),
                        (int) Math.floor(minY),
                        (int) Math.ceil(maxX) - (int) Math.floor(minX),
                        (int) Math.ceil(maxY) - (int) Math.floor(minY));
        var scissor = graphics.scissorStack.peek();
        graphics.guiRenderState.addGuiElement(
                new Surface(
                        pose,
                        TextureSetup.singleTexture(sheet.getTextureView(), sheet.getSampler()),
                        points,
                        color,
                        scissor,
                        scissor == null ? bounds : bounds.intersection(scissor)));
    }

    private record Surface(
            Matrix3x2fc pose,
            TextureSetup textureSetup,
            float[] points,
            int color,
            @Nullable ScreenRectangle scissorArea,
            @Nullable ScreenRectangle bounds)
            implements GuiElementRenderState {
        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI_TEXTURED;
        }

        @Override
        public void buildVertices(VertexConsumer output) {
            for (int i = 0; i < points.length; i += 4)
                output.addVertexWith2DPose(pose, points[i], points[i + 1])
                        .setUv(points[i + 2], points[i + 3])
                        .setColor(color);
        }
    }
}
