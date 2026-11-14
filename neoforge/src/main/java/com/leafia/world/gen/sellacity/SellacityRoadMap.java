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

package com.leafia.world.gen.sellacity;

import java.util.Random;

public final class SellacityRoadMap {
    public static final int SIZE = 140, WIDTH = 7;
    private final long worldSeed, oddX, oddZ;
    private final long[] keys = new long[4];
    private final byte[] pages = new byte[4 * SIZE * SIZE];
    private int valid;

    public SellacityRoadMap(long worldSeed, int dimensionSalt) {
        this.worldSeed = worldSeed;
        var random = new Random(worldSeed + dimensionSalt);
        oddX = random.nextLong() / 2L * 2L + 1L;
        oddZ = random.nextLong() / 2L * 2L + 1L;
    }

    public int at(int roadX, int roadZ) {
        int px = Math.floorDiv(roadX, SIZE),
                pz = Math.floorDiv(roadZ, SIZE),
                slot = (px & 1) | ((pz & 1) << 1);
        long key = ((long) px << 32) | (pz & 0xffffffffL);
        int offset = Math.floorMod(roadX, SIZE) + Math.floorMod(roadZ, SIZE) * SIZE;
        synchronized (this) {
            if ((valid & (1 << slot)) != 0 && keys[slot] == key)
                return pages[slot * SIZE * SIZE + offset];
        }
        var page = page(px, pz);
        synchronized (this) {
            System.arraycopy(page, 0, pages, slot * SIZE * SIZE, SIZE * SIZE);
            keys[slot] = key;
            valid |= 1 << slot;
        }
        return page[offset];
    }

    public byte[] page(int pageX, int pageZ) {
        var random = new Random((long) pageX * oddX + (long) pageZ * oddZ ^ worldSeed);
        int count = SIZE / WIDTH;
        var cells = new byte[count * count];
        for (int index = 0; index < cells.length; index++) cells[index] = (byte) random.nextInt(2);
        var result = new byte[SIZE * SIZE];
        for (int cx = 0; cx < count; cx++)
            for (int cz = 0; cz < count; cz++) {
                int x = cx * WIDTH, z = cz * WIDTH, index = cx + cz * count;
                if (cells[index] == 0) {
                    for (int offset = 0; offset < WIDTH; offset++)
                        result[x + offset + (z + WIDTH / 2) * SIZE] = 1;
                    if (cx + 1 >= count || cells[index + 1] != cells[index])
                        for (int offset = 0; offset < WIDTH; offset++)
                            set(result, x + WIDTH, z + offset);
                    if (cx == 0 || cells[index - 1] != cells[index])
                        for (int offset = 0; offset < WIDTH; offset++) set(result, x, z + offset);
                } else {
                    for (int offset = 0; offset < WIDTH; offset++)
                        result[x + WIDTH / 2 + (z + offset) * SIZE] = 1;
                    if (cz + 1 >= count || cells[index + count] != cells[index])
                        for (int offset = 0; offset < WIDTH; offset++)
                            set(result, x + offset, z + WIDTH);
                    if (cz == 0 || cells[index - count] != cells[index])
                        for (int offset = 0; offset < WIDTH; offset++) set(result, x + offset, z);
                }
            }
        return result;
    }

    private static void set(byte[] page, int x, int z) {
        if (x < SIZE && z < SIZE) page[x + z * SIZE] = 1;
    }

    public record Cell(int kind, int turns) {}

    public Cell cell(int roadX, int roadZ) {
        if (at(roadX, roadZ) == 0) return null;
        return junction(
                at(roadX, roadZ - 1) == 1,
                at(roadX, roadZ + 1) == 1,
                at(roadX - 1, roadZ) == 1,
                at(roadX + 1, roadZ) == 1);
    }

    public static Cell junction(boolean north, boolean south, boolean west, boolean east) {
        if (north && south && west && east) return new Cell(0, 0);
        if (south && west && east) return new Cell(1, 0);
        if (north && west && east) return new Cell(1, 2);
        if (north && west && south) return new Cell(1, 1);
        if (north && east && south) return new Cell(1, 3);
        if (south && east) return new Cell(2, 0);
        if (north && west) return new Cell(2, 2);
        if (west && south) return new Cell(2, 1);
        if (north && east) return new Cell(2, 3);
        return new Cell(3, west || east ? 1 : 0);
    }
}
