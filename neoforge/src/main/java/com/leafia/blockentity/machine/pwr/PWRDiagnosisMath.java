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

final class PWRDiagnosisMath {
    private PWRDiagnosisMath() {}

    static int toughness(float resistanceSum, float resistanceMaximum, float samples) {
        float average = resistanceSum / Math.max(samples, 1);
        float weighted = average * .8F + resistanceMaximum * .2F;
        return (int) (Math.pow(weighted, .25) * 4800);
    }

    static float channelScale(BlockPos top, int height, Iterable<BlockPos> channels) {
        float weight = 0;
        for (BlockPos channel : channels) weight += influence(top, height, channel);
        return (float) (Math.pow(weight, .35) / Math.pow(height, .35));
    }

    static float exchangerScale(BlockPos top, int height, Iterable<BlockPos> exchangers) {
        float weight = 0;
        for (BlockPos exchanger : exchangers) weight += influence(top, height, exchanger);
        return 1 + weight / height;
    }

    private static double influence(BlockPos top, int height, BlockPos component) {
        int x = component.getX() - top.getX(),
                y = component.getY() - top.getY(),
                z = component.getZ() - top.getZ();
        y += Math.clamp(-y, 0, height);
        return Math.pow(
                Math.max(1 - Math.sqrt((double) x * x + (double) y * y + (double) z * z) / 3F, 0),
                .2F);
    }

    static BlockPos local(Direction terminalFacing, BlockPos terminal, BlockPos position) {
        BlockPos relative = position.subtract(terminal);
        return switch (terminalFacing.getOpposite()) {
            case NORTH -> relative;
            case SOUTH -> new BlockPos(-relative.getX(), relative.getY(), -relative.getZ());
            case WEST -> new BlockPos(-relative.getZ(), relative.getY(), relative.getX());
            case EAST -> new BlockPos(relative.getZ(), relative.getY(), -relative.getX());
            default -> throw new IllegalArgumentException("PWR terminal facing " + terminalFacing);
        };
    }

    static BlockPos global(Direction terminalFacing, BlockPos terminal, BlockPos position) {
        return switch (terminalFacing.getOpposite()) {
            case NORTH -> terminal.offset(position);
            case SOUTH -> terminal.offset(-position.getX(), position.getY(), -position.getZ());
            case WEST -> terminal.offset(position.getZ(), position.getY(), -position.getX());
            case EAST -> terminal.offset(-position.getZ(), position.getY(), position.getX());
            default -> throw new IllegalArgumentException("PWR terminal facing " + terminalFacing);
        };
    }
}
