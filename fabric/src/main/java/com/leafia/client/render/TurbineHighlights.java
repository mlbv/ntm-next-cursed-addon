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

import com.hbm.client.render.ParticleRenderTypes;
import com.hbm.render.util.Vertices;
import com.hbm.util.GameTime;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline.Builder;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;

public final class TurbineHighlights {
    private static final int RED = 0xffff0000;
    private static final RenderPipeline LINES =
            RenderPipeline.builder(ParticleRenderTypes.MATRICES_NO_FOG_SNIPPET)
                    .withLocation(Identifier.parse("leafia:pipeline/modular_turbine_error_lines"))
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withPrimitiveTopology(PrimitiveTopology.DEBUG_LINES)
                    .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
                    .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                    .withCull(false)
                    .build();
    private static final RenderType LINE_TYPE =
            RenderType.create(
                    "leafia_modular_turbine_error_lines",
                    RenderSetup.builder(LINES).createRenderSetup());
    private static final RenderPipeline TEXT = textPipeline(false), GRAYSCALE = textPipeline(true);
    private static final Map<Identifier, RenderType> textTypes = new HashMap<>(),
            grayscaleTypes = new HashMap<>();
    private static final ArrayList<Mark> marks = new ArrayList<>();
    private static ClientLevel world;

    private record Mark(Vec3[] lines, Vec3 label, long expires) {}

    private TurbineHighlights() {}

    private static RenderPipeline textPipeline(boolean grayscale) {
        Builder builder =
                RenderPipeline.builder(RenderPipelines.TEXT_SNIPPET)
                        .withLocation(
                                Identifier.parse(
                                        "leafia:pipeline/modular_turbine_error_text"
                                                + (grayscale ? "_grayscale" : "")))
                        .withVertexShader("core/text")
                        .withFragmentShader("core/text")
                        .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
                        .withShaderDefine("ALPHA_CUTOUT", 0F)
                        .withShaderDefine("IS_SEE_THROUGH")
                        .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                        .withCull(false);
        if (grayscale) builder.withShaderDefine("IS_GRAYSCALE");
        return builder.build();
    }

    public static void pipelines(Consumer<RenderPipeline> output) {
        output.accept(LINES);
        output.accept(TEXT);
        output.accept(GRAYSCALE);
    }

    public static void show(BlockPos first, BlockPos second) {
        var level = Minecraft.getInstance().level;
        if (level != world) {
            clear();
            world = level;
        }
        Vec3 a = Vec3.atCenterOf(first), b = Vec3.atCenterOf(second), ray = b.subtract(a);
        long expires = GameTime.millis(level) + 8000;
        marks.add(mark(a, ray, expires));
        marks.add(mark(b, Vec3.ZERO, expires));
    }

    private static Mark mark(Vec3 center, Vec3 ray, long expires) {
        var lines = new ArrayList<Vec3>();
        Vec3[] looks = {new Vec3(0, 0, -1), new Vec3(1, 0, 0), new Vec3(0, -1, 0)};
        Vec3[] ups = {new Vec3(0, 1, 0), new Vec3(0, 1, 0), new Vec3(0, 0, -1)};
        boolean longRay = ray.length() > Math.sqrt(3);
        for (int axis = 0; axis < 3; axis++) {
            Vec3 look = looks[axis], up = ups[axis], right = look.cross(up);
            for (int bits = 0; bits < 4; bits++) {
                int x = (bits >> 1) * 2 - 1, y = (bits & 1) * 2 - 1;
                for (int z = -1; z <= 1; z += 2)
                    lines.add(corner(center, right, up, look, x, y, z));
                if (longRay)
                    for (int z = -1; z <= 1; z += 2) {
                        lines.add(corner(center, right, up, look, x, y, z));
                        lines.add(center.add(ray));
                    }
            }
        }
        if (!longRay) {
            lines.add(center);
            lines.add(center.add(ray));
        }
        return new Mark(lines.toArray(Vec3[]::new), center.add(ray.scale(.41421D)), expires);
    }

    private static Vec3 corner(Vec3 center, Vec3 right, Vec3 up, Vec3 look, int x, int y, int z) {
        Vec3 point = right.scale(x).add(up.scale(y)).add(look.scale(z));
        return center.add(point.x / 2, point.y / 2, point.z / 2);
    }

    public static void submit(CameraRenderState camera, SubmitNodeCollector collector) {
        if (world != Minecraft.getInstance().level) {
            clear();
            return;
        }
        marks.removeIf(mark -> GameTime.now() >= mark.expires());
        if (marks.isEmpty()) return;
        var pose = new PoseStack();
        var font = Minecraft.getInstance().font;
        var output = collector.order(1000);
        Component label = Component.translatable("gui.leafia.modular_turbine.error");
        for (var mark : marks) {
            Vec3 view = camera.pos;
            output.submitCustomGeometry(
                    pose,
                    LINE_TYPE,
                    (matrix, buffer) -> {
                        for (Vec3 point : mark.lines())
                            Vertices.emit(
                                    buffer,
                                    matrix,
                                    (float) (point.x - view.x),
                                    (float) (point.y - view.y),
                                    (float) (point.z - view.z),
                                    RED);
                    });
            pose.pushPose();
            pose.translate(
                    mark.label().x - view.x, mark.label().y - view.y, mark.label().z - view.z);
            pose.rotate((Quaternionfc) Axis.YP.rotationDegrees(-camera.yRot));
            pose.rotate((Quaternionfc) Axis.XP.rotationDegrees(camera.xRot));
            pose.scale(-1, -1, 1);
            pose.scale(1 / 32F, 1 / 32F, 1 / 32F);
            pose.translate(-font.width(label) / 2D, -3.5D, 0);
            font.prepareText(label.getVisualOrderText(), 0, 0, RED, false, false, 0)
                    .visit(
                            new Font.GlyphVisitor() {
                                @Override
                                public void acceptRenderable(TextRenderable glyph) {
                                    RenderType vanilla = glyph.renderType(Font.DisplayMode.NORMAL);
                                    boolean gray =
                                            vanilla.pipeline() == RenderPipelines.TEXT_GRAYSCALE;
                                    Identifier sheet =
                                            vanilla.state.textures.get("Sampler0").location();
                                    RenderType type =
                                            (gray ? grayscaleTypes : textTypes)
                                                    .computeIfAbsent(
                                                            sheet,
                                                            id ->
                                                                    RenderType.create(
                                                                            "leafia_modular_turbine_error_text",
                                                                            RenderSetup.builder(
                                                                                            gray
                                                                                                    ? GRAYSCALE
                                                                                                    : TEXT)
                                                                                    .withTexture(
                                                                                            "Sampler0",
                                                                                            id)
                                                                                    .createRenderSetup()));
                                    output.submitCustomGeometry(
                                            pose,
                                            type,
                                            (matrix, buffer) ->
                                                    glyph.render(
                                                            matrix.pose(),
                                                            buffer,
                                                            LightCoordsUtil.FULL_BRIGHT,
                                                            false));
                                }
                            });
            pose.popPose();
        }
    }

    public static void clear() {
        marks.clear();
        world = null;
    }

    public static void reload() {
        textTypes.clear();
        grayscaleTypes.clear();
    }
}
