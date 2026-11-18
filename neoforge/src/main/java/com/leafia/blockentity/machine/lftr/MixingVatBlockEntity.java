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
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.inventory.material.MaterialShape;
import com.hbm.inventory.material.Materials;
import com.hbm.inventory.recipes.ingredient.CountIngredient;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.Platform;
import com.leafia.blockentity.network.FFNetwork;
import com.leafia.blockentity.network.FFProvider;
import com.leafia.blockentity.network.FFReceiver;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.lftr.MixingVatBlock;
import com.leafia.capability.NativeEnergyEndpoint;
import com.leafia.capability.NativeFluidEndpoint;
import com.leafia.inventory.container.MixingVatMenu;
import com.leafia.inventory.fluid.CursedFluids;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.inventory.fluid.LftrFluidData;
import com.leafia.inventory.fluid.TaggedFluidStack;
import com.leafia.inventory.fluid.TaggedFluidTank;
import com.leafia.items.machine.CursedTaggedFluidItems;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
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

public final class MixingVatBlockEntity extends MachineBlockEntity
        implements EnergyHandler,
                NativeEnergyEndpoint,
                NativeFluidEndpoint,
                FFReceiver,
                FFProvider,
                MenuProvider,
                SyncUnitSchema {
    public static final long MAX_POWER = 100000;
    public static final int SLOT_COUNT = 23, MAX_PROGRESS = 60;
    private static final CountIngredient TH232 =
            CountIngredient.of(Materials.THORIUM.tag(MaterialShape.NUGGET), 1);
    private static final CountIngredient U233 =
            CountIngredient.of(Materials.URANIUM_233.tag(MaterialShape.NUGGET), 1);
    private static final CountIngredient U235 =
            CountIngredient.of(Materials.URANIUM_235.tag(MaterialShape.NUGGET), 1);
    private static final int[] AUTOMATION = IntStream.range(0, SLOT_COUNT).toArray();
    public long power;
    public int progress;
    private Fluid inputType = CursedFluids.fluoride();
    public final TaggedFluidTank input = new TaggedFluidTank(4000, this::inputChanged);
    public final TaggedFluidTank output = new TaggedFluidTank(4000, this::outputChanged);
    private final ResourceHandler<FluidResource> nativeInput, nativeOutput;
    public float mixerRotation, previousRotation;
    private boolean rotationInitialized;

    public MixingVatBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.MIXINGVAT.get(), position, state, SLOT_COUNT);
        var incoming =
                CursedTaggedFluidCapabilities.create(
                        input, true, false, MSRPlugBlockEntity::coolant);
        var outgoing = CursedTaggedFluidCapabilities.create(output, false, true, fluid -> true);
        nativeInput =
                CursedTaggedFluidCapabilities.combine(
                        incoming, CursedTaggedFluidCapabilities.readOnly(outgoing));
        nativeOutput =
                CursedTaggedFluidCapabilities.combine(
                        CursedTaggedFluidCapabilities.readOnly(incoming), outgoing);
    }

    private void inputChanged() {
        markChanged();
        syncUnitsChanged(-1, 2L);
    }

    private void outputChanged() {
        markChanged();
        syncUnitsChanged(-1, 4L);
    }

    private void stateChanged() {
        markChanged();
        syncUnitsChanged(-1, 1L);
    }

    public Fluid inputType() {
        return inputType;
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
    public void setPower(long replacement) {
        replacement = Mth.clamp(replacement, 0, MAX_POWER);
        if (power != replacement) {
            power = replacement;
            stateChanged();
        }
    }

    public static @Nullable String fuel(ItemStack stack) {
        if (TH232.test(stack)) return "th232";
        if (U233.test(stack)) return "u233";
        if (U235.test(stack)) return "u235";
        return null;
    }

    private Map<String, Double> additions() {
        var result = new LinkedHashMap<String, Double>();
        for (int slot = 15; slot < 21; slot++) {
            String isotope = fuel(getItem(slot));
            if (isotope != null) result.merge(isotope, 1D, Double::sum);
        }
        return result;
    }

    public TaggedFluidStack product() {
        var current = input.contents();
        var added = additions();
        if (current.amount() < 1000 || added.isEmpty()) return TaggedFluidStack.EMPTY;
        var mixture = new LinkedHashMap<>(LftrFluidData.mixture(current.data()));
        added.forEach((name, amount) -> mixture.merge(name, amount, Double::sum));
        return current.withAmount(1000)
                .withData(LftrFluidData.withMixture(current.data(), mixture));
    }

    @Override
    public void tickServer() {
        networkPackNTTracking();
        setPower(power + ItemEnergyTransfer.extract(this, 0, MAX_POWER - power, false));
        CursedTaggedFluidItems.loadInto(this, 13, 14, input, MSRPlugBlockEntity::coolant);
        var product = product();
        int before = progress;
        if (!product.isEmpty() && power > 50 && output.fill(product, false) == 1000) {
            setPower(power - 50);
            progress++;
            if (progress == MAX_PROGRESS) {
                if (output.fill(product, true) != 1000)
                    throw new IllegalStateException(
                            "Accepted mixing-vat product changed before craft");
                input.drain(1000, true);
                for (int slot = 15; slot < 21; slot++)
                    if (fuel(getItem(slot)) != null) removeItem(slot, 1);
                progress = 0;
            }
        } else progress = 0;
        if (progress != before) stateChanged();
        updateFilter();
        var front = getBlockState().getValue(MixingVatBlock.FACING).getOpposite();
        var right = front.getClockWise();
        var server = (ServerLevel) level;
        FFNetwork.subscribe(
                server,
                this,
                worldPosition.relative(front.getOpposite()),
                front.getOpposite(),
                inputType);
        FFNetwork.subscribe(
                server,
                this,
                worldPosition.relative(right).relative(front.getOpposite()),
                front.getOpposite(),
                inputType);
        FFNetwork.provide(
                server,
                this,
                output,
                worldPosition.relative(front, 2).relative(right.getOpposite()),
                right.getOpposite());
        FFNetwork.provide(
                server, this, output, worldPosition.relative(front, 2).relative(right, 2), right);
    }

    private void updateFilter() {
        var stack = getItem(21);
        if (!(stack.getItem() instanceof FluidIdentifierItem) || !getItem(22).isEmpty()) return;
        Fluid selected =
                stack.getOrDefault(
                                ModDataComponents.FLUID_IDENTIFIER.get(), FluidIdentifierData.EMPTY)
                        .primary();
        if (!MSRPlugBlockEntity.coolant(selected)) return;
        setItem(22, stack.copyWithCount(1));
        removeItem(21, 1);
        if (inputType != selected) {
            inputType = selected;
            stateChanged();
        }
        if (!input.contents().isEmpty() && input.contents().fluid() != selected)
            input.replace(TaggedFluidStack.EMPTY);
        if (!output.contents().isEmpty() && output.contents().fluid() != selected)
            output.replace(TaggedFluidStack.EMPTY);
    }

    @Override
    public void tickClient() {
        if (!rotationInitialized) {
            mixerRotation = level.getRandom().nextFloat() * 360;
            rotationInitialized = true;
        }
        previousRotation = mixerRotation;
        if (progress > 0) {
            mixerRotation += 9;
            if (mixerRotation >= 360) {
                mixerRotation -= 360;
                previousRotation -= 360;
            }
        }
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> nativeFluidStore(
            BlockPos position, BlockState state, @Nullable Direction side) {
        if (TaggedMachineFaces.open(this, position, side, CapRole.FLUID_IN)) return nativeInput;
        if (TaggedMachineFaces.open(this, position, side, CapRole.FLUID_OUT)) return nativeOutput;
        return null;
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
    public @Nullable TaggedFluidTank receiving(TaggedFluidStack offered) {
        return MSRPlugBlockEntity.coolant(offered.fluid()) ? input : null;
    }

    @Override
    public @Nullable TaggedFluidTank sending(Fluid fluid) {
        return output.contents().fluid() == fluid ? output : null;
    }

    public void clearOutput() {
        output.replace(TaggedFluidStack.EMPTY);
        networkPackNTTracking();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (!Platform.canFitInsideContainerItems(stack)) return false;
        return slot >= 0 && slot < SLOT_COUNT;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return AUTOMATION;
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
        return new MixingVatMenu(id, inventory, this);
    }

    @Override
    protected void saveAdditional(ValueOutput value) {
        super.saveAdditional(value);
        value.putLong("power", power);
        value.putInt("progress", progress);
        value.putString("filter", BuiltInRegistries.FLUID.getKey(inputType).toString());
        input.save(value.child("input"));
        output.save(value.child("output"));
    }

    @Override
    protected void loadAdditional(ValueInput value) {
        super.loadAdditional(value);
        power = value.getLongOr("power", 0);
        progress = value.getIntOr("progress", 0);
        if (power < 0 || power > MAX_POWER || progress < 0 || progress >= MAX_PROGRESS)
            throw new IllegalArgumentException("Invalid mixing-vat work state");
        inputType =
                BuiltInRegistries.FLUID
                        .getOptional(
                                Identifier.parse(
                                        value.getStringOr(
                                                "filter",
                                                BuiltInRegistries.FLUID
                                                        .getKey(CursedFluids.fluoride())
                                                        .toString())))
                        .orElseThrow();
        if (!MSRPlugBlockEntity.coolant(inputType))
            throw new IllegalArgumentException("Invalid mixing-vat coolant");
        value.child("input").ifPresent(input::load);
        value.child("output").ifPresent(output::load);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 7L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf buffer) {
        switch (unit) {
            case 0 -> {
                buffer.writeLong(power);
                buffer.writeInt(progress);
                buffer.writeInt(BuiltInRegistries.FLUID.getId(inputType));
            }
            case 1 -> input.writeSync(new RegistryFriendlyByteBuf(buffer, level.registryAccess()));
            case 2 -> output.writeSync(new RegistryFriendlyByteBuf(buffer, level.registryAccess()));
            default -> super.writeSyncUnit(unit, buffer);
        }
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf buffer) {
        switch (unit) {
            case 0 -> {
                power = buffer.readLong();
                progress = buffer.readInt();
                inputType = BuiltInRegistries.FLUID.byId(buffer.readInt());
                if (!MSRPlugBlockEntity.coolant(inputType)
                        || power < 0
                        || power > MAX_POWER
                        || progress < 0
                        || progress >= MAX_PROGRESS)
                    throw new IllegalArgumentException("Invalid mixing-vat state sync");
            }
            case 1 -> input.readSync(new RegistryFriendlyByteBuf(buffer, level.registryAccess()));
            case 2 -> output.readSync(new RegistryFriendlyByteBuf(buffer, level.registryAccess()));
            default -> super.readSyncUnit(unit, buffer);
        }
    }

    static {
        com.hbm.inventory.container.SyncedData.fields(
                MixingVatBlockEntity.class, "power", "progress");
    }
}
