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

package com.leafia.client.render.flywheel;

import com.hbm.client.render.flywheel.EffectVisuals;
import com.hbm.client.render.flywheel.LightBounds;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.hbm.client.render.flywheel.WorldText;
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import com.leafia.client.render.InstrumentCanvas;
import com.leafia.client.render.InstrumentFrames;
import com.leafia.client.render.InstrumentTriangleInstance;
import com.leafia.control.controls.RBMKDisplay;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Transparency;
import dev.engine_room.flywheel.api.material.WriteMask;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visual.ShaderLightVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.PosedInstance;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.LightShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.material.SimpleMaterialShaders;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import dev.engine_room.flywheel.lib.util.ResourceUtil;
import dev.engine_room.flywheel.lib.util.ShaderWarmupRegistry;
import dev.engine_room.flywheel.lib.visual.AbstractDynamicExtentBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class ControlPanelVisual
        extends AbstractDynamicExtentBlockEntityVisual<ControlPanelBlockEntity>
        implements ShaderLightVisual, CulledDynamicVisual {
    private record ModelKey(String source, InstrumentCanvas.Surface surface, float[] vertices) {
        @Override
        public boolean equals(Object other) {
            return other instanceof ModelKey key
                    && source.equals(key.source)
                    && surface.equals(key.surface);
        }

        @Override
        public int hashCode() {
            return 31 * source.hashCode() + surface.hashCode();
        }
    }

    private record Draw(ModelKey key, PosedInstance instance, boolean crumbling) {}

    private record Label(WorldText text, boolean additive, boolean fullBright) {}

    private static final float[] TRIANGLE = {
        0, 0, 0, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0, 1, 0, 0, 1, 0, 0,
        1
    };
    private static final RendererReloadCache<ModelKey, Model> MODELS =
            new RendererReloadCache<>(ControlPanelVisual::model);
    private final ArrayList<Draw> draws = new ArrayList<>();
    private final ArrayList<Label> labels = new ArrayList<>();
    private volatile InstrumentCanvas.Frame captured;
    private InstrumentCanvas.Frame applied;
    private InstrumentCanvas.Mesh[] appliedMeshes = new InstrumentCanvas.Mesh[0];
    private int[] meshStarts = new int[0];
    private int[] meshDrawCounts = new int[0];
    private volatile long requestedRevision = Long.MIN_VALUE;
    private long requestedTick = Long.MIN_VALUE;
    private volatile boolean remote;
    private volatile boolean deleted;
    private @Nullable AABB lastLightBounds;
    private final Matrix4f world = new Matrix4f();

    public ControlPanelVisual(
            VisualizationContext context, ControlPanelBlockEntity entity, float partial) {
        super(context, entity, partial);
        request();
    }

    private static Model model(ModelKey key) {
        var surface = key.surface();
        var material =
                material(
                                surface.blend(),
                                surface.lighting(),
                                surface.depthWrite(),
                                surface.text(),
                                surface.grayscale())
                        .texture(surface.texture())
                        .build();
        return MeshPart.create(PackedQuadMesh.of(key.vertices(), null, null), material).model();
    }

    public static void registerWarmupVariants() {
        for (InstrumentCanvas.Blend blend : InstrumentCanvas.Blend.values()) {
            ShaderWarmupRegistry.register(material(blend, false, true, false, false).variant());
            for (boolean grayscale : new boolean[] {false, true})
                ShaderWarmupRegistry.register(
                        material(blend, false, true, true, grayscale).variant());
        }
    }

    private static SimpleMaterial.Builder material(
            InstrumentCanvas.Blend blend,
            boolean lighting,
            boolean depthWrite,
            boolean text,
            boolean grayscale) {
        var builder =
                SimpleMaterial.builder()
                        .mipmap(false)
                        .useOverlay(false)
                        .light(LightShaders.SMOOTH)
                        .ambientOcclusion(false)
                        .cutout(CutoutShaders.ONE_TENTH)
                        .cardinalLightingMode(
                                lighting ? CardinalLightingMode.CHUNK : CardinalLightingMode.OFF)
                        .backfaceCulling(true);
        if (blend == InstrumentCanvas.Blend.ADDITIVE) builder.fog(EffectVisuals.FADE);
        if (text) {
            builder.backfaceCulling(false)
                    .transparency(
                            blend == InstrumentCanvas.Blend.ADDITIVE
                                    ? Transparency.ORDER_INDEPENDENT_ADDITIVE
                                    : Transparency.TRANSLUCENT)
                    .writeMask(depthWrite ? WriteMask.COLOR_DEPTH : WriteMask.COLOR);
            if (blend == InstrumentCanvas.Blend.ADDITIVE) builder.cutout(CutoutShaders.OFF);
            if (grayscale)
                builder.shaders(
                        new SimpleMaterialShaders(
                                ResourceUtil.rl("material/default.vert"),
                                ResourceUtil.rl("material/nametag.frag")));
        } else if (blend == InstrumentCanvas.Blend.ALPHA)
            builder.transparency(Transparency.ORDER_INDEPENDENT).writeMask(WriteMask.COLOR);
        else if (blend == InstrumentCanvas.Blend.ADDITIVE)
            builder.transparency(Transparency.ORDER_INDEPENDENT_ADDITIVE)
                    .writeMask(WriteMask.COLOR);
        else builder.writeMask(depthWrite ? WriteMask.COLOR_DEPTH : WriteMask.COLOR);
        return builder;
    }

    private void request() {
        long revision = blockEntity.clientRevision();
        long tick = GameTime.ticks();
        if (revision == requestedRevision && (!remote || tick == requestedTick)) return;
        requestedRevision = revision;
        requestedTick = tick;
        Minecraft.getInstance()
                .execute(
                        () -> {
                            if (!deleted) {
                                remote =
                                        blockEntity.panel().controls.stream()
                                                .anyMatch(
                                                        control -> control instanceof RBMKDisplay);
                                captured = InstrumentFrames.current(blockEntity);
                            }
                        });
    }

    @Override
    public void frame(Context context) {
        request();
        var frame = captured;
        if (frame == null) return;
        if (applied != frame) {
            apply(frame);
            applied = frame;
            refreshVisibleBounds();
        }
        for (int i = 0; i < labels.size(); i++)
            labels.get(i)
                    .text()
                    .write(
                            world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                                    .mul(frame.texts().get(i).pose()));
    }

    @Override
    public void beforeFrame() {
        request();
        if (captured != applied) refreshVisibleBounds();
        lastLightBounds =
                LightBounds.sections(
                        lightSections, getRenderBoundingBox().inflate(1), lastLightBounds);
    }

    private void apply(InstrumentCanvas.Frame frame) {
        int count = frame.meshes().size();
        if (appliedMeshes.length < count) {
            int capacity = Math.max(count, appliedMeshes.length * 2);
            appliedMeshes = Arrays.copyOf(appliedMeshes, capacity);
            meshStarts = Arrays.copyOf(meshStarts, capacity);
            meshDrawCounts = Arrays.copyOf(meshDrawCounts, capacity);
        }
        int index = 0, meshIndex = 0;
        for (var mesh : frame.meshes()) {
            if (mesh.fixed()) continue;
            if (appliedMeshes[meshIndex] == mesh && meshStarts[meshIndex] == index) {
                index += meshDrawCounts[meshIndex++];
                continue;
            }
            int first = index;
            if (!mesh.source().equals("procedural") && !mesh.source().endsWith("#clip")) {
                var key = new ModelKey(mesh.source(), mesh.surface(), mesh.vertices());
                var draw = draw(index++, key, false);
                world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                        .mul(mesh.pose());
                draw.instance().setTransform(world, world.normal(new Matrix3f()));
                write(draw.instance(), mesh);
            } else {
                float[] data = mesh.vertices();
                for (int q = 0; q < data.length; q += 32) {
                    index = triangle(index, mesh, q, q + 8, q + 16);
                    index = triangle(index, mesh, q, q + 16, q + 24);
                }
            }
            appliedMeshes[meshIndex] = mesh;
            meshStarts[meshIndex] = first;
            meshDrawCounts[meshIndex++] = index - first;
        }
        while (meshIndex < appliedMeshes.length) appliedMeshes[meshIndex++] = null;
        while (draws.size() > index) draws.removeLast().instance().delete();
        for (int i = 0; i < frame.texts().size(); i++) {
            var text = frame.texts().get(i);
            if (i < labels.size()
                    && (labels.get(i).additive() != text.additive()
                            || labels.get(i).fullBright() != text.fullBright())) {
                labels.get(i).text().delete();
                labels.set(i, label(text));
            } else if (i == labels.size()) labels.add(label(text));
            labels.get(i).text().set(text.text(), text.x(), text.y(), text.color());
        }
        while (labels.size() > frame.texts().size()) labels.removeLast().text().delete();
    }

    private Label label(InstrumentCanvas.Text text) {
        return new Label(
                new WorldText(
                        instancerProvider(),
                        text.additive() ? WorldText.Style.ADDITIVE : WorldText.Style.NORMAL,
                        text.fullBright()),
                text.additive(),
                text.fullBright());
    }

    private Draw draw(int index, ModelKey key, boolean triangle) {
        if (index < draws.size() && !draws.get(index).key().equals(key)) {
            draws.get(index).instance().delete();
            draws.set(index, create(key, triangle));
        } else if (index == draws.size()) draws.add(create(key, triangle));
        return draws.get(index);
    }

    private Draw create(ModelKey key, boolean triangle) {
        PosedInstance instance =
                triangle
                        ? instancerProvider()
                                .instancer(InstrumentTriangleInstance.TYPE, MODELS.get(key))
                                .createInstance()
                        : instancerProvider()
                                .instancer(InstanceTypes.POSED, MODELS.get(key))
                                .createInstance();
        return new Draw(
                key,
                instance,
                key.surface().blend() == InstrumentCanvas.Blend.OPAQUE
                        && !key.surface().fullBright());
    }

    private void write(PosedInstance instance, InstrumentCanvas.Mesh mesh) {
        instance.setVisible(true);
        instance.colorArgb(mesh.color())
                .light(mesh.surface().fullBright() ? LightCoordsUtil.FULL_BRIGHT : 0);
        instance.overlay(OverlayTexture.NO_OVERLAY);
        instance.setChanged();
    }

    private int triangle(int index, InstrumentCanvas.Mesh mesh, int a, int b, int c) {
        float[] v = mesh.vertices();
        var p0 = new Vector3f(v[a], v[a + 1], v[a + 2]);
        var u = new Vector3f(v[b], v[b + 1], v[b + 2]).sub(p0);
        var w = new Vector3f(v[c], v[c + 1], v[c + 2]).sub(p0);
        var cross = new Vector3f(u).cross(w);
        if (cross.lengthSquared() == 0) return index;
        var key = new ModelKey("triangle", mesh.surface(), TRIANGLE);
        var draw = draw(index++, key, true);
        var instance = (InstrumentTriangleInstance) draw.instance();
        var local =
                new Matrix4f()
                        .m00(u.x)
                        .m01(u.y)
                        .m02(u.z)
                        .m10(w.x)
                        .m11(w.y)
                        .m12(w.z)
                        .m20(cross.x)
                        .m21(cross.y)
                        .m22(cross.z)
                        .m30(p0.x)
                        .m31(p0.y)
                        .m32(p0.z);
        world.translation(visualPos.getX(), visualPos.getY(), visualPos.getZ())
                .mul(mesh.pose())
                .mul(local);
        var normals =
                new Matrix3f()
                        .setColumn(0, new Vector3f(v[a + 5], v[a + 6], v[a + 7]))
                        .setColumn(1, new Vector3f(v[b + 5], v[b + 6], v[b + 7]))
                        .setColumn(2, new Vector3f(v[c + 5], v[c + 6], v[c + 7]));
        mesh.pose().normal(new Matrix3f()).mul(normals, normals);
        instance.setTransform(world, normals);
        instance.uv(
                v[a + 3],
                v[a + 4],
                v[b + 3] - v[a + 3],
                v[b + 4] - v[a + 4],
                v[c + 3] - v[a + 3],
                v[c + 4] - v[a + 4]);
        write(instance, mesh);
        return index;
    }

    @Override
    protected AABB getRenderBoundingBox() {
        var frame = captured;
        return frame == null ? new AABB(pos) : frame.bounds().move(pos);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> output) {
        for (var draw : draws) if (draw.crumbling()) output.accept(draw.instance());
    }

    @Override
    protected void _delete() {
        deleted = true;
        for (var draw : draws) draw.instance().delete();
        for (var label : labels) label.text().delete();
    }
}
