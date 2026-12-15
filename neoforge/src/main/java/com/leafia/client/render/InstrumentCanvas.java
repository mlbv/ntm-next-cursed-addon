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

import com.hbm.render.loader.GroupObject;
import com.hbm.render.loader.HFRWavefrontObject;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.gui.Font.GlyphVisitor;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3d;
import org.joml.Matrix4d;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4d;

public final class InstrumentCanvas {
    public enum Blend {
        OPAQUE,
        ALPHA,
        ADDITIVE
    }

    public record Surface(
            Identifier texture,
            Blend blend,
            boolean lighting,
            boolean fullBright,
            boolean depthWrite,
            boolean text,
            boolean grayscale) {}

    public record Mesh(
            float[] vertices,
            Matrix4f pose,
            Surface surface,
            int color,
            boolean fixed,
            String source,
            int order) {}

    public record Text(
            Component text,
            Matrix4f pose,
            float x,
            float y,
            int color,
            boolean additive,
            boolean fullBright,
            int order) {}

    public record Frame(List<Mesh> meshes, List<Text> texts, AABB bounds) {}

    private static final Identifier WHITE = id("textures/misc/white.png");
    private static final Map<Identifier, HFRWavefrontObject> MODELS = new ConcurrentHashMap<>();
    private final Accumulator output;
    final List<Mesh> meshes;
    final List<Text> texts;
    private final ArrayDeque<Matrix4d> stack = new ArrayDeque<>();
    private final List<Vector4d> planes = new ArrayList<>();
    private static final double[] EMPTY_VERTICES = new double[0];
    private double[] pending = EMPTY_VERTICES;
    private int pendingVertices;
    private final Matrix4d basis;
    private Matrix4d matrix;
    private Identifier texture = WHITE;
    private Blend blend = Blend.OPAQUE;
    private boolean textured = true, lighting = true, fullBright, depthWrite = true, fixed;
    private int color = -1;
    private boolean textSurface, grayscale;
    private Surface preparedSurface;
    private boolean fan;
    private final boolean staticOnly;
    private final boolean dynamicOnly;
    private String kind;
    private int drawOrder;

    void kind(String value) {
        kind = value;
    }

    void startOrder(int value) {
        drawOrder = value;
    }

    InstrumentCanvas(Matrix4d transform, boolean staticOnly) {
        this(transform, staticOnly, false, new Accumulator());
    }

    InstrumentCanvas(
            Matrix4d transform, boolean staticOnly, boolean dynamicOnly, Accumulator output) {
        basis = new Matrix4d(transform);
        matrix = new Matrix4d(transform);
        this.staticOnly = staticOnly;
        this.dynamicOnly = dynamicOnly;
        this.output = output;
        meshes = output.meshes;
        texts = output.texts;
        drawOrder = meshes.size() + texts.size();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("leafia", path);
    }

    public static void clearModels() {
        MODELS.clear();
    }

    public static void preloadModels(ResourceManager resources) {
        for (String name :
                List.of(
                        "button_push",
                        "button_emergency_push",
                        "button_encased_push",
                        "switch_toggle",
                        "switch_rotary_toggle",
                        "slider_vertical",
                        "knob_control",
                        "display_seven_seg",
                        "dial_large",
                        "dial_square",
                        "indicator_lamp"))
            preload(resources, id("models/control_panel/" + name + ".obj"));
        for (String name :
                List.of(
                        "nixie",
                        "starboundswitchlol",
                        "starboundbuttonlol",
                        "textindicator",
                        "meter_vertical",
                        "lever"))
            preload(resources, id("models/control_panel/instruments/" + name + ".obj"));
    }

    private static void preload(ResourceManager resources, Identifier id) {
        MODELS.put(id, new HFRWavefrontObject(resources, id));
    }

    public Frame finish() {
        return output.finish();
    }

    static Frame frame(List<Mesh> meshes, List<Text> texts) {
        var output = new Accumulator();
        for (var mesh : meshes) output.add(mesh);
        for (var text : texts) output.add(text);
        return output.finish();
    }

