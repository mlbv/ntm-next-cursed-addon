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

import com.hbm.client.model.PaddedSpriteContents;
import com.hbm.client.model.QuadLighting;
import com.mojang.blaze3d.platform.Transparency;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadAtlas;
import net.fabricmc.fabric.api.client.renderer.v1.model.MeshQuadCollection;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import org.joml.Matrix3f;
import org.joml.Vector3f;

public final class InstrumentStaticModels {
    private InstrumentStaticModels() {}

    public static BlockStateModelPart bake(InstrumentCanvas.Frame frame, Material.Baked particle) {
        var mesh = Renderer.get().mutableMesh();
        var emitter = mesh.emitter();
        for (var draw : frame.meshes()) {
            if (!draw.fixed()) continue;
            if (draw.surface().blend() != InstrumentCanvas.Blend.OPAQUE)
                throw new IllegalStateException(
                        "Blended surface cannot join static panel: " + draw.source());
            String texture = draw.surface().texture().getPath();
            var spriteId =
                    draw.surface().texture().withPath(texture.substring(9, texture.length() - 4));
            var sprite =
                    Minecraft.getInstance()
                            .getAtlasManager()
                            .get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, spriteId));
            float uScale =
                    sprite.contents() instanceof PaddedSpriteContents padded ? padded.uScale() : 1;
            float vScale =
                    sprite.contents() instanceof PaddedSpriteContents padded ? padded.vScale() : 1;
            var material = new Material.Baked(sprite, false);
            var info =
                    QuadLighting.copy(
                            BakedQuad.MaterialInfo.of(
                                    material,
                                    Transparency.TRANSPARENT,
                                    -1,
                                    draw.surface().lighting() ? null : Direction.UP,
                                    draw.surface().fullBright() ? 15 : 0),
                            QuadLighting.OWN_BLOCK,
                            false);
            var normalMatrix = draw.pose().normal(new Matrix3f());
            float[] vertices = draw.vertices();
            for (int at = 0; at < vertices.length; at += 32)
                for (float[] quad : tiles(vertices, at)) {
                    var positions = new Vector3f[4];
                    var normals = new Vector3f[4];
                    long[] uv = new long[4];
                    for (int corner = 0; corner < 4; corner++) {
                        int v = corner * 8;
                        positions[corner] =
                                draw.pose()
                                        .transformPosition(
                                                new Vector3f(quad[v], quad[v + 1], quad[v + 2]));
                        normals[corner] =
                                normalMatrix
                                        .transform(
                                                new Vector3f(quad[v + 5], quad[v + 6], quad[v + 7]))
                                        .normalize();
                        uv[corner] =
                                UVPair.pack(
                                        sprite.getU(quad[v + 3] * uScale),
                                        sprite.getV(quad[v + 4] * vScale));
                    }
                    var cross =
                            new Vector3f(positions[1])
                                    .sub(positions[0])
                                    .cross(new Vector3f(positions[2]).sub(positions[0]));
                    Direction direction =
                            Direction.getApproximateNearest(cross.x, cross.y, cross.z);
                    for (int i = 0; i < 4; i++)
                        emitter.pos(i, positions[i])
                                .normal(i, normals[i])
                                .uv(
                                        i,
                                        sprite.getU(quad[i * 8 + 3] * uScale),
                                        sprite.getV(quad[i * 8 + 4] * vScale));
                    emitter.color(draw.color(), draw.color(), draw.color(), draw.color())
                            .nominalFace(direction)
                            .tag(QuadLighting.fabricTag(info))
                            .atlas(QuadAtlas.ofLocation(sprite.atlasLocation()))
                            .chunkLayer(info.layer())
                            .itemRenderType(info.itemRenderType())
                            .animated(sprite.contents().isAnimated())
                            .tintIndex(-1)
                            .ambientOcclusion(TriState.FALSE)
                            .emissive(info.lightEmission() >= 15);
                    emitter.shadeDirectionOverride(info.shadeDirectionOverride());
                    emitter.emit();
                }
        }
        return new SimpleModelWrapper(
                new MeshQuadCollection(mesh.immutableCopy()), false, particle);
    }

    private static List<float[]> tiles(float[] input, int offset) {
        List<double[]> polygon = new ArrayList<>(4);
        double minU = Double.POSITIVE_INFINITY,
                minV = minU,
                maxU = Double.NEGATIVE_INFINITY,
                maxV = maxU;
        for (int i = 0; i < 4; i++) {
            double[] vertex = new double[8];
            for (int j = 0; j < 8; j++) vertex[j] = input[offset + i * 8 + j];
            polygon.add(vertex);
            minU = Math.min(minU, vertex[3]);
            maxU = Math.max(maxU, vertex[3]);
            minV = Math.min(minV, vertex[4]);
            maxV = Math.max(maxV, vertex[4]);
        }
        int firstU = (int) Math.floor(minU), lastU = Math.max(firstU, (int) Math.ceil(maxU) - 1);
        int firstV = (int) Math.floor(minV), lastV = Math.max(firstV, (int) Math.ceil(maxV) - 1);
        List<float[]> result = new ArrayList<>();
        for (int u = firstU; u <= lastU; u++)
            for (int v = firstV; v <= lastV; v++) {
                var clipped =
                        cut(
                                cut(cut(cut(polygon, 3, u, true), 3, u + 1, false), 4, v, true),
                                4,
                                v + 1,
                                false);
                if (clipped.size() < 3) continue;
                for (int i = 1; i + 1 < clipped.size(); i++) {
                    float[] quad = new float[32];
                    double[][] corners = {
                        clipped.getFirst(), clipped.get(i), clipped.get(i + 1), clipped.get(i + 1)
                    };
                    for (int c = 0; c < 4; c++)
                        for (int j = 0; j < 8; j++)
                            quad[c * 8 + j] =
                                    (float) (corners[c][j] - (j == 3 ? u : j == 4 ? v : 0));
                    result.add(quad);
                }
            }
        return result;
    }

    private static List<double[]> cut(
            List<double[]> input, int component, double edge, boolean lower) {
        var output = new ArrayList<double[]>();
        if (input.isEmpty()) return output;
        double[] a = input.getLast();
        boolean ain = lower ? a[component] >= edge : a[component] <= edge;
        for (double[] b : input) {
            boolean bin = lower ? b[component] >= edge : b[component] <= edge;
            if (ain != bin) {
                double t = (edge - a[component]) / (b[component] - a[component]);
                double[] c = new double[8];
                for (int i = 0; i < 8; i++) c[i] = a[i] + (b[i] - a[i]) * t;
                output.add(c);
            }
            if (bin) output.add(b);
            a = b;
            ain = bin;
        }
        return output;
    }
}
