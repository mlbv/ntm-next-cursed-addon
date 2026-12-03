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

package com.leafia.blockentity.network;

import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blockentity.TransitionWatch;
import com.hbm.interfaces.injected.TransitionHost;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.network.SPKCableBlock;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public final class SPKCableBlockEntity extends BlockEntity implements BlockEntityTicks {
    public record Beam(Direction direction, BlockPos target, boolean terminal) {}

    public record Frame(List<Beam> beams, AABB bounds) {}

    private final Link[] links = new Link[6];
    private int previousMask = -1;
    private volatile Frame frame;
    private boolean changed;

    public SPKCableBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.SPK_CABLE.get(), position, state);
        frame = new Frame(List.of(), new AABB(position));
        for (Direction direction : Direction.VALUES)
            links[direction.ordinal()] = new Link(direction);
    }

    public Frame frame() {
        return frame;
    }

    @Override
    public void tickClient() {
        if (!DfcRuntimeData.enabled()) {
            for (Link link : links) link.clear();
            if (changed) publishFrame();
            return;
        }
        int mask = SPKCableBlock.mask(getBlockState());
        if (mask != previousMask) {
            previousMask = mask;
            changed = true;
            for (Link link : links) link.clear();
        }
        if (!SPKCableBlock.straight(mask)) {
            for (Link link : links) {
                if ((mask & 1 << link.direction.ordinal()) == 0) {
                    link.clear();
                    continue;
                }
                if (link.peer instanceof SPKCableBlockEntity cable
                        && cable.links[link.direction.getOpposite().ordinal()].peer != this)
                    link.clear();
                if (link.peer == null) discover(link);
            }
        }
        if (changed) publishFrame();
    }

    private void discover(Link link) {
        BlockPos.MutableBlockPos target = worldPosition.mutable();
        for (; ; ) {
            target.move(link.direction);
            BlockEntity candidate = ChunkUtil.blockEntityIfLoaded(level, target);
            if (candidate instanceof SPKCableBlockEntity cable) {
                int mask = SPKCableBlock.mask(cable.getBlockState());
                if (SPKCableBlock.straight(mask)) continue;
                if ((mask & 1 << link.direction.getOpposite().ordinal()) == 0) return;
                link.set(cable, false);
                Link reverse = cable.links[link.direction.getOpposite().ordinal()];
                if (reverse.peer != this) {
                    reverse.set(this, false);
                    link.emit = true;
                }
                return;
            }
            if (candidate != null) {
                var state = candidate.getBlockState();
                if (SPKContracts.RECEIVER.at(level, target, state, link.direction.getOpposite())
                        != null) {
                    link.set(candidate, true);
                    link.emit = true;
                }
            }
            return;
        }
    }

    @Override
    public void setRemoved() {
        for (Link link : links) link.clear();
        super.setRemoved();
    }

    private void publishFrame() {
        List<Beam> beams = new ArrayList<>();
        AABB bounds = new AABB(worldPosition);
        for (Link link : links)
            if (link.peer != null && link.emit) {
                BlockPos target = link.peer.getBlockPos();
                beams.add(new Beam(link.direction, target, link.terminal));
                bounds = bounds.minmax(new AABB(target));
            }
        frame = new Frame(List.copyOf(beams), bounds.inflate(1 / 16D));
        changed = false;
    }

    private final class Link implements TransitionWatch.Watcher {
        final Direction direction;
        @Nullable BlockEntity peer;
        boolean emit;
        boolean terminal;

        Link(Direction direction) {
            this.direction = direction;
        }

        void clear() {
            BlockEntity held = peer;
            if (held == null) return;
            peer = null;
            emit = false;
            terminal = false;
            changed = true;
            transitions().unwatch(held.getBlockPos().asLong(), this);
        }

        void set(BlockEntity target, boolean terminal) {
            if (peer == target && this.terminal == terminal) return;
            if (peer != target) {
                clear();
                transitions().watch(target.getBlockPos().asLong(), this);
            }
            peer = target;
            this.terminal = terminal;
            emit = false;
            changed = true;
        }

        @Override
        public void gone(BlockEntity be, boolean expired) {
            clear();
        }

        private TransitionWatch transitions() {
            return ((TransitionHost) level).hbm$transitions();
        }
    }
}
