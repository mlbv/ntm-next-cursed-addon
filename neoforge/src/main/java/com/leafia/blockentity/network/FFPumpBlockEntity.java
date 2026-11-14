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

import com.hbm.capability.MachineCaps;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.interfaces.LookOverlay;
import com.hbm.platform.BlockLookupCache;
import com.hbm.platform.Caps;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.network.FFUtilityBlock;
import com.leafia.capability.NativeFluidEndpoint;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.inventory.fluid.TaggedFluidStack;
import com.leafia.inventory.fluid.TaggedFluidTank;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

public final class FFPumpBlockEntity extends FFUtilityBlockEntity
        implements NativeFluidEndpoint, FFReceiver, FFProvider {
    public final TaggedFluidTank buffer = new TaggedFluidTank(10000, () -> changed(1));
    private final ResourceHandler<FluidResource> storage =
            CursedTaggedFluidCapabilities.create(buffer, true, true, fluid -> fluid == fluidType());
    private @Nullable BlockLookupCache<ResourceHandler<FluidResource>> nativeBehind, nativeAhead;
    private BlockLookupCache<FFConductor> conductorBehind;
    private BlockLookupCache<FFConductor> conductorAhead;

    public FFPumpBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.FF_PUMP.get(), position, state);
    }

    private BlockPos behind() {
        return worldPosition.relative(facing().getOpposite());
    }

    private BlockPos ahead() {
        return worldPosition.relative(facing());
    }

    public void refreshNativeNeighbors() {
        if (level instanceof ServerLevel server) {
            nativeBehind = Caps.createFluidStoreCache(server, behind(), facing());
            nativeAhead = Caps.createFluidStoreCache(server, ahead(), facing().getOpposite());
        }
    }

    public void refreshConductorBehind() {
        if (level instanceof ServerLevel server)
            conductorBehind = FFContracts.CONDUCTOR.cacheAt(server, behind(), facing());
    }

    public void refreshConductorAhead() {
        if (level instanceof ServerLevel server)
            conductorAhead = FFContracts.CONDUCTOR.cacheAt(server, ahead(), facing().getOpposite());
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        refreshNativeNeighbors();
        refreshConductorBehind();
        refreshConductorAhead();
    }

    @Override
    protected void onFacingChanged() {
        refreshNativeNeighbors();
        refreshConductorBehind();
        refreshConductorAhead();
    }

    @Override
    protected void onTypeChanged() {
        buffer.replace(TaggedFluidStack.EMPTY);
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> nativeFluidStore(
            BlockPos position, BlockState state, @Nullable Direction side) {
        return MachineCaps.accepts(this, side, CapRole.FLUID_IN) ? EMPTY_NATIVE : null;
    }

    @Override
    public boolean canConnectFF(@Nullable Direction side) {
        return MachineCaps.accepts(this, side, CapRole.FLUID_IN);
    }

    @Override
    public @Nullable TaggedFluidTank receiving(TaggedFluidStack stack) {
        return stack.fluid() == fluidType() ? buffer : null;
    }

    @Override
    public @Nullable TaggedFluidTank sending(Fluid fluid) {
        return fluid == fluidType() ? buffer : null;
    }

    private void transfer() {
        Fluid selected = fluidType();
        if (selected == Fluids.EMPTY) return;
        var server = (ServerLevel) level;
        var side = facing();
        var source = nativeBehind.find();
        if (source == EMPTY_NATIVE) source = null;
        if (source != null
                && (!buffer.contents().isEmpty()
                        || CursedTaggedFluidCapabilities.hasExtractable(
                                source, selected, buffer.capacity()))) {
            CursedTaggedFluidCapabilities.move(
                    source, storage, selected, buffer.capacity() - buffer.contents().amount());
            FFNetwork.provide(server, this, buffer, ahead(), side);
            return;
        }
        var destination = nativeAhead.find();
        if (destination == EMPTY_NATIVE) destination = null;
        if (destination != null) {
            CursedTaggedFluidCapabilities.move(
                    storage, destination, selected, buffer.contents().amount());
            if (!buffer.contents().isEmpty())
                FFNetwork.provide(server, this, buffer, behind(), side.getOpposite());
            else FFNetwork.subscribe(server, this, behind(), side.getOpposite(), selected);
            return;
        }
        if (conductorBehind.find() != null && conductorAhead.find() != null) {
            FFNetwork.provide(server, this, buffer, ahead(), side);
            FFNetwork.subscribe(server, this, behind(), side.getOpposite(), selected);
        }
    }

    public void tickServer() {
        transfer();
        networkPackNTTracking();
    }

    @Override
    public void addLookInfo(LookOverlay info) {
        info.row(
                Component.translatable(
                        "tile.ff_pump.buffer", FFUtilityBlock.amount(buffer.contents().amount())),
                0xAAAAAA);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        buffer.save(out.child("buffer"));
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        in.child("buffer").ifPresent(buffer::load);
        if (!buffer.contents().isEmpty() && buffer.contents().fluid() != fluidType())
            throw new IllegalArgumentException(
                    "FF pump buffer differs from its selected identifier");
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 2L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        if (unit == 1) buffer.writeSync(new RegistryFriendlyByteBuf(out, level.registryAccess()));
        else super.writeSyncUnit(unit, out);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        if (unit == 1) buffer.readSync(new RegistryFriendlyByteBuf(in, level.registryAccess()));
        else super.readSyncUnit(unit, in);
    }
}