    static final class Accumulator {
        final List<Mesh> meshes = new ArrayList<>();
        final List<Text> texts = new ArrayList<>();
        private final Vector3f point = new Vector3f();
        private double minX, minY, minZ, maxX = 1, maxY = 1, maxZ = 1;

        void add(Mesh mesh) {
            meshes.add(mesh);
            var vertices = mesh.vertices();
            for (var index = 0; index < vertices.length; index += 8) {
                mesh.pose()
                        .transformPosition(
                                point.set(
                                        vertices[index], vertices[index + 1], vertices[index + 2]));
                include();
            }
        }

        void add(Text text) {
            texts.add(text);
            var font = Minecraft.getInstance().font;
            int width = font.width(text.text()), height = font.lineHeight;
            for (var x = 0; x < 2; x++)
                for (var y = 0; y < 2; y++) {
                    text.pose()
                            .transformPosition(
                                    point.set(text.x() + x * width, text.y() + y * height, 0));
                    include();
                }
        }

        private void include() {
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            minZ = Math.min(minZ, point.z);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
            maxZ = Math.max(maxZ, point.z);
        }

        Frame finish() {
            return new Frame(
                    List.copyOf(meshes),
                    List.copyOf(texts),
                    new AABB(minX, minY, minZ, maxX, maxY, maxZ));
        }
    }

    public void fixed(boolean value) {
        fixed = value;
    }

    public boolean staticOnly() {
        return staticOnly;
    }

    public void pushMatrix() {
        stack.push(new Matrix4d(matrix));
    }

    public void popMatrix() {
        matrix = stack.pop();
    }

    public void translate(double x, double y, double z) {
        matrix.translate(x, y, z);
    }

    public void scale(double value) {
        scale(value, value, value);
    }

    public void scale(double x, double y, double z) {
        matrix.scale(x, y, z);
    }

    public void rotate(double angle, double x, double y, double z) {
        matrix.rotate(Math.toRadians(angle), x, y, z);
    }

    public void color(float r, float g, float b) {
        color(r, g, b, 1);
    }

    public void color(float r, float g, float b, float a) {
        color = packColor(r, g, b, a);
    }

    public static int packColor(float r, float g, float b, float a) {
        return channel(a) << 24 | channel(r) << 16 | channel(g) << 8 | channel(b);
    }

    private static int channel(float value) {
        return Math.min(255, Math.max(0, (int) (value * 255)));
    }

    public void texture(Identifier value) {
        texture = value;
    }

    public void disableTexture2D() {
        textured = false;
    }

    public void enableTexture2D() {
        textured = true;
    }

    public void disableLighting() {
        lighting = false;
    }

    public void enableLighting() {
        lighting = true;
    }

    public void fullBright(boolean value) {
        fullBright = value;
    }

    public void depthMask(boolean value) {
        depthWrite = value;
    }

    public void blend(Blend value) {
        blend = value;
    }

    public void clearClip() {
        planes.clear();
    }

    public void clip(double x, double y, double z, double w) {
        planes.add(new Matrix4d(matrix).invert().transpose().transform(new Vector4d(x, y, z, w)));
    }

    private Surface surface() {
        Blend material =
                fixed && "NixieDisplay".equals(kind) && blend == Blend.ALPHA ? Blend.OPAQUE : blend;
        var selected = textured ? texture : WHITE;
        if (preparedSurface == null
                || !preparedSurface.texture().equals(selected)
                || preparedSurface.blend() != material
                || preparedSurface.lighting() != lighting
                || preparedSurface.fullBright() != fullBright
                || preparedSurface.depthWrite() != depthWrite
                || preparedSurface.text() != textSurface
                || preparedSurface.grayscale() != grayscale) {
            preparedSurface =
                    new Surface(
                            selected,
                            material,
                            lighting,
                            fullBright,
                            depthWrite,
                            textSurface,
                            grayscale);
        }
        return preparedSurface;
    }

    private HFRWavefrontObject resolveModel(Identifier id) {
        var object = MODELS.get(id);
        if (object == null) {
            if (staticOnly)
                throw new IllegalStateException("Instrument model was not preloaded: " + id);
            object =
                    MODELS.computeIfAbsent(
                            id,
                            key ->
                                    new HFRWavefrontObject(
                                            Minecraft.getInstance().getResourceManager(), key));
        }
        return object;
    }

