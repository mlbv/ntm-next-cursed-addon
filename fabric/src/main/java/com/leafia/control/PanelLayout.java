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

import java.util.ArrayList;
import java.util.List;

public final class PanelLayout {
    private PanelLayout() {}

    public record Rectangle(float left, float top, float right, float bottom) {
        public boolean finitePositive() {
            return Float.isFinite(left)
                    && Float.isFinite(top)
                    && Float.isFinite(right)
                    && Float.isFinite(bottom)
                    && left < right
                    && top < bottom;
        }

        public boolean contains(Rectangle other) {
            return other.left >= left
                    && other.top >= top
                    && other.right <= right
                    && other.bottom <= bottom;
        }

        public boolean overlaps(Rectangle other) {
            return left < other.right
                    && right > other.left
                    && top < other.bottom
                    && bottom > other.top;
        }

        public float[] toArray() {
            return new float[] {left, top, right, bottom};
        }

        public Rectangle translated(float x, float y) {
            return new Rectangle(left + x, top + y, right + x, bottom + y);
        }
    }

    public static Rectangle bounds(ControlPanel panel) {
        var fullHeight = (float) (10 / Math.cos(Math.abs(panel.angle())));
        return new Rectangle(
                -5 + panel.dOffset() * 10,
                -fullHeight / 2 + panel.aOffset() * fullHeight,
                5 - panel.bOffset() * 10,
                fullHeight / 2 - panel.cOffset() * fullHeight);
    }

    public static Rectangle footprint(Control control) {
        var box = new float[4];
        control.fillBox(box);
        return new Rectangle(box[0], box[1], box[2], box[3]);
    }

    public static boolean canPlace(ControlPanel panel, Control candidate) {
        var container = bounds(panel);
        var rectangle = footprint(candidate);
        if (!container.finitePositive()
                || !rectangle.finitePositive()
                || !container.contains(rectangle)) return false;
        for (var other : panel.controls) {
            if (other != candidate && rectangle.overlaps(footprint(other))) return false;
        }
        return true;
    }

    public static void validate(ControlPanel panel) {
        validate(panel, panel.controls);
    }

    public static void validateReplacement(
            ControlPanel panel, Control original, Control replacement) {
        var controls = new ArrayList<>(panel.controls);
        var index = controls.indexOf(original);
        if (index < 0)
            throw new IllegalStateException("Edited instrument is absent from its panel");
        controls.set(index, replacement);
        validate(panel, controls);
    }

    private static void validate(ControlPanel panel, List<Control> controls) {
        var container = bounds(panel);
        if (!container.finitePositive())
            throw new PanelFormatException(
                    EditError.INVALID_GEOMETRY,
                    EditPath.of(EditPath.Field.GEOMETRY),
                    "Panel layout has no finite positive area");
        var rectangles = new Rectangle[controls.size()];
        for (var index = 0; index < rectangles.length; index++) {
            var rectangle = footprint(controls.get(index));
            var path = EditPath.of(EditPath.Field.CONTROLS).element(index);
            if (!rectangle.finitePositive())
                throw new PanelFormatException(
                        EditError.INVALID_GEOMETRY,
                        path,
                        "Instrument footprint has no finite positive area");
            if (!container.contains(rectangle))
                throw new PanelFormatException(
                        EditError.OVERHANG, path, "Instrument footprint leaves the panel");
            for (var previous = 0; previous < index; previous++) {
                if (rectangle.overlaps(rectangles[previous]))
                    throw new PanelFormatException(
                            EditError.OVERLAP,
                            path.entry(controls.get(previous).id().toString()),
                            "Instrument footprints overlap");
            }
            rectangles[index] = rectangle;
        }
    }
}
