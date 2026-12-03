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

package com.leafia.blockentity.machine;

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.energymk2.ItemEnergyTransfer;
import com.hbm.api.fluidmk2.FluidFlushOutputs;
import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.api.fluidmk2.FlushFaces;
import com.hbm.api.fluidmk2.FlushLane;
import com.hbm.api.fluidmk2.FlushLanes;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.blocks.network.FluidPipeBlock;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.inventory.fluid.trait.CoolableTrait;
import com.hbm.inventory.fluid.trait.HeatableTrait;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.Platform;
import com.leafia.blockentity.network.FFNetwork;
import com.leafia.blockentity.network.FFProvider;
import com.leafia.blockentity.network.FFReceiver;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.capability.NativeEnergyEndpoint;
import com.leafia.capability.NativeFluidEndpoint;
import com.leafia.inventory.container.CoolantHeatexMenu;
import com.leafia.inventory.fluid.CursedFluids;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.inventory.fluid.LftrFluidData;
import com.leafia.inventory.fluid.TaggedFluidStack;
import com.leafia.inventory.fluid.TaggedFluidTank;
import com.leafia.inventory.fluid.trait.FT_LFTRCoolant;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

public final class CoolantHeatexBlockEntity extends MachineBlockEntity
        implements EnergyHandler,
                FluidTankHandler,
                NativeEnergyEndpoint,
                NativeFluidEndpoint,
                FFReceiver,
                FFProvider,
                MenuProvider,
                SyncUnitSchema {
    public static final int CAPACITY = 2_400_000;
    public static final long MAX_POWER = 10_000, POWER_CONSUMPTION = 5;
    private static final int[] SLOTS = {0, 1};
    public long power;
    public boolean ntmfMode;
    public int coolantMode = 2, amountToCool = 24_000, tickDelay = 1;
    public long heatEnergy;
    public float spin, lastSpin;
    private Fluid inputFilter = CursedFluids.fluoride(), outputFilter = CursedFluids.fluoride();
    public final FluidTankNTM ntmfInputA = new FluidTankNTM(inputFilter, CAPACITY);
    public final FluidTankNTM ntmfOutputA = new FluidTankNTM(outputFilter, CAPACITY);
    public final FluidTankNTM ntmfInputB = new FluidTankNTM(NTMFluids.COOLANT, CAPACITY);
    public final FluidTankNTM ntmfOutputB = new FluidTankNTM(NTMFluids.COOLANT_HOT, CAPACITY);
    public final TaggedFluidTank ffInputA = new TaggedFluidTank(CAPACITY, this::taggedChanged);
    public final TaggedFluidTank ffOutputA =
            new TaggedFluidTank(CAPACITY, this::taggedChanged, TaggedFluidTank.FillMode.LFTR);
    private final FluidTankNTM[] all = {ntmfInputA, ntmfInputB, ntmfOutputA, ntmfOutputB};
    private final FluidTankNTM[] receivingAll = {ntmfInputA, ntmfInputB}, receivingB = {ntmfInputB};
    private final FluidTankNTM[] sendingAll = {ntmfOutputA, ntmfOutputB}, sendingB = {ntmfOutputB};
    private final FluidFlushOutputs flush = new FluidFlushOutputs();
    private final ResourceHandler<FluidResource> nativeFluids;

    public CoolantHeatexBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.COOLANT_HEATEX.get(), position, state, 2);
        for (var tank : all) tank.bindOwner(this);
        nativeFluids =
                CursedTaggedFluidCapabilities.combine(
                        CursedTaggedFluidCapabilities.create(
                                ffInputA,
                                true,
                                false,
                                fluid ->
                                        !ntmfMode
                                                && NTMFluidProperties.kindOf(fluid) == inputFilter),
                        CursedTaggedFluidCapabilities.create(
                                ffOutputA, false, false, fluid -> true));
    }

    private void stateChanged() {
        markChanged();
        syncUnitsChanged(-1, 1L);
    }

    private void ordinaryChanged() {
        markChanged();
        syncUnitsChanged(-1, 2L);
    }

    private void taggedChanged() {
        markChanged();
        syncUnitsChanged(-1, 12L);
    }

    public Fluid inputFilter() {
        return inputFilter;
    }

    public Fluid outputFilter() {
        return outputFilter;
    }

    public static Fluid coolant(int mode) {
        return switch (mode) {
            case 0 -> NTMFluids.AIR;
            case 1 -> NTMFluids.WATER;
            case 2 -> NTMFluids.COOLANT;
            default -> throw new IllegalArgumentException("Invalid coolant " + mode);
        };
    }

    public static Fluid hotCoolant(int mode) {
        return switch (mode) {
            case 0 -> CursedFluids.hotAir();
            case 1 -> CursedFluids.hotWater();
            case 2 -> NTMFluids.COOLANT_HOT;
            default -> throw new IllegalArgumentException("Invalid coolant " + mode);
        };
    }

    public static @Nullable CoolableTrait coolable(Fluid fluid) {
        if (NTMFluidProperties.kindOf(fluid) == NTMFluids.SPENTSTEAM)
            return CoolableTrait.builder(() -> NTMFluids.WATER, 1, 1, 20)
                    .efficiency(CoolableTrait.Mode.HEATEXCHANGER, 1)
                    .build();
        var trait = NTMFluidProperties.getTrait(fluid, CoolableTrait.class);
        return trait != null && trait.efficiency(CoolableTrait.Mode.HEATEXCHANGER) > 0
                ? trait
                : null;
    }

    private HeatableTrait heatable() {
        return switch (coolantMode) {
            case 0 ->
                    HeatableTrait.builder()
                            .step(50, 2, CursedFluids::hotAir, 3)
                            .efficiency(HeatableTrait.Mode.BOILER, 1)
                            .build();
            case 1 ->
                    HeatableTrait.builder()
                            .step(70, 1, CursedFluids::hotWater, 1)
                            .efficiency(HeatableTrait.Mode.BOILER, 1)
                            .build();
            case 2 -> NTMFluidProperties.getTrait(NTMFluids.COOLANT, HeatableTrait.class);
            default -> throw new IllegalArgumentException("Invalid coolant " + coolantMode);
        };
    }

    public boolean configureInput(Fluid selected, boolean identifier) {
        Fluid kind = NTMFluidProperties.kindOf(selected);
        var trait = coolable(kind);
        boolean lftr = NTMFluidProperties.hasTrait(kind, FT_LFTRCoolant.class);
        if (!lftr && trait == null) return false;
        Fluid output = lftr ? kind : trait.product();
        if (kind == inputFilter
                && output == outputFilter
                && (!identifier
                        || ntmfInputA.isStrict() && ntmfInputA.getDeclaredFluid() == selected))
            return true;
        inputFilter = kind;
        outputFilter = output;
        if (identifier) ntmfInputA.setTankTypeByIdentifier(selected);
        else ntmfInputA.setTankType(selected);
        ntmfOutputA.setTankType(output);
        if (!ffInputA.contents().isEmpty()
                && NTMFluidProperties.kindOf(ffInputA.contents().fluid()) != kind)
            ffInputA.replace(TaggedFluidStack.EMPTY);
        if (!ffOutputA.contents().isEmpty()
                && NTMFluidProperties.kindOf(ffOutputA.contents().fluid()) != output)
            ffOutputA.replace(TaggedFluidStack.EMPTY);
        stateChanged();
        ordinaryChanged();
        return true;
    }

    public void toggleMode() {
        ntmfMode = !ntmfMode;
        if (level instanceof ServerLevel server) {
            var block = (MultiblockCoreBlock) getBlockState().getBlock();
            MultiblockCoreBlock.notifyCell(server, worldPosition);
            block.footprint(getBlockState().getValue(MultiblockCoreBlock.FACING))
                    .visit(worldPosition, cell -> MultiblockCoreBlock.notifyCell(server, cell));
        }
        FluidPipeBlock.scheduleConnections(this);
        stateChanged();
    }

    public void cycleCoolant() {
        coolantMode = (coolantMode + 1) % 3;
        ntmfInputB.setTankType(coolant(coolantMode));
        ntmfOutputB.setTankType(hotCoolant(coolantMode));
        stateChanged();
        ordinaryChanged();
    }

    public void configureCycle(int amount, int delay) {
        amount = Math.max(1, amount);
        delay = Math.max(1, delay);
        if (amountToCool != amount || tickDelay != delay) {
            amountToCool = amount;
            tickDelay = delay;
            stateChanged();
        }
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public long getMaxPower() {
        return MAX_POWER;
    }

    @Override
    public void setPower(long value) {
        value = Math.clamp(value, 0, MAX_POWER);
        if (power != value) {
            power = value;
            stateChanged();
        }
    }

    public int coolOrdinary() {
        var trait = coolable(inputFilter);
        if (trait == null || level.getGameTime() % tickDelay != 0) return 0;
        int operations =
                Math.min(
                        ntmfInputA.getFill() / trait.consumed(),
                        Math.min(
                                (CAPACITY - ntmfOutputA.getFill()) / trait.produced(),
                                amountToCool));
        if (operations == 0) return 0;
        ntmfInputA.setFill(ntmfInputA.getFill() - trait.consumed() * operations);
        ntmfOutputA.setFill(ntmfOutputA.getFill() + trait.produced() * operations);
        heatEnergy +=
                (long)
                        ((double) trait.heat()
                                * operations
                                * trait.efficiency(CoolableTrait.Mode.HEATEXCHANGER));
        ordinaryChanged();
        stateChanged();
        return operations;
    }

    public int coolTagged() {
        if (level.getGameTime() % tickDelay != 0) return 0;
        var input = ffInputA.contents();
        if (input.isEmpty()) return 0;
        var trait = coolable(inputFilter);
        int required, produced;
        long heat;
        double efficiency = 1;
        TaggedFluidStack product;
        if (trait != null) {
            required = trait.consumed();
            produced = trait.produced();
            heat = trait.heat();
            efficiency = trait.efficiency(CoolableTrait.Mode.HEATEXCHANGER);
            product =
                    ffOutputA.contents().isEmpty()
                            ? new TaggedFluidStack(outputFilter, 1)
                            : ffOutputA.contents().withAmount(1);
        } else if (NTMFluidProperties.hasTrait(inputFilter, FT_LFTRCoolant.class)) {
            required = produced = 1;
            heat = (long) (LftrFluidData.heat(input.data()) * 2);
            product = input.withAmount(1).withData(LftrFluidData.withHeat(input.data(), 0));
        } else return 0;
        int operations =
                Math.min(
                        input.amount() / required,
                        Math.min(
                                (CAPACITY - ffOutputA.contents().amount()) / produced,
                                amountToCool));
        if (operations == 0) return 0;
        product = product.withAmount(produced * operations);
        if (ffOutputA.fill(product, false) != product.amount()) return 0;
        ffInputA.drain(required * operations, true);
        ffOutputA.fill(product, true);
        heatEnergy += (long) (heat * operations * efficiency);
        stateChanged();
        return operations;
    }

    public int heatCoolant() {
        var trait = heatable();
        if (trait.efficiency(
                        coolantMode == 2
                                ? HeatableTrait.Mode.HEATEXCHANGER
                                : HeatableTrait.Mode.BOILER)
                <= 0) return 0;
        var step = trait.first();
        int operations =
                (int)
                        Math.min(
                                ntmfInputB.getFill() / step.consumed(),
                                Math.min(
                                        (CAPACITY - ntmfOutputB.getFill()) / step.produced(),
                                        heatEnergy / step.heat()));
        if (operations <= 0) return 0;
        ntmfInputB.setFill(ntmfInputB.getFill() - step.consumed() * operations);
        ntmfOutputB.setFill(ntmfOutputB.getFill() + step.produced() * operations);
        heatEnergy -= (long) step.heat() * operations;
        ordinaryChanged();
        stateChanged();
        return operations;
    }

    @Override
    public void tickServer() {
        networkPackNTTracking();
        setPower(power + ItemEnergyTransfer.extract(this, 1, MAX_POWER - power, false));
        var identifier = getItem(0);
        if (identifier.getItem() instanceof FluidIdentifierItem)
            configureInput(
                    identifier
                            .getOrDefault(
                                    ModDataComponents.FLUID_IDENTIFIER.get(),
                                    FluidIdentifierData.EMPTY)
                            .primary(),
                    true);
        var server = (ServerLevel) level;
        var block = (MultiblockCoreBlock) getBlockState().getBlock();
        MultiblockSurface.forEachActiveFace(
                block,
                worldPosition,
                getBlockState().getValue(MultiblockCoreBlock.FACING),
                CapRole.FLUID_IN,
                (cell, side) -> {
                    if (!ntmfMode)
                        FFNetwork.subscribe(server, this, cell.relative(side), side, inputFilter);
                });
        var step = heatable().first();
        double required = step.heat() / (double) step.produced() * step.consumed();
        if (heatEnergy <= required * CAPACITY && power >= POWER_CONSUMPTION) {
            setPower(power - POWER_CONSUMPTION);
            if (ntmfMode) coolOrdinary();
            else coolTagged();
        }
        heatCoolant();
        flush.provide(server, this);
        if (!ntmfMode)
            MultiblockSurface.forEachActiveFace(
                    block,
                    worldPosition,
                    getBlockState().getValue(MultiblockCoreBlock.FACING),
                    CapRole.FLUID_OUT,
                    (cell, side) ->
                            FFNetwork.provide(server, this, ffOutputA, cell.relative(side), side));
    }

    @Override
    public void tickClient() {
        lastSpin = spin;
        if (power >= POWER_CONSUMPTION) {
            spin += 15;
            if (spin >= 360) {
                spin -= 360;
                lastSpin -= 360;
            }
        }
    }

    @Override
    public int tankCount() {
        return all.length;
    }

    @Override
    public FluidTankNTM tank(int index) {
        return all[index];
    }

    @Override
    public FluidTankNTM[] getReceivingTanks() {
        return ntmfMode ? receivingAll : receivingB;
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return ntmfMode ? sendingAll : sendingB;
    }

    @Override
    public long transferFluid(
            Fluid type, DataComponentPatch components, int pressure, long amount) {
        long refused = FluidTankHandler.super.transferFluid(type, components, pressure, amount);
        if (refused != amount) syncUnitsChanged(-1, 2L);
        return refused;
    }

    @Override
    public void useUpFluid(Fluid type, DataComponentPatch components, int pressure, long amount) {
        long before = getFluidAvailable(type, components, pressure);
        FluidTankHandler.super.useUpFluid(type, components, pressure, amount);
        if (getFluidAvailable(type, components, pressure) != before) syncUnitsChanged(-1, 2L);
    }

    @Override
    public void declareFlush(FlushLanes lanes) {
        lanes.add(new FlushLane(this, ntmfOutputA, FlushFaces.own()).onlyWhen(() -> ntmfMode));
        lanes.add(ntmfOutputB, FlushFaces.own());
    }

    private boolean faceOpen(BlockPos cell, @Nullable Direction side, CapRole role) {
        var state = getBlockState();
        var block = (MultiblockCoreBlock) state.getBlock();
        var facing = state.getValue(MultiblockCoreBlock.FACING);
        int dx = cell.getX() - worldPosition.getX(),
                dy = cell.getY() - worldPosition.getY(),
                dz = cell.getZ() - worldPosition.getZ();
        if (side != null) return block.isOpenAt(facing, dx, dy, dz, side, role.passivePlane, role);
        for (var face : Direction.VALUES)
            if (block.isOpenAt(facing, dx, dy, dz, face, role.passivePlane, role)) return true;
        return false;
    }

    @Override
    public @Nullable EnergyHandler nativeEnergyHandler(
            BlockPos cell, BlockState state, @Nullable Direction side, CapRole role) {
        return role == CapRole.POWER_IN && faceOpen(cell, side, role) ? this : null;
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> nativeFluidStore(
            BlockPos cell, BlockState state, @Nullable Direction side) {
        return !ntmfMode && faceOpen(cell, side, CapRole.FLUID_IN) ? nativeFluids : null;
    }

    @Override
    public boolean canConnectFF(@Nullable Direction side) {
        return !ntmfMode;
    }

    @Override
    public @Nullable TaggedFluidTank receiving(TaggedFluidStack offered) {
        return !ntmfMode && NTMFluidProperties.kindOf(offered.fluid()) == inputFilter
                ? ffInputA
                : null;
    }

    @Override
    public @Nullable TaggedFluidTank sending(Fluid fluid) {
        return !ntmfMode && ffOutputA.contents().fluid() == fluid ? ffOutputA : null;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < 2 && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= 0 && slot < 2;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.leafia.coolant_heatex");
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CoolantHeatexMenu(id, inventory, this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("power", power);
        output.putBoolean("ntmf_mode", ntmfMode);
        output.putInt("coolant_mode", coolantMode);
        output.putInt("cycle", amountToCool);
        output.putInt("delay", tickDelay);
        output.putLong("heat", heatEnergy);
        output.store("filter", BuiltInRegistries.FLUID.byNameCodec(), inputFilter);
        for (int i = 0; i < all.length; i++) all[i].serialize(output.child("ordinary" + i));
        ffInputA.save(output.child("ff_input"));
        ffOutputA.save(output.child("ff_output"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        power = input.getLongOr("power", 0);
        ntmfMode = input.getBooleanOr("ntmf_mode", false);
        coolantMode = input.getIntOr("coolant_mode", 2);
        amountToCool = input.getIntOr("cycle", 24000);
        tickDelay = input.getIntOr("delay", 1);
        heatEnergy = input.getLongOr("heat", 0);
        if (power < 0
                || power > MAX_POWER
                || coolantMode < 0
                || coolantMode > 2
                || amountToCool < 1
                || tickDelay < 1)
            throw new IllegalArgumentException("Invalid saved coolant exchanger state");
        inputFilter =
                input.read("filter", BuiltInRegistries.FLUID.byNameCodec())
                        .orElse(CursedFluids.fluoride());
        var trait = coolable(inputFilter);
        if (!NTMFluidProperties.hasTrait(inputFilter, FT_LFTRCoolant.class) && trait == null)
            throw new IllegalArgumentException("Invalid saved exchanger fluid");
        outputFilter =
                NTMFluidProperties.hasTrait(inputFilter, FT_LFTRCoolant.class)
                        ? inputFilter
                        : trait.product();
        for (int i = 0; i < all.length; i++)
            input.child("ordinary" + i).ifPresent(all[i]::deserialize);
        input.child("ff_input").ifPresent(ffInputA::load);
        input.child("ff_output").ifPresent(ffOutputA::load);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 15L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        switch (unit) {
            case 0 -> {
                output.writeLong(power);
                output.writeBoolean(ntmfMode);
                output.writeByte(coolantMode);
                output.writeInt(amountToCool);
                output.writeInt(tickDelay);
                output.writeLong(heatEnergy);
                output.writeInt(BuiltInRegistries.FLUID.getId(inputFilter));
                output.writeInt(BuiltInRegistries.FLUID.getId(outputFilter));
            }
            case 1 -> {
                for (var tank : all) tank.packetSerialize(output);
            }
            case 2 ->
                    ffInputA.writeSync(new RegistryFriendlyByteBuf(output, level.registryAccess()));
            case 3 ->
                    ffOutputA.writeSync(
                            new RegistryFriendlyByteBuf(output, level.registryAccess()));
            default -> super.writeSyncUnit(unit, output);
        }
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        switch (unit) {
            case 0 -> {
                power = input.readLong();
                ntmfMode = input.readBoolean();
                coolantMode = input.readUnsignedByte();
                amountToCool = input.readInt();
                tickDelay = input.readInt();
                heatEnergy = input.readLong();
                inputFilter = BuiltInRegistries.FLUID.byId(input.readInt());
                outputFilter = BuiltInRegistries.FLUID.byId(input.readInt());
            }
            case 1 -> {
                for (var tank : all) tank.packetDeserialize(input);
            }
            case 2 -> ffInputA.readSync(new RegistryFriendlyByteBuf(input, level.registryAccess()));
            case 3 ->
                    ffOutputA.readSync(new RegistryFriendlyByteBuf(input, level.registryAccess()));
            default -> super.readSyncUnit(unit, input);
        }
    }
}