    public Model model(String path) {
        return new Model(resolveModel(id(path)));
    }

    Matrix4d basis() {
        return new Matrix4d(basis);
    }

    void paint(Matrix4d pose, Surface material, int argb, boolean isFixed) {
        matrix.set(pose);
        texture = material.texture();
        blend = material.blend();
        lighting = material.lighting();
        fullBright = material.fullBright();
        depthWrite = material.depthWrite();
        textSurface = material.text();
        grayscale = material.grayscale();
        textured = true;
        color = argb;
        fixed = isFixed;
        planes.clear();
    }

    void clipAt(Matrix4d pose, double x, double y, double z, double w) {
        planes.add(new Matrix4d(pose).invert().transpose().transform(new Vector4d(x, y, z, w)));
    }

    void part(Identifier model, String member) {
        if (staticOnly && !fixed || dynamicOnly && fixed) return;
        var object = resolveModel(model);
        mesh(object.groups[object.partId(member)].quads(true), object.source + "#" + member);
    }

    void except(Identifier model, Set<String> excluded) {
        if (staticOnly && !fixed || dynamicOnly && fixed) return;
        var object = resolveModel(model);
        for (var group : object.groups)
            if (!excluded.contains(group.name))
                mesh(group.quads(true), object.source + "#" + group.name);
    }

    void geometry(float[] vertices) {
        mesh(vertices, "procedural");
    }

    public final class Model {
        private final HFRWavefrontObject object;

        private Model(HFRWavefrontObject object) {
            this.object = object;
        }

        public void renderPart(String name) {
            int index = object.partId(name);
            fixed = fixedPart(name);
            mesh(object.groups[index].quads(true), object.source + "#" + name);
        }

        public void renderAllExcept(String... names) {
            List<String> excluded = Arrays.asList(names);
            for (GroupObject group : object.groups)
                if (!excluded.contains(group.name)) {
                    fixed = fixedPart(group.name);
                    mesh(group.quads(true), object.source + "#" + group.name);
                }
        }
    }

    private boolean fixedPart(String name) {
        return switch (kind) {
            case "ButtonPush" -> name.equals("base") || name.equals("btn_base");
            case "ButtonEmergencyPush",
                    "ButtonEncasedPush",
                    "SwitchToggle",
                    "SwitchRotaryToggle",
                    "SliderVertical",
                    "KnobControl",
                    "DialLarge",
                    "DialSquare",
                    "IndicatorLamp" ->
                    name.equals("base");
            case "DisplaySevenSeg" -> name.equals("base") || name.equals("border");
            case "IndicatorLampRGB" ->
                    name.equals("base") || name.equals("lamp") && blend != Blend.ADDITIVE;
            case "LargeSwitch" -> !name.equals("Switch");
            case "LargeButton" -> !name.equals("Circle.001");
            case "LeverHorizontal", "LeverVertical" -> !name.equals("Lever");
            case "TextIndicator" -> !name.equals("Plane.001") || blend != Blend.ADDITIVE;
            case "MeterVertical" -> name.equals("Base") || name.equals("Needle");
            case "NixieDisplay" -> !name.equals("Tube") && !name.equals("ClipPlane");
            default -> throw new IllegalArgumentException("Unknown instrument mesh: " + kind);
        };
    }

