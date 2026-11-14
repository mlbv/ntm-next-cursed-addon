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

package com.leafia.blockentity.machine.ams;

import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.machine.ams.AMSBlock;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public final class AMSLinks {
    private static final Map<ServerLevel, LongOpenHashSet> OWNERS = new WeakHashMap<>();

    private AMSLinks() {}

    public static void clear() {
        OWNERS.clear();
    }

    static void attach(ServerLevel server, BlockPos position) {
        OWNERS.computeIfAbsent(server, key -> new LongOpenHashSet()).add(position.asLong());
        changed(server, position);
    }

    static void detach(ServerLevel server, BlockPos position) {
        var owners = OWNERS.get(server);
        if (owners != null) owners.remove(position.asLong());
        changed(server, position);
    }

    private static @Nullable BlockEntity owner(ServerLevel server, long position) {
        var owners = OWNERS.get(server);
        return owners != null && owners.contains(position)
                ? ChunkUtil.blockEntityIfLoaded(server, BlockPos.of(position))
                : null;
    }

    private static void refresh(ServerLevel server, long position) {
        var owner = owner(server, position);
        if (owner instanceof AMSBaseBlockEntity base) base.refreshLinks();
        else if (owner instanceof AMSDriverBlockEntity driver) driver.refreshLinks();
    }

    public static void changed(ServerLevel server, BlockPos position) {
        if (!OWNERS.containsKey(server)) return;
        refresh(server, position.asLong());
        refresh(server, position.offset(6, 0, 0).asLong());
        refresh(server, position.offset(-6, 0, 0).asLong());
        refresh(server, position.offset(0, 0, 6).asLong());
        refresh(server, position.offset(0, 0, -6).asLong());
        refresh(server, position.above(9).asLong());
        refresh(server, position.below(9).asLong());
    }

    static void fuelChanged(AMSBaseBlockEntity base) {
        var server = (ServerLevel) base.getLevel();
        var position = base.getBlockPos();
        boolean balefire = balefirePair(base);
        AMSBlock.visualState(server, position, base.locked, balefire);
        skin(server, position.offset(6, 0, 0), base, balefire);
        skin(server, position.offset(-6, 0, 0), base, balefire);
        skin(server, position.offset(0, 0, 6), base, balefire);
        skin(server, position.offset(0, 0, -6), base, balefire);
        skin(server, position.above(9), base, balefire);
    }

    private static void skin(
            ServerLevel server, BlockPos position, AMSBaseBlockEntity base, boolean balefire) {
        var owner = owner(server, position.asLong());
        if (owner instanceof AMSDriverBlockEntity driver && driver.linkedBase() == base)
            AMSBlock.visualState(server, position, driver.locked, balefire);
    }

    static @Nullable AMSBaseBlockEntity baseAt(Level level, BlockPos position) {
        return ChunkUtil.blockEntityIfLoaded(level, position) instanceof AMSBaseBlockEntity base
                ? base
                : null;
    }

    static boolean balefirePair(AMSBaseBlockEntity base) {
        var first = base.tanks[2].getTankType();
        var second = base.tanks[3].getTankType();
        return first == NTMFluids.ASCHRAB && second == NTMFluids.BALEFIRE_FUEL
                || first == NTMFluids.BALEFIRE_FUEL && second == NTMFluids.ASCHRAB;
    }
}
