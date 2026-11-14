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

import com.hbm.blockentity.AudioLoop;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.platform.Caps;
import com.hbm.platform.Platform;
import com.hbm.sound.SoundHandle;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.machine.pwr.PWRColumnBlock;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlProvider;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.items.machine.LeafiaFuelItem;
import com.leafia.items.machine.LeafiaFuelState;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public final class PWRFuelBlockEntity extends PWRComponentBlockEntity
        implements PWRFuelHost, WorldlyContainer, ControlProvider, AudioLoop {
    private static final int[] SLOT = {0}, NO_SLOTS = new int[0];
    public static Function<PWRFuelBlockEntity, SoundHandle> CLIENT_AUDIO =
            entity -> {
                throw new IllegalStateException("PWR fuel client audio factory not installed");
            };
    private ItemStack fuel = ItemStack.EMPTY;
    private @Nullable BlockPos fuelTop;
    private PWRNeutronMap.@Nullable Result neutronMap;
    private int height = 1;
    private float channelScale, exchangerScale = 1;
    private boolean neutronDirty = true, endpointActive, failureInProgress, pendingFuelGeneration;
    private final PWRFuelTransfer itemTransfer = new PWRFuelTransfer(this);

    public PWRFuelBlockEntity(BlockEntityType<?> type, BlockPos position, BlockState state) {
        super(type, position, state);
        endpointActive = !state.getValue(PWRColumnBlock.STACKED);
    }

    public boolean active() {
        return !getBlockState().getValue(PWRColumnBlock.STACKED);
    }

    public int height() {
        return height;
    }

    @Override
    public ItemStack pwrFuel() {
        return fuel;
    }

    @Override
    public SoundHandle createAudioLoop() {
        return CLIENT_AUDIO.apply(this);
    }

    @Override
    public boolean controlEndpointActive() {
        return endpointActive;
    }

    private void refreshColumn() {
        var state = ChunkUtil.blockStateIfLoaded(level, worldPosition);
        if (state == null) return;
        setBlockState(state);
        BlockPos previousTop = fuelTop;
        boolean previousActive = endpointActive;
        fuelTop = ((PWRColumnBlock) state.getBlock()).top(level, worldPosition);
        if (level instanceof ServerLevel) {
            endpointActive = !state.getValue(PWRColumnBlock.STACKED);
            if (previousActive != endpointActive || !Objects.equals(previousTop, fuelTop))
                Caps.invalidateCaps(level, worldPosition);
            var system = ControlEventSystem.get(level);
            if (endpointActive) system.addControllable(this);
            else system.removeControllable(this);
        }
    }

    @Override
    public void geometryChanged() {
        super.geometryChanged();
        neutronDirty = true;
        refreshColumn();
        handoff();
    }

    @Override
    public void pwrGeometryChanged(BlockPos position, int roles) {
        if ((roles & PWRGeometryIndex.Role.NEUTRONS.bit()) != 0) neutronDirty = true;
        super.pwrGeometryChanged(position, roles);
    }

    @Override
    public void pwrResidencyChanged(ChunkPos chunk, int roles) {
        if ((roles & PWRGeometryIndex.Role.NEUTRONS.bit()) != 0) neutronDirty = true;
        super.pwrResidencyChanged(chunk, roles);
    }

    @Override
    public void loaded() {
        refreshColumn();
        super.loaded();
        handoff();
        if (active()) {
            int count = ((PWRColumnBlock) getBlockState().getBlock()).height(level, worldPosition);
            for (int cell = 1; cell < count; cell++)
                if (ChunkUtil.blockEntityIfLoaded(level, worldPosition.below(cell))
                        instanceof PWRFuelBlockEntity lower) {
                    lower.refreshColumn();
                    lower.handoff();
                }
        }
    }

    private @Nullable PWRFuelBlockEntity inventoryOwner() {
        if (active()) return this;
        if (fuelTop == null) return null;
        var entity = ChunkUtil.blockEntityIfLoaded(level, fuelTop);
        return entity instanceof PWRFuelBlockEntity upper && !upper.isRemoved() && upper.active()
                ? upper
                : null;
    }

    private void handoff() {
        if (!(level instanceof ServerLevel) || active() || fuel.isEmpty()) return;
        var upper = inventoryOwner();
        if (upper == null) return;
        ItemStack detached = detachLocal();
        if (upper.fuel.isEmpty()) upper.setLocal(detached);
        else
            Containers.dropItemStack(
                    level,
                    worldPosition.getX(),
                    worldPosition.getY(),
                    worldPosition.getZ(),
                    detached);
    }

    private void fuelChanged() {
        markChanged();
        syncUnitsChanged(-1, 2L);
    }

    void thermalChanged() {
        fuelChanged();
    }

    private void setLocal(ItemStack value) {
        fuel = value;
        fuel.limitSize(getMaxStackSize(value));
        fuelChanged();
    }

    private ItemStack detachLocal() {
        if (fuel.isEmpty()) return ItemStack.EMPTY;
        ItemStack detached = fuel;
        fuel = ItemStack.EMPTY;
        fuelChanged();
        return detached;
    }

    ItemStack localFuel() {
        return fuel;
    }

    public @Nullable PWRFuelBlockEntity itemOwner() {
        return inventoryOwner();
    }

    private @Nullable PWRFuelBlockEntity localInventory() {
        return active()
                        && !isRemoved()
                        && ChunkUtil.blockEntityIfLoaded(level, worldPosition) == this
                ? this
                : null;
    }

    public PWRFuelTransfer itemTransfer() {
        return itemTransfer;
    }

    boolean itemTransferLive() {
        return active()
                && level instanceof ServerLevel server
                && loaded(server, worldPosition) == this;
    }

    boolean transferCanExtract() {
        return !blowoutInProgress();
    }

    boolean pendingFuelGeneration() {
        return pendingFuelGeneration;
    }

    void pendingFuelGeneration(boolean value) {
        pendingFuelGeneration = value;
    }

    void transactionFuel(ItemStack value) {
        fuel = value;
    }

    void commitFuelGeneration() {
        boolean inserted = pendingFuelGeneration;
        pendingFuelGeneration = false;
        if (inserted
                && itemTransferLive()
                && fuel.getItem() instanceof LeafiaFuelItem
                && !blowoutInProgress()) rearmAfterInsertion();
    }

    boolean failureInProgress() {
        return failureInProgress;
    }

    private @Nullable PWRComponentBlockEntity knownStorageOwner() {
        if (ownerPosition == null || ownerPosition.equals(worldPosition)) return this;
        if (level instanceof ServerLevel server) return loaded(server, ownerPosition);
        return ChunkUtil.blockEntityIfLoaded(level, ownerPosition)
                        instanceof PWRComponentBlockEntity owner
                ? owner
                : null;
    }

    private boolean blowoutInProgress() {
        if (failureInProgress) return true;
        var owner = knownStorageOwner();
        return owner != null && owner.payloads().stream().anyMatch(PWRStorage::failureInProgress);
    }

    private void rearmAfterInsertion() {
        var owner = knownStorageOwner();
        if (owner != null) for (var payload : owner.payloads()) payload.newFuelGeneration();
    }

    void beginFailureConsumption() {
        if (failureInProgress) throw new IllegalStateException("Reentrant PWR fuel consumption");
        failureInProgress = true;
    }

    void finishFailureConsumption() {
        failureInProgress = false;
    }

    ItemStack detachForFailure() {
        if (!failureInProgress)
            throw new IllegalStateException("PWR fuel detached outside accepted failure");
        return detachLocal();
    }

    @Override
    protected void diagnosed(PWRTopology.Result result) {
        if (!active()) return;
        int next = ((PWRColumnBlock) getBlockState().getBlock()).height(level, worldPosition);
        if (next == 0) return;
        if (height != next) {
            height = next;
            syncUnitsChanged(-1, 2L);
        }
        neutronDirty = true;
        var channels = new ArrayList<BlockPos>(result.channels().size());
        for (long position : result.channels()) channels.add(BlockPos.of(position));
        var exchangers = new ArrayList<BlockPos>(result.exchangers().size());
        for (long position : result.exchangers()) exchangers.add(BlockPos.of(position));
        channelScale = PWRDiagnosisMath.channelScale(worldPosition, height, channels);
        exchangerScale = PWRDiagnosisMath.exchangerScale(worldPosition, height, exchangers);
    }

    @Override
    public void tickServer() {
        if (PWRFuelTransfer.transactionOpen()) return;
        tickOwner();
        if (!active() || blowoutInProgress()) return;
        if (!(fuel.getItem() instanceof LeafiaFuelItem rod)) {
            networkPackNTTracking();
            return;
        }
        PWRStorage gathered = gathered();
        PWRCoolant coolant = gathered == null ? null : gathered.coolant;
        if (gathered != null && gathered.failureSpent()) {
            networkPackNTTracking();
            return;
        }
        var view = new PWRNeutronView((ServerLevel) level, rod, coolant);
        if (neutronDirty || neutronMap == null) {
            neutronMap = PWRNeutronMap.build(view, worldPosition);
            neutronDirty = false;
            ((PWRLevelAccess) level)
                    .leafia$pwrGeometry()
                    .replace(this, PWRGeometryIndex.Role.NEUTRONS, neutronMap.readPositions());
        }
        double incoming = neutronMap.incoming(view),
                cooling = 0,
                coolantTemperature = 400,
                required = 0;
        if (coolant != null) {
            cooling =
                    Math.pow(
                            coolant.tanks[0].getFill()
                                    / (double) Math.max(coolant.tanks[0].getMaxFill(), 1),
                            .4);
            coolantTemperature =
                    NTMFluidProperties.get(coolant.tanks[1].getTankType()).temperature();
            required = 1 / coolant.multiplier() / (12 / coolant.multiplier());
        }
        LeafiaFuelState before = LeafiaFuelItem.data(fuel);
        var next =
                rod.heat(
                        fuel,
                        incoming,
                        channelScale * cooling,
                        coolantTemperature,
                        400 * exchangerScale,
                        required,
                        Math.pow(height, .25));
        double radiation = Math.pow(incoming, .65) / 2;
        RadiationSystemNT.incrementRad(
                (ServerLevel) level, worldPosition, (float) radiation / 8, (float) radiation);
        ItemStack decay = rod.decayProduct(fuel);
        if (!decay.isEmpty()) setLocal(decay);
        else if (!next.equals(before)) fuelChanged();
        if (next.nuclear()) {
            if (gathered != null) PWRFailures.explode(this, rod, 1);
            else {
                detachLocal();
                LeafiaFuelNukes.detonate((ServerLevel) level, worldPosition, rod.definition);
            }
            return;
        }
        if (next.spillage() > 100) {
            PWRFailures.spill(this, rod, gathered);
            if (isRemoved()) return;
        }
        if (next.cooled() > 0 && coolant != null && coolant.spend(next.cooled()))
            PWRFailures.explode(this, null, 0);
        networkPackNTTracking();
    }

    public void tickClient() {
        if (fuelTop == null)
            fuelTop = ((PWRColumnBlock) getBlockState().getBlock()).top(level, worldPosition);
        audioLoop(
                active()
                        && fuel.getItem() instanceof LeafiaFuelItem
                        && LeafiaFuelItem.data(fuel).incoming() > 0,
                .0175F,
                1F);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return getItem(0).isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        if (slot != 0) throw new IndexOutOfBoundsException(slot);
        var owner = localInventory();
        return owner == null ? ItemStack.EMPTY : owner.fuel;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot != 0) throw new IndexOutOfBoundsException(slot);
        var owner = localInventory();
        if (owner == null) return ItemStack.EMPTY;
        var result = owner.fuel.split(amount);
        if (!result.isEmpty()) owner.fuelChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot != 0) throw new IndexOutOfBoundsException(slot);
        var owner = localInventory();
        return owner == null ? ItemStack.EMPTY : owner.detachLocal();
    }

    @Override
    public void setItem(int slot, ItemStack value) {
        if (slot != 0) throw new IndexOutOfBoundsException(slot);
        if (!value.isEmpty() && !Platform.canFitInsideContainerItems(value))
            throw new IllegalArgumentException("Nested container in PWR fuel");
        var owner = localInventory();
        if (owner == null) throw new IllegalStateException("PWR fuel owner unreadable");
        if (!value.isEmpty() && owner.blowoutInProgress())
            throw new IllegalStateException("PWR fuel insertion during blowout");
        if (owner.itemTransfer.deferContainerSetter(value)) return;
        boolean inserted = owner.fuel.isEmpty() && value.getItem() instanceof LeafiaFuelItem;
        owner.setLocal(value);
        if (inserted) owner.rearmAfterInsertion();
    }

    @Override
    public void setItem(int slot, ItemStack value, boolean insideTransaction) {
        if (!insideTransaction) {
            setItem(slot, value);
            return;
        }
        if (slot != 0) throw new IndexOutOfBoundsException(slot);
        var owner = localInventory();
        if (owner == null) throw new IllegalStateException("PWR fuel owner unreadable");
        if (!value.isEmpty() && !Platform.canFitInsideContainerItems(value))
            throw new IllegalArgumentException("Nested container in PWR fuel");
        if (!value.isEmpty() && owner.blowoutInProgress())
            throw new IllegalStateException("PWR fuel insertion during blowout");
        owner.transactionFuel(value);
    }

    @Override
    public void onTransfer(int slot, int delta, TransactionContext transaction) {
        if (slot != 0) throw new IndexOutOfBoundsException(slot);
        var owner = localInventory();
        if (owner != null) owner.itemTransfer.containerTransfer(delta, transaction);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        var owner = localInventory();
        return slot == 0
                && owner != null
                && !owner.blowoutInProgress()
                && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        fuelChanged();
    }

    @Override
    public void clearContent() {
        var owner = localInventory();
        if (owner != null) owner.detachLocal();
    }

    @Override
    public boolean stillValid(Player player) {
        return localInventory() != null && player.isWithinBlockInteractionRange(worldPosition, 4);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return localInventory() == null ? NO_SLOTS : SLOT;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == 0 && localInventory() != null;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        var items = NonNullList.withSize(1, ItemStack.EMPTY);
        items.set(0, fuel);
        ContainerHelper.saveAllItems(output.child("pwr_fuel"), items);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        var items = NonNullList.withSize(1, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input.childOrEmpty("pwr_fuel"), items);
        fuel = items.getFirst();
        failureInProgress = false;
        pendingFuelGeneration = false;
        neutronDirty = true;
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 2L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit != 1) {
            super.writeSyncUnit(unit, output);
            return;
        }
        output.writeInt(height);
        var saved =
                TagValueOutput.createWithContext(
                        ProblemReporter.DISCARDING, level.registryAccess());
        var items = NonNullList.withSize(1, ItemStack.EMPTY);
        items.set(0, fuel);
        ContainerHelper.saveAllItems(saved, items);
        ByteBufCodecs.COMPOUND_TAG.encode(output, saved.buildResult());
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit != 1) {
            super.readSyncUnit(unit, input);
            return;
        }
        height = input.readInt();
        var items = NonNullList.withSize(1, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(
                TagValueInput.create(
                        ProblemReporter.DISCARDING,
                        level.registryAccess(),
                        ByteBufCodecs.COMPOUND_TAG.decode(input)),
                items);
        fuel = items.getFirst();
    }

    @Override
    public void preRemoveSideEffects(BlockPos position, BlockState state) {
        ItemStack detached = detachLocal();
        if (!detached.isEmpty())
            Containers.dropItemStack(
                    level, position.getX(), position.getY(), position.getZ(), detached);
        super.preRemoveSideEffects(position, state);
    }

    @Override
    public BlockPos getControlPos() {
        return worldPosition;
    }

    @Override
    public Level getControlWorld() {
        return level;
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        float temperature = 20, melting = 0, depletion = 100;
        if (fuel.getItem() instanceof LeafiaFuelItem rod) {
            var state = LeafiaFuelItem.data(fuel);
            temperature = (float) state.heat();
            melting = (float) rod.stats().meltingPoint();
            if (rod.life() > 0) depletion = (float) (state.depletion() * 100 / rod.life());
        }
        return Map.of(
                "temperature",
                new DataValueFloat(temperature),
                "meltingPoint",
                new DataValueFloat(melting),
                "depletion",
                new DataValueFloat(depletion));
    }

    private SoundHandle hbm$audio;

    public void audioLoop(boolean running, float volume) {
        hbm$audio = AudioLoop.loop(this, hbm$audio, running, volume, 0F, false);
    }

    public void audioLoop(boolean running, float volume, float pitch) {
        hbm$audio = AudioLoop.loop(this, hbm$audio, running, volume, pitch, true);
    }

    private void hbm$audioRemove() {
        audioLoop(false, 0F);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        hbm$audioRemove();
    }
}
