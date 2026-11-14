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

import com.hbm.blockentity.machine.rbmk.RBMKBaseBlockEntity;
import com.leafia.client.particle.RBMKJumpBodyParticle;
import com.leafia.client.particle.RBMKJumpJetParticle;
import com.leafia.client.render.RBMKJumpBlockMeshes;
import com.leafia.packet.RBMKJetPayload;
import com.leafia.packet.RBMKJumpPayload;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

public final class RBMKJumpEffects {
    private static final Long2ObjectOpenHashMap<RBMKJumpBodyParticle> BODIES =
            new Long2ObjectOpenHashMap<>();

    private RBMKJumpEffects() {}

    public static void jet(RBMKJetPayload payload) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level != null && level.dimension().identifier().equals(payload.dimension))
            minecraft.particleEngine.add(
                    new RBMKJumpJetParticle(
                            level, payload.x, payload.y, payload.z, payload.lifetime));
    }

    public static void body(RBMKJumpPayload payload) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level == null
                || !level.dimension().identifier().equals(payload.dimension)
                || !(level.getBlockEntity(payload.core) instanceof RBMKBaseBlockEntity owner))
            return;
        long key = payload.core.asLong();
        var old = BODIES.get(key);
        if (old != null && old.isAlive() && old.owner == owner) return;
        if (old != null) old.remove();
        var actor = new RBMKJumpBodyParticle(level, owner);
        BODIES.put(key, actor);
        minecraft.particleEngine.add(actor);
    }

    public static void retire(RBMKJumpBodyParticle actor) {
        BODIES.remove(actor.core.asLong(), actor);
    }

    public static void blockChanged(ClientLevel level, BlockPos position) {
        for (var actor : List.copyOf(BODIES.values()))
            if (actor.level() == level && actor.depends(position)) {
                if (level.getBlockEntity(actor.core) != actor.owner) actor.remove();
                else actor.rebuild();
            }
    }

    public static void chunkChanged(ClientLevel level, ChunkPos chunk) {
        for (var actor : List.copyOf(BODIES.values()))
            if (actor.level() == level) {
                for (long position : actor.geometry().dependencies())
                    if ((BlockPos.getX(position) >> 4) == chunk.x()
                            && (BlockPos.getZ(position) >> 4) == chunk.z()) {
                        if (level.getBlockEntity(actor.core) != actor.owner) actor.remove();
                        else actor.rebuild();
                        break;
                    }
            }
    }

    public static void reload() {
        RBMKJumpBlockMeshes.clear();
        for (var actor : List.copyOf(BODIES.values())) actor.rebuild();
    }

    public static void clear() {
        for (var actor : List.copyOf(BODIES.values())) actor.remove();
        BODIES.clear();
        RBMKJumpBlockMeshes.clear();
    }
}
