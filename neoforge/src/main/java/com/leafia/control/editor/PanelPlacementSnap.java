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

package com.leafia.control.editor;

import com.leafia.control.Control;
import com.leafia.control.ControlPanel;
import com.leafia.control.PanelLayout;

public final class PanelPlacementSnap {
    private PanelPlacementSnap() {}

    private enum Axis {
        X,
        Y
    }

    private record Choice(float position, double distance) {}

    public static void align(ControlPanel panel, Control moving) {
        if (PanelLayout.canPlace(panel, moving)) return;
        var originalX = moving.posX();
        var originalY = moving.posY();
        var footprint = PanelLayout.footprint(moving);
        if (!footprint.finitePositive()) return;
        moving.setPosition(alignAxis(panel, moving, Axis.X), moving.posY());
        moving.setPosition(moving.posX(), alignAxis(panel, moving, Axis.Y));
        if (!PanelLayout.canPlace(panel, moving)) {
            moving.setPosition(originalX, originalY);
        }
    }

    private static float alignAxis(ControlPanel panel, Control moving, Axis axis) {
        var rectangle = PanelLayout.footprint(moving);
        var position = position(moving, axis);
        var choice = new Choice(position, Double.POSITIVE_INFINITY);
        var container = PanelLayout.bounds(panel);
        choice = consider(moving, axis, rectangle, true, minimum(container, axis), choice);
        choice = consider(moving, axis, rectangle, false, maximum(container, axis), choice);
        for (var other : panel.controls) {
            if (other == moving) continue;
            var neighbor = PanelLayout.footprint(other);
            if (!orthogonalSpanMeets(rectangle, neighbor, axis)) continue;
            choice = consider(moving, axis, rectangle, true, maximum(neighbor, axis), choice);
            choice = consider(moving, axis, rectangle, false, minimum(neighbor, axis), choice);
        }
        return choice.position;
    }

    private static Choice consider(
            Control moving,
            Axis axis,
            PanelLayout.Rectangle rectangle,
            boolean minimum,
            float target,
            Choice best) {
        var original = position(moving, axis);
        var edge = minimum ? minimum(rectangle, axis) : maximum(rectangle, axis);
        if (edge == target) return best;
        var extent = maximum(rectangle, axis) - minimum(rectangle, axis);
        var rounding =
                4
                        * Math.max(
                                Math.max(Math.ulp(original), Math.ulp(extent)),
                                Math.max(Math.ulp(edge), Math.ulp(target)));
        if (Math.abs((double) edge - target) > rounding) return best;
        var proposed = (float) ((double) original + target - edge);
        try {
            assign(moving, axis, proposed);
            var adjusted = PanelLayout.footprint(moving);
            var actual = minimum ? minimum(adjusted, axis) : maximum(adjusted, axis);
            if (minimum ? actual < target : actual > target) {
                proposed += minimum ? rounding : -rounding;
                assign(moving, axis, proposed);
                adjusted = PanelLayout.footprint(moving);
                actual = minimum ? minimum(adjusted, axis) : maximum(adjusted, axis);
            }
            if (!adjusted.finitePositive() || (minimum ? actual < target : actual > target))
                return best;
            var distance = Math.abs((double) proposed - original);
            return distance < best.distance ? new Choice(proposed, distance) : best;
        } finally {
            assign(moving, axis, original);
        }
    }

    private static boolean orthogonalSpanMeets(
            PanelLayout.Rectangle a, PanelLayout.Rectangle b, Axis axis) {
        return axis == Axis.X
                ? a.top() <= b.bottom() && a.bottom() >= b.top()
                : a.left() <= b.right() && a.right() >= b.left();
    }

    private static float minimum(PanelLayout.Rectangle rectangle, Axis axis) {
        return axis == Axis.X ? rectangle.left() : rectangle.top();
    }

    private static float maximum(PanelLayout.Rectangle rectangle, Axis axis) {
        return axis == Axis.X ? rectangle.right() : rectangle.bottom();
    }

    private static float position(Control control, Axis axis) {
        return axis == Axis.X ? control.posX() : control.posY();
    }

    private static void assign(Control control, Axis axis, float value) {
        if (axis == Axis.X) control.setPosition(value, control.posY());
        else control.setPosition(control.posX(), value);
    }
}
