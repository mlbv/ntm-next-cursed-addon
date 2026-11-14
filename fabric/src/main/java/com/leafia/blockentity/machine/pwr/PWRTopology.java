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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class PWRTopology {
    private static final Direction[] PROJECTION_DIRECTIONS = {
        Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST
    };
    public static final int PART = 1,
            FUEL = 2,
            CONTROL = 4,
            CHANNEL = 8,
            CONDUCTOR = 16,
            EXCHANGER = 32,
            ACTIVE = 64,
            CANDIDATE = 128,
            DISPLAY = 256,
            FINITE_CORIUM = 512,
            SOLID_CORIUM = 1024,
            SOLID = 2048,
            LOADED = 4096;

    interface View {
        boolean valid(BlockPos position);

        int flags(BlockPos position);

        float resistance(BlockPos position);
    }

    record Projection(int x, int y, int z, boolean fuel) {
        BlockPos position() {
            return new BlockPos(x, y, z);
        }
    }

    record Result(
            LongSet members,
            LongSet candidates,
            LongSet fuels,
            LongSet controls,
            LongSet channels,
            LongSet exchangers,
            LongSet corium,
            LongSet readPositions,
            int conductors,
            int toughness,
            List<Projection> projection,
            boolean complete) {}

    private final View view;
    private final LongOpenHashSet members = new LongOpenHashSet(),
            candidates = new LongOpenHashSet(),
            fuels = new LongOpenHashSet(),
            controls = new LongOpenHashSet(),
            channels = new LongOpenHashSet(),
            exchangers = new LongOpenHashSet(),
            corium = new LongOpenHashSet(),
            visited = new LongOpenHashSet(),
            reads = new LongOpenHashSet();
    private final Map<Long, Projection> projection = new LinkedHashMap<>();
    private boolean complete = true;
    private float resistanceSum, resistanceMaximum, samples;
    private int conductors,
            minX = Integer.MAX_VALUE,
            maxX = Integer.MIN_VALUE,
            minZ = Integer.MAX_VALUE,
            maxZ = Integer.MIN_VALUE;

    private PWRTopology(View view) {
        this.view = view;
    }

    static Result scan(View view, BlockPos trigger) {
        return new PWRTopology(view).scan(trigger);
    }

    private int flags(BlockPos position) {
        reads.add(position.asLong());
        if (!view.valid(position)) return LOADED;
        int flags = view.flags(position);
        if ((flags & LOADED) == 0) complete = false;
        return flags;
    }

    private Result scan(BlockPos trigger) {
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(trigger);
        while (!queue.isEmpty()) {
            BlockPos position = queue.removeLast();
            if (!visited.add(position.asLong())) continue;
            int cell = flags(position);
            if ((cell & LOADED) == 0 || (cell & (PART | FINITE_CORIUM | SOLID_CORIUM)) == 0)
                continue;
            if ((cell & FINITE_CORIUM) != 0) corium.add(position.asLong());
            else {
                members.add(position.asLong());
                if ((cell & (PART | ACTIVE | CANDIDATE)) == (PART | ACTIVE | CANDIDATE))
                    candidates.add(position.asLong());
                boolean fuel = (cell & (FUEL | ACTIVE)) == (FUEL | ACTIVE);
                if (fuel) fuels.add(position.asLong());
                if ((cell & (CONTROL | ACTIVE)) == (CONTROL | ACTIVE))
                    controls.add(position.asLong());
                if ((cell & (CHANNEL | CONDUCTOR)) != 0) channels.add(position.asLong());
                if ((cell & CONDUCTOR) != 0) conductors++;
                if ((cell & EXCHANGER) != 0) exchangers.add(position.asLong());
                if ((cell & DISPLAY) != 0) project(position, fuel);
            }
            for (int face = Direction.VALUES.length - 1; face >= 0; face--)
                for (int distance = 1; distance <= 2; distance++) {
                    Direction direction = Direction.VALUES[face];
                    BlockPos neighbor = position.relative(direction, distance);
                    if (!view.valid(neighbor)) break;
                    int next = flags(neighbor);
                    if ((next & LOADED) == 0) continue;
                    if (distance == 1 && (next & (PART | FINITE_CORIUM | SOLID_CORIUM)) != 0)
                        queue.addLast(neighbor);
                    if ((next & PART) != 0) continue;
                    samples++;
                    if ((next & SOLID) != 0) {
                        float strength = view.resistance(neighbor);
                        resistanceSum += strength;
                        resistanceMaximum = Math.max(resistanceMaximum, strength);
                    }
                }
        }
        fillProjection();
        return new Result(
                members,
                candidates,
                fuels,
                controls,
                channels,
                exchangers,
                corium,
                reads,
                conductors,
                PWRDiagnosisMath.toughness(resistanceSum, resistanceMaximum, samples),
                List.copyOf(projection.values()),
                complete);
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }

    private void project(BlockPos position, boolean fuel) {
        long key = key(position.getX(), position.getZ());
        Projection old = projection.get(key);
        int previous = old == null ? Integer.MIN_VALUE : old.y;
        boolean previousFuel = old != null && old.fuel;
        if ((position.getY() > previous || fuel && !previousFuel) && (fuel || !previousFuel)) {
            projection.put(
                    key, new Projection(position.getX(), position.getY(), position.getZ(), fuel));
            minX = Math.min(minX, position.getX());
            maxX = Math.max(maxX, position.getX());
            minZ = Math.min(minZ, position.getZ());
            maxZ = Math.max(maxZ, position.getZ());
        }
    }

    private void fillProjection() {
        for (Projection from : List.copyOf(projection.values()))
            for (Direction direction : PROJECTION_DIRECTIONS) {
                List<Long> gap = new ArrayList<>();
                for (int distance = 1; ; distance++) {
                    int x = from.x + direction.getStepX() * distance,
                            z = from.z + direction.getStepZ() * distance;
                    if (x < minX || x > maxX || z < minZ || z > maxZ) break;
                    long key = key(x, z);
                    Projection to = projection.get(key);
                    if (to != null) {
                        int height = Math.min(from.y, to.y);
                        for (long missing : gap)
                            projection.put(
                                    missing,
                                    new Projection(
                                            (int) (missing >> 32), height, (int) missing, false));
                        break;
                    }
                    gap.add(key);
                }
            }
    }
}
