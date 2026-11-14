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
import com.hbm.util.ChunkUtil;
import com.leafia.handler.fallout.FalloutField;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Random;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;

public final class FalloutWeatherColumns {
    private static final float[] RAIN_X = new float[1024], RAIN_Z = new float[1024];

    static {
        for (int z = 0; z < 32; z++)
            for (int x = 0; x < 32; x++) {
                float dx = x - 16, dz = z - 16;
                if (dx == 0 && dz == 0) continue;
                float length = (float) Math.sqrt(dx * dx + dz * dz);
                RAIN_X[z * 32 + x] = -dz / length;
                RAIN_Z[z * 32 + x] = dx / length;
            }
    }

    private FalloutWeatherColumns() {}

    public static Frame capture(
            ClientLevel level,
            Entity eye,
            CameraRenderState camera,
            FalloutField field,
            long additionalTicks,
            long tick,
            float partial,
            int range) {
        if (range < 5 || range > 10)
            throw new IllegalArgumentException("Fallout weather radius outside source bounds");
        float raw = (float) field.density(additionalTicks);
        float strength = (float) Math.min(Math.pow(raw * 2, .5), 1);
        int side = range * 2 + 1;
        float[] columns = new float[side * side * 10];
        int[] colors = new int[side * side];
        int originX = Mth.floor(eye.getX()),
                originY = Mth.floor(eye.getY()),
                originZ = Mth.floor(eye.getZ());
        float time = tick + partial;
        var random = new Random();
        var position = new BlockPos.MutableBlockPos();
        int count = 0;
        for (int z = originZ - range; z <= originZ + range; z++)
            for (int x = originX - range; x <= originX + range; x++) {
                double multiplier = field.distanceMultiplier(x + .5, z + .5);
                if (multiplier <= 0 || strength <= 0) continue;
                var chunk = ChunkUtil.chunkIfLoaded(level, position.set(x, 50, z));
                if (chunk == null) continue;
                int rainHeight =
                        chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15) + 1;
                int bottom = Math.max(originY - range, rainHeight),
                        top = Math.max(originY + range, rainHeight);
                if (bottom == top) continue;
                int index = (z - originZ + 16) * 32 + x - originX + 16;
                float halfX = RAIN_X[index] * .5F, halfZ = RAIN_Z[index] * .5F;
                if (x == originX && z == originZ) {
                    double dx = x + .5 - eye.getX(), dz = z + .5 - eye.getZ();
                    double length = Math.sqrt(dx * dx + dz * dz);
                    if (length != 0) {
                        halfX = (float) (-dz / length * .5);
                        halfZ = (float) (dx / length * .5);
                    } else {
                        float rightX = camera.viewRotationMatrix.m00(),
                                rightZ = camera.viewRotationMatrix.m20();
                        float horizontal = rightX * rightX + rightZ * rightZ;
                        if (horizontal == 0) {
                            rightX = camera.viewRotationMatrix.m01();
                            rightZ = camera.viewRotationMatrix.m21();
                            horizontal = rightX * rightX + rightZ * rightZ;
                        }
                        float scale = .5F / (float) Math.sqrt(horizontal);
                        halfX = rightX * scale;
                        halfZ = rightZ * scale;
                    }
                }
                random.setSeed(x * x * 3121 + x * 45238971 ^ z * z * 418711 + z * 13761);
                float loop = ((tick & 511) + partial) / 512F;
                float u0 = random.nextFloat() + time * .01F * (float) random.nextGaussian();
                float fall = random.nextFloat() + time * (float) random.nextGaussian() * .001F;
                double dx = x + .5 - eye.getX(), dz = z + .5 - eye.getZ();
                float distance = (float) Math.sqrt(dx * dx + dz * dz) / range;
                float alpha =
                        ((1 - distance * distance) * .3F + .5F) * (float) (strength * multiplier);
                int at = count * 10;
                columns[at] = (float) (x - halfX + .5 - camera.pos.x);
                columns[at + 1] = (float) (bottom - camera.pos.y);
                columns[at + 2] = (float) (z - halfZ + .5 - camera.pos.z);
                columns[at + 3] = (float) (x + halfX + .5 - camera.pos.x);
                columns[at + 4] = (float) (top - camera.pos.y);
                columns[at + 5] = (float) (z + halfZ + .5 - camera.pos.z);
                columns[at + 6] = u0;
                columns[at + 7] = bottom / 4F + loop + fall;
                columns[at + 8] = 1 + u0;
                columns[at + 9] = top / 4F + loop + fall;
                colors[count++] = ((int) (alpha * 255) << 24) | 0xFFFFFF;
            }
        return new Frame(count, columns, colors);
    }

    public record Frame(int count, float[] columns, int[] colors) {
        public void emit(PoseStack.Pose pose, VertexConsumer buffer) {
            for (int i = 0; i < count; i++) {
                int at = i * 10;
                float x0 = columns[at], y0 = columns[at + 1], z0 = columns[at + 2];
                float x1 = columns[at + 3], y1 = columns[at + 4], z1 = columns[at + 5];
                float u0 = columns[at + 6],
                        v0 = columns[at + 7],
                        u1 = columns[at + 8],
                        v1 = columns[at + 9];
                vertex(buffer, pose, x0, y0, z0, u0, v0, colors[i]);
                vertex(buffer, pose, x1, y0, z1, u1, v0, colors[i]);
                vertex(buffer, pose, x1, y1, z1, u1, v1, colors[i]);
                vertex(buffer, pose, x0, y1, z0, u0, v1, colors[i]);
            }
        }

        private static void vertex(
                VertexConsumer buffer,
                PoseStack.Pose pose,
                float x,
                float y,
                float z,
                float u,
                float v,
                int color) {
            Vertices.emit(buffer, pose, x, y, z, color, u, v, 0, 0, 1, 0);
        }
    }
}
