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

package com.leafia.blockentity.machine.pwr;

import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Gaseous;
import com.hbm.inventory.fluid.trait.HeatableTrait;
import com.leafia.capability.OwnedFluidPort;
import com.leafia.inventory.fluid.CursedFluids;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.LeafiaFuelItem;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class PWRCoolant {
    public static final int EMERGENCY_QUANTUM = 96;
    private final BlockEntity owner;
    public final FluidTankNTM[] tanks;
    public OwnedFluidPort loop;
    public OwnedFluidPort occsInput;
    public OwnedFluidPort occsOutput;
    public OwnedFluidPort rescue;
    private boolean live, formed;
    private final Map<Conversion, Residue> dormant = new LinkedHashMap<>();

    private record Conversion(
            Fluid cold,
            Fluid warm,
            Fluid boiled,
            int coldPressure,
            int warmPressure,
            int boiledPressure,
            double ratio) {}

    private record Residue(double demand, int paidHot) {}

    private Fluid coolant = NTMFluids.COOLANT;
    private double multiplier = 1;
    private double spendCarry;
    private int boilingCarry;
    private int compression;
    private int channels;
    private int conductors;
    private int toughness = 16000;
    private double stressTimer = 300;

    public PWRCoolant(BlockEntity owner) {
        this(owner, true);
    }

    PWRCoolant(BlockEntity owner, boolean live) {
        this.owner = owner;
        this.live = live;
        tanks =
                new FluidTankNTM[] {
                    new FluidTankNTM(NTMFluids.COOLANT, 128000),
                    new FluidTankNTM(NTMFluids.COOLANT_HOT, 128000),
                    new FluidTankNTM(CursedFluids.coolantMal(), 16000),
                    new FluidTankNTM(NTMFluids.WATER, 512000),
                    new FluidTankNTM(NTMFluids.STEAM, 256000),
                    new FluidTankNTM(NTMFluids.WATER, 0),
                    new FluidTankNTM(NTMFluids.WATER, 0),
                    new FluidTankNTM(NTMFluids.SPENTSTEAM, 0)
                };
        if (live) for (FluidTankNTM tank : tanks) tank.bindOwner(owner);
        publishPorts();
    }

    void formed(boolean value) {
        if (formed == value) return;
        retirePorts();
        formed = value;
        publishPorts();
    }

    void retire() {
        retirePorts();
        live = false;
    }

    private void publishPorts() {
        var layout = tanks.clone();
        Runnable dirty = this::changed;
        loop = OwnedFluidPort.owned(owner, layout, new int[] {0, 3}, new int[] {1, 4}, dirty);
        occsInput = OwnedFluidPort.owned(owner, layout, new int[] {5}, new int[0], dirty);
        occsOutput = OwnedFluidPort.owned(owner, layout, new int[0], new int[] {7, 6}, dirty);
        rescue =
                OwnedFluidPort.owned(
                        owner, layout, new int[0], new int[] {0, 1, 2, 3, 4, 5, 6, 7}, dirty);
    }

    private void retirePorts() {
        loop.retire();
        occsInput.retire();
        occsOutput.retire();
        rescue.retire();
        OwnedFluidPort.retireStorage(owner, loop.storageTanks());
    }

    public Fluid coolant() {
        return coolant;
    }

    public double multiplier() {
        return multiplier;
    }

    public int compression() {
        return compression;
    }

    public int boilingCarry() {
        return boilingCarry;
    }

    public double spendCarry() {
        return spendCarry;
    }

    private void changed() {
        if (live) ((PWRComponentBlockEntity) owner).payloadChanged();
    }

    public void activate() {
        if (live) return;
        live = true;
        for (var tank : tanks) tank.bindOwner(owner);
    }

    private Conversion conversion() {
        return new Conversion(
                tanks[0].getDeclaredFluid(),
                tanks[1].getTankType(),
                tanks[2].getTankType(),
                tanks[0].getPressure(),
                tanks[1].getPressure(),
                tanks[2].getPressure(),
                multiplier);
    }

    public boolean hasFluid() {
        for (var tank : tanks) if (tank.getFill() != 0) return true;
        return false;
    }

    public int dormantContracts() {
        return dormant.size();
    }

    public boolean pristine() {
        if (hasFluid()
                || spendCarry != 0
                || boilingCarry != 0
                || !dormant.isEmpty()
                || coolant != NTMFluids.COOLANT
                || multiplier != 1
                || compression != 0
                || stressTimer != 300) return false;
        for (int index = 0; index < tanks.length; index++) {
            Fluid expected =
                    switch (index) {
                        case 0 -> NTMFluids.COOLANT;
                        case 1 -> NTMFluids.COOLANT_HOT;
                        case 2 -> CursedFluids.coolantMal();
                        case 4 -> NTMFluids.STEAM;
                        case 7 -> NTMFluids.SPENTSTEAM;
                        default -> NTMFluids.WATER;
                    };
            var tank = tanks[index];
            if (tank.getTankType() != expected
                    || tank.getDeclaredFluid() != expected
                    || tank.isStrict()
                    || tank.getPressure() != 0) return false;
        }
        return true;
    }

    private void residue(Conversion key, double demand, int paidHot) {
        if (demand == 0 && paidHot == 0) return;
        var previous = dormant.get(key);
        if (previous != null) {
            demand += previous.demand;
            paidHot = Math.addExact(paidHot, previous.paidHot);
        }
        if (!Double.isFinite(demand))
            throw new IllegalStateException("Unrepresentable PWR conversion residue");
        dormant.put(key, new Residue(demand, paidHot));
    }

    private void park() {
        residue(conversion(), spendCarry, boilingCarry);
        spendCarry = 0;
        boilingCarry = 0;
    }

    private void resume() {
        var saved = dormant.remove(conversion());
        if (saved != null) {
            spendCarry += saved.demand;
            boilingCarry = Math.addExact(boilingCarry, saved.paidHot);
        }
    }

    private record Heated(Fluid warm, Fluid boiled, double ratio) {}

    private static HeatableTrait.@Nullable Step firstStep(Fluid fluid) {
        var properties = NTMFluidProperties.get(fluid);
        if (properties == null) return null;
        HeatableTrait heatable = properties.getTrait(HeatableTrait.class);
        return heatable == null ? null : heatable.first();
    }

    private static @Nullable Heated heated(Fluid selected) {
        var step = firstStep(selected);
        if (step == null) return null;
        Fluid warm = step.product(), boiled = warm;
        double ratio = step.produced() / (double) step.consumed(), nextRatio = ratio;
        Set<Fluid> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        visited.add(selected);
        while (true) {
            if (!visited.add(boiled))
                throw new IllegalStateException(
                        "Cyclic PWR coolant heating chain at "
                                + BuiltInRegistries.FLUID.getKey(boiled));
            var next = firstStep(boiled);
            if (next == null) break;
            ratio = nextRatio;
            nextRatio *= next.produced() / (double) next.consumed();
            warm = boiled;
            boiled = next.product();
        }
        return new Heated(warm, boiled, ratio);
    }

    public boolean selectCoolant(Fluid selected) {
        Fluid kind = NTMFluidProperties.kindOf(selected);
        Heated conversion = heated(kind);
        if (conversion == null) return false;
        boolean changedKind =
                coolant != kind
                        || tanks[1].getTankType() != conversion.warm
                        || tanks[2].getTankType() != conversion.boiled;
        boolean changedChoice = tanks[0].getDeclaredFluid() != selected || !tanks[0].isStrict();
        if (!changedKind && !changedChoice && multiplier == conversion.ratio) return true;
        if ((changedKind || multiplier != conversion.ratio)
                && (tanks[0].getFill() != 0 || tanks[1].getFill() != 0 || tanks[2].getFill() != 0))
            return false;
        if (changedChoice && tanks[0].getFill() != 0 && tanks[0].getFluid() != selected)
            return false;
        park();
        coolant = kind;
        multiplier = conversion.ratio;
        tanks[0].setTankTypeByIdentifier(selected);
        tanks[1].setTankType(conversion.warm);
        tanks[2].setTankType(conversion.boiled);
        resume();
        resize();
        changed();
        return true;
    }

    public boolean setCompression(int compression) {
        if (compression < 0 || compression > 2)
            throw new IllegalArgumentException("PWR compression " + compression);
        if (this.compression == compression) return true;
        if (tanks[4].getFill() != 0) return false;
        this.compression = compression;
        tanks[4].setTankType(
                switch (compression) {
                    case 0 -> NTMFluids.STEAM;
                    case 1 -> NTMFluids.HOTSTEAM;
                    case 2 -> NTMFluids.SUPERHOTSTEAM;
                    default -> throw new AssertionError(compression);
                });
        changed();
        return true;
    }

    public boolean getDebugInfo(int channels, int conductors, int fuelColumns, int toughness) {
        int[] capacities = capacities(channels, conductors, fuelColumns, toughness);
        for (int index = 0; index < tanks.length; index++)
            if (tanks[index].getFill() > capacities[index]) return false;
        boolean change =
                this.channels != channels
                        || this.conductors != conductors
                        || this.toughness != toughness;
        this.channels = channels;
        this.conductors = conductors;
        this.toughness = toughness;
        for (int index = 0; index < tanks.length; index++) {
            change |= tanks[index].getMaxFill() != capacities[index];
            tanks[index].changeTankSize(capacities[index]);
        }
        if (change) changed();
        return true;
    }

    private int[] capacities(int channels, int conductors, int fuelColumns, int toughness) {
        var properties = NTMFluidProperties.get(tanks[1].getTankType());
        boolean gas = properties != null && properties.hasTrait(FT_Gaseous.class);
        int occs = Math.multiplyExact(fuelColumns, 750);
        return new int[] {
            Math.multiplyExact(3200, channels),
            Math.multiplyExact(3200, (int) Math.ceil(channels / (gas ? 1.5 : 1) * multiplier)),
            (int) Math.ceil(toughness / (float) (gas ? 10 : 1) * multiplier),
            Math.multiplyExact(25600, conductors),
            Math.multiplyExact(12800, conductors),
            occs,
            occs,
            occs
        };
    }

    private boolean resize() {
        int[] capacities = capacities(channels, conductors, 0, toughness);
        for (int index = 0; index < 5; index++)
            if (tanks[index].getFill() > capacities[index]) return false;
        boolean change = false;
        for (int index = 0; index < 5; index++) {
            change |= tanks[index].getMaxFill() != capacities[index];
            tanks[index].changeTankSize(capacities[index]);
        }
        return change;
    }

    public boolean mergeFrom(PWRCoolant other) {
        if (other == this)
            throw new IllegalArgumentException("Cannot merge PWR storage with itself");
        boolean ownFluid = hasFluid(), otherFluid = other.hasFluid();
        if (ownFluid && otherFluid) {
            if (!conversion().equals(other.conversion()) || compression != other.compression)
                return false;
            for (int index = 0; index < tanks.length; index++) {
                var to = tanks[index];
                var from = other.tanks[index];
                if ((long) to.getFill() + from.getFill() > Integer.MAX_VALUE) return false;
                if (from.getFill() == 0 || to.getFill() == 0) continue;
                if (to.getFluid() != from.getFluid()
                        || to.getDeclaredFluid() != from.getDeclaredFluid()
                        || to.isStrict() != from.isStrict()
                        || to.getPressure() != from.getPressure()) return false;
            }
        }
        if (!ownFluid && otherFluid) {
            park();
            coolant = other.coolant;
            multiplier = other.multiplier;
            compression = other.compression;
            for (int index = 0; index < tanks.length; index++)
                copyTank(other.tanks[index], tanks[index]);
            spendCarry = other.spendCarry;
            boilingCarry = other.boilingCarry;
            resume();
        } else {
            for (int index = 0; index < tanks.length; index++) {
                var to = tanks[index];
                var from = other.tanks[index];
                if (from.getFill() == 0) continue;
                if (to.getFill() == 0) copyTank(from, to);
                else {
                    int sum = Math.addExact(to.getFill(), from.getFill());
                    to.changeTankSize(Math.max(to.getMaxFill(), sum));
                    if (to.fill(from.getFluid(), from.getFill(), true) != from.getFill())
                        throw new IllegalStateException("Validated PWR fluid merge refused");
                }
            }
            if (conversion().equals(other.conversion())) {
                spendCarry += other.spendCarry;
                boilingCarry = Math.addExact(boilingCarry, other.boilingCarry);
            } else residue(other.conversion(), other.spendCarry, other.boilingCarry);
        }
        for (var entry : other.dormant.entrySet())
            residue(entry.getKey(), entry.getValue().demand, entry.getValue().paidHot);
        resume();
        stressTimer = Math.min(stressTimer, other.stressTimer);
        changed();
        return true;
    }

    private void copyTank(FluidTankNTM from, FluidTankNTM to) {
        var saved =
                TagValueOutput.createWithContext(
                        ProblemReporter.DISCARDING, owner.getLevel().registryAccess());
        from.serialize(saved);
        to.deserialize(
                TagValueInput.create(
                        ProblemReporter.DISCARDING,
                        owner.getLevel().registryAccess(),
                        saved.buildResult()));
    }

    public boolean spend(double cooled) {
        double oldSpendCarry = spendCarry;
        int oldBoilingCarry = boilingCarry;
        double amount = cooled * 12 / multiplier;
        int requested = (int) Math.floor(amount);
        spendCarry += amount - requested;
        int extra = (int) Math.floor(spendCarry);
        spendCarry -= extra;
        requested += extra;
        requested = (int) ((int) (requested * multiplier) / multiplier);
        int cold = tanks[0].drain(requested, true);
        int remaining = (int) (cold * multiplier);
        remaining -= tanks[1].fill(tanks[1].getTankType(), remaining, true);
        if (remaining > 0) {
            int units = remaining / EMERGENCY_QUANTUM;
            boilingCarry += remaining % EMERGENCY_QUANTUM;
            int complete = boilingCarry / EMERGENCY_QUANTUM;
            boilingCarry -= complete * EMERGENCY_QUANTUM;
            remaining -=
                    tanks[2].fill(tanks[2].getTankType(), units + complete, true)
                            * EMERGENCY_QUANTUM;
        }
        if (cold != 0 || oldSpendCarry != spendCarry || oldBoilingCarry != boilingCarry) changed();
        return remaining > 0 && tanks[2].getFill() >= tanks[2].getMaxFill();
    }

    public double relieve() {
        FluidTankNTM emergency = tanks[2], hot = tanks[1];
        if (emergency.getFill() <= 0) return -1;
        int decr = Math.min(emergency.getFill(), emergency.getMaxFill() / 300);
        boolean change = false;
        if (hot.getMaxFill() - hot.getFill() >= decr * 4 && decr > 0) {
            hot.setFill(hot.getFill() + decr * 4);
            emergency.setFill(emergency.getFill() - decr);
            change = true;
        }
        double stress = emergency.getFill() / (double) emergency.getMaxFill();
        double before = stressTimer;
        stressTimer -= Math.pow(stress, .9) * 64;
        double sound = -1;
        if (stressTimer <= 0) {
            stressTimer = 300;
            sound = stress;
        }
        if (change || before != stressTimer) changed();
        return sound;
    }

    public boolean quench(ItemStack stack, PWRFuelBlockEntity fuelOwner) {
        if (tanks[5].getFill() < 150
                || tanks[6].getMaxFill() - tanks[6].getFill() < 150
                || tanks[7].getMaxFill() - tanks[7].getFill() < 150) return false;
        boolean steamed = false;
        if (stack.getItem() instanceof LeafiaFuelItem) {
            var before = LeafiaFuelItem.data(stack);
            double next = (before.heat() - 20) * .995 + 20;
            steamed = before.heat() - next > .05;
            if (next != before.heat()) {
                stack.set(CursedDataComponents.THERMAL.get(), before.withHeat(next));
                fuelOwner.thermalChanged();
            }
        }
        tanks[5].drain(150, true);
        int output = steamed ? 7 : 6;
        tanks[output].fill(tanks[output].getTankType(), 150, true);
        changed();
        return true;
    }

    public void boil() {
        if (coolant != NTMFluids.COOLANT || tanks[3].getMaxFill() == 0) return;
        int rate = 16;
        int consumption =
                (int)
                        Math.round(
                                Math.pow(
                                                tanks[1].getFill()
                                                        / (double)
                                                                Math.max(tanks[3].getMaxFill(), 1)
                                                        * 4,
                                                .4)
                                        * 80
                                        * rate);
        int division =
                switch (compression) {
                    case 0 -> 1;
                    case 1 -> 10;
                    case 2 -> 100;
                    default -> throw new AssertionError(compression);
                };
        int steamPerHot = rate * 100 / division;
        int units =
                Math.min(
                        Math.min(tanks[1].getFill(), consumption / rate),
                        Math.min(
                                tanks[3].getFill() / rate,
                                (tanks[4].getMaxFill() - tanks[4].getFill()) / steamPerHot));
        if (units <= 0) return;
        tanks[4].fill(tanks[4].getTankType(), units * steamPerHot, true);
        tanks[1].drain(units, true);
        tanks[0].fill(tanks[0].getTankType(), (int) (units / multiplier), true);
        tanks[3].drain(units * rate, true);
        changed();
    }

    public PWRCoolant copyTo(BlockEntity targetOwner) {
        TagValueOutput saved =
                TagValueOutput.createWithContext(
                        ProblemReporter.DISCARDING, owner.getLevel().registryAccess());
        save(saved);
        PWRCoolant target = new PWRCoolant(targetOwner, false);
        target.load(
                TagValueInput.create(
                        ProblemReporter.DISCARDING,
                        targetOwner.getLevel().registryAccess(),
                        saved.buildResult()));
        return target;
    }

    public void save(ValueOutput output) {
        output.putString("coolant", BuiltInRegistries.FLUID.getKey(coolant).toString());
        output.putDouble("multiplier", multiplier);
        output.putDouble("spend_carry", spendCarry);
        output.putInt("boiling_carry", boilingCarry);
        output.putInt("compression", compression);
        output.putInt("channels", channels);
        output.putInt("conductors", conductors);
        output.putInt("toughness", toughness);
        output.putDouble("stress_timer", stressTimer);
        for (int index = 0; index < tanks.length; index++)
            tanks[index].serialize(output.child("tank" + index));
        var residues = output.childrenList("conversion_residues");
        for (var entry : dormant.entrySet()) {
            var child = residues.addChild();
            var key = entry.getKey();
            var value = entry.getValue();
            child.putString("cold", BuiltInRegistries.FLUID.getKey(key.cold).toString());
            child.putString("warm", BuiltInRegistries.FLUID.getKey(key.warm).toString());
            child.putString("boiled", BuiltInRegistries.FLUID.getKey(key.boiled).toString());
            child.putInt("cold_pressure", key.coldPressure);
            child.putInt("warm_pressure", key.warmPressure);
            child.putInt("boiled_pressure", key.boiledPressure);
            child.putDouble("ratio", key.ratio);
            child.putDouble("demand", value.demand);
            child.putInt("paid_hot", value.paidHot);
        }
    }

    private static Fluid savedFluid(ValueInput input, String key) {
        String id = input.getStringOr(key, "");
        var fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(id));
        if (fluid == Fluids.EMPTY)
            throw new IllegalStateException("Unknown PWR residue fluid " + id);
        return fluid;
    }

    public void load(ValueInput input) {
        String coolantId = input.getStringOr("coolant", "hbm:coolant");
        coolant = BuiltInRegistries.FLUID.getValue(Identifier.parse(coolantId));
        if (coolant == Fluids.EMPTY)
            throw new IllegalStateException("Unknown saved PWR coolant " + coolantId);
        multiplier = input.getDoubleOr("multiplier", 1);
        spendCarry = input.getDoubleOr("spend_carry", 0);
        boilingCarry = input.getIntOr("boiling_carry", 0);
        compression = input.getIntOr("compression", 0);
        channels = input.getIntOr("channels", 0);
        conductors = input.getIntOr("conductors", 0);
        toughness = input.getIntOr("toughness", 16000);
        stressTimer = input.getDoubleOr("stress_timer", 300);
        for (int index = 0; index < tanks.length; index++)
            tanks[index].deserialize(input.childOrEmpty("tank" + index));
        dormant.clear();
        for (var child : input.childrenListOrEmpty("conversion_residues")) {
            var key =
                    new Conversion(
                            savedFluid(child, "cold"),
                            savedFluid(child, "warm"),
                            savedFluid(child, "boiled"),
                            child.getIntOr("cold_pressure", 0),
                            child.getIntOr("warm_pressure", 0),
                            child.getIntOr("boiled_pressure", 0),
                            child.getDoubleOr("ratio", 1));
            residue(key, child.getDoubleOr("demand", 0), child.getIntOr("paid_hot", 0));
        }
    }
}
