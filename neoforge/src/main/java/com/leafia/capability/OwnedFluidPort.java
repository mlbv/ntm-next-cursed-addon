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

import com.hbm.api.fluidmk2.PlainFluidProvider;
import com.hbm.api.fluidmk2.PlainFluidReceiver;
import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import com.hbm.capability.NtmCapabilities;
import com.hbm.capability.port.PortView;
import com.hbm.inventory.fluid.tank.FluidTankAccess;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.function.Function;
import java.util.stream.IntStream;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class OwnedFluidPort
        implements PortView, PlainFluidProvider, PlainFluidReceiver, FluidTankAccess, Binding {
    private static final int[] NO_SLOTS = new int[0];
    private static final OwnedFluidPort NONE =
            new OwnedFluidPort(null, new FluidTankNTM[0], NO_SLOTS, NO_SLOTS, null, null);
    private static final Object JOURNALS = new Object();
    private final @Nullable BlockEntity owner;
    private final FluidTankNTM[] tanks;
    private final int[] receive, provide;
    private final int[] exposed;
    private final @Nullable Runnable onChanged, onReceived;
    private boolean retired, severed;

    private OwnedFluidPort(
            @Nullable BlockEntity owner,
            FluidTankNTM[] tanks,
            int[] receive,
            int[] provide,
            @Nullable Runnable onChanged,
            @Nullable Runnable onReceived) {
        this.owner = owner;
        this.tanks = tanks;
        this.receive = receive;
        this.provide = provide;
        this.onChanged = onChanged;
        this.onReceived = onReceived;
        exposed =
                IntStream.concat(Arrays.stream(receive), Arrays.stream(provide))
                        .distinct()
                        .sorted()
                        .toArray();
    }

    public static OwnedFluidPort none() {
        return NONE;
    }

    public static OwnedFluidPort owned(
            BlockEntity owner,
            FluidTankNTM[] tanks,
            int[] receive,
            int[] provide,
            Runnable onChanged) {
        return filed(new OwnedFluidPort(owner, tanks, receive, provide, onChanged, null));
    }

    public static OwnedFluidPort owned(
            BlockEntity owner,
            FluidTankNTM[] tanks,
            int[] receive,
            int[] provide,
            Runnable onChanged,
            Runnable onReceived) {
        return filed(new OwnedFluidPort(owner, tanks, receive, provide, onChanged, onReceived));
    }

    private static OwnedFluidPort filed(OwnedFluidPort port) {
        ForeignBridges.of(port.owner).bind(port);
        return port;
    }

    private static Journals journals(BlockEntity owner) {
        var bridges = ForeignBridges.of(owner);
        if (bridges.fluid(JOURNALS) instanceof Journals held) return held;
        var created = new Journals();
        bridges.fluid(JOURNALS, created);
        return created;
    }

    public static <J> J journal(
            OwnedFluidPort port, Class<J> type, Function<OwnedFluidPort, J> create) {
        var journals = journals(port.owner);
        var held = journals.byLayout.get(port.tanks);
        if (type.isInstance(held)) return type.cast(held);
        J journal = create.apply(port);
        journals.put(port.tanks, journal);
        return journal;
    }

    public static void retireStorage(BlockEntity owner, FluidTankNTM[] tanks) {
        if (ForeignBridges.of(owner).fluid(JOURNALS) instanceof Journals journals
                && journals.byLayout.remove(tanks) instanceof Binding retired) retired.sever();
    }

    @Override
    public int tankCount() {
        return exposed.length;
    }

    @Override
    public FluidTankNTM tank(int index) {
        return tanks[exposed[index]];
    }

    public boolean observesInput() {
        return onReceived != null;
    }

    public void storageReceived() {
        if (onReceived != null) onReceived.run();
    }

    public @Nullable BlockEntity storageOwner() {
        return owner;
    }

    public FluidTankNTM[] storageTanks() {
        return tanks;
    }

    public int storageIndex(int exposedIndex) {
        return exposed[exposedIndex];
    }

    public void retire() {
        if (owner == null) throw new IllegalStateException("Cannot retire an unowned fluid port");
        retired = true;
        ForeignBridges.of(owner).unbind(this);
    }

    public boolean storageReadable() {
        return owner == null || !retired && !severed;
    }

    @Override
    public void sever() {
        severed = true;
    }

    @Override
    public void rearm(BlockEntity be) {
        severed = false;
    }

    public boolean receives(int exposedIndex, Fluid fluid, int pressure) {
        if (!storageReadable()) return false;
        int storageIndex = exposed[exposedIndex];
        for (int index : receive)
            if (index == storageIndex) return takes(tanks[index], fluid, pressure);
        return false;
    }

    public boolean provides(int exposedIndex, Fluid fluid, int pressure) {
        if (!storageReadable()) return false;
        int storageIndex = exposed[exposedIndex];
        for (int index : provide)
            if (index == storageIndex) return gives(tanks[index], fluid, pressure);
        return false;
    }

    public void storageChanged() {
        changed();
    }

    @Override
    public <T> @Nullable T as(Class<T> type, NtmCapabilities.CapRole role) {
        if (!storageReadable()) return null;
        if (role == NtmCapabilities.CapRole.FLUID_IN && receive.length > 0) return type.cast(this);
        if (role == NtmCapabilities.CapRole.FLUID_OUT && provide.length > 0) return type.cast(this);
        return null;
    }

    private static boolean takes(FluidTankNTM tank, Fluid type, int pressure) {
        return tank.getPressure() == pressure && tank.accepts(type);
    }

    private static boolean gives(FluidTankNTM tank, Fluid type, int pressure) {
        return tank.getPressure() == pressure && tank.provides(type);
    }

    @Override
    public boolean canReceiveFluid(Fluid type) {
        if (!storageReadable()) return false;
        for (int slot : receive) if (tanks[slot].joins(type)) return true;
        return false;
    }

    @Override
    public boolean canProvideFluid(Fluid type) {
        if (!storageReadable()) return false;
        for (int slot : provide) if (tanks[slot].joins(type)) return true;
        return false;
    }

    @Override
    public long getDemand(Fluid type, int pressure) {
        if (!storageReadable()) return 0;
        long demand = 0;
        for (int slot : receive) {
            FluidTankNTM tank = tanks[slot];
            if (takes(tank, type, pressure)) demand += tank.getMaxFill() - tank.getFill();
        }
        return demand;
    }

    @Override
    public long transferFluid(Fluid type, int pressure, long amount) {
        if (!storageReadable()) return amount;
        long before = amount;
        for (int slot : receive) {
            if (amount <= 0) break;
            FluidTankNTM tank = tanks[slot];
            if (!takes(tank, type, pressure)) continue;
            amount -= tank.fill(type, (int) Math.min(amount, Integer.MAX_VALUE), true);
        }
        if (amount != before) {
            changed();
            storageReceived();
        }
        return amount;
    }

    @Override
    public int receivingPressureMask(Fluid type) {
        return pressureMask(receive, type, true);
    }

    @Override
    public long getFluidAvailable(Fluid type, int pressure) {
        if (!storageReadable()) return 0;
        long available = 0;
        for (int slot : provide) {
            FluidTankNTM tank = tanks[slot];
            if (gives(tank, type, pressure)) available += tank.getFill();
        }
        return available;
    }

    @Override
    public void useUpFluid(Fluid type, int pressure, long amount) {
        if (!storageReadable()) return;
        long before = amount;
        for (int slot : provide) {
            if (amount <= 0) break;
            FluidTankNTM tank = tanks[slot];
            if (!gives(tank, type, pressure)) continue;
            amount -= tank.drain((int) Math.min(amount, Integer.MAX_VALUE), true);
        }
        if (amount != before) changed();
    }

    @Override
    public int providingPressureMask(Fluid type) {
        return pressureMask(provide, type, false);
    }

    private int pressureMask(int[] slots, Fluid type, boolean receiving) {
        if (!storageReadable()) return 0;
        int mask = 0;
        for (int slot : slots) {
            FluidTankNTM tank = tanks[slot];
            if (receiving ? !tank.accepts(type) : !tank.provides(type)) continue;
            mask |= 1 << tank.getPressure();
        }
        return mask;
    }

    private void changed() {
        if (onChanged != null) onChanged.run();
    }

    private static final class Journals implements Binding {
        final IdentityHashMap<FluidTankNTM[], Object> byLayout = new IdentityHashMap<>(2);
        private boolean severed;

        void put(FluidTankNTM[] tanks, Object journal) {
            byLayout.put(tanks, journal);
            if (severed && journal instanceof Binding binding) binding.sever();
        }

        @Override
        public void sever() {
            severed = true;
            for (Object journal : byLayout.values())
                if (journal instanceof Binding binding) binding.sever();
        }

        @Override
        public void rearm(BlockEntity be) {
            severed = false;
            for (Object journal : byLayout.values())
                if (journal instanceof Binding binding) binding.rearm(be);
        }
    }
}
