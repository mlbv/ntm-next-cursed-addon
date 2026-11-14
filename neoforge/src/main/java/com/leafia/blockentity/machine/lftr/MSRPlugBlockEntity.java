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

package com.leafia.blockentity.machine.lftr;

import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.network.FFNetwork;
import com.leafia.blockentity.network.FFProvider;
import com.leafia.blockentity.network.FFReceiver;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.machine.lftr.MSRPlugBlock;
import com.leafia.inventory.fluid.CursedFluids;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.inventory.fluid.LftrFluidData;
import com.leafia.inventory.fluid.TaggedFluidStack;
import com.leafia.inventory.fluid.TaggedFluidTank;
import com.leafia.inventory.fluid.trait.FT_LFTRCoolant;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

public final class MSRPlugBlockEntity extends MSRBlockEntity implements FFReceiver, FFProvider {
    private volatile boolean molten;
    private Fluid inputType = CursedFluids.fluoride();
    private final ResourceHandler<FluidResource> nativeStore;

    public MSRPlugBlockEntity(BlockPos position, BlockState state) {
        super(
                CursedBlockEntities.MSR_PLUG.get(),
                position,
                state,
                10000,
                TaggedFluidTank.FillMode.LFTR);
        nativeStore =
                CursedTaggedFluidCapabilities.create(
                        tank, true, false, MSRPlugBlockEntity::coolant);
    }

    public static boolean coolant(Fluid fluid) {
        return NTMFluidProperties.hasTrait(fluid, FT_LFTRCoolant.class);
    }

    public boolean molten() {
        return molten;
    }

    public Fluid inputType() {
        return inputType;
    }

    public Direction direction() {
        return getBlockState().getValue(MSRPlugBlock.FACING);
    }

    public ResourceHandler<FluidResource> nativeStore() {
        return nativeStore;
    }

    public void inputType(Fluid replacement) {
        if (!coolant(replacement))
            throw new IllegalArgumentException("LFTR plug filter requires LFTR coolant");
        if (inputType != replacement) {
            inputType = replacement;
            markChanged();
            syncUnitsChanged(-1, 2L);
            networkPackNTTracking();
        }
    }

    @Override
    public void tickServer() {
        sendFluids();
        FFNetwork.subscribe(
                (ServerLevel) level,
                this,
                worldPosition.relative(direction()),
                direction(),
                inputType);
        TaggedFluidStack stack = tank.contents();
        if (!stack.isEmpty()) {
            if (!molten && LftrFluidData.heat(stack.data()) > 4000 - baseTemperature(stack)) {
                molten = true;
                markChanged();
                syncUnitsChanged(-1, 2L);
            }
            if (molten) {
                FFNetwork.provide(
                        (ServerLevel) level, this, tank, worldPosition.below(), Direction.DOWN);
                BlockPos below = worldPosition.below();
                BlockState state = ChunkUtil.blockStateIfLoaded(level, below);
                if (state != null
                        && state.canBeReplaced()
                        && state.getFluidState().isEmpty()
                        && tank.contents().amount() >= 1000
                        && level.setBlock(
                                below,
                                CursedBlocks.FLUORIDE_FLUID.get().defaultBlockState(),
                                Block.UPDATE_ALL)) {
                    tank.drain(1000, true);
                    level.playSound(
                            null,
                            worldPosition,
                            SoundEvents.GENERIC_SPLASH,
                            SoundSource.BLOCKS,
                            3,
                            .5F);
                    double radiation =
                            RadiationSystemNT.getRadForCoord(
                                    (ServerLevel) level, worldPosition.above());
                    RadiationSystemNT.incrementRad(
                            (ServerLevel) level, below, radiation, radiation);
                }
            }
        }
        networkPackNTTracking();
    }

    @Override
    public boolean canConnectFF(@Nullable Direction side) {
        return side == null || side == direction() || side == Direction.DOWN;
    }

    @Override
    public @Nullable TaggedFluidTank receiving(TaggedFluidStack offered) {
        return coolant(offered.fluid()) ? tank : null;
    }

    @Override
    public @Nullable TaggedFluidTank sending(Fluid fluid) {
        return null;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("molten", molten);
        output.putString("filter", BuiltInRegistries.FLUID.getKey(inputType).toString());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        molten = input.getBooleanOr("molten", false);
        inputType =
                BuiltInRegistries.FLUID
                        .getOptional(
                                Identifier.parse(
                                        input.getStringOr(
                                                "filter",
                                                BuiltInRegistries.FLUID
                                                        .getKey(CursedFluids.fluoride())
                                                        .toString())))
                        .orElseThrow();
        if (!coolant(inputType)) throw new IllegalArgumentException("Invalid saved LFTR coolant");
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 2L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == 1) {
            output.writeBoolean(molten);
            output.writeInt(BuiltInRegistries.FLUID.getId(inputType));
        } else super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 1) {
            molten = input.readBoolean();
            inputType = BuiltInRegistries.FLUID.byId(input.readInt());
            if (!coolant(inputType))
                throw new IllegalArgumentException("Invalid LFTR coolant sync");
        } else super.readSyncUnit(unit, input);
    }
}
