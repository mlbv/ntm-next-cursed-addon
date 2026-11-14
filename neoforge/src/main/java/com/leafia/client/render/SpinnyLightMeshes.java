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
import com.hbm.client.render.flywheel.PackedQuadMesh;
import com.hbm.render.loader.HFRWavefrontObject;
import com.hbm.util.GameTime;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import org.joml.Matrix4f;

public final class SpinnyLightMeshes {
    public static final Identifier MODEL = Identifier.parse("leafia:models/spinny_light.obj");
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/block/spinnylight.png");
    public static final int SIDES = 12;
    private static volatile Parts parts;
    private static final float[] CONES = cones();

    private SpinnyLightMeshes() {}

    public record Parts(HFRWavefrontObject model, int rotor, int dome) {}

    public static Parts parts() {
        Parts loaded = parts;
        if (loaded == null) {
            var model = Meshes.load(MODEL);
            if (model.groups.length != 3
                    || !Set.copyOf(model.getGroupNames()).equals(Set.of("base", "light", "dome")))
                throw new IllegalStateException(
                        "Unexpected SpinnyLight OBJ groups: " + model.getGroupNames());
            model.partId("base");
            loaded = new Parts(model, model.partId("light"), model.partId("dome"));
            parts = loaded;
        }
        return loaded;
    }

    public static void reload() {
        parts = null;
    }

    public static int color(DyeColor dye, float alpha) {
        int rgb = dye.getTextureDiffuseColor();
        return ARGB.colorFromFloat(
                alpha, (rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }

    public static int squaredColor(DyeColor dye, float alpha, boolean cone) {
        int rgb = cone && dye == DyeColor.RED ? 0xFF0000 : dye.getTextureDiffuseColor();
        float r = (rgb >> 16 & 255) / 255F, g = (rgb >> 8 & 255) / 255F, b = (rgb & 255) / 255F;
        return ARGB.colorFromFloat(alpha, r * r, g * g, b * b);
    }

    public static float angle(boolean powered, long start, float partial) {
        return angle(powered, start, GameTime.ticks(), partial);
    }

    public static float angle(boolean powered, long start, long ticks, float partial) {
        float time = powered ? (ticks - start) % 10000 + partial : 0;
        return time * 12 % 360;
    }

    public static Matrix4f pose(Direction facing) {
        var pose = new Matrix4f().translate(.5F, .5F, .5F);
        switch (facing) {
            case DOWN -> pose.rotateX((float) Math.PI);
            case UP -> {}
            case NORTH -> pose.rotateY((float) Math.PI).rotateX((float) Math.PI / 2);
            case SOUTH -> pose.rotateX((float) Math.PI / 2);
            case WEST -> pose.rotateY((float) Math.PI * 1.5F).rotateX((float) Math.PI / 2);
            case EAST -> pose.rotateY((float) Math.PI / 2).rotateX((float) Math.PI / 2);
        }
        return pose.translate(0, -.5F, 0);
    }

    public static float[] coneVertices() {
        return CONES;
    }

    public static PackedQuadMesh coneMesh() {
        var mesh = PackedQuadMesh.builder(SIDES * 2);
        for (int at = 0; at < CONES.length; at += 4)
            mesh.vertex(CONES[at], CONES[at + 1], CONES[at + 2], 0, 0, CONES[at + 3] > 0 ? -1 : 0);
        return mesh.build();
    }

    private static float[] cones() {
        float[] ring = new float[(SIDES + 1) * 3];
        ring[1] = .1708F;
        float turn = (float) (2 * Math.PI * (1F / SIDES));
        double c = Mth.cos(turn), s = Mth.sin(turn), y = 3, z = 0;
        for (int i = 0; i < SIDES; i++) {
            double ny = y * c + z * s;
            z = z * c - y * s;
            y = ny;
            ring[(i + 1) * 3] = 5;
            ring[(i + 1) * 3 + 1] = (float) y + .1708F;
            ring[(i + 1) * 3 + 2] = (float) z;
        }
        float[] output = new float[SIDES * 2 * 4 * 4];
        int at = 0;
        for (int mirror = -1; mirror <= 1; mirror += 2)
            for (int i = 1; i <= SIDES; i++) {
                at = vertex(output, at, 0, .1708F, 0, 1);
                at = vertex(output, at, ring[i * 3] * mirror, ring[i * 3 + 1], ring[i * 3 + 2], 0);
                int next = i == SIDES ? 1 : i + 1;
                at =
                        vertex(
                                output,
                                at,
                                ring[next * 3] * mirror,
                                ring[next * 3 + 1],
                                ring[next * 3 + 2],
                                0);
                at =
                        vertex(
                                output,
                                at,
                                ring[next * 3] * mirror,
                                ring[next * 3 + 1],
                                ring[next * 3 + 2],
                                0);
            }
        return output;
    }

    private static int vertex(float[] output, int at, float x, float y, float z, float alpha) {
        output[at++] = x;
        output[at++] = y;
        output[at++] = z;
        output[at++] = alpha;
        return at;
    }
}
