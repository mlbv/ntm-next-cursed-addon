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

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

public final class TaggedFluidTank {
    public enum FillMode {
        EXACT,
        LFTR
    }

    private final FillMode fillMode;
    private int capacity;
    private final @Nullable Fluid acceptedFluid;
    private final Runnable markChanged;
    private TaggedFluidStack contents = TaggedFluidStack.EMPTY;
    private boolean canFill = true;
    private boolean canDrain = true;

    public TaggedFluidTank(int capacity, Runnable markChanged) {
        this(capacity, null, markChanged, FillMode.EXACT);
    }

    public TaggedFluidTank(int capacity, Runnable markChanged, FillMode mode) {
        this(capacity, null, markChanged, mode);
    }

    public TaggedFluidTank(int capacity, @Nullable Fluid acceptedFluid, Runnable markChanged) {
        this(capacity, acceptedFluid, markChanged, FillMode.EXACT);
    }

    private TaggedFluidTank(
            int capacity, @Nullable Fluid acceptedFluid, Runnable markChanged, FillMode mode) {
        this.fillMode = mode;
        if (capacity < 0)
            throw new IllegalArgumentException("Negative tagged-fluid capacity " + capacity);
        this.capacity = capacity;
        this.acceptedFluid = acceptedFluid;
        this.markChanged = markChanged;
    }

    public int capacity() {
        return capacity;
    }

    public TaggedFluidStack contents() {
        return contents;
    }

    public boolean canFill() {
        return canFill;
    }

    public boolean canDrain() {
        return canDrain;
    }

    public void setCanFill(boolean canFill) {
        this.canFill = canFill;
    }

    public void setCanDrain(boolean canDrain) {
        this.canDrain = canDrain;
    }

    public boolean accepts(Fluid fluid) {
        return acceptedFluid == null || acceptedFluid == fluid;
    }

    int insertable(TaggedFluidStack current, TaggedFluidStack offered) {
        if (!canFill || offered.isEmpty() || !accepts(offered.fluid())) return 0;
        if (!current.isEmpty()
                && !current.sameFluidAndData(offered)
                && (fillMode != FillMode.LFTR || !LftrFluidData.compatible(current, offered)))
            return 0;
        return Math.min(capacity - current.amount(), offered.amount());
    }

    TaggedFluidStack inserted(TaggedFluidStack current, TaggedFluidStack offered, int accepted) {
        if (fillMode == FillMode.LFTR && !current.isEmpty())
            return LftrFluidData.mixForFill(current, offered, accepted);
        return offered.withAmount(current.amount() + accepted);
    }

    public int fill(TaggedFluidStack resource, boolean execute) {
        int accepted = insertable(contents, resource);
        if (execute && accepted > 0) replace(inserted(contents, resource, accepted));
        return accepted;
    }

    public TaggedFluidStack drain(int maximum, boolean execute) {
        if (!canDrain || maximum <= 0 || contents.isEmpty()) return TaggedFluidStack.EMPTY;
        TaggedFluidStack drained = contents.withAmount(Math.min(maximum, contents.amount()));
        if (execute) replace(contents.withAmount(contents.amount() - drained.amount()));
        return drained;
    }

    public TaggedFluidStack drain(TaggedFluidStack requested, boolean execute) {
        if (!contents.sameFluidAndData(requested)) return TaggedFluidStack.EMPTY;
        return drain(requested.amount(), execute);
    }

    public void setCapacity(int capacity) {
        if (capacity < contents.amount() || capacity < 0)
            throw new IllegalArgumentException(
                    "Capacity " + capacity + " cannot hold " + contents.amount() + " mB");
        if (this.capacity != capacity) {
            this.capacity = capacity;
            markChanged.run();
        }
    }

    public void replace(TaggedFluidStack replacement) {
        validate(replacement, capacity);
        if (!contents.equals(replacement)) {
            contents = replacement;
            markChanged.run();
        }
    }

    private void validate(TaggedFluidStack stack, int capacity) {
        if (stack.amount() > capacity || (!stack.isEmpty() && !accepts(stack.fluid())))
            throw new IllegalArgumentException(
                    "Tagged-fluid contents violate capacity or fluid filter");
    }

    public void writeSync(RegistryFriendlyByteBuf output) {
        output.writeVarInt(capacity);
        TaggedFluidStack.STREAM_CODEC.encode(output, contents);
    }

    public void readSync(RegistryFriendlyByteBuf input) {
        int restoredCapacity = input.readVarInt();
        TaggedFluidStack restored = TaggedFluidStack.STREAM_CODEC.decode(input);
        if (restoredCapacity < 0)
            throw new IllegalArgumentException(
                    "Negative tagged-fluid capacity " + restoredCapacity);
        validate(restored, restoredCapacity);
        capacity = restoredCapacity;
        contents = restored;
    }

    public void save(ValueOutput output) {
        output.putInt("capacity", capacity);
        output.store("contents", TaggedFluidStack.CODEC, contents);
    }

    public void load(ValueInput input) {
        int restoredCapacity = input.getIntOr("capacity", capacity);
        TaggedFluidStack restored =
                input.read("contents", TaggedFluidStack.CODEC).orElse(TaggedFluidStack.EMPTY);
        if (restoredCapacity < 0)
            throw new IllegalArgumentException(
                    "Negative tagged-fluid capacity " + restoredCapacity);
        validate(restored, restoredCapacity);
        capacity = restoredCapacity;
        contents = restored;
    }

    public CompoundTag save() {
        return saveContents(contents.save());
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        return saveContents(contents.save(registries));
    }

    private CompoundTag saveContents(CompoundTag encoded) {
        CompoundTag saved = new CompoundTag();
        saved.putInt("capacity", capacity);
        saved.put("contents", encoded);
        return saved;
    }

    public void load(CompoundTag saved) {
        loadContents(saved, TaggedFluidStack.load(saved.getCompound("contents").orElseThrow()));
    }

    public void load(CompoundTag saved, HolderLookup.Provider registries) {
        loadContents(
                saved,
                TaggedFluidStack.load(saved.getCompound("contents").orElseThrow(), registries));
    }

    private void loadContents(CompoundTag saved, TaggedFluidStack restored) {
        int restoredCapacity = saved.getInt("capacity").orElseThrow();
        if (restoredCapacity < 0)
            throw new IllegalArgumentException(
                    "Negative tagged-fluid capacity " + restoredCapacity);
        validate(restored, restoredCapacity);
        capacity = restoredCapacity;
        contents = restored;
    }
}
