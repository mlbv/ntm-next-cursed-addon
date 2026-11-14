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

package com.leafia.blockentity.machine.pwr;

import java.util.ArrayList;
import java.util.List;

final class PWRControlCoverage {
    record Span(double min, double max) {}

    record Rod(int topDepth, int height, double position) {}

    private PWRControlCoverage() {}

    static List<Span> intersect(List<Span> first, List<Span> second) {
        List<Span> result = new ArrayList<>();
        for (Span a : first)
            for (Span b : second) {
                double min = Math.max(a.min, b.min), max = Math.min(a.max, b.max);
                if (min <= max) result.add(new Span(min, max));
            }
        return result;
    }

    static double open(List<Span> areas, List<Rod> controls, int receiverHeight) {
        List<Span> intersection = areas;
        for (Rod control : controls) {
            double bottomStart =
                    (control.topDepth + control.height - receiverHeight) / (double) control.height;
            double topStart = control.topDepth / (double) control.height;
            double bottomEnd = bottomStart + receiverHeight / (double) control.height;
            double topEnd = topStart - receiverHeight / (double) control.height;
            double bottom =
                    Math.max((control.position - bottomStart) / (bottomEnd - bottomStart), 0);
            double top = Math.max((control.position - topStart) / (topEnd - topStart), 0);
            List<Span> open = new ArrayList<>(2);
            if (top > 0) open.add(new Span(0, top));
            if (bottom > 0) open.add(new Span(1 - bottom, 1));
            if (open.isEmpty()) return 0;
            intersection = intersect(intersection, open);
        }
        double result = 0;
        for (Span span : intersection) result += Math.abs(span.max - span.min);
        return result;
    }

    static double move(double current, double target, int height, boolean modern) {
        double speed = (modern ? .22 : .1) / 20 / height;
        return Math.abs(target - current) < speed
                ? target
                : current + Math.signum(target - current) * speed;
    }
}
