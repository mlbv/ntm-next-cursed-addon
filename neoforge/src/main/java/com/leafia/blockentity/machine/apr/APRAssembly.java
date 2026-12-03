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

package com.leafia.blockentity.machine.apr;

import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.uninos.graph.PhysicalGraph;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.machine.apr.APRComponentBlock;
import com.leafia.blocks.machine.apr.APRComponentContent;
import com.leafia.blocks.machine.apr.APRFluidIOBlock;
import com.leafia.blocks.machine.apr.APRPowerOutletBlock;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class APRAssembly {
    private static final long[] NONE = new long[0];
    private static final APRComponentBlock.Type[] COMPONENT_TYPES = APRComponentBlock.Type.values();
    private final Long2IntOpenHashMap cells = new Long2IntOpenHashMap(),
            chunks = new Long2IntOpenHashMap();
    private final LongOpenHashSet attached = new LongOpenHashSet();
    private long[] owners = new long[256];
    private int[] next = new int[256];
    private int size, free = -1;

    private APRAssembly() {
        cells.defaultReturnValue(-1);
        chunks.defaultReturnValue(-1);
    }

    private static @Nullable BlockState readState(ServerLevel server, BlockPos position) {
        var chunk = MultiblockCoreBlock.readableChunk(server, position.getX(), position.getZ());
        return chunk == null ? null : chunk.getBlockState(position);
    }

    public static boolean validateAndBind(APRCoreBlockEntity core) {
        var server = (ServerLevel) core.getLevel();
        for (var entry : core.requirements.long2ByteEntrySet()) {
            var position = core.getBlockPos().offset(BlockPos.of(entry.getLongKey()));
            var state = readState(server, position);
            if (state == null || !matches(entry.getByteValue(), state)) return false;
            if (state.getBlock() instanceof APRFluidIOBlock
                    && !(ChunkUtil.blockEntityIfLoaded(server, position)
                            instanceof APRFluidIOBlockEntity)) return false;
        }
        bindPorts(core, server, true);
        core.structureReadable(true);
        return true;
    }

    static BlockState requiredState(byte required) {
        if (required == APRRequirements.AIR) return Blocks.AIR.defaultBlockState();
        if (required == APRRequirements.OUTLET)
            return CursedBlocks.APR_OUTLET.get().defaultBlockState();
        return APRComponentContent.state(COMPONENT_TYPES[required]);
    }

    static boolean matches(byte required, BlockState state) {
        if (required == APRRequirements.AIR)
            return state.canBeReplaced() && !state.isSolid() && state.getFluidState().isEmpty();
        if (required == APRRequirements.OUTLET)
            return state.getBlock() instanceof APRPowerOutletBlock;
        if (required == APRRequirements.SUPPORT && state.getBlock() instanceof APRFluidIOBlock)
            return true;
        if (!(state.getBlock() instanceof APRComponentBlock)) return false;
        int type = state.getValue(APRComponentBlock.TYPE).ordinal();
        if (required == APRRequirements.PLATING || required == APRRequirements.PLATING_DARK)
            return type == APRRequirements.PLATING || type == APRRequirements.PLATING_DARK;
        return type == required;
    }

    private static void bindPorts(APRCoreBlockEntity core, ServerLevel server, boolean redraw) {
        if (ChunkUtil.blockEntityIfLoaded(server, core.getBlockPos().below(5))
                instanceof APRPowerOutletBlockEntity outlet) outlet.refreshCore();
        for (var entry : core.requirements.long2ByteEntrySet())
            if (entry.getByteValue() == APRRequirements.SUPPORT) {
                var position = core.getBlockPos().offset(BlockPos.of(entry.getLongKey()));
                if (ChunkUtil.blockEntityIfLoaded(server, position)
                                instanceof APRFluidIOBlockEntity port
                        && port.bind(core.getBlockPos(), core.radius(closest(core, position)))
                        && redraw) PhysicalGraph.refreshAround(server, position);
            }
    }

    private static int closest(APRCoreBlockEntity core, BlockPos position) {
        double dx = position.getX() - core.getBlockPos().getX(),
                dz = position.getZ() - core.getBlockPos().getZ();
        double distance = Math.sqrt(dx * dx + dz * dz), closest = Double.MAX_VALUE;
        int chamber = 0;
        for (int i = 0; i < core.chamberCount(); i++) {
            double difference = Math.abs(distance - core.radius(i));
            if (difference < closest) {
                closest = difference;
                chamber = i;
            }
        }
        return chamber;
    }

    public static void attach(APRCoreBlockEntity core) {
        var server = (ServerLevel) core.getLevel();
        var index = ((com.leafia.extprop.CursedLevelState) (server)).leafia$aprAssembly();
        if (index == null)
            ((com.leafia.extprop.CursedLevelState) (server))
                    .leafia$aprAssembly(index = new APRAssembly());
        long owner = core.getBlockPos().asLong();
        if (index.attached.add(owner)) {
            var usedChunks = new LongOpenHashSet();
            usedChunks.add(ChunkPos.pack(core.getBlockPos()));
            for (long relative : core.requirements.keySet()) {
                var cell = core.getBlockPos().offset(BlockPos.of(relative));
                index.insert(index.cells, cell.asLong(), owner);
                usedChunks.add(ChunkPos.pack(cell));
            }
            for (long chunk : usedChunks) index.insert(index.chunks, chunk, owner);
        }
        refresh(core, server);
    }

    public static void detach(APRCoreBlockEntity core) {
        if (!(core.getLevel() instanceof ServerLevel server)) return;
        core.structureReadable(false);
        var index = ((com.leafia.extprop.CursedLevelState) (server)).leafia$aprAssembly();
        long owner = core.getBlockPos().asLong();
        if (index == null || !index.attached.remove(owner)) return;
        var usedChunks = new LongOpenHashSet();
        usedChunks.add(ChunkPos.pack(core.getBlockPos()));
        for (long relative : core.requirements.keySet()) {
            var cell = core.getBlockPos().offset(BlockPos.of(relative));
            index.remove(index.cells, cell.asLong(), owner);
            usedChunks.add(ChunkPos.pack(cell));
        }
        for (long chunk : usedChunks) index.remove(index.chunks, chunk, owner);
    }

    private static void refresh(APRCoreBlockEntity core, ServerLevel server) {
        if (!core.assembled()) return;
        BlockPos invalid = null;
        boolean readable = true;
        for (var entry : core.requirements.long2ByteEntrySet()) {
            var position = core.getBlockPos().offset(BlockPos.of(entry.getLongKey()));
            var state = readState(server, position);
            if (state == null) readable = false;
            else if (!matches(entry.getByteValue(), state) && invalid == null) invalid = position;
        }
        core.structureReadable(readable);
        if (invalid != null) core.disassemble(invalid);
        else if (readable) bindPorts(core, server, false);
    }

    public static void changed(ServerLevel server, BlockPos position) {
        var index = ((com.leafia.extprop.CursedLevelState) (server)).leafia$aprAssembly();
        if (index == null) return;
        long[] affected = index.snapshot(index.cells, position.asLong());
        for (long owner : affected) {
            if (!(ChunkUtil.blockEntityIfLoaded(server, BlockPos.of(owner))
                            instanceof APRCoreBlockEntity core)
                    || !core.assembled()) continue;
            byte required =
                    core.requirements.get(
                            BlockPos.asLong(
                                    position.getX() - core.getBlockPos().getX(),
                                    position.getY() - core.getBlockPos().getY(),
                                    position.getZ() - core.getBlockPos().getZ()));
            var state = readState(server, position);
            if (state != null && !matches(required, state)) core.disassemble(position);
        }
    }

    public static void chunkReadabilityChanged(ServerLevel server, long chunk, boolean readable) {
        var index = ((com.leafia.extprop.CursedLevelState) (server)).leafia$aprAssembly();
        if (index == null) return;
        for (long owner : index.snapshot(index.chunks, chunk))
            if (ChunkUtil.blockEntityIfLoaded(server, BlockPos.of(owner))
                    instanceof APRCoreBlockEntity core) {
                if (readable) refresh(core, server);
                else core.structureReadable(false);
            }
    }

    private void insert(Long2IntOpenHashMap heads, long key, long owner) {
        int head = heads.get(key);
        for (int node = head; node != -1; node = next[node]) if (owners[node] == owner) return;
        int node;
        if (free != -1) {
            node = free;
            free = next[node];
        } else {
            node = size++;
            if (node == owners.length) {
                owners = Arrays.copyOf(owners, owners.length * 2);
                next = Arrays.copyOf(next, next.length * 2);
            }
        }
        owners[node] = owner;
        next[node] = head;
        heads.put(key, node);
    }

    private void remove(Long2IntOpenHashMap heads, long key, long owner) {
        int previous = -1;
        for (int node = heads.get(key); node != -1; node = next[node]) {
            if (owners[node] == owner) {
                if (previous == -1) {
                    if (next[node] == -1) heads.remove(key);
                    else heads.put(key, next[node]);
                } else next[previous] = next[node];
                next[node] = free;
                free = node;
                return;
            }
            previous = node;
        }
    }

    private long[] snapshot(Long2IntOpenHashMap heads, long key) {
        int head = heads.get(key);
        if (head == -1) return NONE;
        int count = 0;
        for (int node = head; node != -1; node = next[node]) count++;
        var result = new long[count];
        int at = 0;
        for (int node = head; node != -1; node = next[node]) result[at++] = owners[node];
        return result;
    }
}
