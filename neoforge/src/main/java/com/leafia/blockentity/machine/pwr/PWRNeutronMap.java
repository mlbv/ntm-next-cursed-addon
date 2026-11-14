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

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class PWRNeutronMap {
    public static final int FUEL = 1,
            CONTROL = 2,
            REFLECTOR = 4,
            MODERATOR = 8,
            RESISTANT = 16,
            TOP = 32,
            LOADED = 64;

    interface View {
        boolean valid(BlockPos position);

        int flags(BlockPos position);

        double controlPosition(BlockPos position);

        double flux(BlockPos fuel, boolean moderated);
    }

    record Control(BlockPos position, int topDepth, int height) {}

    record Retrieval(
            BlockPos fuel,
            List<PWRControlCoverage.Span> areas,
            List<Control> controls,
            double moderation) {
        double open(View view, int receiverHeight) {
            List<PWRControlCoverage.Rod> rods = new ArrayList<>(controls.size());
            for (Control control : controls)
                rods.add(
                        new PWRControlCoverage.Rod(
                                control.topDepth,
                                control.height,
                                view.controlPosition(control.position)));
            return PWRControlCoverage.open(areas, rods, receiverHeight);
        }

        double flux(View view) {
            return view.flux(fuel, false) * (1 - moderation) + view.flux(fuel, true) * moderation;
        }
    }

    record Corner(Retrieval first, Retrieval second) {}

    record Result(
            int height,
            List<Retrieval> linear,
            List<Corner> corners,
            LongSet readPositions,
            boolean complete) {
        double incoming(View view) {
            if (!complete) return 0;
            double flux = 0;
            for (Corner corner : corners) {
                flux += corner.first.flux(view) * corner.first.open(view, height) * height / 2;
                flux += corner.second.flux(view) * corner.second.open(view, height) * height / 2;
            }
            for (Retrieval retrieval : linear)
                flux += retrieval.flux(view) * retrieval.open(view, height) * height;
            return flux;
        }
    }

    private static final class Rows {
        int min, max;

        Rows(int min, int max) {
            this.min = min;
            this.max = max;
        }
    }

    private static final class Missing extends RuntimeException {
        @Override
        public synchronized Throwable fillInStackTrace() {
            return this;
        }
    }

    private final View view;
    private final BlockPos receiver;
    private final LongOpenHashSet reads = new LongOpenHashSet();
    private int height;

    private PWRNeutronMap(View view, BlockPos receiver) {
        this.view = view;
        this.receiver = receiver;
    }

    static Result build(View view, BlockPos receiver) {
        return new PWRNeutronMap(view, receiver).build();
    }

    private int flags(BlockPos position) {
        reads.add(position.asLong());
        if (!view.valid(position)) return LOADED;
        int flags = view.flags(position);
        if ((flags & LOADED) == 0) throw new Missing();
        return flags;
    }

    private Result build() {
        List<Retrieval> linear = new ArrayList<>();
        List<Corner> corners = new ArrayList<>();
        try {
            height = 1;
            while (view.valid(receiver.below(height))) {
                if ((flags(receiver.below(height)) & FUEL) == 0) break;
                height++;
            }
            for (int x : new int[] {-1, 1})
                for (int z : new int[] {-1, 1}) {
                    List<Map<BlockPos, Retrieval>> fuels = new ArrayList<>(2),
                            reflections = new ArrayList<>(2);
                    for (int path = 0; path < 2; path++) {
                        List<Rows> areas = rows();
                        Map<BlockPos, Control> controls = new LinkedHashMap<>();
                        Set<Integer> moderated = new HashSet<>();
                        Map<BlockPos, Retrieval> reflection = new LinkedHashMap<>(),
                                fuel = new LinkedHashMap<>();
                        trace(
                                receiver.offset(path == 0 ? 0 : x, 0, path == 0 ? z : 0),
                                areas,
                                controls,
                                moderated,
                                reflection);
                        search(receiver.offset(x, 0, z), areas, controls, moderated, fuel);
                        reflections.add(reflection);
                        fuels.add(fuel);
                    }
                    pair(fuels.get(0), fuels.get(1), corners);
                    pair(reflections.get(0), reflections.get(1), corners);
                }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                List<Rows> areas = rows();
                Map<BlockPos, Control> controls = new LinkedHashMap<>();
                Set<Integer> moderated = new HashSet<>();
                for (int distance = 1; distance < 20 && !areas.isEmpty(); distance++) {
                    BlockPos base = receiver.relative(direction, distance);
                    if (!view.valid(base)) break;
                    Map<BlockPos, Retrieval> reflections = new LinkedHashMap<>();
                    trace(base, areas, controls, moderated, reflections);
                    linear.addAll(reflections.values());
                    Map<BlockPos, Retrieval> fuels = new LinkedHashMap<>();
                    search(base, copyRows(areas), new LinkedHashMap<>(controls), moderated, fuels);
                    linear.addAll(fuels.values());
                }
            }
            return new Result(height, List.copyOf(linear), List.copyOf(corners), reads, true);
        } catch (Missing missing) {
            return new Result(height, List.of(), List.of(), reads, false);
        }
    }

    private static void pair(
            Map<BlockPos, Retrieval> a, Map<BlockPos, Retrieval> b, List<Corner> out) {
        for (var entry : a.entrySet()) {
            Retrieval second = b.get(entry.getKey());
            if (second != null) out.add(new Corner(entry.getValue(), second));
        }
    }

    private List<Rows> rows() {
        List<Rows> rows = new ArrayList<>();
        rows.add(new Rows(0, height - 1));
        return rows;
    }

    private static List<Rows> copyRows(List<Rows> rows) {
        List<Rows> copy = new ArrayList<>(rows.size());
        for (Rows row : rows) copy.add(new Rows(row.min, row.max));
        return copy;
    }

    private List<PWRControlCoverage.Span> spans(List<Rows> areas) {
        List<PWRControlCoverage.Span> spans = new ArrayList<>(areas.size());
        for (Rows area : areas)
            spans.add(
                    new PWRControlCoverage.Span(
                            area.min / (double) height, (area.max + 1) / (double) height));
        return spans;
    }

    private void search(
            BlockPos base,
            List<Rows> areas,
            Map<BlockPos, Control> controls,
            Set<Integer> moderated,
            Map<BlockPos, Retrieval> out) {
        List<PWRControlCoverage.Span> scaled = spans(areas);
        Set<Integer> blocked = new HashSet<>();
        for (Rows area : areas)
            for (int depth = area.min; depth <= area.max; depth++) {
                int current = depth;
                while (!blocked.contains(current) && view.valid(base.below(current))) {
                    blocked.add(current);
                    int cell = flags(base.below(current));
                    if ((cell & FUEL) == 0) break;
                    if ((cell & TOP) != 0) {
                        int bottom = depth;
                        while (view.valid(base.below(bottom + 1))
                                && (flags(base.below(bottom + 1)) & FUEL) != 0)
                            blocked.add(++bottom);
                        int count = 0;
                        for (int row = current; row <= bottom; row++)
                            if (moderated.contains(row)) count++;
                        var covered =
                                List.of(
                                        new PWRControlCoverage.Span(
                                                current / (double) height,
                                                (bottom + 1) / (double) height));
                        out.put(
                                base.below(current),
                                new Retrieval(
                                        base.below(current),
                                        List.copyOf(PWRControlCoverage.intersect(scaled, covered)),
                                        List.copyOf(controls.values()),
                                        count / (double) (bottom - current + 1)));
                        break;
                    }
                    current--;
                }
            }
    }

    private void trace(
            BlockPos base,
            List<Rows> areas,
            Map<BlockPos, Control> controls,
            Set<Integer> moderated,
            Map<BlockPos, Retrieval> reflection) {
        List<PWRControlCoverage.Span> reflectAreas = spans(areas);
        boolean[] reflectors = new boolean[height];
        for (int depth = 0; depth < height; depth++) {
            Rows subject = null;
            for (Rows area : areas)
                if (area.min <= depth && depth <= area.max) {
                    subject = area;
                    break;
                }
            if (subject == null) continue;
            int cell = flags(base.below(depth));
            if ((cell & MODERATOR) != 0) moderated.add(depth);
            reflectors[depth] = (cell & REFLECTOR) != 0;
            if ((cell & RESISTANT) == 0) continue;
            areas.remove(subject);
            if (subject.min < depth) areas.add(new Rows(subject.min, depth - 1));
            if (depth < subject.max) areas.add(new Rows(depth + 1, subject.max));
        }
        List<PWRControlCoverage.Span> ranges = new ArrayList<>();
        int reflected = 0;
        for (int depth = 0; depth < height; ) {
            if (!reflectors[depth]) {
                depth++;
                continue;
            }
            int first = depth;
            while (depth < height && reflectors[depth]) {
                if (moderated.contains(depth)) reflected++;
                depth++;
            }
            ranges.add(
                    new PWRControlCoverage.Span(first / (double) height, depth / (double) height));
        }
        if (!ranges.isEmpty())
            reflection.put(
                    receiver,
                    new Retrieval(
                            receiver,
                            List.copyOf(PWRControlCoverage.intersect(reflectAreas, ranges)),
                            List.copyOf(controls.values()),
                            reflected / (double) height));
        Integer top = null;
        if ((flags(base) & CONTROL) != 0) {
            top = 0;
            for (BlockPos above = base.above();
                    view.valid(above) && (flags(above) & CONTROL) != 0;
                    above = above.above()) top--;
        }
        for (int depth = 0; depth <= height || top != null; depth++) {
            BlockPos position = base.below(depth);
            boolean isControl = view.valid(position) && (flags(position) & CONTROL) != 0;
            if (top == null) {
                if (isControl) top = depth;
            } else if (!isControl) {
                if (top <= height)
                    controls.put(base.below(top), new Control(base.below(top), top, depth - top));
                top = null;
            }
        }
    }
}
