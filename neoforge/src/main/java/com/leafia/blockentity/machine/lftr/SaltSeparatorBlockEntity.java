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

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.energymk2.ItemEnergyTransfer;
import com.hbm.api.fluidmk2.FluidFlushOutputs;
import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.api.fluidmk2.FlushFaces;
import com.hbm.api.fluidmk2.FlushLanes;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.UpgradeInfoProvider;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.capability.port.CapabilityPortProvider;
import com.hbm.capability.port.FluidPort;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.machine.upgrade.UpgradeInfo;
import com.hbm.items.machine.upgrade.UpgradeLimits;
import com.hbm.items.machine.upgrade.UpgradeManager;
import com.hbm.items.machine.upgrade.UpgradeType;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.Platform;
import com.leafia.blockentity.network.FFNetwork;
import com.leafia.blockentity.network.FFProvider;
import com.leafia.blockentity.network.FFReceiver;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.lftr.SaltSeparatorBlock;
import com.leafia.capability.NativeEnergyEndpoint;
import com.leafia.capability.NativeFluidEndpoint;
import com.leafia.inventory.container.SaltSeparatorMenu;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.inventory.fluid.LftrFluidData;
import com.leafia.inventory.fluid.TaggedFluidStack;
import com.leafia.inventory.fluid.TaggedFluidTank;
import com.leafia.inventory.recipes.SaltSeparatorRecipe;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

