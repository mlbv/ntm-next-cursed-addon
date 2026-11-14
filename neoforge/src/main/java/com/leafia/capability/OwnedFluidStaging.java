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

import com.hbm.api.fluidmk2.FluidHandler;
import com.hbm.inventory.fluid.tank.FluidTankAccess;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import java.util.Arrays;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

public final class OwnedFluidStaging {
    public static final int PRESSURE = 0;
    private static final OwnedFluidPort[] NO_PORTS = new OwnedFluidPort[0];
    private static final int[] NO_SLOTS = new int[0];
    private final OwnedFluidPort owned;
    private final BlockEntity be;
    private final FluidTankNTM[] canonical;
    private final long[] delta;
    private final @Nullable Fluid[] staged;
    private OwnedFluidPort[] receivingPorts = NO_PORTS;
    private int[] receivingSlots = NO_SLOTS;
    private int receivingCount;

    public OwnedFluidStaging(OwnedFluidPort port) {
        owned = port;
        be = port.storageOwner();
        canonical = port.storageTanks();
        delta = new long[canonical.length];
        staged = new Fluid[canonical.length];
    }

    public static @Nullable BlockEntity ownerOf(OwnedFluidPort port) {
        return port.storageReadable() ? port.storageOwner() : null;
    }

    public boolean matches(FluidHandler handler) {
        return handler instanceof OwnedFluidPort port
                && port.storageOwner() == be
                && port.storageTanks() == canonical;
    }

    public boolean readable(FluidHandler handler) {
        return matches(handler) && !be.isRemoved() && ((OwnedFluidPort) handler).storageReadable();
    }

    public static boolean sameHalf(@Nullable FluidHandler current, FluidHandler captured) {
        return current != null && current == captured;
    }

    public BlockEntity owner() {
        return be;
    }

    private static int index(FluidTankAccess tanks, int index) {
        return ((OwnedFluidPort) tanks).storageIndex(index);
    }

    private static long roomIn(FluidTankNTM tank) {
        return (long) tank.getMaxFill() - tank.getFill();
    }

    private static boolean addresses(FluidTankNTM tank, @Nullable Fluid fluid, boolean inserts) {
        return fluid != null
                && tank.getPressure() == PRESSURE
                && (inserts ? tank.accepts(fluid) : tank.provides(fluid));
    }

    public Fluid resource(FluidTankAccess tanks, int index) {
        Fluid content = tanks.tank(index).getFluid();
        return content != null ? content : Fluids.EMPTY;
    }

    public long amountMb(FluidTankAccess tanks, int index) {
        return Math.max(0L, tanks.tank(index).getFill() + delta[index(tanks, index)]);
    }

    public long capacityMb(FluidTankAccess tanks, int index) {
        return tanks.tank(index).getMaxFill();
    }

    public long insertableMb(
            @Nullable FluidHandler receiver, FluidTankAccess tanks, int index, Fluid fluid) {
        if (receiver == null || be.isRemoved() || !addressable(tanks, index, fluid, true))
            return 0L;
        long room = roomIn(tanks.tank(index)) - delta[index(tanks, index)];
        if (!(receiver instanceof OwnedFluidPort port)
                || receiver != tanks
                || !matches(port)
                || !port.receives(index, fluid, PRESSURE)) return 0L;
        return Math.max(0L, Math.min(room, receiver.getReceiverSpeed(fluid, PRESSURE)));
    }

    public long extractableMb(
            @Nullable FluidHandler provider, FluidTankAccess tanks, int index, Fluid fluid) {
        if (provider == null || be.isRemoved() || !addressable(tanks, index, fluid, false))
            return 0L;
        long held = tanks.tank(index).getFill() + delta[index(tanks, index)];
        if (!(provider instanceof OwnedFluidPort port)
                || provider != tanks
                || !matches(port)
                || !port.provides(index, fluid, PRESSURE)) return 0L;
        return Math.max(0L, Math.min(held, provider.getProviderSpeed(fluid, PRESSURE)));
    }

    private boolean addressable(FluidTankAccess tanks, int index, Fluid fluid, boolean inserts) {
        if (!addresses(tanks.tank(index), fluid, inserts)) return false;
        Fluid pending = staged[index(tanks, index)];
        return pending == null || pending == fluid;
    }

