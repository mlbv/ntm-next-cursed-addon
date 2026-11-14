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

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public record PWRTerminalLayout(int minX, int maxX, int minZ, int maxZ) {
    public PWRTerminalLayout {
        if (minX > maxX || minZ > maxZ)
            throw new IllegalArgumentException("Empty PWR terminal projection");
    }

    public int rawWidth() {
        return Math.addExact(
                Math.multiplyExact(Math.addExact(Math.subtractExact(maxX, minX), 1), 18), 20);
    }

    public int rawHeight() {
        return Math.addExact(
                Math.multiplyExact(Math.addExact(Math.subtractExact(maxZ, minZ), 1), 18), 20);
    }

    public View view(int width, int height) {
        double scale =
                Math.min(
                        Math.min(176 / (double) rawWidth(), (height - 105) / (double) rawHeight()),
                        1);
        int offset = (int) Math.round(rawHeight() * scale) + 5 - 18 - 10;
        int imageHeight = offset + 100,
                top = (height - imageHeight) / 2 - 5,
                left = width / 2 - 45 - 176 / 2;
        return new View(this, scale, offset, left, top, imageHeight);
    }

    public static BlockPos toLocal(Direction terminalFacing, BlockPos terminal, BlockPos world) {
        BlockPos relative = world.subtract(terminal);
        return switch (terminalFacing.getOpposite()) {
            case NORTH -> relative;
            case SOUTH -> new BlockPos(-relative.getX(), relative.getY(), -relative.getZ());
            case WEST -> new BlockPos(-relative.getZ(), relative.getY(), relative.getX());
            case EAST -> new BlockPos(relative.getZ(), relative.getY(), -relative.getX());
            default -> throw new IllegalArgumentException("Vertical PWR terminal facing");
        };
    }

    public static BlockPos toGlobal(Direction terminalFacing, BlockPos terminal, BlockPos local) {
        return switch (terminalFacing.getOpposite()) {
            case NORTH -> terminal.offset(local.getX(), local.getY(), local.getZ());
            case SOUTH -> terminal.offset(-local.getX(), local.getY(), -local.getZ());
            case WEST -> terminal.offset(local.getZ(), local.getY(), -local.getX());
            case EAST -> terminal.offset(-local.getZ(), local.getY(), local.getX());
            default -> throw new IllegalArgumentException("Vertical PWR terminal facing");
        };
    }

    public record View(
            PWRTerminalLayout layout,
            double scale,
            int containerOffset,
            int left,
            int top,
            int imageHeight) {
        public int rawSlotX(int localX) {
            return (int) ((left + 45 + 176 / 2) / scale)
                    - layout.rawWidth() / 2
                    + (localX - layout.minX) * 18
                    + 10;
        }

        public int rawSlotY(int localZ) {
            return (int) (top / scale) + (localZ - layout.minZ) * 18;
        }

        public double slotX(int localX) {
            return (rawSlotX(localX) + 1) * scale;
        }

        public double slotY(int localZ) {
            return (rawSlotY(localZ) + 1) * scale;
        }

        public int sliderX(int index) {
            return left + 244 + 19 * index;
        }

        public int sliderY() {
            return top + containerOffset + 7;
        }

        public double sliderPosition(double mouseY) {
            return Math.clamp((mouseY - (sliderY() + 18 + 88)) / -88, 0, 1);
        }
    }
}