public final class SaltSeparatorBlockEntity extends MachineBlockEntity
        implements EnergyHandler,
                FluidTankHandler,
                CapabilityPortProvider,
                NativeEnergyEndpoint,
                NativeFluidEndpoint,
                FFReceiver,
                FFProvider,
                MenuProvider,
                UpgradeInfoProvider,
                SyncUnitSchema {
    private static final int[] SLOTS = IntStream.range(0, 14).toArray();
    private static final UpgradeLimits UPGRADES =
            UpgradeLimits.of(UpgradeType.SPEED, 3)
                    .and(UpgradeType.POWER, 3)
                    .and(UpgradeType.OVERDRIVE, 3);
    public long power;
    public long maxPower = 100000;
    public boolean didProcess;
    private Fluid saltType = Fluids.EMPTY;
    public final FluidTankNTM[] inputTanks = {new FluidTankNTM(12000), new FluidTankNTM(12000)};
    public final FluidTankNTM[] outputTanks = {
        new FluidTankNTM(12000), new FluidTankNTM(12000), new FluidTankNTM(12000)
    };
    public final FluidTankNTM concentrationInput = new FluidTankNTM(12000),
            concentrationOutput = new FluidTankNTM(12000);
    private final FluidTankNTM[] ordinary = {
        inputTanks[0],
        inputTanks[1],
        outputTanks[0],
        outputTanks[1],
        outputTanks[2],
        concentrationInput,
        concentrationOutput
    };
    private final FluidTankNTM[] receiving = {inputTanks[0], inputTanks[1], concentrationInput};
    public final TaggedFluidTank salt = new TaggedFluidTank(12000, () -> taggedChanged(3));
    public final TaggedFluidTank bufferInput = new TaggedFluidTank(12000, () -> taggedChanged(4));
    public final TaggedFluidTank bufferOutput = new TaggedFluidTank(12000, () -> taggedChanged(5));
    public final SaltSeparatorModule module;
    private final UpgradeManager upgradeManager = new UpgradeManager(this);
    private final FluidFlushOutputs flush = new FluidFlushOutputs();
    private final FluidPort processPort =
            FluidPort.of(ordinary, 0b0000011, 0b0011100, this::ordinaryChanged);
    private final FluidPort concentrationPort =
            FluidPort.of(ordinary, 1 << 5, 1 << 6, this::ordinaryChanged);
    private final FluidPort corePort =
            FluidPort.of(ordinary, 0b0100011, 0b0011100, this::ordinaryChanged);
    private final ResourceHandler<FluidResource> nativeBuffers;

    public SaltSeparatorBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.SALT_SEPARATOR.get(), position, state, 14);
        module = new SaltSeparatorModule(this, this, inputTanks, outputTanks, salt);
        nativeBuffers =
                CursedTaggedFluidCapabilities.combine(
                        CursedTaggedFluidCapabilities.create(
                                bufferInput, true, false, fluid -> true),
                        CursedTaggedFluidCapabilities.create(
                                bufferOutput, false, true, fluid -> true));
        for (var tank : ordinary) tank.bindOwner(this);
    }

    @Override
    public UpgradeLimits upgradeCaps() {
        return UPGRADES;
    }

    @Override
    public void appendUpgradeInfo(UpgradeType type, int level, List<Component> tooltip) {
        UpgradeInfo.processor(type, level, tooltip);
    }

    private void stateChanged() {
        markChanged();
        syncUnitsChanged(-1, 3L);
    }

    private void ordinaryChanged() {
        markChanged();
        syncUnitsChanged(-1, 4L);
    }

    private void taggedChanged(int unit) {
        markChanged();
        syncUnitsChanged(-1, 1L << unit);
    }

    public Fluid saltType() {
        return saltType;
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public long getMaxPower() {
        return maxPower;
    }

    @Override
    public void setPower(long replacement) {
        replacement = Math.clamp(replacement, 0, maxPower);
        if (power != replacement) {
            power = replacement;
            stateChanged();
        }
    }

    @Override
    public int tankCount() {
        return ordinary.length;
    }

    @Override
    public FluidTankNTM tank(int index) {
        return ordinary[index];
    }

    @Override
    public FluidTankNTM[] getReceivingTanks() {
        return receiving;
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return outputTanks;
    }

    private boolean corner(BlockPos position) {
        return position.getX() != worldPosition.getX() && position.getZ() != worldPosition.getZ();
    }

    @Override
    public FluidPort fluidAccess(BlockPos cell, Direction side) {
        return cell.equals(worldPosition)
                ? corePort
                : corner(cell) ? processPort : concentrationPort;
    }

    @Override
    public void declareFlush(FlushLanes lanes) {
        var corners = FlushFaces.activePlane((cell, side) -> corner(cell));
        var centers = FlushFaces.activePlane((cell, side) -> !corner(cell));
        for (var tank : outputTanks) lanes.add(processPort, tank, corners);
        lanes.add(concentrationPort, concentrationOutput, centers);
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> nativeFluidStore(
            BlockPos position, BlockState state, @Nullable Direction side) {
        return TaggedMachineFaces.open(this, position, side, CapRole.FLUID_IN)
                ? nativeBuffers
                : null;
    }

    @Override
    public @Nullable EnergyHandler nativeEnergyHandler(
            BlockPos position, BlockState state, @Nullable Direction side, CapRole role) {
        return role == CapRole.POWER_IN && TaggedMachineFaces.open(this, position, side, role)
                ? this
                : null;
    }

    @Override
    public boolean canConnectFF(@Nullable Direction side) {
        return true;
    }

    @Override
    public TaggedFluidTank receiving(TaggedFluidStack stack) {
        return bufferInput;
    }

    @Override
    public @Nullable TaggedFluidTank sending(Fluid fluid) {
        return bufferOutput.contents().fluid() == fluid ? bufferOutput : null;
    }

    private void configureType(@Nullable SaltSeparatorRecipe recipe) {
        Fluid selected = recipe == null ? Fluids.EMPTY : recipe.salt();
        if (saltType != selected) {
            saltType = selected;
            stateChanged();
        }
        configureConcentration(concentrationInput, selected);
        configureConcentration(concentrationOutput, selected);
    }

    private void configureConcentration(FluidTankNTM tank, Fluid selected) {
        Fluid wanted = selected == Fluids.EMPTY ? null : NTMFluidProperties.kindOf(selected);
        if (tank.getTankType() != wanted) {
            tank.setTankType(selected);
            ordinaryChanged();
        }
    }

    private boolean prepareReserve(SaltSeparatorRecipe recipe) {
        var held = salt.contents();
        boolean recover = salt.capacity() != recipe.saltAmount();
        if (!held.isEmpty()) {
            recover |=
                    NTMFluidProperties.kindOf(held.fluid())
                            != NTMFluidProperties.kindOf(recipe.salt());
            for (var entry : LftrFluidData.mixture(held.data()).entrySet())
                recover |=
                        !recipe.mixture().containsKey(entry.getKey())
                                || entry.getValue()
                                        > recipe.mixture().getOrDefault(entry.getKey(), 0D);
            if (concentrationInput.getFill() > 0)
                recover |= held.fluid() != concentrationInput.getFluid();
        }
        if (recover && !held.isEmpty()) {
            if (bufferOutput.capacity() - bufferOutput.contents().amount() < held.amount()
                    || FFNetwork.move(salt, bufferOutput, held.amount()) != held.amount())
                return false;
            held = salt.contents();
        }
        if (salt.capacity() != recipe.saltAmount()) salt.setCapacity(recipe.saltAmount());
        int demand = salt.capacity() - held.amount();
        if (demand > 0 && concentrationInput.getFill() > 0) {
            int accepted = Math.min(demand, concentrationInput.getFill());
            Fluid fluid = concentrationInput.getFluid();
            if (NTMFluidProperties.kindOf(fluid) != NTMFluidProperties.kindOf(recipe.salt()))
                return false;
            if (!held.isEmpty() && held.fluid() != fluid) return false;
            salt.replace(
                    held.isEmpty()
                            ? new TaggedFluidStack(fluid, accepted)
                            : held.withAmount(held.amount() + accepted));
            concentrationInput.setFill(concentrationInput.getFill() - accepted);
            ordinaryChanged();
        } else if (demand == 0
                && NTMFluidProperties.kindOf(bufferInput.contents().fluid())
                        == NTMFluidProperties.kindOf(recipe.salt()))
            SaltMixtures.extract(bufferInput, salt, recipe.mixture());
        return true;
    }

    @Override
    public void tickServer() {
        var selected = module.getRecipe();
        long maximum = Math.max(Math.max(power, maxPower), 100000);
        if (selected != null)
            maximum = Math.max(Math.max(power, Math.multiplyExact(selected.power, 100L)), 100000);
        if (maxPower != maximum) {
            maxPower = maximum;
            stateChanged();
        }
        setPower(power + ItemEnergyTransfer.extract(this, 0, maxPower - power, false));
        if (selected != null && selected.inputFluid != null)
            for (int i = 0; i < Math.min(2, selected.inputFluid.length); i++)
                if (inputTanks[i].loadTank(4 + i, 6 + i, inventory)) ordinaryChanged();
        for (int i = 0; i < 3; i++)
            if (outputTanks[i].unloadTank(8 + i, 11 + i, inventory)) ordinaryChanged();
        configureType(selected);
        var server = (ServerLevel) level;
        var block = (SaltSeparatorBlock) getBlockState().getBlock();
        if (saltType != Fluids.EMPTY)
            MultiblockSurface.forEachActiveFace(
                    block,
                    worldPosition,
                    getBlockState().getValue(SaltSeparatorBlock.FACING),
                    CapRole.FLUID_IN,
                    (cell, side) -> {
                        if (corner(cell)) {
                            FFNetwork.subscribe(server, this, cell.relative(side), side, saltType);
                            FFNetwork.provide(
                                    server, this, bufferOutput, cell.relative(side), side);
                        }
                    });
        boolean ready = selected != null && prepareReserve(selected);
        if (selected != null)
            FFNetwork.move(bufferInput, bufferOutput, bufferInput.contents().amount());
        upgradeManager.scan(this, 2, 3);
        int speed = Math.min(upgradeManager.getLevel(UpgradeType.SPEED), 3),
                overdrive = Math.min(upgradeManager.getLevel(UpgradeType.OVERDRIVE), 3),
                economy = Math.min(upgradeManager.getLevel(UpgradeType.POWER), 3);
        double powerMultiplier = 1 - economy * .25D + speed + overdrive * 10D / 3D;
        double previousProgress = module.progress;
        boolean previousProcess = didProcess;
        module.update(speed, overdrive, powerMultiplier, ready, getItem(1));
        didProcess = module.didProcess;
        if (module.markDirty) ordinaryChanged();
        if (previousProgress != module.progress || previousProcess != didProcess) stateChanged();
        flush.provide(server, this);
        networkPackNTTracking();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < 14 && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return true;
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new SaltSeparatorMenu(id, inventory, this);
    }

    public void selectRecipe(String name) {
        if (!name.equals(module.getRecipeName())) {
            module.setRecipe(name);
            stateChanged();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putLong("power", power);
        out.putLong("maxPower", maxPower);
        module.save(out);
        for (int i = 0; i < ordinary.length; i++) ordinary[i].serialize(out.child("ordinary" + i));
        salt.save(out.child("salt"));
        bufferInput.save(out.child("buffer_input"));
        bufferOutput.save(out.child("buffer_output"));
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        power = in.getLongOr("power", 0);
        maxPower = in.getLongOr("maxPower", 100000);
        if (power < 0 || maxPower < 100000 || power > maxPower)
            throw new IllegalArgumentException("Invalid salt separator power state");
        module.load(in);
        for (int i = 0; i < ordinary.length; i++)
            in.child("ordinary" + i).ifPresent(ordinary[i]::deserialize);
        in.child("salt").ifPresent(salt::load);
        in.child("buffer_input").ifPresent(bufferInput::load);
        in.child("buffer_output").ifPresent(bufferOutput::load);
        saltType = module.getRecipe() == null ? Fluids.EMPTY : module.getRecipe().salt();
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 63L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        switch (unit) {
            case 0 -> {
                out.writeLong(power);
                out.writeLong(maxPower);
                out.writeBoolean(didProcess);
                out.writeInt(BuiltInRegistries.FLUID.getId(saltType));
            }
            case 1 -> module.serialize(out);
            case 2 -> {
                for (var tank : ordinary) tank.packetSerialize(out);
            }
            case 3 -> salt.writeSync(new RegistryFriendlyByteBuf(out, level.registryAccess()));
            case 4 ->
                    bufferInput.writeSync(new RegistryFriendlyByteBuf(out, level.registryAccess()));
            case 5 ->
                    bufferOutput.writeSync(
                            new RegistryFriendlyByteBuf(out, level.registryAccess()));
            default -> super.writeSyncUnit(unit, out);
        }
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        switch (unit) {
            case 0 -> {
                power = in.readLong();
                maxPower = in.readLong();
                didProcess = in.readBoolean();
                saltType = BuiltInRegistries.FLUID.byId(in.readInt());
                if (power < 0 || maxPower < 100000 || power > maxPower)
                    throw new IllegalArgumentException("Invalid salt separator power sync");
            }
            case 1 -> module.deserialize(in);
            case 2 -> {
                for (var tank : ordinary) tank.packetDeserialize(in);
            }
            case 3 -> salt.readSync(new RegistryFriendlyByteBuf(in, level.registryAccess()));
            case 4 -> bufferInput.readSync(new RegistryFriendlyByteBuf(in, level.registryAccess()));
            case 5 ->
                    bufferOutput.readSync(new RegistryFriendlyByteBuf(in, level.registryAccess()));
            default -> super.readSyncUnit(unit, in);
        }
    }

    public final FluidTankNTM hbm$syncArraySet$SaltSeparatorBlockEntity$ordinary(
            FluidTankNTM[] array, int index, FluidTankNTM next) {
        if (array[index] != next) {
            if (array == this.ordinary && syncBound())
                com.hbm.packet.SyncBindings.unbind(this, array[index]);
            array[index] = next;
            if (array == this.ordinary) {
                syncArrayChanged(array, index, 3, 4L);
            }
        }
        return next;
    }

    static {
        com.hbm.packet.SyncBindings.field(SaltSeparatorBlockEntity.class, "ordinary", 3, 4L);
        com.hbm.inventory.container.SyncedData.fields(
                SaltSeparatorBlockEntity.class, "maxPower", "power");
    }
}
