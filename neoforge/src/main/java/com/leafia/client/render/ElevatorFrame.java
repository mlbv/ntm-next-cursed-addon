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

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public record ElevatorFrame(List<Draw> draws, List<Label> labels) {
    public record Draw(ElevatorMeshes.Key key, Matrix4fc pose, int color) {}

    public record Label(Component text, Matrix4fc pose) {}

    public AABB bounds() {
        if (draws.isEmpty()) return new AABB(0, 0, 0, 1, 1, 1);
        double x0 = Double.POSITIVE_INFINITY,
                y0 = x0,
                z0 = x0,
                x1 = Double.NEGATIVE_INFINITY,
                y1 = x1,
                z1 = x1;
        var point = new Vector3f();
        for (var draw : draws) {
            var bounds = ElevatorMeshes.group(draw.key()).bounds();
            for (int corner = 0; corner < 8; corner++) {
                draw.pose()
                        .transformPosition(
                                point.set(
                                        bounds[(corner & 1) == 0 ? 0 : 3],
                                        bounds[(corner & 2) == 0 ? 1 : 4],
                                        bounds[(corner & 4) == 0 ? 2 : 5]));
                x0 = Math.min(x0, point.x);
                y0 = Math.min(y0, point.y);
                z0 = Math.min(z0, point.z);
                x1 = Math.max(x1, point.x);
                y1 = Math.max(y1, point.y);
                z1 = Math.max(z1, point.z);
            }
        }
        return new AABB(x0, y0, z0, x1, y1, z1);
    }

    public static final class Builder {
        private final List<Draw> draws = new ArrayList<>();
        private final List<Label> labels = new ArrayList<>();

        public void part(String source, String part, Identifier texture, Matrix4fc pose) {
            part(source, part, texture, pose, false);
        }

        public void part(
                String source, String part, Identifier texture, Matrix4fc pose, boolean unlit) {
            draws.add(
                    new Draw(
                            new ElevatorMeshes.Key(source, part, texture, unlit),
                            new Matrix4f(pose),
                            -1));
        }

        public void quad(
                Identifier texture,
                Matrix4fc parent,
                double x,
                double y,
                double z,
                double width,
                double height) {
            part(
                    "quad",
                    "",
                    texture,
                    new Matrix4f(parent)
                            .translate((float) x, (float) y, (float) z)
                            .scale((float) width, (float) height, 1));
        }

        public void label(Component text, Matrix4fc pose) {
            labels.add(new Label(text, new Matrix4f(pose)));
        }

        public void draw(Draw draw) {
            draws.add(draw);
        }

        public ElevatorFrame build() {
            return new ElevatorFrame(List.copyOf(draws), List.copyOf(labels));
        }
    }
}
