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

import com.hbm.inventory.fluid.NTMFluidProperties;
import com.leafia.inventory.fluid.LftrFluidData;
import com.leafia.inventory.fluid.TaggedFluidTank;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

final class SaltMixtures {
    private SaltMixtures() {}

    static boolean extract(
            TaggedFluidTank input, TaggedFluidTank salt, Map<String, Double> desired) {
        var a = input.contents();
        var b = salt.contents();
        if (a.isEmpty()
                || b.isEmpty()
                || NTMFluidProperties.kindOf(a.fluid()) != NTMFluidProperties.kindOf(b.fluid()))
            return false;
        CompoundTag aData = a.data(), bData = b.data();
        Map<String, Double> aMix = new LinkedHashMap<>(LftrFluidData.mixture(aData)),
                bMix = new LinkedHashMap<>(LftrFluidData.mixture(bData));
        double ratio = a.amount() / (double) b.amount();
        boolean changed = false;
        Map<String, CompoundTag> sourceEntries = entries(aData), targetEntries = entries(bData);
        for (var entry : desired.entrySet()) {
            String name = entry.getKey();
            double present = aMix.getOrDefault(name, 0D),
                    held = bMix.getOrDefault(name, 0D),
                    demand = entry.getValue() - held;
            if (present <= 0 || demand <= 0) continue;
            CompoundTag from = sourceEntries.get(name), into = targetEntries.get(name);
            if (into != null) {
                var sourceMetadata = from.copy();
                var targetMetadata = into.copy();
                sourceMetadata.remove("amount");
                targetMetadata.remove("amount");
                if (!sourceMetadata.equals(targetMetadata)) return false;
            }
            double requested = demand / ratio, transfer = Math.min(present, requested);
            aMix.put(name, present - transfer);
            bMix.put(name, present >= requested ? entry.getValue() : held + transfer * ratio);
            if (!targetEntries.containsKey(name))
                targetEntries.put(name, sourceEntries.get(name).copy());
            changed = true;
        }
        if (!changed) return false;
        ListTag targetList = new ListTag();
        bMix.forEach(
                (name, amount) -> {
                    CompoundTag entry = targetEntries.get(name).copy();
                    entry.putDouble("amount", amount);
                    targetList.add(entry);
                });
        bData.put("itemMixture", targetList);
        input.replace(a.withData(LftrFluidData.withMixture(aData, aMix)));
        salt.replace(b.withData(bData));
        return true;
    }

    private static Map<String, CompoundTag> entries(CompoundTag data) {
        Map<String, CompoundTag> entries = new LinkedHashMap<>();
        for (Tag tag : data.getList("itemMixture").orElseGet(ListTag::new)) {
            CompoundTag entry = (CompoundTag) tag;
            entries.put(entry.getString("type").orElseThrow(), entry);
        }
        return entries;
    }
}
