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

import com.leafia.inventory.fluid.LftrFluidData;
import com.leafia.inventory.fluid.TaggedFluidTank;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

final class FFSpeciesTransfer {
    private FFSpeciesTransfer() {}

    static boolean move(TaggedFluidTank source, TaggedFluidTank destination, String species) {
        var from = source.contents();
        var to = destination.contents();
        if (source == destination || from.isEmpty() || to.isEmpty() || from.fluid() != to.fluid())
            return false;
        var a = from.data();
        var b = to.data();
        var fromEntry = entry(a, species);
        if (fromEntry == null) return false;
        var toEntry = entry(b, species);
        var metadata = fromEntry.copy();
        metadata.remove("amount");
        if (toEntry != null) {
            var previous = toEntry.copy();
            previous.remove("amount");
            if (!metadata.equals(previous)) return false;
        }
        double moved = fromEntry.getDouble("amount").orElseThrow() * from.amount() / to.amount(),
                held = toEntry == null ? 0 : toEntry.getDouble("amount").orElseThrow();
        if (!Double.isFinite(moved + held))
            throw new IllegalArgumentException("FF species transfer overflow");
        var input = new ListTag();
        for (var tag : a.getList("itemMixture").orElseThrow())
            if (!((CompoundTag) tag).getStringOr("type", "").equals(species)) input.add(tag.copy());
        a.put("itemMixture", input);
        var output = new ListTag();
        for (var tag : b.getList("itemMixture").orElseGet(ListTag::new))
            if (!((CompoundTag) tag).getStringOr("type", "").equals(species))
                output.add(tag.copy());
        var transferred = fromEntry.copy();
        transferred.putDouble("amount", held + moved);
        output.add(transferred);
        b.put("itemMixture", output);
        source.replace(from.withData(a));
        destination.replace(to.withData(b));
        return true;
    }

    private static CompoundTag entry(CompoundTag data, String species) {
        LftrFluidData.mixture(data);
        for (var tag : data.getList("itemMixture").orElseGet(ListTag::new)) {
            var entry = (CompoundTag) tag;
            if (entry.getStringOr("type", "").equals(species)) return entry;
        }
        return null;
    }
}