    public long stageInsert(
            @Nullable FluidHandler receiver,
            FluidTankAccess tanks,
            int index,
            Fluid fluid,
            long maxMb) {
        if (maxMb <= 0L) return 0L;
        long accepted = Math.min(maxMb, insertableMb(receiver, tanks, index, fluid));
        if (accepted <= 0L) return 0L;
        int storageIndex = index(tanks, index);
        delta[storageIndex] += accepted;
        staged[storageIndex] = fluid;
        if (receiver instanceof OwnedFluidPort port && port.observesInput())
            rememberInput(port, storageIndex);
        return accepted;
    }

    public long stageExtract(
            @Nullable FluidHandler provider,
            FluidTankAccess tanks,
            int index,
            Fluid fluid,
            long maxMb) {
        if (maxMb <= 0L) return 0L;
        long given = Math.min(maxMb, extractableMb(provider, tanks, index, fluid));
        if (given <= 0L) return 0L;
        int storageIndex = index(tanks, index);
        delta[storageIndex] -= given;
        staged[storageIndex] = fluid;
        return given;
    }

    private void rememberInput(OwnedFluidPort port, int storageIndex) {
        for (int i = 0; i < receivingCount; i++)
            if (receivingPorts[i] == port && receivingSlots[i] == storageIndex) return;
        if (receivingCount == receivingPorts.length) {
            int capacity = Math.max(4, receivingCount * 2);
            receivingPorts = Arrays.copyOf(receivingPorts, capacity);
            receivingSlots = Arrays.copyOf(receivingSlots, capacity);
        }
        receivingPorts[receivingCount] = port;
        receivingSlots[receivingCount++] = storageIndex;
    }

    public Saved save() {
        return new Saved(
                delta.clone(),
                staged.clone(),
                receivingCount == 0 ? NO_PORTS : Arrays.copyOf(receivingPorts, receivingCount),
                receivingCount == 0 ? NO_SLOTS : Arrays.copyOf(receivingSlots, receivingCount));
    }

    public void restore(Saved saved) {
        System.arraycopy(saved.delta(), 0, delta, 0, delta.length);
        System.arraycopy(saved.staged(), 0, staged, 0, staged.length);
        receivingCount = saved.receivingPorts().length;
        receivingPorts = receivingCount == 0 ? NO_PORTS : saved.receivingPorts().clone();
        receivingSlots = receivingCount == 0 ? NO_SLOTS : saved.receivingSlots().clone();
    }

    public void commit() {
        try {
            if (!owned.storageReadable())
                throw new IllegalStateException("Owned fluid layout retired during transaction");
            FluidTankNTM[] tanks = owned.storageTanks();
            for (int i = 0; i < receivingCount; i++)
                if (!receivingPorts[i].storageReadable())
                    throw new IllegalStateException(
                            "Receiving fluid view retired during transaction");
            for (int i = 0; i < delta.length; i++) {
                if (delta[i] == 0) continue;
                Fluid fluid = staged[i];
                FluidTankNTM tank = tanks[i];
                boolean inserts = delta[i] > 0;
                if (!addresses(tank, fluid, inserts)
                        || (inserts ? delta[i] > roomIn(tank) : -delta[i] > tank.getFill()))
                    throw new IllegalStateException(
                            "Owned fluid storage changed during transaction at tank " + i);
            }
            boolean changed = false;
            for (int i = 0; i < delta.length; i++) {
                long amount = delta[i];
                if (amount == 0) continue;
                FluidTankNTM tank = tanks[i];
                long moved =
                        amount > 0
                                ? tank.fill(staged[i], Math.toIntExact(amount), true)
                                : tank.drain(Math.toIntExact(-amount), true);
                if (moved != Math.abs(amount))
                    throw new IllegalStateException(
                            "Validated owned fluid crossing refused at tank " + i);
                changed = true;
            }
            if (changed) owned.storageChanged();
            for (int i = 0; i < receivingCount; i++)
                if (delta[receivingSlots[i]] > 0) receivingPorts[i].storageReceived();
        } finally {
            Arrays.fill(receivingPorts, 0, receivingCount, null);
            receivingCount = 0;
            Arrays.fill(delta, 0L);
            Arrays.fill(staged, null);
        }
    }

    public record Saved(
            long[] delta,
            @Nullable Fluid[] staged,
            OwnedFluidPort[] receivingPorts,
            int[] receivingSlots) {}
}
