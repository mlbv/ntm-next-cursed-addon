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

import com.hbm.api.energymk2.EnergyConversion;
import com.hbm.api.energymk2.EnergyHandler;
import java.util.Arrays;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public final class OwnedEnergyStaging {
    private static final OwnedEnergyPort[] NO_PORTS = new OwnedEnergyPort[0];
    private final BlockEntity be;
    private final EnergyHandler machine;
    private final EnergyHandler[] canonical;
    private OwnedEnergyPort[] origins = NO_PORTS;
    private int originCount;
    private long insertFe, extractFe;

    public OwnedEnergyStaging(OwnedEnergyPort port) {
        be = port.storageOwner();
        canonical = port.storageBuffers();
        machine = canonical[0];
    }

    public static @Nullable OwnedEnergyPort portOf(@Nullable EnergyHandler handler) {
        if (!(handler instanceof OwnedEnergyPort.StorageView view)) return null;
        OwnedEnergyPort port = view.energyStorage();
        return port.storageOwner() == null ? null : port;
    }

    public boolean readable(EnergyHandler handler) {
        if (be.isRemoved()) return false;
        OwnedEnergyPort port = portOf(handler);
        return port != null
                && port.storageOwner() == be
                && port.storageBuffers() == canonical
                && port.storageReadable();
    }

    public static boolean sameView(
            @Nullable EnergyHandler handler, @Nullable OwnedEnergyPort captured) {
        return portOf(handler) == captured && (captured == null || captured.storageReadable());
    }

    public BlockEntity owner() {
        return be;
    }

    public long insertableFe(long maxFe, EnergyHandler receiver) {
        if (!readable(receiver) || maxFe <= 0) return 0;
        long offered =
                Math.min(receiver.getMaxPower() - receiver.getPower(), receiver.getReceiveRate());
        long quantum = EnergyConversion.feQuantum();
        return Math.max(
                0,
                Math.min(maxFe, EnergyConversion.feFromHe(offered) - insertFe) / quantum * quantum);
    }

    public long extractableFe(long maxFe, EnergyHandler provider) {
        if (!readable(provider) || maxFe <= 0) return 0;
        long available = Math.min(provider.getPower(), provider.getSendRate());
        long quantum = EnergyConversion.feQuantum();
        return Math.max(
                0,
                Math.min(maxFe, EnergyConversion.feFromHe(available) - extractFe)
                        / quantum
                        * quantum);
    }

    public void stageInsert(long fe, EnergyHandler origin) {
        insertFe += fe;
        if (fe != 0) remember(origin);
    }

    public void stageExtract(long fe, EnergyHandler origin) {
        extractFe += fe;
        if (fe != 0) remember(origin);
    }

    private void remember(EnergyHandler handler) {
        OwnedEnergyPort port = portOf(handler);
        if (port == null) return;
        for (int i = 0; i < originCount; i++) if (origins[i] == port) return;
        if (originCount == origins.length)
            origins = Arrays.copyOf(origins, Math.max(4, originCount * 2));
        origins[originCount++] = port;
    }

    public Saved save() {
        return new Saved(
                insertFe,
                extractFe,
                originCount == 0 ? NO_PORTS : Arrays.copyOf(origins, originCount));
    }

    public void restore(Saved saved) {
        insertFe = saved.insertFe();
        extractFe = saved.extractFe();
        originCount = saved.origins().length;
        origins = originCount == 0 ? NO_PORTS : saved.origins().clone();
    }

    public void commit() {
        boolean changed = insertFe != 0 || extractFe != 0;
        try {
            for (int i = 0; i < originCount; i++)
                if (!origins[i].storageReadable())
                    throw new IllegalStateException("Owned energy view retired during transaction");
            if (be.isRemoved()
                    || EnergyConversion.heFromFe(insertFe)
                            > machine.getMaxPower() - machine.getPower()
                    || EnergyConversion.heFromFe(extractFe) > machine.getPower())
                throw new IllegalStateException("Owned energy storage changed during transaction");
            if (insertFe > 0) machine.transferPower(EnergyConversion.heFromFe(insertFe));
            if (extractFe > 0) machine.usePower(EnergyConversion.heFromFe(extractFe));
        } finally {
            insertFe = 0;
            extractFe = 0;
            Arrays.fill(origins, 0, originCount, null);
            originCount = 0;
        }
        if (changed) be.setChanged();
    }

    public long amountFe() {
        return be.isRemoved()
                ? 0
                : Math.max(0, EnergyConversion.feFromHe(machine.getPower()) + insertFe - extractFe);
    }

    public long capacityFe() {
        return be.isRemoved() ? 0 : EnergyConversion.feFromHe(machine.getMaxPower());
    }

    public record Saved(long insertFe, long extractFe, OwnedEnergyPort[] origins) {}
}
