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

package com.leafia.blockentity.machine;

import com.hbm.api.fluidmk2.FluidFlushOutputs;
import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.api.fluidmk2.FlushFaces;
import com.hbm.api.fluidmk2.FlushLanes;
import com.hbm.api.tile.HeatHandler;
import com.hbm.blockentity.AudioLoop;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.ContractLink;
import com.hbm.capability.NtmContracts;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankAccess;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.Platform;
import com.hbm.saveddata.TomSaveData;
import com.hbm.sound.ModSounds;
import com.hbm.sound.SoundHandle;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.CursedBlocks;
import com.leafia.capability.NativeFluidPortEndpoint;
import com.leafia.capability.OwnedFluidHost;
import com.leafia.capability.OwnedFluidPort;
import com.leafia.client.sound.HPBoilerAudio;
import com.leafia.inventory.container.HPBoilerMenu;
import io.netty.buffer.ByteBuf;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class HPBoilerBlockEntity extends MachineBlockEntity
        implements FluidTankHandler,
                FluidTankAccess,
                OwnedFluidHost,
                NativeFluidPortEndpoint,
                MenuProvider,
                SyncUnitSchema,
                AudioLoop {
    public static final int MAX_HEAT = 128000000;
    private static final int[] SLOTS = IntStream.range(0, 5).toArray();
    public final FluidTankNTM input, output;
    private final FluidTankNTM[] receiving, sending;
    private final FluidFlushOutputs flush = new FluidFlushOutputs();
    private final FluidTankNTM[] tanks;
    private final OwnedFluidPort port;
    private int compression, inputAmount, outputAmount, heatRequired;
    public int heat;
    public boolean running;
    private int audioTime;
    private final ContractLink<HeatHandler> heatBelow =
            new ContractLink<>(NtmContracts.HEAT_SOURCE);

    public HPBoilerBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.HP_BOILER.get(), position, state, 5);
        var plan = HPBoilerPlan.resolve(NTMFluids.WATER, 4);
        setPlan(plan);
        input = new FluidTankNTM(NTMFluids.WATER, plan.inputCapacity());
        output = new FluidTankNTM(plan.output(), plan.outputCapacity());
        tanks = new FluidTankNTM[] {input, output};
        port = OwnedFluidPort.owned(this, tanks, new int[] {0}, new int[] {1}, this::fluidsChanged);
        receiving = new FluidTankNTM[] {input};
        sending = new FluidTankNTM[] {output};
        input.bindOwner(this);
        output.bindOwner(this);
    }

    private void setPlan(HPBoilerPlan plan) {
        compression = plan.compression();
        inputAmount = plan.inputAmount();
        outputAmount = plan.outputAmount();
        heatRequired = plan.heatRequired();
    }

    private void fluidsChanged() {
        markChanged();
        syncUnitsChanged(-1, 2L);
    }

    public int compression() {
        return compression;
    }

    public int heatRequired() {
        return heatRequired;
    }

    public int inputAmount() {
        return inputAmount;
    }

    public int outputAmount() {
        return outputAmount;
    }

    public boolean configure(Fluid selected, int compression, boolean identifier) {
        var next = HPBoilerPlan.resolve(selected, compression);
        if (next == null) return false;
        var kind = NTMFluidProperties.kindOf(selected);
        if (input.getFill() > 0
                && (input.getTankType() != kind || identifier && input.getFluid() != selected))
            return false;
        if (output.getFill() > 0 && output.getFluid() != next.output()) return false;
        if (input.getFill() > next.inputCapacity() || output.getFill() > next.outputCapacity())
            return false;
        boolean changed =
                next.compression() != this.compression
                        || next.inputAmount() != inputAmount
                        || next.outputAmount() != outputAmount
                        || next.heatRequired() != heatRequired
                        || next.output() != output.getTankType()
                        || input.getTankType() != kind
                        || identifier
                                && (!input.isStrict() || input.getDeclaredFluid() != selected);
        if (!changed) return true;
        if (identifier) input.setTankTypeByIdentifier(selected);
        else input.setTankType(kind);
        output.setTankType(next.output());
        input.changeTankSize(next.inputCapacity());
        output.changeTankSize(next.outputCapacity());
        setPlan(next);
        markChanged();
        syncUnitsChanged(-1, 3L);
        return true;
    }

    @Override
    public void tickServer() {
        int previous = heat;
        hbm$syncSet$HPBoilerBlockEntity$running(false);
        if (input.loadTank(0, 1, inventory) | output.unloadTank(2, 3, inventory)) markChanged();
        var stack = getItem(4);
        if (stack.getItem() instanceof FluidIdentifierItem)
            configure(
                    stack.getOrDefault(
                                    ModDataComponents.FLUID_IDENTIFIER.get(),
                                    FluidIdentifierData.EMPTY)
                            .primary(),
                    compression(),
                    true);
        if (level.getBrightness(LightLayer.SKY, worldPosition) > 7
                && TomSaveData.get((ServerLevel) level).fire > 1E-5F)
            hbm$syncSet$HPBoilerBlockEntity$heat(
                    (int) (heat + ((int) ((MAX_HEAT - heat) * .000005))));
        pullHeat();
        convert();
        if (heat != previous) markChanged();
        flush.provide((ServerLevel) level, this);
        networkPackNTTracking();
    }

    private void pullHeat() {
        var below = worldPosition.below();
        var source = heatBelow.get(level, below);
        if (source != null) {
            int difference = source.getHeatStored() - heat;
            if (difference == 0) return;
            if (difference > 0) {
                int amount = Math.min((int) Math.ceil(difference * .1), MAX_HEAT - heat);
                source.drainHeat(amount);
                hbm$syncSet$HPBoilerBlockEntity$heat((int) (heat + (amount)));
                return;
            }
        }
        hbm$syncSet$HPBoilerBlockEntity$heat(Math.max(heat - Math.max(heat / 1000, 1), 0));
    }

    public int convert() {
        int operations =
                Math.min(
                        input.getFill() / inputAmount,
                        Math.min(
                                (output.getMaxFill() - output.getFill()) / outputAmount,
                                heat / heatRequired));
        if (operations == 0) return 0;
        input.setFill(input.getFill() - operations * inputAmount);
        output.setFill(output.getFill() + operations * outputAmount);
        hbm$syncSet$HPBoilerBlockEntity$heat((int) (heat - (operations * heatRequired)));
        hbm$syncSet$HPBoilerBlockEntity$running(true);
        markChanged();
        if (level.getRandom().nextInt(400) == 0)
            level.playSound(
                    null,
                    worldPosition.getX() + .5,
                    worldPosition.getY() + 2.,
                    worldPosition.getZ() + .5,
                    ModSounds.BOILER_GROAN.get(),
                    SoundSource.BLOCKS,
                    .5F,
                    1);
        return operations;
    }

    @Override
    public void tickClient() {
        if (running) audioTime = 20;
        boolean active = audioTime > 0;
        if (active) audioTime--;
        audioLoop(active, 1);
    }

    @Override
    public SoundHandle createAudioLoop() {
        return new HPBoilerAudio(this);
    }

    @Override
    public OwnedFluidPort ownedFluidAccess(BlockPos position, @Nullable Direction side) {
        return port;
    }

    @Override
    public @Nullable OwnedFluidPort nativeFluidPort(
            BlockPos position, BlockState state, @Nullable Direction side) {
        if (!port.storageReadable()) return null;
        var core = MultiblockSurface.coreOfAny(level, position, state);
        if (!worldPosition.equals(core)) return null;
        var block = (MultiblockCoreBlock) getBlockState().getBlock();
        var facing = getBlockState().getValue(MultiblockCoreBlock.FACING);
        int dx = position.getX() - worldPosition.getX(),
                dy = position.getY() - worldPosition.getY(),
                dz = position.getZ() - worldPosition.getZ();
        if (side != null)
            return block.isPassiveOnlyOpenAt(
                            facing, dx, dy, dz, side, MultiblockCoreBlock.PASSIVE_FLUID_IN)
                    ? port
                    : null;
        for (var face : Direction.VALUES)
            if (block.isPassiveOnlyOpenAt(
                    facing, dx, dy, dz, face, MultiblockCoreBlock.PASSIVE_FLUID_IN)) return port;
        return null;
    }

    @Override
    public FluidTankNTM[] getReceivingTanks() {
        return receiving;
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return sending;
    }

    @Override
    public int tankCount() {
        return 2;
    }

    @Override
    public FluidTankNTM tank(int index) {
        return tanks[index];
    }

    @Override
    public void declareFlush(FlushLanes lanes) {
        lanes.add(port, output, FlushFaces.own());
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < 5 && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot >= 0 && slot < 5;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty() && !Platform.canFitInsideContainerItems(stack))
            throw new IllegalArgumentException("Nested container in High-Pressure Boiler");
        stack.limitSize(getMaxStackSize(stack));
        var previous = getItem(slot);
        if (previous == stack || !ItemStack.matches(previous, stack)) super.setItem(slot, stack);
    }

    @Override
    protected Component getDefaultName() {
        return CursedBlocks.HP_BOILER.get().getName();
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new HPBoilerMenu(id, inventory, this);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 3L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf buffer) {
        if (unit == 0) {
            buffer.writeInt(heat);
            buffer.writeBoolean(running);
            buffer.writeByte(compression());
            buffer.writeInt(heatRequired);
            buffer.writeInt(inputAmount);
            buffer.writeInt(outputAmount);
        } else if (unit == 1) {
            input.packetSerialize(buffer);
            output.packetSerialize(buffer);
        } else super.writeSyncUnit(unit, buffer);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf buffer) {
        if (unit == 0) {
            hbm$syncSet$HPBoilerBlockEntity$heat(buffer.readInt());
            hbm$syncSet$HPBoilerBlockEntity$running(buffer.readBoolean());
            compression = buffer.readUnsignedByte();
            heatRequired = buffer.readInt();
            inputAmount = buffer.readInt();
            outputAmount = buffer.readInt();
        } else if (unit == 1) {
            input.packetDeserialize(buffer);
            output.packetDeserialize(buffer);
        } else super.readSyncUnit(unit, buffer);
    }

    @Override
    protected void loadAdditional(ValueInput value) {
        super.loadAdditional(value);
        hbm$syncSet$HPBoilerBlockEntity$heat(value.getIntOr("heat", 0));
        value.child("input").ifPresent(input::deserialize);
        value.child("output").ifPresent(output::deserialize);
        var plan = HPBoilerPlan.resolve(input.getDeclaredFluid(), value.getIntOr("compression", 4));
        if (plan == null
                || input.getMaxFill() != plan.inputCapacity()
                || output.getMaxFill() != plan.outputCapacity()
                || output.getTankType() != plan.output())
            throw new IllegalArgumentException("Invalid saved High-Pressure Boiler conversion");
        setPlan(plan);
        for (int slot = 0; slot < 5; slot++)
            if (!getItem(slot).isEmpty() && !Platform.canFitInsideContainerItems(getItem(slot)))
                throw new IllegalArgumentException(
                        "Nested container in saved High-Pressure Boiler");

        heatBelow.load(value, "heatBelow");
    }

    @Override
    protected void saveAdditional(ValueOutput value) {
        super.saveAdditional(value);
        value.putInt("heat", heat);
        value.putInt("compression", compression());
        input.serialize(value.child("input"));
        output.serialize(value.child("output"));

        heatBelow.save(value, "heatBelow");
    }

    public void refreshHeatBelow() {
        heatBelow.refresh(level, worldPosition.below());
    }

    @java.lang.Override
    public void setRemoved() {
        super.setRemoved();
        heatBelow.release();

        com$hbm$blockentity$AudioLoop$setRemoved();
    }

    public final void hbm$syncSet$HPBoilerBlockEntity$heat(int next) {
        if (this.heat != next) {
            this.heat = next;
            if ((1L) == 0L) syncChanged(3);
            else syncUnitsChanged(3, 1L);
        }
    }

    public final void hbm$syncSet$HPBoilerBlockEntity$running(boolean next) {
        if (this.running != next) {
            this.running = next;
            if ((1L) == 0L) syncChanged(3);
            else syncUnitsChanged(3, 1L);
        }
    }

    static {
        com.hbm.packet.SyncBindings.field(HPBoilerBlockEntity.class, "input", 3, 2L);
        com.hbm.packet.SyncBindings.field(HPBoilerBlockEntity.class, "output", 3, 2L);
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

    private void com$hbm$blockentity$AudioLoop$setRemoved() {
        hbm$audioRemove();
    }
}
