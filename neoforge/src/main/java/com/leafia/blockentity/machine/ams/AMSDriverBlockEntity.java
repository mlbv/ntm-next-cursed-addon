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

package com.leafia.blockentity.machine.ams;

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.energymk2.ItemEnergyTransfer;
import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.blockentity.GraphResident;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.capability.ContractLink;
import com.hbm.explosion.BlastSmoke;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.Platform;
import com.hbm.sound.ModSounds;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.ams.AMSBlock;
import com.leafia.capability.OwnedFluidHost;
import com.leafia.capability.OwnedFluidPort;
import com.leafia.inventory.container.AMSDriverMenu;
import com.leafia.items.CursedItems;
import com.leafia.sound.CursedSounds;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class AMSDriverBlockEntity extends MachineBlockEntity
        implements EnergyHandler,
                FluidTankHandler,
                OwnedFluidHost,
                MenuProvider,
                SyncUnitSchema,
                GraphResident {
    private static final int[] SLOTS = {0, 1, 2, 3};
    public final boolean emitter;
    public long power;
    public int efficiency, heat, warning, mode;
    public boolean locked;
    public final FluidTankNTM tank;
    private final FluidTankNTM[] tanks;
    private final OwnedFluidPort fluids;
    private final ContractLink<AMSBaseBlockEntity> base = new ContractLink<>(AMSLinks::baseAt);
    private BlockPos basePosition;
    private Direction linkFacing;

    public AMSDriverBlockEntity(boolean emitter, BlockPos position, BlockState state) {
        super(
                emitter
                        ? CursedBlockEntities.AMS_EMITTER.get()
                        : CursedBlockEntities.AMS_LIMITER.get(),
                position,
                state,
                4);
        this.emitter = emitter;
        tank = new FluidTankNTM(NTMFluids.COOLANT, emitter ? 16000 : 8000);
        tanks = new FluidTankNTM[] {tank};
        fluids = OwnedFluidPort.owned(this, tanks, new int[] {0}, new int[0], this::fluidChanged);
        tank.bindOwner(this);
        linkFacing = state.getValue(AMSBlock.FACING);
        basePosition =
                emitter ? position.below(9) : position.relative(linkFacing.getClockWise(), 6);
    }

    private void stateChanged() {
        markChanged();
        syncUnitsChanged(-1, 1L);
    }

    private void fluidChanged() {
        markChanged();
        syncUnitsChanged(-1, 2L);
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public long getMaxPower() {
        return emitter ? 100_000_000L : 10_000_000L;
    }

    @Override
    public void setPower(long value) {
        value = Math.clamp(value, 0, getMaxPower());
        if (value != power) {
            power = value;
            stateChanged();
        }
    }

    @Override
    public int tankCount() {
        return tanks.length;
    }

    @Override
    public FluidTankNTM tank(int index) {
        return tanks[index];
    }

    @Override
    public FluidTankNTM[] getReceivingTanks() {
        return tanks;
    }

    @Override
    public long transferFluid(
            Fluid fluid, DataComponentPatch components, int pressure, long amount) {
        long refused = FluidTankHandler.super.transferFluid(fluid, components, pressure, amount);
        if (refused != amount) fluidChanged();
        return refused;
    }

    @Override
    public OwnedFluidPort ownedFluidAccess(BlockPos cell, @Nullable Direction side) {
        return fluids;
    }

    public Direction beamDirection() {
        return getBlockState().getValue(AMSBlock.FACING).getClockWise();
    }

    private void updateTarget() {
        var facing = getBlockState().getValue(AMSBlock.FACING);
        if (facing != linkFacing) {
            linkFacing = facing;
            basePosition =
                    emitter
                            ? worldPosition.below(9)
                            : worldPosition.relative(facing.getClockWise(), 6);
            base.refresh(level, basePosition);
        }
    }

    public BlockPos linkedBasePosition() {
        updateTarget();
        return basePosition;
    }

    public @Nullable AMSBaseBlockEntity linkedBase() {
        updateTarget();
        return base.get(level, basePosition);
    }

    void refreshLinks() {
        updateTarget();
        base.refresh(level, basePosition);
        var target = linkedBase();
        AMSBlock.visualState(
                (ServerLevel) level,
                worldPosition,
                locked,
                target != null && AMSLinks.balefirePair(target));
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        refreshLinks();
        AMSLinks.attach(server, worldPosition);
    }

    @Override
    public void onGraphDetach(ServerLevel server) {
        AMSLinks.detach(server, worldPosition);
    }

    public boolean validFocus() {
        var item = getItem(2).getItem();
        return emitter
                ? item == CursedItems.AMS_MUZZLE.get()
                : item == CursedItems.AMS_FOCUS_LIMITER.get()
                        || item == CursedItems.AMS_FOCUS_BOOSTER.get();
    }

    @Override
    public void tickServer() {
        var server = (ServerLevel) level;
        long previousPower = power;
        int previousHeat = heat,
                previousEfficiency = efficiency,
                previousWarning = warning,
                previousMode = mode;
        boolean previousLocked = locked;
        if (locked) {
            efficiency = 0;
            power = 0;
            warning = 3;
            mode = 0;
            AMSFailures.driverSmoke(server, this);
        } else {
            if (AMSFluidInput.service(tank, null, inventory, 0, 1, false, false)) fluidChanged();
            boolean focus = validFocus();
            efficiency = focus ? AMSPhysics.driverEfficiency(power, heat, getMaxPower()) : 0;
            warning = power > 0 ? 0 : 1;
            if (focus && power > 0) power -= AMSPhysics.driverConsumption(power);
            var type = tank.getTankType();
            boolean cryogel = type == NTMFluids.CRYOGEL,
                    coolant = type == NTMFluids.COOLANT,
                    water = type == NTMFluids.WATER;
            int required = (emitter ? 15 : 5) * (water ? 3 : 1);
            boolean enough = (cryogel || coolant || water) && tank.getFill() >= required;
            if (enough && heat > 0) {
                tank.setFill(tank.getFill() - required);
                fluidChanged();
            }
            heat =
                    AMSPhysics.driverHeat(
                            heat,
                            efficiency,
                            cryogel ? 1250 : coolant ? 625 : 2125,
                            cryogel ? 10 : coolant ? 5 : 2,
                            enough);
            mode =
                    !emitter && focus
                            ? (getItem(2).getItem() == CursedItems.AMS_FOCUS_LIMITER.get() ? 1 : 2)
                            : 0;
            if (!focus || !cryogel && !coolant && !water || tank.getFill() <= 5 || heat > 2250)
                warning = 2;
            if (heat > AMSPhysics.DRIVER_MAX_HEAT) {
                heat = AMSPhysics.DRIVER_MAX_HEAT;
                locked = true;
                efficiency = 0;
                mode = 0;
                warning = 3;
                destroyed(server);
            } else power += ItemEnergyTransfer.extract(this, 3, getMaxPower() - power, false);
        }
        if (previousLocked != locked) {
            var target = linkedBase();
            AMSBlock.visualState(
                    server, worldPosition, locked, target != null && AMSLinks.balefirePair(target));
        }
        if (previousPower != power
                || previousHeat != heat
                || previousEfficiency != efficiency
                || previousWarning != warning
                || previousMode != mode
                || previousLocked != locked) stateChanged();
        networkPackNTTracking();
    }

    private void destroyed(ServerLevel server) {
        double x = worldPosition.getX() + .5,
                y = worldPosition.getY(),
                z = worldPosition.getZ() + .5;
        if (emitter)
            for (double strength : new double[] {3, 2.5, 2, 1.5, 1})
                BlastSmoke.flameRing(server, x, y, z, 36, strength);
        else {
            BlastSmoke.shock(server, x, y, z, 24, 3);
            BlastSmoke.flameRing(server, x, y, z, 24, 3);
        }
        server.playSound(null, x, y, z, ModSounds.OLD_EXPLOSION.get(), SoundSource.BLOCKS, 10, 1);
        server.playSound(
                null,
                worldPosition.getX(),
                y,
                worldPosition.getZ(),
                CursedSounds.MACHINE_DESTROYED.get(),
                SoundSource.BLOCKS,
                10,
                1);
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < 4 && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return ChunkUtil.blockEntityIfLoaded(level, worldPosition) == this
                && player.position().distanceToSqr(Vec3.atCenterOf(worldPosition)) <= 128;
    }

    @Override
    protected boolean syncName() {
        return true;
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new AMSDriverMenu(id, inventory, this);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putLong("power", power);
        out.putInt("heat", heat);
        out.putBoolean("locked", locked);
        tank.serialize(out.child("coolant"));
        base.save(out, "linked");
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        power = in.getLongOr("power", 0);
        heat = in.getIntOr("heat", 0);
        locked = in.getBooleanOr("locked", false);
        in.child("coolant").ifPresent(tank::deserialize);
        base.load(in, "linked");
        if (power < 0 || power > getMaxPower() || heat < 0 || heat > AMSPhysics.DRIVER_MAX_HEAT)
            throw new IllegalArgumentException("Invalid saved AMS driver");
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 3L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        switch (unit) {
            case 0 -> {
                out.writeLong(power);
                out.writeInt(heat);
                out.writeInt(efficiency);
                out.writeInt(warning);
                out.writeInt(mode);
                out.writeBoolean(locked);
            }
            case 1 -> tank.packetSerialize(out);
            default -> super.writeSyncUnit(unit, out);
        }
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        switch (unit) {
            case 0 -> {
                power = in.readLong();
                heat = in.readInt();
                efficiency = in.readInt();
                warning = in.readInt();
                mode = in.readInt();
                locked = in.readBoolean();
            }
            case 1 -> tank.packetDeserialize(in);
            default -> super.readSyncUnit(unit, in);
        }
    }

    static {
        com.hbm.inventory.container.SyncedData.fields(
                AMSDriverBlockEntity.class,
                "efficiency",
                "heat",
                "locked",
                "mode",
                "power",
                "warning");
    }
}
