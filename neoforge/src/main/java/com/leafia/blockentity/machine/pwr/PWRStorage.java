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

import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.hbm.platform.Platform;
import com.hbm.util.ChunkUtil;
import com.leafia.sound.CursedSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class PWRStorage implements Container {
    private final BlockEntity owner;
    public final PWRCoolant coolant;
    private final NonNullList<ItemStack> resources = NonNullList.withSize(3, ItemStack.EMPTY);
    private final Map<String, Double> demand = new TreeMap<>();
    private double master = .25;
    private boolean live;
    private long failureId;
    private boolean failureSpent;

    public PWRStorage(BlockEntity owner) {
        this(owner, new PWRCoolant(owner), true);
    }

    private PWRStorage(BlockEntity owner, PWRCoolant coolant, boolean live) {
        this.owner = owner;
        this.coolant = coolant;
        this.live = live;
    }

    static PWRStorage freshFor(BlockEntity owner) {
        return new PWRStorage(owner, new PWRCoolant(owner, false), false);
    }

    public void activate() {
        if (live) return;
        live = true;
        coolant.activate();
    }

    void formed(boolean value) {
        coolant.formed(value);
    }

    void retire() {
        coolant.retire();
        live = false;
    }

    private void changed() {
        if (live) ((PWRComponentBlockEntity) owner).payloadChanged();
    }

    public boolean pristine() {
        settleFailure();
        return failureId == 0
                && !failureSpent
                && isEmpty()
                && master == .25
                && demand.isEmpty()
                && coolant.pristine();
    }

    public boolean failureInProgress() {
        settleFailure();
        return failureId != 0;
    }

    public boolean failureSpent() {
        settleFailure();
        return failureSpent;
    }

    long failureId() {
        settleFailure();
        return failureId;
    }

    private void settleFailure() {
        if (failureId != 0 && !PWRFailureCalls.running(failureId)) {
            failureId = 0;
            failureSpent = true;
        }
    }

    boolean beginFailure(long id) {
        settleFailure();
        if (id <= 0) throw new IllegalArgumentException("Invalid PWR failure generation " + id);
        if (failureId != 0 || failureSpent) return false;
        failureId = id;
        changed();
        return true;
    }

    void completeFailure(long id) {
        if (failureId != id) throw new IllegalStateException("Mismatched PWR failure generation");
        failureId = 0;
        failureSpent = true;
    }

    void newFuelGeneration() {
        settleFailure();
        if (failureId == 0 && failureSpent) {
            failureSpent = false;
            changed();
        }
    }

    void tick(PWRComponentBlockEntity carrier, PWRTopology.Result topology) {
        if (coolant.tanks[3].loadTank(1, 2, resources)) changed();
        var level = (ServerLevel) owner.getLevel();
        for (long position : topology.fuels()) {
            if (PWRComponentBlockEntity.loaded(level, BlockPos.of(position))
                    instanceof PWRFuelBlockEntity fuel) coolant.quench(fuel.getItem(0), fuel);
        }
        if (!topology.corium().isEmpty()
                && coolant.spend(Math.pow(topology.corium().size() * 2727, .414))) {
            if (PWRFailures.explode(carrier, null, 0)) return;
        }
        double stress = coolant.relieve();
        if (stress >= 0) {
            var positions = new ArrayList<BlockPos>(topology.members().size());
            for (long position : topology.members()) positions.add(BlockPos.of(position));
            positions.sort(Comparator.naturalOrder());
            var random = level.getRandom();
            var at = positions.get(random.nextInt(positions.size()));
            var sound = CursedSounds.STRESS.get(random.nextInt(7)).get();
            float volume = (float) (.25 + (14 - .25) * Math.clamp(Math.pow(stress, 4), 0, 1));
            level.playSound(null, at, sound, SoundSource.BLOCKS, volume, 1);
        }
        coolant.boil();
    }

    public double master() {
        return master;
    }

    public Map<String, Double> demands() {
        return Map.copyOf(demand);
    }

    public double target(String name) {
        return demand.getOrDefault(name, 0D) * master;
    }

    public void master(double value) {
        if (!Double.isFinite(value) || value < 0 || value > 1)
            throw new IllegalArgumentException("Invalid PWR master demand " + value);
        if (value == master) return;
        master = value;
        changed();
    }

    public void demand(String name, double value) {
        if (!Double.isFinite(value) || value < 0 || value > 1)
            throw new IllegalArgumentException("Invalid PWR rod demand " + value);
        Double old = demand.put(name, value);
        if (old == null || old != value) changed();
    }

    public boolean forgetDemand(String name) {
        if (failureInProgress()) return false;
        if (demand.remove(name) == null) return false;
        changed();
        return true;
    }

    public boolean drainToResource(int tank) {
        if (PWRFuelTransfer.transactionOpen()
                || failureInProgress()
                || !live
                || owner.isRemoved()
                || !(owner instanceof PWRComponentBlockEntity part)
                || !part.ownsStorage(this)
                || ChunkUtil.blockEntityIfLoaded(owner.getLevel(), owner.getBlockPos()) != owner)
            return false;
        var input = resources.get(1).copy();
        var output = resources.get(2).copy();
        boolean drained =
                coolant.tanks[Objects.checkIndex(tank, coolant.tanks.length)].unloadTank(
                        1, 2, resources);
        if (drained
                || !ItemStack.matches(input, resources.get(1))
                || !ItemStack.matches(output, resources.get(2))) changed();
        return drained;
    }

    public PWRStorage copyTo(BlockEntity target) {
        settleFailure();
        PWRStorage copy = new PWRStorage(target, coolant.copyTo(target), false);
        copy.master = master;
        copy.demand.putAll(demand);
        copy.failureId = failureId;
        copy.failureSpent = failureSpent;
        for (int slot = 0; slot < 3; slot++) copy.resources.set(slot, resources.get(slot).copy());
        return copy;
    }

    public boolean mergeFrom(PWRStorage other) {
        settleFailure();
        other.settleFailure();
        if (other == this) throw new IllegalArgumentException("Cannot merge PWR owner with itself");
        if (master != other.master
                || failureId != 0 && other.failureId != 0 && failureId != other.failureId)
            return false;
        for (var entry : other.demand.entrySet())
            if (demand.containsKey(entry.getKey())
                    && demand.get(entry.getKey()).doubleValue() != entry.getValue()) return false;
        for (int slot = 0; slot < 3; slot++) {
            var from = other.resources.get(slot);
            var to = resources.get(slot);
            if (from.isEmpty() || to.isEmpty()) continue;
            if (!ItemStack.isSameItemSameComponents(from, to)
                    || (long) from.getCount() + to.getCount() > getMaxStackSize(to)) return false;
        }
        if (!coolant.mergeFrom(other.coolant)) return false;
        for (int slot = 0; slot < 3; slot++) {
            var from = other.resources.get(slot);
            var to = resources.get(slot);
            if (from.isEmpty()) continue;
            if (to.isEmpty()) resources.set(slot, from.copy());
            else to.grow(from.getCount());
        }
        demand.putAll(other.demand);
        if (failureId == 0) failureId = other.failureId;
        failureSpent |= other.failureSpent;
        changed();
        return true;
    }

    public void save(ValueOutput output) {
        coolant.save(output.child("coolant"));
        ContainerHelper.saveAllItems(output.child("resources"), resources);
        output.putBoolean("failure_spent", failureId != 0 || failureSpent);
        output.putDouble("master", master);
        var list = output.childrenList("rod_demand");
        for (var entry : demand.entrySet()) {
            var child = list.addChild();
            child.putString("name", entry.getKey());
            child.putDouble("level", entry.getValue());
        }
    }

    public void load(ValueInput input) {
        coolant.load(input.childOrEmpty("coolant"));
        resources.clear();
        ContainerHelper.loadAllItems(input.childOrEmpty("resources"), resources);
        failureId = 0;
        failureSpent = input.getBooleanOr("failure_spent", false);
        master = input.getDoubleOr("master", .25);
        demand.clear();
        for (var child : input.childrenListOrEmpty("rod_demand"))
            demand.put(child.getStringOr("name", ""), child.getDoubleOr("level", 0));
    }

    @Override
    public int getContainerSize() {
        return 3;
    }

    @Override
    public boolean isEmpty() {
        for (var item : resources) if (!item.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return resources.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        var result = ContainerHelper.removeItem(resources, slot, count);
        if (!result.isEmpty()) setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(resources, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty() && !Platform.canFitInsideContainerItems(stack))
            throw new IllegalArgumentException("Nested container in PWR resources");
        resources.set(slot, stack);
        stack.limitSize(getMaxStackSize(stack));
        if (slot == 0 && stack.getItem() instanceof FluidIdentifierItem) {
            var selected =
                    stack.getOrDefault(
                                    ModDataComponents.FLUID_IDENTIFIER.get(),
                                    FluidIdentifierData.EMPTY)
                            .primary();
            if (selected != Fluids.EMPTY) coolant.selectCoolant(selected);
        }
        setChanged();
    }

    @Override
    public void setChanged() {
        changed();
    }

    @Override
    public boolean stillValid(Player player) {
        return !(owner instanceof PWRComponentBlockEntity part && !part.ownsStorage(this))
                && !owner.isRemoved()
                && ChunkUtil.blockEntityIfLoaded(owner.getLevel(), owner.getBlockPos()) == owner
                && player.isWithinBlockInteractionRange(owner.getBlockPos(), 4);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public void clearContent() {
        if (isEmpty()) return;
        resources.clear();
        setChanged();
    }
}
