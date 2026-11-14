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

import java.util.function.Predicate;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class TaggedFluidStaging {
    private final TaggedFluidTank tank;
    private @Nullable TaggedFluidStack pending;
    private final boolean input, output;
    private final Predicate<Fluid> filter;

    public TaggedFluidStaging(
            TaggedFluidTank tank, boolean input, boolean output, Predicate<Fluid> filter) {
        this.tank = tank;
        this.input = input;
        this.output = output;
        this.filter = filter;
    }

    public TaggedFluidStack contents() {
        return pending == null ? tank.contents() : pending;
    }

    public int capacity() {
        return tank.capacity();
    }

    public boolean supportsInsertion() {
        return input && tank.canFill();
    }

    public boolean supportsExtraction() {
        return output && tank.canDrain();
    }

    public boolean accepts(Fluid fluid) {
        return tank.accepts(fluid) && filter.test(fluid);
    }

    public int insertable(TaggedFluidStack offered) {
        if (!supportsInsertion() || !filter.test(offered.fluid())) return 0;
        return tank.insertable(contents(), offered);
    }

    public int extractable(TaggedFluidStack requested) {
        TaggedFluidStack current = contents();
        if (!supportsExtraction() || requested.isEmpty() || !current.sameFluidAndData(requested))
            return 0;
        return Math.min(current.amount(), requested.amount());
    }

    public int insert(TaggedFluidStack offered) {
        TaggedFluidStack current = contents();
        int inserted = insertable(offered);
        if (inserted > 0) pending = tank.inserted(current, offered, inserted);
        return inserted;
    }

    public TaggedFluidStack extract(TaggedFluidStack requested) {
        TaggedFluidStack current = contents();
        int extracted = extractable(requested);
        if (extracted <= 0) return TaggedFluidStack.EMPTY;
        pending = current.withAmount(current.amount() - extracted);
        return current.withAmount(extracted);
    }

    public Saved save() {
        return new Saved(pending);
    }

    public void restore(Saved saved) {
        pending = saved.pending;
    }

    public void commit() {
        TaggedFluidStack committed = pending;
        pending = null;
        if (committed != null) tank.replace(committed);
    }

    public record Saved(@Nullable TaggedFluidStack pending) {}
}
