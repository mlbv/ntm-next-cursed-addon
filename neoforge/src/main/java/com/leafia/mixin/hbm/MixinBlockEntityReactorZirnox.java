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

package com.leafia.mixin.hbm;

import com.hbm.api.fluidmk2.FluidFlushOutputs;
import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.Synced;
import com.hbm.blockentity.Tiltable;
import com.hbm.blockentity.machine.ReactorZirnoxBlockEntity;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ZirnoxRodItem;
import com.hbm.items.tool.SwordMeteoriteItem;
import com.hbm.sound.ModSounds;
import com.leafia.blockentity.machine.CursedZirnox;
import com.leafia.blockentity.machine.ZirnoxFuelLayout;
import com.leafia.blockentity.machine.ZirnoxMeltdown;
import com.leafia.blockentity.machine.ZirnoxMode;
import com.leafia.blockentity.machine.ZirnoxPhysics;
import com.leafia.blockentity.machine.pwr.LeafiaFuelNukes;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.endpoint.CEControlQueries;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.inventory.container.CursedZirnoxMenu;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.LeafiaFuelItem;
import com.leafia.sound.CursedSounds;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.hbm.api.redstoneoverradio.RadioCommandParser.FUN;
import static com.hbm.api.redstoneoverradio.RadioCommandParser.VAL;

