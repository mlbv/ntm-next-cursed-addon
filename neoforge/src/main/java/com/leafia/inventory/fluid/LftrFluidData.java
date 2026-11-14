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

package com.leafia.inventory.fluid;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class LftrFluidData {
    private static final String MIXTURE = "itemMixture";
    private static final String HEAT = "heat";

    private LftrFluidData() {}

    public static double heat(CompoundTag data) {
        if (!data.contains(HEAT)) return 0;
        double heat = data.getDouble(HEAT).orElseThrow();
        if (!Double.isFinite(heat))
            throw new IllegalArgumentException("Non-finite LFTR heat " + heat);
        return heat;
    }

    public static Map<String, Double> mixture(CompoundTag data) {
        Map<String, Double> mixture = new LinkedHashMap<>();
        entries(data)
                .forEach(
                        (name, entry) ->
                                mixture.put(name, entry.getDouble("amount").orElseThrow()));
        return Collections.unmodifiableMap(mixture);
    }

    public static CompoundTag create(Map<String, Double> mixture, double heat) {
        if (!Double.isFinite(heat))
            throw new IllegalArgumentException("Non-finite LFTR heat " + heat);
        CompoundTag data = new CompoundTag();
        ListTag list = new ListTag();
        mixture.forEach(
                (name, amount) -> {
                    if (name.isEmpty() || !Double.isFinite(amount))
                        throw new IllegalArgumentException(
                                "Invalid LFTR mixture entry " + name + "=" + amount);
                    CompoundTag entry = new CompoundTag();
                    entry.putString("type", name);
                    entry.putDouble("amount", amount);
                    list.add(entry);
                });
        data.put(MIXTURE, list);
        data.putDouble(HEAT, heat);
        return data;
    }

    public static CompoundTag withHeat(CompoundTag original, double heat) {
        if (!Double.isFinite(heat))
            throw new IllegalArgumentException("Non-finite LFTR heat " + heat);
        CompoundTag result = original.copy();
        result.putDouble(HEAT, heat);
        return result;
    }

    public static CompoundTag withMixture(CompoundTag original, Map<String, Double> mixture) {
        Map<String, CompoundTag> previous = entries(original);
        ListTag list = new ListTag();
        mixture.forEach(
                (name, amount) -> {
                    if (name.isEmpty() || !Double.isFinite(amount))
                        throw new IllegalArgumentException(
                                "Invalid LFTR mixture entry " + name + "=" + amount);
                    CompoundTag entry =
                            previous.containsKey(name)
                                    ? previous.get(name).copy()
                                    : new CompoundTag();
                    entry.putString("type", name);
                    entry.putDouble("amount", amount);
                    list.add(entry);
                });
        CompoundTag result = original.copy();
        result.put(MIXTURE, list);
        return result;
    }

    public static boolean compatible(TaggedFluidStack first, TaggedFluidStack second) {
        if (first.fluid() != second.fluid() || !first.sameOtherComponents(second)) return false;
        CompoundTag a = first.data(), b = second.data();
        if (!sameUnknownData(a, b)) return false;
        Map<String, CompoundTag> ae = entries(a), be = entries(b);
        for (var entry : ae.entrySet()) {
            CompoundTag other = be.get(entry.getKey());
            if (other != null && !sameComponentData(entry.getValue(), other)) return false;
        }
        heat(a);
        heat(b);
        return true;
    }

    public static TaggedFluidStack mixForFill(
            TaggedFluidStack current, TaggedFluidStack offered, int accepted) {
        if (accepted <= 0 || !compatible(current, offered))
            throw new IllegalArgumentException("Incompatible LFTR fill");
        if (accepted > offered.amount())
            throw new IllegalArgumentException("LFTR accepted parcel exceeds offer");
        CompoundTag data = current.data();
        Map<String, CompoundTag> aEntries = entries(offered.data()), bEntries = entries(data);
        ListTag mixed = new ListTag();
        double total = (double) accepted + current.amount();
        for (var entry : aEntries.entrySet()) {
            CompoundTag result = entry.getValue().copy(), other = bEntries.remove(entry.getKey());
            double amount = result.getDouble("amount").orElseThrow() * accepted / total;
            if (other != null)
                amount += other.getDouble("amount").orElseThrow() * current.amount() / total;
            result.putDouble("amount", amount);
            mixed.add(result);
        }
        for (var entry : bEntries.entrySet()) {
            CompoundTag result = entry.getValue().copy();
            result.putDouble(
                    "amount", result.getDouble("amount").orElseThrow() * current.amount() / total);
            mixed.add(result);
        }
        data.put(MIXTURE, mixed);
        data.putDouble(HEAT, heat(data) + (heat(offered.data()) - heat(data)) / 2);
        return current.withData(data).withAmount(current.amount() + accepted);
    }

    public static boolean exchange(
            TaggedFluidTank first, TaggedFluidTank second, int divisor, boolean execute) {
        if (divisor <= 0)
            throw new IllegalArgumentException("LFTR exchange divisor must be positive");
        if (first == second) return false;
        TaggedFluidStack a = first.contents();
        TaggedFluidStack b = second.contents();
        if (a.isEmpty() || b.isEmpty() || a.fluid() != b.fluid() || !a.sameOtherComponents(b))
            return false;
        CompoundTag aData = a.data();
        CompoundTag bData = b.data();
        if (!sameUnknownData(aData, bData)) return false;
        Map<String, CompoundTag> aEntries = entries(aData);
        Map<String, CompoundTag> bEntries = entries(bData);
        Map<String, CompoundTag> combined = new LinkedHashMap<>();
        double total = (double) a.amount() + b.amount();
        for (Map.Entry<String, CompoundTag> entry : aEntries.entrySet()) {
            CompoundTag result = entry.getValue().copy();
            CompoundTag other = bEntries.get(entry.getKey());
            if (other != null && !sameComponentData(result, other)) return false;
            double amount = result.getDouble("amount").orElseThrow() * a.amount() / total;
            if (other != null)
                amount += other.getDouble("amount").orElseThrow() * b.amount() / total;
            result.putDouble("amount", amount);
            combined.put(entry.getKey(), result);
        }
        for (Map.Entry<String, CompoundTag> entry : bEntries.entrySet()) {
            if (combined.containsKey(entry.getKey())) continue;
            CompoundTag result = entry.getValue().copy();
            result.putDouble(
                    "amount", result.getDouble("amount").orElseThrow() * b.amount() / total);
            combined.put(entry.getKey(), result);
        }
        ListTag combinedList = new ListTag();
        combined.values().forEach(combinedList::add);
        double aHeat = heat(aData);
        double bHeat = heat(bData);
        double transferredHeat = (aHeat - bHeat) / (divisor * 2.0);
        aData.put(MIXTURE, combinedList);
        bData.put(MIXTURE, combinedList.copy());
        aData.putDouble(HEAT, aHeat - transferredHeat);
        bData.putDouble(HEAT, bHeat + transferredHeat);
        if (execute) {
            first.replace(a.withData(aData));
            second.replace(b.withData(bData));
        }
        return true;
    }

    public static int moveAfterExchange(
            TaggedFluidTank source, TaggedFluidTank target, int maximum, boolean execute) {
        if (source == target || !target.canFill()) return 0;
        TaggedFluidStack offered = source.drain(maximum, false);
        TaggedFluidStack receiving = target.contents();
        if (offered.isEmpty() || !target.accepts(offered.fluid())) return 0;
        if (receiving.isEmpty()) return TaggedFluidTransfer.move(source, target, maximum, execute);
        if (offered.fluid() != receiving.fluid() || !offered.sameOtherComponents(receiving))
            return 0;
        CompoundTag offeredData = offered.data();
        CompoundTag receivingData = receiving.data();
        if (!sameUnknownData(offeredData, receivingData)
                || !entries(offeredData).equals(entries(receivingData))) return 0;
        heat(offeredData);
        heat(receivingData);
        int accepted = Math.min(offered.amount(), target.capacity() - receiving.amount());
        if (execute && accepted > 0) {
            target.replace(receiving.withAmount(receiving.amount() + accepted));
            source.drain(accepted, true);
        }
        return accepted;
    }

    private static boolean sameUnknownData(CompoundTag a, CompoundTag b) {
        CompoundTag aOther = a.copy();
        CompoundTag bOther = b.copy();
        aOther.remove(MIXTURE);
        aOther.remove(HEAT);
        bOther.remove(MIXTURE);
        bOther.remove(HEAT);
        return aOther.equals(bOther);
    }

    private static boolean sameComponentData(CompoundTag a, CompoundTag b) {
        CompoundTag aOther = a.copy();
        CompoundTag bOther = b.copy();
        aOther.remove("amount");
        bOther.remove("amount");
        return aOther.equals(bOther);
    }

    private static Map<String, CompoundTag> entries(CompoundTag data) {
        Map<String, CompoundTag> entries = new LinkedHashMap<>();
        if (!data.contains(MIXTURE)) return entries;
        for (Tag tag : data.getList(MIXTURE).orElseThrow()) {
            if (!(tag instanceof CompoundTag entry))
                throw new IllegalArgumentException("LFTR mixture entry must be a compound");
            String name = entry.getString("type").orElseThrow();
            double amount = entry.getDouble("amount").orElseThrow();
            if (name.isEmpty()
                    || !Double.isFinite(amount)
                    || entries.putIfAbsent(name, entry) != null)
                throw new IllegalArgumentException(
                        "Invalid or duplicate LFTR mixture entry " + name);
        }
        return entries;
    }
}