    private void mesh(float[] vertices, String source) {
        if (staticOnly && !fixed || dynamicOnly && fixed) return;
        if (planes.isEmpty())
            output.add(
                    new Mesh(
                            vertices,
                            new Matrix4f(matrix),
                            surface(),
                            color,
                            fixed,
                            source,
                            drawOrder++));
        else {
            var normalMatrix = matrix.normal(new Matrix3d());
            var point = new Vector3d();
            var normal = new Vector3d();
            for (int q = 0; q < vertices.length; q += 32) {
                List<double[]> polygon = new ArrayList<>(4);
                for (int v = 0; v < 4; v++) {
                    int at = q + v * 8;
                    matrix.transformPosition(
                            point.set(vertices[at], vertices[at + 1], vertices[at + 2]));
                    normalMatrix
                            .transform(
                                    normal.set(
                                            vertices[at + 5], vertices[at + 6], vertices[at + 7]))
                            .normalize();
                    polygon.add(
                            new double[] {
                                point.x,
                                point.y,
                                point.z,
                                vertices[at + 3],
                                vertices[at + 4],
                                normal.x,
                                normal.y,
                                normal.z
                            });
                }
                for (Vector4d plane : planes) polygon = clip(polygon, plane);
                for (int v = 1; v + 1 < polygon.size(); v++) {
                    float[] triangle = new float[32];
                    double[][] corners = {
                        polygon.getFirst(), polygon.get(v), polygon.get(v + 1), polygon.get(v + 1)
                    };
                    for (int i = 0; i < 4; i++)
                        for (int j = 0; j < 8; j++) triangle[i * 8 + j] = (float) corners[i][j];
                    output.add(
                            new Mesh(
                                    triangle,
                                    new Matrix4f(),
                                    surface(),
                                    color,
                                    fixed,
                                    source + "#clip",
                                    drawOrder++));
                }
            }
        }
    }

    private static List<double[]> clip(List<double[]> input, Vector4d p) {
        List<double[]> output = new ArrayList<>();
        if (input.isEmpty()) return output;
        double[] a = input.getLast();
        double da = distance(a, p);
        for (double[] b : input) {
            double db = distance(b, p);
            if ((da >= 0) != (db >= 0)) {
                double t = da / (da - db);
                double[] intersection = new double[8];
                for (int i = 0; i < 8; i++) intersection[i] = a[i] + (b[i] - a[i]) * t;
                output.add(intersection);
            }
            if (db >= 0) output.add(b);
            a = b;
            da = db;
        }
        return output;
    }

    private static double distance(double[] v, Vector4d p) {
        return v[0] * p.x + v[1] * p.y + v[2] * p.z + p.w;
    }

    public void startDrawingQuads() {
        pendingVertices = 0;
        fan = false;
    }

    public void startFan() {
        pendingVertices = 0;
        fan = true;
    }

    public void addVertexWithUV(double x, double y, double z, double u, double v) {
        int at = pendingVertices++ * 8;
        if (at + 8 > pending.length)
            pending = Arrays.copyOf(pending, Math.max(32, Math.max(at + 8, pending.length * 2)));
        pending[at] = x;
        pending[at + 1] = y;
        pending[at + 2] = z;
        pending[at + 3] = u;
        pending[at + 4] = v;
        pending[at + 5] = 0;
        pending[at + 6] = 0;
        pending[at + 7] = 1;
    }

    public void draw() {
        if (fan) {
            for (var index = 1; index + 1 < pendingVertices; index++)
                emit(0, index, index + 1, index + 1);
        } else {
            if (pendingVertices % 4 != 0)
                throw new IllegalStateException("Incomplete instrument quad: " + pendingVertices);
            for (var index = 0; index < pendingVertices; index += 4)
                emit(index, index + 1, index + 2, index + 3);
        }
        pendingVertices = 0;
    }

    private void emit(int a, int b, int c, int d) {
        var data = new float[32];
        copyVertex(a, data, 0);
        copyVertex(b, data, 8);
        copyVertex(c, data, 16);
        copyVertex(d, data, 24);
        mesh(data, "procedural");
    }

    private void copyVertex(int source, float[] target, int at) {
        int start = source * 8;
        for (var component = 0; component < 8; component++)
            target[at + component] = (float) pending[start + component];
    }

    public void coloredQuad(double... values) {
        if (values.length != 24)
            throw new IllegalArgumentException("Expected four colored vertices");
        int previous = color;
        color = (int) values[5];
        startDrawingQuads();
        for (int i = 0; i < 24; i += 6)
            addVertexWithUV(values[i], values[i + 1], values[i + 2], values[i + 3], values[i + 4]);
        draw();
        color = previous;
    }

    public Font font() {
        return new Font();
    }

    public final class Font {
        public final int FONT_HEIGHT = staticOnly ? 0 : Minecraft.getInstance().font.lineHeight;
        private boolean unicode =
                !staticOnly && Minecraft.getInstance().options.forceUnicodeFont().get();

