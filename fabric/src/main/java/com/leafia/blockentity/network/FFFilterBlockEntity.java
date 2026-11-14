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

import com.hbm.interfaces.LookOverlay;
import com.hbm.platform.BlockLookupCache;
import com.leafia.blockentity.machine.lftr.MSRFuel;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.inventory.fluid.TaggedFluidStack;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class FFFilterBlockEntity extends FFUtilityBlockEntity {
    private MSRFuel filter = MSRFuel.u235;
    public boolean valid;
    private BlockLookupCache<FFProvider> providerBehind;
    private BlockLookupCache<FFReceiver> receiverAhead;

    public FFFilterBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.FF_FILTER.get(), position, state);
    }

    public MSRFuel filter() {
        return filter;
    }

    private BlockPos behind() {
        return worldPosition.relative(facing().getOpposite());
    }

    private BlockPos ahead() {
        return worldPosition.relative(facing());
    }

    public void refreshProviderBehind() {
        if (level instanceof ServerLevel server)
            providerBehind = FFContracts.PROVIDER.cacheAt(server, behind(), facing());
    }

    public void refreshReceiverAhead() {
        if (level instanceof ServerLevel server)
            receiverAhead = FFContracts.RECEIVER.cacheAt(server, ahead(), facing().getOpposite());
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        refreshProviderBehind();
        refreshReceiverAhead();
    }

    @Override
    protected void onFacingChanged() {
        refreshProviderBehind();
        refreshReceiverAhead();
    }

    public void filter(MSRFuel replacement) {
        if (filter != replacement) {
            filter = replacement;
            changed(1);
        }
    }

    public void tickServer() {
        boolean accepted = false;
        if (fluidType() != Fluids.EMPTY) {
            var provider = providerBehind.find();
            var receiver = receiverAhead.find();
            if (provider != null && receiver != null) {
                var sending = provider.sending(fluidType());
                var receiving = receiver.receiving(new TaggedFluidStack(fluidType(), 1));
                if (sending != null && receiving != null && sending != receiving) {
                    accepted = true;
                    FFSpeciesTransfer.move(sending, receiving, filter.name());
                }
            }
        }
        if (valid != accepted) {
            valid = accepted;
            syncUnitsChanged(-1, 2L);
        }
        networkPackNTTracking();
    }

    @Override
    public void addLookInfo(LookOverlay info) {
        info.row(
                Component.translatable(
                        "tile.ff_filter.filter",
                        Component.translatable("tile.msr.fuel." + filter.name())),
                0xAAAAAA);
        info.row(
                Component.translatable("tile.ff_filter." + (valid ? "valid" : "invalid")),
                valid ? 0x55FF55 : 0xFF0000);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putString("filter", filter.name());
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        filter = MSRFuel.valueOf(in.getStringOr("filter", "u235"));
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 2L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        if (unit == 1) {
            out.writeBoolean(valid);
            out.writeByte(filter.ordinal());
        } else super.writeSyncUnit(unit, out);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        if (unit == 1) {
            valid = in.readBoolean();
            filter = MSRFuel.values()[in.readUnsignedByte()];
        } else super.readSyncUnit(unit, in);
    }
}
