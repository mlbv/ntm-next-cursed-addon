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

package com.leafia.neoforge.capability;

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.fluidmk2.FluidHandler;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.MachineCaps;
import com.hbm.capability.MachineEnergyHandler;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.leafia.capability.NativeEnergyEndpoint;
import com.leafia.capability.NativeFluidEndpoint;
import com.leafia.capability.NativeFluidPortEndpoint;
import com.leafia.capability.OwnedEnergyStaging;
import com.leafia.capability.OwnedFluidHost;
import com.leafia.capability.OwnedFluidPort;
import com.leafia.capability.OwnedFluidStaging;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.IBlockCapabilityProvider;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

public final class CursedNeoForgeCaps {
    private CursedNeoForgeCaps() {}

    public static IBlockCapabilityProvider<ResourceHandler<FluidResource>, @Nullable Direction>
            fluid(
                    IBlockCapabilityProvider<ResourceHandler<FluidResource>, @Nullable Direction>
                            projection) {
        return (level, pos, state, be, side) -> {
            var nativeOwner = NativeFluidEndpoint.ownerAt(level, pos, state, be);
            if (nativeOwner != null) return nativeOwner.nativeFluidStore(pos, state, side);
            BlockEntity host = OwnedFluidHost.at(level, pos, state, be);
            if (host instanceof NativeFluidPortEndpoint endpoint) {
                if (!NativeFluidPortEndpoint.readable(host, level, pos)) return null;
                var port = endpoint.nativeFluidPort(pos, state, side);
                if (port == null) return null;
                if (port.storageOwner() != host)
                    throw new IllegalStateException("Native fluid port belongs to another owner");
                return new OwnedFluidHandler(level, pos.immutable(), side, port, endpoint);
            }
            if (side != null && host instanceof OwnedFluidHost) {
                FluidHandler machine = OwnedFluidHandler.resolve(level, pos, side, null, true);
                if (machine == null)
                    machine = OwnedFluidHandler.resolve(level, pos, side, null, false);
                if (machine instanceof OwnedFluidPort port && port.storageOwner() != null) {
                    if (port.tankCount() == 0 || OwnedFluidStaging.ownerOf(port) == null)
                        return null;
                    return new OwnedFluidHandler(level, pos.immutable(), side, port, null);
                }
            }
            return projection.getCapability(level, pos, state, be, side);
        };
    }

    public static IBlockCapabilityProvider<
                    net.neoforged.neoforge.transfer.energy.EnergyHandler, @Nullable Direction>
            energy(
                    IBlockCapabilityProvider<
                                    net.neoforged.neoforge.transfer.energy.EnergyHandler,
                                    @Nullable Direction>
                            projection) {
        return (level, pos, state, be, side) -> {
            BlockEntity nativeOwner = be;
            if (nativeOwner == null && MultiblockSurface.isFoldedCell(state))
                nativeOwner = MultiblockSurface.resolveOwner(level, pos, state, null);
            if (!(nativeOwner instanceof NativeEnergyEndpoint endpoint))
                return projection.getCapability(level, pos, state, be, side);
            if (nativeOwner.isRemoved()) return null;
            if (!MultiblockSurface.ownerDeclares(nativeOwner, MachineCaps.FE)) return null;
            int bits = MachineCaps.declaredDomains(nativeOwner);
            EnergyHandler receiver =
                    (bits & MachineCaps.POWER_IN) != 0
                                    && MachineCaps.accepts(nativeOwner, side, CapRole.POWER_IN)
                            ? endpoint.nativeEnergyHandler(pos, state, side, CapRole.POWER_IN)
                            : null;
            EnergyHandler provider =
                    (bits & MachineCaps.POWER_OUT) != 0
                                    && MachineCaps.accepts(nativeOwner, side, CapRole.POWER_OUT)
                            ? endpoint.nativeEnergyHandler(pos, state, side, CapRole.POWER_OUT)
                            : null;
            if (receiver != null && receiver != nativeOwner
                    || provider != null && provider != nativeOwner)
                throw new IllegalStateException(
                        "Native energy endpoint returned another owner's handler");
            return receiver == null && provider == null
                    ? null
                    : new MachineEnergyHandler(
                            receiver != null ? receiver : provider,
                            nativeOwner,
                            receiver,
                            provider,
                            pos,
                            side);
        };
    }

    public static ICapabilityProvider<
                    BlockEntity,
                    @Nullable Direction,
                    net.neoforged.neoforge.transfer.energy.EnergyHandler>
            ownedEnergy(
                    ICapabilityProvider<
                                    BlockEntity,
                                    @Nullable Direction,
                                    net.neoforged.neoforge.transfer.energy.EnergyHandler>
                            projection) {
        return (be, side) -> {
            var storage = be instanceof EnergyHandler e ? OwnedEnergyStaging.portOf(e) : null;
            if (side == null || storage == null) return projection.getCapability(be, side);
            var e = (EnergyHandler) be;
            int bits = MachineCaps.declaredDomains(be);
            EnergyHandler in =
                    (bits & MachineCaps.POWER_IN) != 0
                                    && MachineCaps.accepts(be, side, CapRole.POWER_IN)
                            ? e
                            : null;
            EnergyHandler out =
                    (bits & MachineCaps.POWER_OUT) != 0
                                    && MachineCaps.accepts(be, side, CapRole.POWER_OUT)
                            ? e
                            : null;
            return in == null && out == null
                    ? null
                    : new OwnedEnergyHandler(storage, be, in, out, be.getBlockPos(), side);
        };
    }
}
