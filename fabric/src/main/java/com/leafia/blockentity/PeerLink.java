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
import com.hbm.interfaces.injected.TransitionHost;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public final class PeerLink<T extends BlockEntity> implements TransitionWatch.Watcher {
    private @Nullable T peer;

    public @Nullable T get() {
        return peer;
    }

    public void set(@Nullable T next) {
        T held = peer;
        if (held == next) return;
        peer = next;
        if (held != null) transitions(held).unwatch(held.getBlockPos().asLong(), this);
        if (next != null) transitions(next).watch(next.getBlockPos().asLong(), this);
    }

    @Override
    public void gone(BlockEntity be, boolean expired) {
        peer = null;
        transitions(be).unwatch(be.getBlockPos().asLong(), this);
    }

    private static TransitionWatch transitions(BlockEntity peer) {
        return ((TransitionHost) peer.getLevel()).hbm$transitions();
    }
}
