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

package com.leafia.blockentity.machine.elevator;

import com.hbm.util.ChunkUtil;
import com.leafia.blocks.machine.elevator.ElevatorFloorBlock;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

public final class ElevatorPulleyIndex {
    private record Column(
            TreeMap<Integer, BlockPos> pulleys,
            Map<BlockPos, Integer> floors,
            Map<Integer, TreeMap<Integer, HashSet<BlockPos>>> destinations) {}

    private final Map<Long, Column> columns = new HashMap<>();

    private ElevatorPulleyIndex() {}

    private static long key(BlockPos position) {
        return (long) position.getX() << 32 | Integer.toUnsignedLong(position.getZ());
    }

    private static Column column(ServerLevel level, BlockPos position) {
        var index = ((com.leafia.extprop.CursedLevelState) (level)).leafia$elevatorPulleys();
        if (index == null)
            ((com.leafia.extprop.CursedLevelState) (level))
                    .leafia$elevatorPulleys(index = new ElevatorPulleyIndex());
        return index.columns.computeIfAbsent(
                key(position),
                ignored -> new Column(new TreeMap<>(), new HashMap<>(), new HashMap<>()));
    }

    private static @Nullable Column find(ServerLevel level, BlockPos position) {
        var index = ((com.leafia.extprop.CursedLevelState) (level)).leafia$elevatorPulleys();
        return index == null ? null : index.columns.get(key(position));
    }

    public static void add(ServerLevel level, BlockPos position) {
        var column = column(level, position);
        column.pulleys.put(position.getY(), position.immutable());
        refresh(level, column);
    }

    public static void remove(ServerLevel level, BlockPos position) {
        var column = find(level, position);
        if (column == null) return;
        column.pulleys.remove(position.getY());
        refresh(level, column);
    }

    public static void watch(ServerLevel level, BlockPos center, BlockPos floor, int number) {
        unwatch(level, center, floor);
        var column = column(level, center);
        column.floors.put(floor.immutable(), number);
        column.destinations
                .computeIfAbsent(number, ignored -> new TreeMap<>())
                .computeIfAbsent(floor.getY(), ignored -> new HashSet<>())
                .add(floor.immutable());
    }

    public static void unwatch(ServerLevel level, BlockPos center, BlockPos floor) {
        var column = find(level, center);
        if (column == null) return;
        var number = column.floors.remove(floor);
        if (number == null) return;
        var heights = column.destinations.get(number);
        var markers = heights.get(floor.getY());
        markers.remove(floor);
        if (markers.isEmpty()) heights.remove(floor.getY());
        if (heights.isEmpty()) column.destinations.remove(number);
    }

    private static void refresh(ServerLevel level, Column column) {
        for (var position : List.copyOf(column.floors.keySet()))
            if (ChunkUtil.blockEntityIfLoaded(level, position)
                    instanceof ElevatorFloorBlockEntity floor) floor.refreshLinks();
    }

    public static OptionalDouble destination(
            ServerLevel level, BlockPos center, BlockPos pulley, int number) {
        var column = find(level, center);
        if (column == null || ChunkUtil.chunkIfLoaded(level, center) == null)
            return OptionalDouble.empty();
        var heights = column.destinations.get(number);
        if (heights == null) return OptionalDouble.empty();
        OptionalDouble result = OptionalDouble.empty();
        for (var entry : heights.entrySet())
            for (var position : entry.getValue())
                if (ChunkUtil.blockEntityIfLoaded(level, position)
                                instanceof ElevatorFloorBlockEntity floor
                        && floor.floor() == number
                        && pulley.equals(floor.pulleyPosition())
                        && key(
                                        position.relative(
                                                floor.getBlockState()
                                                        .getValue(ElevatorFloorBlock.FACING)
                                                        .getOpposite()))
                                == key(center)) {
                    if (result.isPresent() && result.getAsDouble() != entry.getKey())
                        return OptionalDouble.empty();
                    result = OptionalDouble.of(entry.getKey());
                    break;
                }
        return result;
    }

    public static @Nullable ElevatorPulleyBlockEntity above(ServerLevel level, BlockPos position) {
        var column = find(level, position);
        if (column == null) return null;
        for (var target : column.pulleys.tailMap(position.getY(), true).values()) {
            var chunk = ChunkUtil.chunkIfLoaded(level, target);
            if (chunk == null) return null;
            var pulley = ElevatorLinks.pulley(level, target);
            if (pulley != null) return pulley;
        }
        return null;
    }
}
