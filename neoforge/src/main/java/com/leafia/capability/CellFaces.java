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

package com.leafia.capability;

import com.hbm.blockentity.TransitionWatch;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class CellFaces implements TransitionWatch.ChunkWatcher {
    public interface Face {
        void cellSuspended();

        void cellResumed();
    }

    private final ServerLevel level;
    private final Long2ObjectOpenHashMap<ArrayList<Face>> byChunk = new Long2ObjectOpenHashMap<>();

    public CellFaces(ServerLevel level) {
        this.level = level;
    }

    public static boolean remote(Level level, BlockEntity host, BlockPos cell) {
        return level instanceof ServerLevel
                && ChunkPos.pack(cell) != ChunkPos.pack(host.getBlockPos());
    }

    public static CellFaces of(Level level) {
        return ((com.leafia.extprop.CursedLevelState) (((ServerLevel) level))).leafia$cellFaces();
    }

    public static void published(ServerLevel level, long chunk) {
        CellFaces faces =
                ((com.leafia.extprop.CursedLevelState) (level)).leafia$cellFacesIfPresent();
        if (faces != null) faces.resumed(chunk);
    }

    public boolean file(BlockPos cell, Face face) {
        long chunk = ChunkPos.pack(cell);
        byChunk.computeIfAbsent(chunk, _ -> new ArrayList<>(2)).add(face);
        return ((com.hbm.interfaces.injected.ServerLevelExtension) (level))
                .hbm$publishedChunks()
                .contains(chunk);
    }

    public void leave(BlockPos cell, Face face) {
        long chunk = ChunkPos.pack(cell);
        ArrayList<Face> faces = byChunk.get(chunk);
        faces.remove(face);
        if (faces.isEmpty()) byChunk.remove(chunk);
    }

    @Override
    public void suspended(long chunk) {
        ArrayList<Face> faces = byChunk.get(chunk);
        if (faces == null) return;
        for (int i = 0; i < faces.size(); i++) faces.get(i).cellSuspended();
    }

    @Override
    public void resumed(long chunk) {
        ArrayList<Face> faces = byChunk.get(chunk);
        if (faces == null) return;
        for (int i = 0; i < faces.size(); i++) faces.get(i).cellResumed();
    }
}
