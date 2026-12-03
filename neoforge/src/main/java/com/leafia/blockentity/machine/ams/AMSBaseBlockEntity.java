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

import com.hbm.api.energymk2.EnergyCaps;
import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.energymk2.PowerNetwork;
import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.blockentity.GraphResident;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.capability.ContractLink;
import com.hbm.handler.ArmorUtil;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.ModItems;
import com.hbm.items.SatelliteFrequencyProvider;
import com.hbm.items.machine.CatalystItem;
import com.hbm.items.special.AMSCoreItem;
import com.hbm.lib.ModDamageTypes;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.BlockLookupCache;
import com.hbm.platform.Caps;
import com.hbm.platform.Platform;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.saveddata.satellites.SatelliteResonator;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.capability.OwnedFluidHost;
import com.leafia.capability.OwnedFluidPort;
import com.leafia.inventory.container.AMSBaseMenu;
import com.leafia.items.machine.DfcCatalyst;
import com.leafia.items.machine.DfcCoreItem;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class AMSBaseBlockEntity extends MachineBlockEntity
        implements EnergyHandler,
                FluidTankHandler,
                OwnedFluidHost,
                MenuProvider,
                SyncUnitSchema,
                GraphResident {
    private static final int[] SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
    public long power;
    public int heat, field, efficiency, warning, mode;
    public int color = -1;
    public boolean locked, resonators;
    public final FluidTankNTM[] tanks = {
        new FluidTankNTM(NTMFluids.COOLANT, 8000),
        new FluidTankNTM(NTMFluids.CRYOGEL, 8000),
        new FluidTankNTM(NTMFluids.DEUTERIUM, 8000),
        new FluidTankNTM(NTMFluids.TRITIUM, 8000)
    };
    private final OwnedFluidPort fluids =
            OwnedFluidPort.owned(
                    this, tanks, new int[] {0, 1, 2, 3}, new int[0], this::fluidChanged);
    private final ContractLink<AMSDriverBlockEntity>
            east = new ContractLink<>(AMSBaseBlockEntity::driverAt),
            west = new ContractLink<>(AMSBaseBlockEntity::driverAt),
            south = new ContractLink<>(AMSBaseBlockEntity::driverAt),
            north = new ContractLink<>(AMSBaseBlockEntity::driverAt),
            emitter = new ContractLink<>(AMSBaseBlockEntity::driverAt);
    private final BlockPos eastPosition,
            westPosition,
            southPosition,
            northPosition,
            emitterPosition;
    private final BlockLookupCache<EnergyHandler>[] outputs = new BlockLookupCache[5];
    private final ArrayList<EnergyHandler> flush = new ArrayList<>(5);
    private boolean retired;

    public AMSBaseBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.AMS_BASE.get(), position, state, 16);
        eastPosition = position.offset(6, 0, 0);
        westPosition = position.offset(-6, 0, 0);
        southPosition = position.offset(0, 0, 6);
        northPosition = position.offset(0, 0, -6);
        emitterPosition = position.above(9);
        for (var tank : tanks) tank.bindOwner(this);
    }

    private static @Nullable AMSDriverBlockEntity driverAt(Level level, BlockPos position) {
        return ChunkUtil.blockEntityIfLoaded(level, position) instanceof AMSDriverBlockEntity driver
                ? driver
                : null;
    }

    void refreshLinks() {
        east.refresh(level, eastPosition);
        west.refresh(level, westPosition);
        south.refresh(level, southPosition);
        north.refresh(level, northPosition);
        emitter.refresh(level, emitterPosition);
        AMSLinks.fuelChanged(this);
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

    private void stateChanged() {
        markChanged();
        syncUnitsChanged(-1, 1L);
    }

    private void fluidChanged() {
        markChanged();
        syncUnitsChanged(-1, 2L);
        if (level instanceof ServerLevel && !retired) AMSLinks.fuelChanged(this);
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

    @Override
    public long getPower() {
        return retired ? 0 : power;
    }

    @Override
    public long getMaxPower() {
        return AMSPhysics.BASE_MAX_POWER;
    }

    @Override
    public long getReceiveRate() {
        return 0;
    }

    @Override
    public void setPower(long value) {
        value = Math.clamp(value, 0, getMaxPower());
        if (power != value) {
            power = value;
            stateChanged();
        }
    }

    private static int stabilizer(@Nullable AMSDriverBlockEntity driver, Direction towardCore) {
        return driver != null
                        && !driver.emitter
                        && !driver.locked
                        && driver.beamDirection() == towardCore
                ? driver.efficiency
                : 0;
    }

    private static boolean booster(@Nullable AMSDriverBlockEntity driver, Direction towardCore) {
        return driver != null
                && !driver.emitter
                && !driver.locked
                && driver.beamDirection() == towardCore
                && driver.mode == 2;
    }

    private boolean setup() {
        for (int slot = 8; slot < 12; slot++)
            if (!(getItem(slot).getItem() instanceof CatalystItem)) return false;
        return getItem(12).getItem() instanceof AMSCoreItem;
    }

    private boolean hasResonators(ServerLevel server) {
        for (int slot = 13; slot < 16; slot++)
            if (getItem(slot).getItem() != ModItems.SAT_CHIP.get()) return false;
        int first = SatelliteFrequencyProvider.frequency(getItem(13)),
                second = SatelliteFrequencyProvider.frequency(getItem(14)),
                third = SatelliteFrequencyProvider.frequency(getItem(15));
        if (first == second || first == third || second == third) return false;
        var satellites = SatelliteSavedData.at(server, worldPosition.getX(), worldPosition.getZ());
        return satellites.getSatFromFreq(first) instanceof SatelliteResonator
                && satellites.getSatFromFreq(second) instanceof SatelliteResonator
                && satellites.getSatFromFreq(third) instanceof SatelliteResonator;
    }

    @Override
    public void tickServer() {
        if (retired) return;
        var server = (ServerLevel) level;
        long oldPower = power;
        int oldHeat = heat,
                oldField = field,
                oldEfficiency = efficiency,
                oldWarning = warning,
                oldMode = mode,
                oldColor = color;
        boolean oldResonators = resonators;
        if (locked) {
            field = 0;
            efficiency = 0;
            power = 0;
            warning = 3;
            color = -1;
            mode = 0;
        } else {
            providePower(server);
            for (int index = 0; index < 4; index++)
                if (AMSFluidInput.service(
                        tanks[index],
                        tanks[index ^ 1],
                        inventory,
                        index * 2,
                        index * 2 + 1,
                        index >= 2,
                        true)) fluidChanged();
            var a = east.get(server, eastPosition);
            var b = west.get(server, westPosition);
            var c = south.get(server, southPosition);
            var d = north.get(server, northPosition);
            var driver = emitter.get(server, emitterPosition);
            field =
                    AMSPhysics.field(
                            stabilizer(a, Direction.WEST),
                            stabilizer(b, Direction.EAST),
                            stabilizer(c, Direction.NORTH),
                            stabilizer(d, Direction.SOUTH));
            int boosters =
                    (booster(a, Direction.WEST) ? 1 : 0)
                            + (booster(b, Direction.EAST) ? 1 : 0)
                            + (booster(c, Direction.NORTH) ? 1 : 0)
                            + (booster(d, Direction.SOUTH) ? 1 : 0);
            mode = boosters > 0 ? 2 : field > 0 ? 1 : 0;
            efficiency = driver != null && driver.emitter && !driver.locked ? driver.efficiency : 0;
            resonators = hasResonators(server);
            boolean complete = setup();
            color = -1;
            warning = !resonators ? 3 : !complete ? 2 : efficiency <= 0 ? 1 : 0;
            if (complete && resonators && efficiency > 0) {
                color =
                        AMSPhysics.averageColor(
                                AMSPhysics.averageColor(
                                        CatalystItem.getColor(getItem(8)),
                                        CatalystItem.getColor(getItem(9))),
                                AMSPhysics.averageColor(
                                        CatalystItem.getColor(getItem(10)),
                                        CatalystItem.getColor(getItem(11))));
                float powerModifier = 1, heatModifier = 1, fuelModifier = 1;
                for (int slot = 8; slot < 12; slot++) {
                    var catalyst = (DfcCatalyst) getItem(slot).getItem();
                    powerModifier *= catalyst.dfc$powerModifier();
                    heatModifier *= catalyst.dfc$heatModifier();
                    fuelModifier *= catalyst.dfc$fuelModifier();
                }
                var core = (DfcCoreItem) getItem(12).getItem();
                long basePower = core.dfc$power() * 2_000_000L;
                int baseHeat = (int) (Math.sqrt(core.dfc$heatModifier()) * 220),
                        baseFuel = (int) (core.dfc$fuelModifier() * (100 / 15F));
                basePower *= efficiency;
                basePower *= Math.pow(1.25F, boosters);
                baseHeat *= Math.pow(1.25F, boosters);
                baseHeat *= 100 - field;
                int consumed = (int) (baseFuel * fuelModifier),
                        first = AMSFluidInput.fuelPower(tanks[2].getTankType()),
                        second = AMSFluidInput.fuelPower(tanks[3].getTankType());
                if (consumed < 0)
                    throw new IllegalArgumentException("Invalid AMS fuel consumption");
                if (first > 0
                        && second > 0
                        && tanks[2].getFill() >= Math.max(1, consumed)
                        && tanks[3].getFill() >= Math.max(1, consumed)) {
                    if (field <= 0) {
                        tanks[2].setFill(tanks[2].getFill() - consumed);
                        tanks[3].setFill(tanks[3].getFill() - consumed);
                        fluidChanged();
                        fail(server);
                        return;
                    }
                    long generated =
                            AMSPhysics.generation(basePower, powerModifier, heat, first, second);
                    long nextHeat =
                            (long) heat + AMSPhysics.reactionHeat(baseHeat, heatModifier, field);
                    tanks[2].setFill(tanks[2].getFill() - consumed);
                    tanks[3].setFill(tanks[3].getFill() - consumed);
                    fluidChanged();
                    power = AMSPhysics.addPower(power, generated);
                    heat = (int) Math.min(Integer.MAX_VALUE, nextHeat);
                    radiation(server);
                    if (heat > AMSPhysics.BASE_MAX_HEAT) {
                        fail(server);
                        return;
                    }
                }
            }
            if (heat > 0 && tanks[0].getFill() >= 10 && tanks[1].getFill() >= 10) {
                heat = Math.max(0, heat - cooling(tanks[0]) * cooling(tanks[1]));
                for (int index = 0; index < 2; index++)
                    tanks[index].setFill(tanks[index].getFill() - 10);
                fluidChanged();
            }
        }
        if (oldPower != power
                || oldHeat != heat
                || oldField != field
                || oldEfficiency != efficiency
                || oldWarning != warning
                || oldMode != mode
                || oldColor != color
                || oldResonators != resonators) stateChanged();
        networkPackNTTracking();
    }

    private int cooling(FluidTankNTM tank) {
        var type = tank.getTankType();
        if (type == NTMFluids.WATER) return 5;
        if (type == NTMFluids.OIL) return 15;
        if (type == NTMFluids.COOLANT) return heat / 250;
        if (type == NTMFluids.CRYOGEL) return heat > 0 ? 25 : 5;
        return 0;
    }

    private void fail(ServerLevel server) {
        if (retired) return;
        retired = true;
        efficiency = 0;
        power = 0;
        AMSLinks.detach(server, worldPosition);
        AMSFailures.base(server, this);
    }

    private void providePower(ServerLevel server) {
        if (power <= 0) return;
        if (outputs[0] == null) {
            outputs[0] =
                    Caps.createCache(
                            EnergyCaps.RECEIVER, server, worldPosition.below(), Direction.UP);
            int index = 1;
            for (var direction : Direction.Plane.HORIZONTAL)
                outputs[index++] =
                        Caps.createCache(
                                EnergyCaps.RECEIVER,
                                server,
                                worldPosition.relative(direction, 2),
                                direction.getOpposite());
        }
        for (var cache : outputs) {
            var target = cache.find();
            if (target == null || target == this || !target.canReceiveDirectly()) continue;
            boolean duplicate = false;
            for (var held : flush)
                if (held == target) {
                    duplicate = true;
                    break;
                }
            if (!duplicate) flush.add(target);
        }
        try {
            PowerNetwork.provideDirect(this, flush);
        } finally {
            flush.clear();
        }
    }

    private void radiation(ServerLevel server) {
        double x = worldPosition.getX() + .5,
                y = worldPosition.getY() + 6.5,
                z = worldPosition.getZ() + .5;
        var origin = new Vec3(x, y, z);
        var bounds = new AABB(x - 10, y - 10, z - 10, x + 10, y + 10, z + 10);
        var damage = server.damageSources().source(ModDamageTypes.AMS);
        for (var entity : server.getEntities((Entity) null, bounds)) {
            if (entity instanceof Player player && ArmorUtil.checkForHazmat(player)) continue;
            var target =
                    new Vec3(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());
            var sight =
                    DfcAiming.segment(
                            server,
                            origin,
                            target,
                            null,
                            ClipContext.Block.COLLIDER,
                            ClipContext.Fluid.NONE);
            if (sight.getType() != HitResult.Type.MISS || !sight.getLocation().equals(target))
                continue;
            entity.hurtServer(server, damage, 1000);
            entity.igniteForSeconds(3);
        }
        double scale = AMSPhysics.coreScale(tanks[2].getFill(), tanks[3].getFill()) * .60;
        var core = server.damageSources().source(ModDamageTypes.AMS_CORE);
        for (var entity :
                server.getEntities(
                        (Entity) null,
                        new AABB(
                                x - scale, y - scale, z - scale, x + scale, y + scale,
                                z + scale))) {
            if (entity instanceof Player player && ArmorUtil.checkForHaz2(player)) continue;
            entity.hurtServer(server, core, 10000);
        }
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < 16 && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.position().distanceToSqr(Vec3.atCenterOf(worldPosition)) <= 128;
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
        return new AMSBaseMenu(id, inventory, this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        east.release();
        west.release();
        south.release();
        north.release();
        emitter.release();
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putLong("power", power);
        out.putInt("heat", heat);
        out.putBoolean("locked", locked);
        for (int index = 0; index < 4; index++) tanks[index].serialize(out.child("tank" + index));
        east.save(out, "east");
        west.save(out, "west");
        south.save(out, "south");
        north.save(out, "north");
        emitter.save(out, "emitter");
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        power = in.getLongOr("power", 0);
        heat = in.getIntOr("heat", 0);
        locked = in.getBooleanOr("locked", false);
        for (int index = 0; index < 4; index++)
            in.child("tank" + index).ifPresent(tanks[index]::deserialize);
        east.load(in, "east");
        west.load(in, "west");
        south.load(in, "south");
        north.load(in, "north");
        emitter.load(in, "emitter");
        if (power < 0 || power > getMaxPower() || heat < 0 || heat > AMSPhysics.BASE_MAX_HEAT)
            throw new IllegalArgumentException("Invalid saved AMS base");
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
                out.writeInt(field);
                out.writeInt(efficiency);
                out.writeInt(warning);
                out.writeInt(mode);
                out.writeInt(color);
                out.writeBoolean(locked);
                out.writeBoolean(resonators);
            }
            case 1 -> {
                for (var tank : tanks) tank.packetSerialize(out);
            }
            default -> super.writeSyncUnit(unit, out);
        }
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        switch (unit) {
            case 0 -> {
                power = in.readLong();
                heat = in.readInt();
                field = in.readInt();
                efficiency = in.readInt();
                warning = in.readInt();
                mode = in.readInt();
                color = in.readInt();
                locked = in.readBoolean();
                resonators = in.readBoolean();
            }
            case 1 -> {
                for (var tank : tanks) tank.packetDeserialize(in);
            }
            default -> super.readSyncUnit(unit, in);
        }
    }

    static {
        com.hbm.inventory.container.SyncedData.fields(
                AMSBaseBlockEntity.class,
                "efficiency",
                "field",
                "heat",
                "mode",
                "power",
                "warning");
    }
}
