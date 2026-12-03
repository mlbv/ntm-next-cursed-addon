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

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import com.hbm.capability.NtmCapabilities;
import com.hbm.capability.port.PortView;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

public final class OwnedEnergyPort implements PortView, Binding {
    private static final EnergyHandler[] NO_BUFFERS = new EnergyHandler[0];
    private static final int[] NO_SLOTS = new int[0];
    private static final OwnedEnergyPort NONE =
            new OwnedEnergyPort(null, null, NO_BUFFERS, NO_SLOTS, NO_SLOTS);
    private final @Nullable BlockEntity owner, surface;
    private final EnergyHandler[] buffers;
    private final int[] receive, provide;
    private final @Nullable Receiver receiverView;
    private final @Nullable Provider providerView;
    private final Surface surfaceSwitch = new Surface();
    private boolean retired, severed;

    public interface StorageView extends EnergyHandler {
        OwnedEnergyPort energyStorage();
    }

    private OwnedEnergyPort(
            @Nullable BlockEntity owner,
            @Nullable BlockEntity surface,
            EnergyHandler[] buffers,
            int[] receive,
            int[] provide) {
        this.owner = owner;
        this.surface = surface;
        this.buffers = buffers;
        this.receive = receive;
        this.provide = provide;
        receiverView = receive.length > 0 ? new Receiver() : null;
        providerView = provide.length > 0 ? new Provider() : null;
    }

    public static OwnedEnergyPort none() {
        return NONE;
    }

    public static OwnedEnergyPort owned(
            BlockEntity owner,
            BlockEntity surface,
            EnergyHandler[] buffers,
            int[] receive,
            int[] provide) {
        if (buffers.length != 1)
            throw new IllegalArgumentException("Owned energy ports require one canonical buffer");
        var port = new OwnedEnergyPort(owner, surface, buffers, receive, provide);
        ForeignBridges.of(owner).bind(port);
        ForeignBridges.of(surface).bind(port.surfaceSwitch);
        return port;
    }

    public @Nullable BlockEntity storageOwner() {
        return owner;
    }

    public EnergyHandler[] storageBuffers() {
        return buffers;
    }

    public boolean storageReadable() {
        return owner == null || !retired && !severed && !surfaceSwitch.severed;
    }

    public void retire() {
        if (owner == null) throw new IllegalStateException("Cannot retire an unowned energy port");
        retired = true;
        ForeignBridges.of(owner).unbind(this);
        ForeignBridges.of(surface).unbind(surfaceSwitch);
    }

    @Override
    public void sever() {
        severed = true;
    }

    @Override
    public void rearm(BlockEntity be) {
        severed = false;
    }

    @Override
    public <T> @Nullable T as(Class<T> type, NtmCapabilities.CapRole role) {
        if (!storageReadable()) return null;
        if (role == NtmCapabilities.CapRole.POWER_IN && receiverView != null)
            return type.cast(receiverView);
        if (role == NtmCapabilities.CapRole.POWER_OUT && providerView != null)
            return type.cast(providerView);
        return null;
    }

    private abstract class Slots implements StorageView {
        @Override
        public OwnedEnergyPort energyStorage() {
            return OwnedEnergyPort.this;
        }

        abstract int[] slots();

        @Override
        public long getPower() {
            if (!storageReadable()) return 0;
            long total = 0;
            for (int slot : slots()) total += buffers[slot].getPower();
            return total;
        }

        @Override
        public void setPower(long power) {
            throw new UnsupportedOperationException(
                    "an EnergyPort aggregates several buffers and has no single power level to set; use insertHe/extractHe");
        }

        @Override
        public long getMaxPower() {
            if (!storageReadable()) return 0;
            long total = 0;
            for (int slot : slots()) total += buffers[slot].getMaxPower();
            return total;
        }
    }

    private final class Receiver extends Slots {
        @Override
        int[] slots() {
            return receive;
        }

        @Override
        public long getReceiveRate() {
            if (!storageReadable()) return 0;
            long total = 0;
            for (int slot : receive) total += buffers[slot].getReceiveRate();
            return total;
        }

        @Override
        public long transferPower(long power) {
            if (!storageReadable()) return power;
            long left = power;
            for (int slot : receive) {
                if (left <= 0) break;
                EnergyHandler buffer = buffers[slot];
                long room = buffer.getMaxPower() - buffer.getPower();
                if (room <= 0) continue;
                long take = Math.min(room, left);
                buffer.setPower(buffer.getPower() + take);
                left -= take;
            }
            return left;
        }
    }

    private final class Provider extends Slots {
        @Override
        int[] slots() {
            return provide;
        }

        @Override
        public long getSendRate() {
            if (!storageReadable()) return 0;
            long total = 0;
            for (int slot : provide) total += buffers[slot].getSendRate();
            return total;
        }

        @Override
        public void usePower(long power) {
            if (!storageReadable()) return;
            long left = power;
            for (int slot : provide) {
                if (left <= 0) break;
                EnergyHandler buffer = buffers[slot];
                long take = Math.min(buffer.getPower(), left);
                if (take <= 0) continue;
                buffer.setPower(buffer.getPower() - take);
                left -= take;
            }
        }
    }

    private static final class Surface implements Binding {
        boolean severed;

        @Override
        public void sever() {
            severed = true;
        }

        @Override
        public void rearm(BlockEntity be) {
            severed = false;
        }
    }
}
