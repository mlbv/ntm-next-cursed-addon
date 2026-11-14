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

package com.leafia.blockentity.machine.turbine;

import com.hbm.inventory.fluid.tank.FluidTankNTM;
import it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.Arrays;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

final class TurbineStage {
    final IntArrayList positions = new IntArrayList();
    final Int2BooleanOpenHashMap blades = new Int2BooleanOpenHashMap();
    final IntOpenHashSet receiving = new IntOpenHashSet();
    final IntOpenHashSet previousReceiving = new IntOpenHashSet();
    Fluid type;
    boolean decompress = true;
    int size;
    FluidTankNTM input, output;
    double baseGear = 1, opCarry, bufferMass, nominalMass;
    double massEquivalent, specificWork, radius, inletWhirl, authority;
    double torqueScale, lastRawMass, lastEffectiveMass, lastBladeEfficiency;
    int lastConsumed, maxStacked, wrongBlades;

    int start() {
        return positions.getInt(0);
    }

    int end() {
        return positions.getInt(positions.size() - 1);
    }

    void initializeTanks() {
        input = new FluidTankNTM(type, TurbineSteam.capacity(type, blades.size(), size));
        Fluid next = TurbineSteam.next(type, decompress);
        output = new FluidTankNTM(next, TurbineSteam.capacity(next, blades.size() * 4, size));
    }

    void compile() {
        massEquivalent = TurbineSteam.massEquivalent(type);
        specificWork = TurbineSteam.stageWork(type, decompress, .2D);
        radius = TurbineRotorMath.radius(size);
        inletWhirl = TurbineRotorMath.inletWhirl(specificWork, 32D);
        authority = Math.max(blades.size() * massEquivalent, 1e-9D);
    }

    int transfer(double admission, boolean governed) {
        int inputAmount = TurbineSteam.inputAmount(type, decompress),
                outputAmount = TurbineSteam.outputAmount(type, decompress);
        int inputOps = inputAmount > 0 ? input.getFill() / inputAmount : 0;
        int outputOps =
                outputAmount > 0 ? (output.getMaxFill() - output.getFill()) / outputAmount : 0;
        int maximum = Math.min(inputOps, outputOps);
        double admitted = maximum * admission + opCarry;
        int operations = (int) Math.floor(admitted);
        opCarry = admitted - operations;
        if (!governed) operations = maximum;
        input.setFill(input.getFill() - maximum * inputAmount);
        output.setFill(output.getFill() + maximum * outputAmount);
        return lastConsumed = operations * inputAmount;
    }

    int countWrongBlades() {
        int wrong = 0;
        maxStacked = 0;
        if (!receiving.isEmpty()) {
            int initialFlows = receiving.size(), flows = initialFlows, stacked = 0;
            boolean opposite = true;
            for (int position = start(); position <= end(); position++) {
                if (receiving.contains(position)) {
                    flows--;
                    opposite = false;
                    maxStacked = Math.max(maxStacked, stacked);
                    stacked = 0;
                }
                if (blades.containsKey(position)) {
                    stacked++;
                    if (opposite != blades.get(position) || flows > 0 && flows < initialFlows)
                        wrong++;
                }
            }
            maxStacked = Math.max(maxStacked, stacked);
            previousReceiving.clear();
            previousReceiving.addAll(receiving);
            receiving.clear();
        }
        return wrongBlades = wrong;
    }

    double effectiveMass(double raw) {
        if (nominalMass <= 1e-9D && bufferMass <= 1e-6D) {
            nominalMass = raw;
            bufferMass = 0;
            return raw;
        }
        nominalMass += (raw - nominalMass) * (1D - Math.exp(-1D / 4D));
        double band = Math.max(nominalMass * .03D, 1e-9D), maximum = Math.max(nominalMass, 0) * 2D;
        if (Math.abs(raw - nominalMass) <= band && bufferMass <= 1e-6D) {
            bufferMass = 0;
            return raw;
        }
        double available = raw + bufferMass, effective = Math.min(nominalMass, available);
        bufferMass = Math.max(available - effective, 0);
        if (bufferMass > maximum) {
            effective += bufferMass - maximum;
            bufferMass = maximum;
        }
        if (bufferMass <= 1e-6D && Math.abs(effective - raw) <= band) {
            bufferMass = 0;
            return raw;
        }
        return effective;
    }

    void evaluate(double admission, boolean governed) {
        int consumed = transfer(admission, governed), wrong = countWrongBlades();
        lastBladeEfficiency = Math.max(blades.size() - wrong, 0) / (double) blades.size();
        lastRawMass = consumed * massEquivalent;
        lastEffectiveMass = effectiveMass(lastRawMass);
        torqueScale =
                lastEffectiveMass > 0 && specificWork > 0
                        ? lastEffectiveMass * radius * lastBladeEfficiency * .02D * (1D + .82D)
                        : 0;
    }

    void save(ValueOutput out) {
        out.putIntArray("positions", positions.toIntArray());
        int[] bladePositions = blades.keySet().toIntArray();
        Arrays.sort(bladePositions);
        out.putIntArray("blades", bladePositions);
        int[] opposite = new int[bladePositions.length];
        for (int i = 0; i < opposite.length; i++)
            opposite[i] = blades.get(bladePositions[i]) ? 1 : 0;
        out.putIntArray("opposite", opposite);
        out.putInt("steam", TurbineSteam.index(type));
        out.putInt("size", size);
        out.putBoolean("decompress", decompress);
        out.putDouble("gear", baseGear);
        out.putDouble("carry", opCarry);
        out.putDouble("bufferMass", bufferMass);
        out.putDouble("nominalMass", nominalMass);
        input.serialize(out.child("input"));
        output.serialize(out.child("output"));
    }

    static TurbineStage load(ValueInput in) {
        TurbineStage stage = new TurbineStage();
        stage.positions.addElements(0, in.getIntArray("positions").orElseThrow());
        int[] bladePositions = in.getIntArray("blades").orElseThrow(),
                opposite = in.getIntArray("opposite").orElseThrow();
        if (bladePositions.length != opposite.length)
            throw new IllegalStateException("Mismatched saved turbine blade directions");
        for (int i = 0; i < bladePositions.length; i++)
            stage.blades.put(bladePositions[i], opposite[i] != 0);
        stage.type = TurbineSteam.fluid(in.getIntOr("steam", -1));
        stage.size = in.getIntOr("size", 0);
        stage.decompress = in.getBooleanOr("decompress", true);
        stage.baseGear = in.getDoubleOr("gear", 1);
        stage.opCarry = in.getDoubleOr("carry", 0);
        stage.bufferMass = in.getDoubleOr("bufferMass", 0);
        stage.nominalMass = in.getDoubleOr("nominalMass", 0);
        stage.initializeTanks();
        stage.input.deserialize(in.childOrEmpty("input"));
        stage.output.deserialize(in.childOrEmpty("output"));
        stage.compile();
        return stage;
    }
}
