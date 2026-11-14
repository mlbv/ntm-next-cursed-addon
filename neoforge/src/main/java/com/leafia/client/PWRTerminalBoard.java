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

package com.leafia.client;

import com.leafia.blockentity.machine.pwr.PWRMenuView;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.util.List;

public final class PWRTerminalBoard {
    public static final int STRIDE = 6;

    private record Tile(int width, int height, int u, int v, int x, int y) {}

    private record Edge(Tile lu, Tile ru, Tile ld, Tile rd) {}

    private PWRTerminalBoard() {}

    public static int[] blits(List<PWRMenuView.Cell> cells, int minX, int minZ) {
        var occupied = new LongLinkedOpenHashSet();
        for (var cell : cells) occupied.add(key(cell.x(), cell.z()));
        var edges = new Long2ObjectLinkedOpenHashMap<Edge>();
        for (var iterator = occupied.iterator(); iterator.hasNext(); ) {
            long position = iterator.nextLong();
            int x = (int) (position >> 32), z = (int) position;
            for (int direction = 0; direction < 4; direction++) {
                int dx =
                        switch (direction) {
                            case 1 -> -1;
                            case 3 -> 1;
                            default -> 0;
                        };
                int dz =
                        switch (direction) {
                            case 0 -> 1;
                            case 2 -> -1;
                            default -> 0;
                        };
                int rx = -dz, rz = dx;
                int fx = x + dx, fz = z + dz;
                if (occupied.contains(key(fx, fz))) continue;
                boolean right = !occupied.contains(key(x + rx, z + rz));
                boolean left = !occupied.contains(key(x - rx, z - rz));
                boolean rightDown = !occupied.contains(key(x - dx + rx, z - dz + rz));
                boolean leftDown = !occupied.contains(key(x - dx - rx, z - dz - rz));
                boolean rightUp = !occupied.contains(key(fx + rx, fz + rz));
                boolean leftUp = !occupied.contains(key(fx - rx, fz - rz));
                boolean rightTwoUp = !occupied.contains(key(fx + rx * 2, fz + rz * 2));
                boolean leftTwoUp = !occupied.contains(key(fx - rx * 2, fz - rz * 2));
                if (!leftUp && rightUp) {
                    put(
                            edges,
                            fx,
                            fz,
                            direction,
                            a(dx, dz, 0, 0),
                            a(dx, dz, 1, 1),
                            a(dx, dz, 0, 0),
                            a(dx, dz, 0, 0));
                    if (right && !rightDown)
                        put(
                                edges,
                                fx + rx,
                                fz + rz,
                                direction,
                                a(dx, dz, 2, 2),
                                b(dx, dz, 0, 0),
                                a(dx, dz, 1, 1),
                                a(dx, dz, 2, 2));
                } else if (leftUp && !rightUp) {
                    put(
                            edges,
                            fx,
                            fz,
                            direction,
                            a(dx, dz, -1, 1),
                            a(dx, dz, 0, 0),
                            a(dx, dz, 0, 0),
                            a(dx, dz, 0, 0));
                    if (left && !leftDown)
                        put(
                                edges,
                                fx - rx,
                                fz - rz,
                                direction,
                                b(dx, dz, 0, 0),
                                a(dx, dz, -2, 2),
                                a(dx, dz, -2, 2),
                                a(dx, dz, -1, 1));
                } else {
                    put(
                            edges,
                            fx,
                            fz,
                            direction,
                            !leftTwoUp ? a(dx, dz, 2, 2) : b(dx, dz, 0, 0),
                            !rightTwoUp ? a(dx, dz, -2, 2) : b(dx, dz, 0, 0),
                            !leftTwoUp ? b(dx, dz, 0, 1) : a(dx, dz, 0, 2),
                            !rightTwoUp ? b(dx, dz, -1, 1) : a(dx, dz, 0, 2));
                    if (right)
                        put(
                                edges,
                                fx + rx,
                                fz + rz,
                                direction,
                                b(dx, dz, 0, 0),
                                b(dx, dz, 0, 0),
                                a(dx, dz, 1, rightDown ? 0 : 2),
                                rightDown ? b(dx, dz, 0, 0) : a(dx, dz, 2, 2));
                    if (left)
                        put(
                                edges,
                                fx - rx,
                                fz - rz,
                                direction,
                                b(dx, dz, 0, 0),
                                b(dx, dz, 0, 0),
                                leftDown ? b(dx, dz, 0, 0) : a(dx, dz, -2, 2),
                                a(dx, dz, leftDown ? 0 : -1, leftDown ? 1 : 2));
                }
            }
        }
        int[] draws = new int[edges.size() * 4 * STRIDE];
        int cursor = 0;
        for (var entry : edges.long2ObjectEntrySet()) {
            long position = entry.getLongKey();
            int x = ((int) (position >> 32) - minX) * 18;
            int y = ((int) position - minZ) * 18;
            var edge = entry.getValue();
            cursor = emit(draws, cursor, x, y, edge.lu);
            cursor = emit(draws, cursor, x + 9, y, edge.ru);
            cursor = emit(draws, cursor, x, y + 9, edge.ld);
            cursor = emit(draws, cursor, x + 9, y + 9, edge.rd);
        }
        return draws;
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xffffffffL);
    }

    private static void put(
            Long2ObjectLinkedOpenHashMap<Edge> edges,
            int x,
            int z,
            int direction,
            Tile lu,
            Tile ru,
            Tile ld,
            Tile rd) {
        edges.put(
                key(x, z),
                switch (direction) {
                    case 0 -> new Edge(rd, ld, ru, lu);
                    case 1 -> new Edge(ru, rd, lu, ld);
                    case 2 -> new Edge(lu, ru, ld, rd);
                    case 3 -> new Edge(ld, lu, rd, ru);
                    default ->
                            throw new IllegalArgumentException("PWR edge direction " + direction);
                });
    }

    private static int emit(int[] draws, int cursor, int x, int y, Tile tile) {
        draws[cursor++] = x + tile.x;
        draws[cursor++] = y + tile.y;
        draws[cursor++] = tile.u;
        draws[cursor++] = tile.v;
        draws[cursor++] = tile.width;
        draws[cursor++] = tile.height;
        return cursor;
    }

    private static Tile a(int dx, int dz, int right, int forward) {
        return a(2 + dx * forward - dz * right, 2 + dz * forward + dx * right);
    }

    private static Tile b(int dx, int dz, int right, int forward) {
        return b(1 + dx * forward - dz * right, 1 + dz * forward + dx * right);
    }

    private static Tile a(int tx, int ty) {
        int width = 10, height = 10, u = 0, v = 0, x = 0, y = 0;
        switch (tx * 10 + ty) {
            case 21 -> {
                u = 140;
                v = 130;
                x = -1;
                y = -1;
            }
            case 12 -> {
                u = 130;
                v = 141;
                x = -1;
            }
            case 32 -> {
                u = 151;
                v = 140;
                y = -1;
            }
            case 23 -> {
                u = 141;
                v = 151;
            }
            default -> {
                width = 9;
                height = 9;
                switch (tx) {
                    case 0 -> {
                        u = 120;
                        width = 10;
                        x = -1;
                    }
                    case 4 -> {
                        u = 161;
                        width = 10;
                    }
                    default -> u = 131 + (tx - 1) * 10;
                }
                switch (ty) {
                    case 0 -> {
                        v = 120;
                        height = 10;
                        y = -1;
                    }
                    case 4 -> {
                        v = 161;
                        height = 10;
                    }
                    default -> v = 131 + (ty - 1) * 10;
                }
            }
        }
        return new Tile(width, height, u, v, x, y);
    }

    private static Tile b(int tx, int ty) {
        return switch (tx * 10 + ty) {
            case 0 -> new Tile(9, 10, 121, 172, 0, -1);
            case 10 -> new Tile(9, 10, 131, 172, 0, -1);
            case 20 -> new Tile(10, 9, 141, 173, 0, 0);
            case 1 -> new Tile(10, 9, 120, 183, -1, 0);
            case 11 -> new Tile(9, 9, 131, 183, 0, 0);
            case 21 -> new Tile(10, 9, 141, 183, 0, 0);
            case 2 -> new Tile(10, 9, 120, 193, -1, 0);
            case 12 -> new Tile(9, 10, 131, 193, 0, 0);
            case 22 -> new Tile(9, 10, 141, 193, 0, 0);
            default -> throw new IllegalArgumentException("PWR type B tile " + tx + "," + ty);
        };
    }
}
