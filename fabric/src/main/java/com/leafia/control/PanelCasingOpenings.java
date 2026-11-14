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

package com.leafia.control;

import com.leafia.control.controls.NixieDisplay;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4d;
import org.joml.Vector3d;

public final class PanelCasingOpenings {
    private PanelCasingOpenings() {}

    public record Rect(double x0, double z0, double x1, double z1) {
        public double area() {
            return (x1 - x0) * (z1 - z0);
        }
    }

    public static List<Rect> top(ControlPanel panel, BlockState state) {
        List<Rect> remaining =
                List.of(
                        new Rect(
                                panel.aOffset(),
                                panel.bOffset(),
                                1 - panel.cOffset(),
                                1 - panel.dOffset()));
        Matrix4d frame =
                PanelGeometry.casing(state).invert().mul(PanelGeometry.instruments(panel, state));
        for (Control control : panel.controls) {
            if (!(control instanceof NixieDisplay nixie) || nixie.length() <= 0) continue;
            float[] size = nixie.getSize();
            double offsetX = (size[0] - 1) / 2, offsetZ = (size[1] - 1) / 2;
            double x0 = nixie.posX() + offsetX - 0.5, x1 = x0 + nixie.length();
            double z0 = nixie.posY() + offsetZ - 0.75, z1 = z0 + 1.5;
            Vector3d first = frame.transformPosition(new Vector3d(x0, 0, z0));
            Vector3d across = frame.transformPosition(new Vector3d(x1, 0, z0));
            Vector3d other = frame.transformPosition(new Vector3d(x1, 0, z1));
            if (Math.abs(first.x - across.x) > 1.0E-10 && Math.abs(first.z - across.z) > 1.0E-10) {
                throw new IllegalStateException("Nixie footprint is not aligned with its casing");
            }
            Rect opening =
                    new Rect(
                            Math.min(first.x, other.x),
                            Math.min(first.z, other.z),
                            Math.max(first.x, other.x),
                            Math.max(first.z, other.z));
            List<Rect> next = new ArrayList<>();
            for (Rect rectangle : remaining) subtract(rectangle, opening, next);
            remaining = next;
        }
        return remaining;
    }

    private static void subtract(Rect rectangle, Rect opening, List<Rect> output) {
        double x0 = Math.max(rectangle.x0, opening.x0), x1 = Math.min(rectangle.x1, opening.x1);
        double z0 = Math.max(rectangle.z0, opening.z0), z1 = Math.min(rectangle.z1, opening.z1);
        if (x0 >= x1 || z0 >= z1) {
            output.add(rectangle);
            return;
        }
        if (rectangle.x0 < x0) output.add(new Rect(rectangle.x0, rectangle.z0, x0, rectangle.z1));
        if (x1 < rectangle.x1) output.add(new Rect(x1, rectangle.z0, rectangle.x1, rectangle.z1));
        if (rectangle.z0 < z0) output.add(new Rect(x0, rectangle.z0, x1, z0));
        if (z1 < rectangle.z1) output.add(new Rect(x0, z1, x1, rectangle.z1));
    }
}
