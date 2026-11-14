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

package com.leafia.client.render;

import com.leafia.blockentity.machine.storage.RackBlockEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

public final class RackPoses {
    private RackPoses() {}

    public static float yaw(Direction facing) {
        return switch (facing) {
            case NORTH -> 180;
            case SOUTH -> 0;
            case WEST -> 270;
            case EAST -> 90;
            default -> throw new IllegalArgumentException("Vertical rack facing");
        };
    }

    public static Matrix4f world(Matrix4f pose, Direction facing) {
        return pose.identity()
                .translate(.5F, 0, .5F)
                .rotateY((float) Math.toRadians(yaw(facing)))
                .translate(0, 0, -.5F);
    }

    public static Matrix4f stored(Matrix4f pose, Direction facing, int index) {
        world(pose, facing)
                .translate((index & 1) == 0 ? -1.125F : .125F, index < 2 ? .375F : 1.75F, .375F);
        return pose.translate(1, 0, 0).rotateY((float) Math.PI);
    }

    public static void extract(
            MovingBlockRenderState output,
            RackBlockEntity rack,
            BlockState state,
            boolean retained) {
        ClientLevel level = (ClientLevel) rack.getLevel();
        output.blockState = state;
        output.blockPos = rack.getBlockPos();
        output.randomSeedPos = rack.getBlockPos();
        output.biome = level.getBiome(rack.getBlockPos());
        output.cardinalLighting = level.cardinalLighting();
        output.lightEngine = retained ? LevelLightEngine.EMPTY : level.getLightEngine();
    }

    public static AABB bounds(RackBlockEntity rack) {
        return new AABB(rack.getBlockPos()).inflate(1, 0, 1).expandTowards(0, 2, 0);
    }
}
