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

package com.leafia.blockentity;

import com.hbm.blockentity.TransitionWatch;
import java.util.ArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class PeerList<T extends BlockEntity> implements TransitionWatch.Watcher {
    private final ArrayList<T> peers = new ArrayList<>(4);

    public int size() {
        return peers.size();
    }

    public boolean isEmpty() {
        return peers.isEmpty();
    }

    public T get(int index) {
        return peers.get(index);
    }

    public void add(T peer) {
        if (peers.contains(peer)) return;
        peers.add(peer);
        transitions(peer).watch(peer.getBlockPos().asLong(), this);
    }

    public T take() {
        T peer = peers.removeFirst();
        transitions(peer).unwatch(peer.getBlockPos().asLong(), this);
        return peer;
    }

    public void clear() {
        for (int i = 0; i < peers.size(); i++) {
            T peer = peers.get(i);
            transitions(peer).unwatch(peer.getBlockPos().asLong(), this);
        }
        peers.clear();
    }

    @Override
    public void gone(BlockEntity be, boolean expired) {
        peers.remove(be);
        transitions(be).unwatch(be.getBlockPos().asLong(), this);
    }

    private static TransitionWatch transitions(BlockEntity peer) {
        return ((com.hbm.interfaces.injected.ServerLevelExtension)
                        (((ServerLevel) peer.getLevel())))
                .hbm$transitions();
    }
}
