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

import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.interfaces.LookOverlay;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.network.FFUtilityBlock;
import com.leafia.capability.NativeFluidEndpoint;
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

public final class FFConverterBlockEntity extends FFUtilityBlockEntity
        implements FluidTankHandler, NativeFluidEndpoint, FFProvider {
    public final TaggedFluidTank tagged = new TaggedFluidTank(10000, () -> changed(1));
    public final FluidTankNTM ordinary = new FluidTankNTM(10000);
    private final FluidTankNTM[] tanks = {ordinary};

    public FFConverterBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.FF_CONVERTER.get(), position, state);
        ordinary.bindOwner(this);
    }

    @Override
    public int tankCount() {
        return tanks.length;
    }

    @Override
    public FluidTankNTM tank(int index) {
        return tanks[index];
    }

    @Override
    public FluidTankNTM[] getReceivingTanks() {
        return tanks;
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return tanks;
    }

    @Override
    protected void onTypeChanged() {
        tagged.replace(TaggedFluidStack.EMPTY);
        ordinary.setTankTypeByIdentifier(fluidType());
        changed(1);
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> nativeFluidStore(
            BlockPos position, BlockState state, @Nullable Direction side) {
        return FFUtilityBlock.nativeAxis(state, side) ? EMPTY_NATIVE : null;
    }

    @Override
    public boolean canConnectFF(@Nullable Direction side) {
        return FFUtilityBlock.nativeAxis(getBlockState(), side);
    }

    @Override
    public @Nullable TaggedFluidTank sending(Fluid fluid) {
        return fluid == fluidType() ? tagged : null;
    }

    public void tickServer() {
        if (fluidType() != Fluids.EMPTY) {
            FFNetwork.provide(
                    (ServerLevel) level, this, tagged, worldPosition.relative(facing()), facing());
            if (ordinary.getFill() > 0) {
                int accepted =
                        tagged.fill(
                                new TaggedFluidStack(ordinary.getFluid(), ordinary.getFill()),
                                true);
                if (accepted > 0) {
                    ordinary.setFill(ordinary.getFill() - accepted);
                    changed(1);
                }
            }
        }
        networkPackNTTracking();
    }

    @Override
    public void addLookInfo(LookOverlay info) {
        info.row(
                Component.translatable(
                        "tile.ff_converter.ntmf", FFUtilityBlock.amount(ordinary.getFill())),
                0xAAAAAA);
        info.row(
                Component.translatable(
                        "tile.ff_converter.ff", FFUtilityBlock.amount(tagged.contents().amount())),
                0xAAAAAA);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        tagged.save(out.child("tagged"));
        ordinary.serialize(out.child("ordinary"));
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        in.child("tagged").ifPresent(tagged::load);
        in.child("ordinary").ifPresent(ordinary::deserialize);
        if (!tagged.contents().isEmpty() && tagged.contents().fluid() != fluidType()
                || ordinary.getFill() > 0 && ordinary.getFluid() != fluidType())
            throw new IllegalArgumentException(
                    "FF converter contents differ from its selected identifier");
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 2L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        if (unit == 1) {
            tagged.writeSync(new RegistryFriendlyByteBuf(out, level.registryAccess()));
            ordinary.packetSerialize(out);
        } else super.writeSyncUnit(unit, out);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        if (unit == 1) {
            tagged.readSync(new RegistryFriendlyByteBuf(in, level.registryAccess()));
            ordinary.packetDeserialize(in);
        } else super.readSyncUnit(unit, in);
    }

    static {
        com.hbm.packet.SyncBindings.field(FFConverterBlockEntity.class, "ordinary", 3, 2L);
    }
}