        public boolean getUnicodeFlag() {
            return unicode;
        }

        public void setUnicodeFlag(boolean value) {
            unicode = value;
        }

        private MutableComponent component(String text) {
            return Component.literal(text)
                    .withStyle(
                            Style.EMPTY.withFont(
                                    new FontDescription.Resource(
                                            unicode
                                                    ? Identifier.withDefaultNamespace("uniform")
                                                    : id("control_default"))));
        }

        public int getStringWidth(String text) {
            return staticOnly ? 0 : Minecraft.getInstance().font.width(component(text));
        }

        public void drawString(String text, float x, float y, int argb) {
            drawString(text, x, y, argb, false);
        }

        public void drawString(String text, float x, float y, int argb, boolean shadow) {
            if (staticOnly || text.isEmpty()) return;
            if (shadow)
                throw new IllegalArgumentException("Instrument text has no authored shadow");
            int rgba = (argb & 0xFC000000) == 0 ? argb | 0xFF000000 : argb;
            if (planes.isEmpty() && blend != Blend.ADDITIVE && depthWrite)
                output.add(
                        new Text(
                                component(text),
                                new Matrix4f(matrix),
                                x,
                                y,
                                rgba,
                                false,
                                fullBright,
                                drawOrder++));
            else clippedText(component(text), x, y, rgba);
        }

        public void drawSplitString(String text, int x, int y, int width, int argb) {
            if (staticOnly) return;
            int line = 0;
            for (var chars : Minecraft.getInstance().font.split(component(text), width)) {
                StringBuilder value = new StringBuilder();
                chars.accept(
                        (index, style, codepoint) -> {
                            value.appendCodePoint(codepoint);
                            return true;
                        });
                drawString(value.toString(), x, y + line++ * FONT_HEIGHT, argb);
            }
        }
    }

    private void clippedText(Component component, float x, float y, int argb) {
        Identifier savedTexture = texture;
        Blend savedBlend = blend;
        boolean savedLighting = lighting, savedFixed = fixed, savedDepth = depthWrite;
        texture = WHITE;
        lighting = false;
        fixed = false;
        textSurface = true;
        if (blend == Blend.OPAQUE) blend = Blend.ALPHA;
        Minecraft.getInstance()
                .font
                .prepareText(component.getVisualOrderText(), x, y, argb, false, false, 0)
                .visit(
                        new GlyphVisitor() {
                            @Override
                            public void acceptRenderable(TextRenderable glyph) {
                                var type = glyph.renderType(DisplayMode.NORMAL);
                                texture = type.state.textures.get("Sampler0").location();
                                grayscale = type.pipeline() == RenderPipelines.TEXT_GRAYSCALE;
                                var capture = new GlyphCapture();
                                glyph.render(
                                        new Matrix4f(),
                                        capture,
                                        LightCoordsUtil.FULL_BRIGHT,
                                        false);
                                capture.flush();
                            }
                        });
        texture = savedTexture;
        blend = savedBlend;
        lighting = savedLighting;
        fixed = savedFixed;
        depthWrite = savedDepth;
        textSurface = false;
        grayscale = false;
    }

    private final class GlyphCapture implements VertexConsumer {
        private final List<float[]> vertices = new ArrayList<>();
        private int glyphColor;

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            vertices.add(new float[] {x, y, z, 0, 0, 0, 0, 1});
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            glyphColor = a << 24 | r << 16 | g << 8 | b;
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            glyphColor = color;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            var vertex = vertices.getLast();
            vertex[3] = u;
            vertex[4] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float value) {
            return this;
        }

        void flush() {
            int savedColor = color;
            color = glyphColor;
            if (vertices.size() % 4 != 0)
                throw new IllegalStateException("Incomplete instrument glyph");
            for (int at = 0; at < vertices.size(); at += 4) {
                float[] quad = new float[32];
                for (int c = 0; c < 4; c++)
                    System.arraycopy(vertices.get(at + c), 0, quad, c * 8, 8);
                mesh(quad, "glyph#clip");
            }
            color = savedColor;
        }
    }
}