@Mixin(ReactorZirnoxBlockEntity.class)
abstract class MixinBlockEntityReactorZirnox extends MachineBlockEntity
        implements CursedZirnox, BlockEntityControllable {
    @Shadow @Final public FluidTankNTM steam;
    @Shadow @Final public FluidTankNTM carbonDioxide;
    @Shadow @Final public FluidTankNTM water;
    @Shadow public int heat;

    @Shadow
    private void decay(int slot) {
        throw new AssertionError();
    }

    @Unique private static final long CURSED_STATE = 1L << 7;
    @Unique private int cursed$rods, cursed$target, cursed$compression, cursed$moveDelay;
    @Unique
    private double cursed$hull = 20, cursed$pressure, cursed$previousPressure, cursed$averageHeat;
    @Unique private double cursed$stress = 300;
    @Unique private int cursed$generosity = 100, cursed$valveLevel, cursed$dialX, cursed$dialY;
    @Unique private boolean cursed$valve, cursed$destroyed;
    @Unique private final FluidFlushOutputs cursed$flush = new FluidFlushOutputs();

    protected MixinBlockEntityReactorZirnox(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void cursed$initialSteam(CallbackInfo callback) {
        if (ZirnoxMode.enabled()) steam.setTankType(NTMFluids.STEAM);
    }

    @Override
    public int cursed$rods() {
        return cursed$rods;
    }

    @Override
    public int cursed$rodsTarget() {
        return cursed$target;
    }

    @Override
    public double cursed$hullTemperature() {
        return cursed$hull;
    }

    @Override
    public double cursed$pressure() {
        return cursed$pressure;
    }

    @Override
    public double cursed$lastPressure() {
        return cursed$previousPressure;
    }

    @Override
    public int cursed$compression() {
        return cursed$compression;
    }

    @Override
    public boolean cursed$valveOpen() {
        return cursed$valve;
    }

    @Override
    public double cursed$averageFuelHeat() {
        return cursed$averageHeat;
    }

    @Override
    public int cursed$valveLevel() {
        return cursed$valveLevel;
    }

    @Override
    public int cursed$dialX() {
        return cursed$dialX;
    }

    @Override
    public int cursed$dialY() {
        return cursed$dialY;
    }

    @Unique
    private void cursed$changed() {
        markChanged();
        ((Synced) this).syncUnitsChanged(-1, CURSED_STATE);
    }

    @Override
    public boolean cursed$rodsTarget(int value) {
        if (!ZirnoxMode.enabled() || value < 0 || value > 100 || value == cursed$target)
            return false;
        cursed$target = value;
        cursed$changed();
        return true;
    }

    @Override
    public boolean cursed$compression(int value) {
        if (!ZirnoxMode.enabled() || value < 0 || value > 3 || value == cursed$compression)
            return false;
        int amount =
                steam.getFill()
                        * ZirnoxPhysics.compressionScale(cursed$compression)
                        / ZirnoxPhysics.compressionScale(value);
        cursed$compression = value;
        steam.setTankType(ZirnoxPhysics.steam(value));
        steam.setFill(amount);
        cursed$changed();
        return true;
    }

    @Override
    public boolean cursed$valveOpen(boolean value) {
        if (!ZirnoxMode.enabled() || value == cursed$valve) return false;
        cursed$valve = value;
        cursed$changed();
        level.playSound(
                null, worldPosition, ModSounds.RBMK_AZ5_COVER.get(), SoundSource.BLOCKS, .5F, .5F);
        return true;
    }

    @ModifyReturnValue(method = "canPlaceItem", at = @At("RETURN"), remap = false)
    private boolean cursed$fuelAdmission(boolean original, int slot, ItemStack stack) {
        return original
                || ZirnoxMode.enabled()
                        && slot >= 0
                        && slot < 24
                        && stack.getItem() instanceof LeafiaFuelItem;
    }

    @Inject(method = "createMenu", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$menu(
            int id,
            Inventory inventory,
            Player player,
            CallbackInfoReturnable<AbstractContainerMenu> callback) {
        if (ZirnoxMode.enabled())
            callback.setReturnValue(
                    new CursedZirnoxMenu(id, inventory, (ReactorZirnoxBlockEntity) (Object) this));
    }

    @Inject(
            method = {"toggleReactor", "ventCarbonDioxide"},
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void cursed$nativeControl(CallbackInfo callback) {
        if (ZirnoxMode.enabled()) callback.cancel();
    }

    @Inject(method = "tickServer", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$tick(CallbackInfo callback) {
        if (!ZirnoxMode.enabled()) return;
        callback.cancel();
        if (cursed$destroyed) return;
        ((Tiltable) this).tickTilt(Tiltable.Policy.CONFIGURED, true);
        cursed$moveDelay = (cursed$moveDelay + 1) % 2;
        if (cursed$moveDelay == 0 && cursed$rods != cursed$target) {
            cursed$rods += cursed$rods < cursed$target ? 1 : -1;
            cursed$changed();
        }
        boolean loaded = carbonDioxide.loadTank(24, 25, inventory);
        loaded |= water.loadTank(26, 27, inventory);
        if (loaded) setChanged();
        if (cursed$rods >= 100)
            for (int i = 0; i < 24; i++) {
                if (inventory.get(i).getItem() instanceof ZirnoxRodItem) decay(i);
                else
                    SwordMeteoriteItem.upgrade(
                            inventory,
                            i,
                            ModItems.METEORITE_SWORD_BRED,
                            ModItems.METEORITE_SWORD_IRRADIATED);
            }
        double oldPressure = cursed$pressure,
                oldHull = cursed$hull,
                oldStress = cursed$stress,
                oldAverage = cursed$averageHeat;
        int oldGenerosity = cursed$generosity;
        cursed$previousPressure = cursed$pressure;
        cursed$pressure = ZirnoxPhysics.pressure(carbonDioxide.getFill(), cursed$hull);
        if (cursed$valve) carbonDioxide.drain(ZirnoxPhysics.vent(cursed$pressure), true);
        cursed$stress -= Math.pow(Math.max(cursed$pressure - 22, 0) / 6, .9) * 64;
        if (cursed$stress <= 0) {
            cursed$stress = 300;
            var random = level.getRandom();
            float volume =
                    (float)
                            (.25
                                    + (4 - .25)
                                            * Math.clamp(
                                                    Math.pow((cursed$pressure - 16) / 14, 4),
                                                    0,
                                                    1));
            level.playSound(
                    null,
                    worldPosition.getX() + .5,
                    worldPosition.getY() + 2.5,
                    worldPosition.getZ() + .5,
                    CursedSounds.STRESS.get(random.nextInt(7)).get(),
                    SoundSource.BLOCKS,
                    volume,
                    1);
        }
        if (cursed$pressure >= MAX_PRESSURE && cursed$pressure >= cursed$previousPressure - .2) {
            if (--cursed$generosity <= 0) {
                cursed$explode();
                return;
            }
        } else cursed$generosity = 100;
        if (cursed$hull >= 1300) {
            cursed$explode();
            return;
        }
        double coolant = (float) Math.pow(carbonDioxide.getFill() / 16000F, .4);
        cursed$hull += (heat * .00001 * 780) * coolant / 3.5;
        if (heat != 0) {
            heat = 0;
            markChanged();
        }
        double feedwater = (float) Math.pow(water.getFill() / 32000F, .4), cooled = 0;
        cursed$averageHeat = 20;
        for (int slot = 0; slot < 24; slot++) {
            var stack = inventory.get(slot);
            if (!(stack.getItem() instanceof LeafiaFuelItem rod)) continue;
            boolean thermal = stack.has(CursedDataComponents.THERMAL.get());
            var before = LeafiaFuelItem.data(stack);
            var after =
                    rod.heat(
                            stack,
                            ZirnoxFuelLayout.incoming(this, slot, rod) * (cursed$rods / 100F),
                            coolant * 1.5,
                            20,
                            Math.pow(cursed$pressure / 30, 2) * 1000,
                            0,
                            1);
            var decay = rod.decayProduct(stack);
            if (!decay.isEmpty()) setItem(slot, decay);
            else if (!thermal || !after.equals(before)) markChanged();
            cursed$averageHeat += (after.heat() - 20) / 24;
            if (after.nuclear()) {
                var server = (ServerLevel) level;
                var position = worldPosition.above(3);
                var definition = rod.definition;
                cursed$explode();
                server.getServer()
                        .schedule(
                                new TickTask(
                                        server.getServer().getTickCount(),
                                        () ->
                                                LeafiaFuelNukes.detonate(
                                                        server, position, definition)));
                return;
            }
            if (after.spillage() > 200) {
                cursed$explode();
                return;
            }
            cooled += after.cooled();
        }
        double difference = Math.abs(cursed$averageHeat - cursed$hull);
        cursed$hull +=
                Math.pow(difference, .25) * (cursed$hull > cursed$averageHeat ? -1 : 1)
                        + cooled / 24;
        double boiling =
                ZirnoxPhysics.boiling(
                        cursed$hull,
                        NTMFluidProperties.get(steam.getTankType()).temperature(),
                        feedwater);
        int output = (int) (boiling * 24);
        cursed$hull = Math.max(cursed$hull - boiling, 20);
        water.drain(ZirnoxPhysics.waterConsumed(output, cursed$compression), true);
        steam.fill(steam.getTankType(), output, true);
        if (oldHull != cursed$hull
                || oldPressure != cursed$pressure
                || oldAverage != cursed$averageHeat
                || oldStress != cursed$stress
                || oldGenerosity != cursed$generosity) cursed$changed();
        if (!((Tiltable) this).isTilted())
            cursed$flush.provide((ServerLevel) level, (FluidTankHandler) this);
        networkPackNT(15);
    }

    @Unique
    private void cursed$explode() {
        if (cursed$destroyed) return;
        cursed$destroyed = true;
        ZirnoxMeltdown.explode((ReactorZirnoxBlockEntity) (Object) this);
    }

    @Override
    public void tickClient() {
        if (!ZirnoxMode.enabled()) {
            super.tickClient();
            return;
        }
        if (cursed$valve && cursed$valveLevel < 6) cursed$valveLevel++;
        else if (!cursed$valve && cursed$valveLevel > 0) cursed$valveLevel--;
        var random = level.getRandom();
        cursed$dialX = random.nextInt(5) == 0 ? 1 : random.nextInt(3);
        cursed$dialY = random.nextInt(3) == 0 ? random.nextInt(2) : 1;
    }

    @Override
    public boolean controlEndpointActive() {
        return ZirnoxMode.enabled();
    }

    @Override
    public List<String> getInEvents() {
        return ZirnoxMode.enabled() ? List.of("zirnox_ctrl_set_level") : List.of();
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (ZirnoxMode.enabled() && event.name.equals("zirnox_ctrl_set_level"))
            cursed$rodsTarget(
                    (int) Math.clamp(CEControlQueries.number(event, ControlEvents.LEVEL), 0, 100));
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        return ZirnoxMode.enabled()
                ? Map.of(
                        "temperature",
                        new DataValueFloat((float) cursed$hull),
                        "pressure",
                        new DataValueFloat((float) cursed$pressure),
                        "water",
                        new DataValueFloat(water.getFill()),
                        "steam",
                        new DataValueFloat(steam.getFill()),
                        "co2",
                        new DataValueFloat(carbonDioxide.getFill()),
                        "compression",
                        new DataValueFloat(ZirnoxPhysics.compressionScale(cursed$compression)))
                : Map.of();
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void cursed$save(ValueOutput output, CallbackInfo callback) {
        if (!ZirnoxMode.enabled()) return;
        output.putDouble("hulltemp", cursed$hull);
        output.putDouble("cursed_pressure", cursed$pressure);
        output.putInt("rods", cursed$rods);
        output.putInt("rodsD", cursed$target);
        output.putInt("compression", cursed$compression);
        output.putInt("generosity", cursed$generosity);
        output.putDouble("stress", cursed$stress);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void cursed$load(ValueInput input, CallbackInfo callback) {
        if (!ZirnoxMode.enabled()) {
            steam.setTankType(NTMFluids.SUPERHOTSTEAM);
            return;
        }
        cursed$hull = input.getDoubleOr("hulltemp", 20);
        cursed$pressure = cursed$previousPressure = input.getDoubleOr("cursed_pressure", 0);
        cursed$rods = input.getIntOr("rods", 0);
        cursed$target = input.getIntOr("rodsD", 0);
        cursed$compression = input.getIntOr("compression", 0);
        cursed$valve = false;
        steam.setTankType(ZirnoxPhysics.steam(cursed$compression));
        cursed$generosity = input.getIntOr("generosity", 100);
        cursed$stress = input.getDoubleOr("stress", 300);
    }

    @ModifyReturnValue(method = "syncUnitMask", at = @At("RETURN"), remap = false)
    private long cursed$mask(long original) {
        return ZirnoxMode.enabled() ? original | CURSED_STATE : original;
    }

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$write(int unit, ByteBuf output, CallbackInfo callback) {
        if (ZirnoxMode.enabled() && unit == 7) {
            output.writeDouble(cursed$hull)
                    .writeDouble(cursed$pressure)
                    .writeByte(cursed$rods)
                    .writeByte(cursed$target)
                    .writeByte(cursed$compression)
                    .writeBoolean(cursed$valve)
                    .writeDouble(cursed$averageHeat);
            callback.cancel();
        }
    }

    @Inject(method = "readSyncUnit", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$read(int unit, ByteBuf input, CallbackInfo callback) {
        if (ZirnoxMode.enabled() && unit == 7) {
            double hull = input.readDouble(), pressure = input.readDouble();
            int rods = input.readUnsignedByte(),
                    target = input.readUnsignedByte(),
                    compression = input.readUnsignedByte();
            boolean valve = input.readBoolean();
            double average = input.readDouble();
            if (!Double.isFinite(hull)
                    || !Double.isFinite(pressure)
                    || !Double.isFinite(average)
                    || rods > 100
                    || target > 100
                    || compression > 3) throw new IllegalArgumentException("Invalid ZIRNOX state");
            cursed$hull = hull;
            cursed$previousPressure = cursed$pressure;
            cursed$pressure = pressure;
            cursed$rods = rods;
            cursed$target = target;
            cursed$compression = compression;
            cursed$valve = valve;
            cursed$averageHeat = average;
            callback.cancel();
        }
    }

    @Shadow private int rorSlot;

    @Inject(method = "getRadioValue", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$readout(String name, CallbackInfoReturnable<String> callback) {
        if (!ZirnoxMode.enabled()) return;
        var owner = (ReactorZirnoxBlockEntity) (Object) this;
        var reactor = (CursedZirnox) ((java.lang.Object) (owner));
        switch (name) {
            case VAL + "heat" ->
                    callback.setReturnValue(Double.toString(reactor.cursed$hullTemperature()));
            case VAL + "pressure" ->
                    callback.setReturnValue(Double.toString(reactor.cursed$pressure()));
            case VAL + "state" -> callback.setReturnValue(reactor.cursed$rods() > 0 ? "1" : "0");
            case VAL + "slottype", VAL + "slotdep", VAL + "slotmaxdep" -> {
                var stack = owner.getItem(rorSlot);
                if (stack.getItem() instanceof LeafiaFuelItem fuel)
                    callback.setReturnValue(
                            switch (name) {
                                case VAL + "slottype" -> fuel.definition.label;
                                case VAL + "slotdep" ->
                                        Double.toString(LeafiaFuelItem.data(stack).depletion());
                                default -> Double.toString(fuel.life());
                            });
            }
            default -> {}
        }
    }

    @Inject(
            method = "appendReadout(Ljava/util/function/Consumer;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private void cursed$probeReadout(CallbackInfo callback) {
        if (ZirnoxMode.enabled()) callback.cancel();
    }

    @Inject(method = "runRadioFunction", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$command(String name, String[] parameters, CallbackInfo callback) {
        if (!ZirnoxMode.enabled()) return;
        if (!name.equals(FUN + "setstate") && !name.equals(FUN + "setslot")) return;
        callback.cancel();
        if (parameters.length == 0) return;
        try {
            int value = Integer.parseInt(parameters[0]);
            if (name.equals(FUN + "setslot")) {
                if (value >= 0 && value < 24) rorSlot = value;
            } else if (value == 0 || value == 1)
                ((CursedZirnox) this).cursed$rodsTarget(value * 100);
        } catch (NumberFormatException ignored) {
        }
    }
}
