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

import com.hbm.client.model.Meshes;
import com.hbm.render.loader.GroupObject;
import com.hbm.render.loader.HFRWavefrontObject;
import com.leafia.blockentity.machine.pwr.PWRWreckBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRWreckGeometry;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public final class PWRWreckMeshes {
    public record Part(int id, @Nullable Direction face) {}

    public record Loaded(
            HFRWavefrontObject source,
            HFRWavefrontObject twoSided,
            List<Part> parts,
            AABB[] bounds) {}

    private static final RendererReloadCache<String, Loaded> CACHE =
            new RendererReloadCache<>(PWRWreckMeshes::load);

    private PWRWreckMeshes() {}

    public static Loaded get(PWRWreckGeometry.Variant variant) {
        return CACHE.get(variant.mesh());
    }

    public static boolean runtime(
            PWRWreckGeometry.Variant variant, PWRWreckBlockEntity.Display display) {
        return display.scorch() > 0 || repeating(variant);
    }

    public static boolean repeating(PWRWreckGeometry.Variant variant) {
        return switch (variant.mesh()) {
            case "stone_slight_0", "stone_slight_1", "stone_rubble_2" -> true;
            default -> false;
        };
    }

    private static Loaded load(String name) {
        var source =
                Meshes.flatShaded(
                        Meshes.load(
                                Identifier.parse(
                                        "leafia:models/leafia/pwrwreck/" + name + ".obj")));
        var parts = new ArrayList<Part>();
        var names = Arrays.stream(source.groups).map(group -> group.name).toList();
        if (names.contains("FRONT")) {
            String[] ordered = {"FRONT", "RIGHT", "BACK", "LEFT", "BOTTOM", "TOP"};
            Direction[] faces = {
                Direction.NORTH,
                Direction.EAST,
                Direction.SOUTH,
                Direction.WEST,
                Direction.DOWN,
                Direction.UP
            };
            for (int i = 0; i < ordered.length; i++)
                parts.add(new Part(source.partId(ordered[i]), faces[i]));
        } else if (names.contains("BOTTOM")) {
            parts.add(new Part(source.partId("BOTTOM"), Direction.DOWN));
            parts.add(new Part(source.partId("TOP"), Direction.UP));
            parts.add(new Part(source.partId("SIDE"), null));
        } else if (names.contains("TOP")) {
            parts.add(new Part(source.partId("TOP"), Direction.UP));
            parts.add(new Part(source.partId("SIDE"), null));
        } else for (int i = 0; i < source.groups.length; i++) parts.add(new Part(i, null));
        boolean[] claimed = new boolean[source.groups.length];
        for (var part : parts) {
            if (claimed[part.id()])
                throw new IllegalArgumentException(
                        "Duplicate PWR wreck part " + source.source + " " + part.id());
            claimed[part.id()] = true;
        }
        for (int i = 0; i < claimed.length; i++)
            if (!claimed[i])
                throw new IllegalArgumentException(
                        "Unclaimed PWR wreck part " + source.source + " " + source.groups[i].name);
        var doubled = new ArrayList<GroupObject>(source.groups.length);
        for (var group : source.groups) {
            var input = group.quads(true);
            float[] output = new float[input.length * 2],
                    normals = new float[input.length / GroupObject.QUAD * 6];
            System.arraycopy(input, 0, output, 0, input.length);
            for (int at = 0; at < input.length; at += GroupObject.QUAD) {
                for (int corner = 0; corner < 4; corner++)
                    System.arraycopy(
                            input,
                            at + (corner == 3 ? 3 : 2 - corner) * GroupObject.STRIDE,
                            output,
                            input.length + at + corner * GroupObject.STRIDE,
                            GroupObject.STRIDE);
                float ax = input[at + 8] - input[at],
                        ay = input[at + 9] - input[at + 1],
                        az = input[at + 10] - input[at + 2],
                        bx = input[at + 16] - input[at],
                        by = input[at + 17] - input[at + 1],
                        bz = input[at + 18] - input[at + 2];
                float nx = ay * bz - az * by,
                        ny = az * bx - ax * bz,
                        nz = ax * by - ay * bx,
                        length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                if (length < 1e-6F) length = 1;
                int face = at / GroupObject.QUAD * 3, back = normals.length / 2 + face;
                normals[face] = nx / length;
                normals[face + 1] = ny / length;
                normals[face + 2] = nz / length;
                normals[back] = -normals[face];
                normals[back + 1] = -normals[face + 1];
                normals[back + 2] = -normals[face + 2];
            }
            doubled.add(new GroupObject(group.name, output, normals));
        }
        AABB[] bounds = new AABB[6];
        Vector3f vertex = new Vector3f();
        for (Direction facing : Direction.VALUES) {
            Matrix4f pose = PWRWreckPose.apply(new Matrix4f(), facing);
            double x0 = Double.POSITIVE_INFINITY,
                    y0 = x0,
                    z0 = x0,
                    x1 = Double.NEGATIVE_INFINITY,
                    y1 = x1,
                    z1 = x1;
            for (var group : source.groups) {
                var input = group.quads(true);
                for (int at = 0; at < input.length; at += GroupObject.STRIDE) {
                    pose.transformPosition(vertex.set(input[at], input[at + 1], input[at + 2]));
                    x0 = Math.min(x0, vertex.x);
                    y0 = Math.min(y0, vertex.y);
                    z0 = Math.min(z0, vertex.z);
                    x1 = Math.max(x1, vertex.x);
                    y1 = Math.max(y1, vertex.y);
                    z1 = Math.max(z1, vertex.z);
                }
            }
            bounds[facing.ordinal()] = new AABB(x0, y0, z0, x1, y1, z1);
        }
        return new Loaded(
                source, new HFRWavefrontObject(source.source, doubled), List.copyOf(parts), bounds);
    }
}
