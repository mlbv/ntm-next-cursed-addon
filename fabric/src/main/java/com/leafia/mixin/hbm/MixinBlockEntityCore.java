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

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcReceiverBlockEntity;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.ModItems;
import com.hbm.items.machine.CatalystItem;
import com.hbm.items.special.AMSCoreItem;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.sound.SoundHandle;
import com.leafia.blockentity.PeerList;
import com.leafia.blockentity.machine.dfc.CorePulserBlockEntity;
import com.leafia.blockentity.machine.dfc.DfcAbsorber;
import com.leafia.blockentity.machine.dfc.DfcCore;
import com.leafia.blockentity.machine.dfc.DfcCoreAudio;
import com.leafia.blockentity.machine.dfc.DfcCoreEffects;
import com.leafia.blockentity.machine.dfc.DfcCoreFaults;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.client.render.DfcClientEffects;
import com.leafia.inventory.container.DfcCoreMenu;
import com.leafia.inventory.fluid.trait.FT_DFCFuel;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.DfcCatalyst;
import com.leafia.items.machine.DfcCoreItem;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DfcChamberBlockEntity.class, remap = false)
abstract class MixinBlockEntityCore extends MachineBlockEntity
        implements DfcCore, DfcCoreAudio, SyncUnitSchema {
    @Shadow @Final public FluidTankNTM[] tanks;

    @Shadow
    public static float fuelCoefficient(Fluid fluid) {
        throw new AssertionError();
    }

    @Shadow public int color;
    @Shadow public int heat;
    @Shadow public int field;
    @Unique private static final int LEAFIA_STATE_UNIT = 8;
    @Unique private static final double LEAFIA_MAX_ENERGY = 10000;
    @Unique private static final double LEAFIA_FAILSAFE = 250000000;
    @Unique
    private SoundHandle leafia$sound,
            leafia$meltdownSound,
            leafia$overloadSound,
            leafia$extinguishSound,
            leafia$explosionsSound;
    @Unique private int leafia$soundKind = -1;
    @Unique private double leafia$temperature;
    @Unique private double leafia$stabilization;
    @Unique private double leafia$displayStabilization;
    @Unique private double leafia$contained;
    @Unique private double leafia$expelling;
    @Unique private double leafia$potential;
    @Unique private double leafia$gained;
    @Unique private double leafia$collapsing;
    @Unique private double leafia$incoming;
    @Unique private double leafia$expelledSPK;
    @Unique private double leafia$energyModifier = 1;
    @Unique private boolean leafia$hasCatalysts;
    @Unique private boolean leafia$wasActive;
    @Unique private boolean leafia$wasBoosted;
    @Unique private int leafia$stabilizers;
    @Unique private int leafia$lastStabilizers;
    @Unique private int leafia$lastAbsorberCount;
    @Unique private int leafia$melting = 2250;
    @Unique private int leafia$catalystColor = 0xFFFFFF;
    @Unique private int leafia$coreType = -1;
    @Unique private final RandomSource leafia$renderRandom = RandomSource.create();
    @Unique private long leafia$renderTick = Long.MIN_VALUE;
    @Unique private long leafia$renderEntropy;
    @Unique private int leafia$renderBranch = Integer.MIN_VALUE;
    @Unique private int leafia$shockCooldown;
    @Unique private int leafia$activationParticles;
    @Unique private int leafia$sampleIndex;
    @Unique private final double[] leafia$expelHistory = new double[20];
    @Unique private final PeerList<DfcReceiverBlockEntity> leafia$absorbers = new PeerList<>();
    @Unique private final PeerList<CorePulserBlockEntity> leafia$pulsers = new PeerList<>();
    @Unique private final LongOpenHashSet leafia$components = new LongOpenHashSet();
    @Unique private final LongOpenHashSet leafia$previousComponents = new LongOpenHashSet();
    @Unique private volatile long[] leafia$renderComponents = new long[0];
    @Unique private boolean leafia$detonation;
    @Unique private int leafia$detonationTicks;
    @Unique private int leafia$lastPulserCount;
    @Unique private int leafia$overloadTicks;
    @Unique private double leafia$explosionIn = -1;
    @Unique private BlockPos leafia$jammer;
    @Unique private long leafia$explosionClock;
    @Unique private boolean leafia$destroyed;
    @Unique private boolean leafia$finalPhase;
    @Unique private float leafia$ringAngle;
    @Unique private float leafia$ringSpinSpeed = 18;
    @Unique private float leafia$angle;
    @Unique private float leafia$ringAlpha;
    @Unique private double leafia$dialMaximum = .95;

    protected MixinBlockEntityCore(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Override
    public synchronized long dfc$renderRandom(long tick, int branch) {
        if (leafia$renderTick != tick || leafia$renderBranch != branch) {
            var random = leafia$renderRandom;
            long sample = 0;
            if (branch == -2) sample = random.nextInt(50) == 0 ? 1 : 0;
            else if (branch == 2 || branch == 3) {
                for (int shell = 0; shell < 5; shell++)
                    sample |= (long) random.nextInt(10) << (shell * 4);
                if (branch == 2) sample |= (long) Float.floatToRawIntBits(random.nextFloat()) << 32;
            }
            leafia$renderEntropy = sample;
            leafia$renderBranch = branch;
            leafia$renderTick = tick;
        }
        return leafia$renderEntropy;
    }

    @Inject(method = "tickServer", at = @At("HEAD"), cancellable = true)
    private void leafia$tick(CallbackInfo callback) {
        if (!DfcRuntimeData.enabled()) return;
        callback.cancel();
        if (leafia$destroyed) return;
        ServerLevel server = (ServerLevel) level;
        boolean syncComponentsChanged = !leafia$previousComponents.equals(leafia$components);
        BlockPos syncOldJammer = leafia$jammer;
        int syncOldHeat = heat, syncOldField = field;
        double syncOldExpelled = leafia$expelledSPK;
        double syncOldTemperature = leafia$temperature;
        double syncOldDisplayStabilization = leafia$displayStabilization;
        double syncOldContained = leafia$contained;
        double syncOldExpelling = leafia$expelling;
        double syncOldPotential = leafia$potential;
        double syncOldGained = leafia$gained;
        double syncOldCollapsing = leafia$collapsing;
        int syncOldAbsorbers = leafia$lastAbsorberCount;
        int syncOldMelting = leafia$melting;
        int syncOldColor = color;
        int syncOldCatalystColor = leafia$catalystColor;
        int syncOldType = leafia$coreType;
        int syncOldDetonationTicks = leafia$detonationTicks;
        int syncOldPulsers = leafia$lastPulserCount;
        int syncOldStabilizers = leafia$lastStabilizers;
        boolean syncOldCatalysts = leafia$hasCatalysts;
        boolean syncOldFinalPhase = leafia$finalPhase;
        boolean syncOldDetonation = leafia$detonation;

        leafia$previousComponents.clear();
        leafia$previousComponents.addAll(leafia$components);
        leafia$components.clear();
        if (leafia$tickDetonation(server)) return;
        double oldTemperature = leafia$temperature, oldContained = leafia$contained;
        boolean oldActive = leafia$wasActive;
        leafia$lastStabilizers = leafia$stabilizers;
        leafia$stabilizers = 0;
        leafia$sampleIndex = (leafia$sampleIndex + 1) % 20;
        leafia$expelHistory[leafia$sampleIndex] = 0;
        ItemStack first = inventory.get(0), second = inventory.get(2), core = inventory.get(1);
        leafia$hasCatalysts =
                first.getItem() instanceof CatalystItem && second.getItem() instanceof CatalystItem;
        double firstDamage = 100, secondDamage = 100;
        if (leafia$hasCatalysts) {
            firstDamage = first.getOrDefault(CursedDataComponents.CATALYST_DAMAGE.get(), 0D);
            secondDamage = second.getOrDefault(CursedDataComponents.CATALYST_DAMAGE.get(), 0D);
            int a = CatalystItem.getColor(first), b = CatalystItem.getColor(second);
            leafia$catalystColor =
                    (((a >>> 16 & 255) + (b >>> 16 & 255)) / 2) << 16
                            | (((a >>> 8 & 255) + (b >>> 8 & 255)) / 2) << 8
                            | ((a & 255) + (b & 255)) / 2;
            double ratio = Math.pow(Math.max(firstDamage, secondDamage) / 100, 2);
            int red =
                    leafia$mixChannel(
                            leafia$catalystColor >>> 16 & 255,
                            server.getRandom().nextFloat(),
                            ratio);
            int green =
                    leafia$mixChannel(
                            leafia$catalystColor >>> 8 & 255,
                            server.getRandom().nextFloat(),
                            ratio);
            int blue =
                    leafia$mixChannel(
                            leafia$catalystColor & 255, server.getRandom().nextFloat(), ratio);
            color = red << 16 | green << 8 | blue;
        } else color = 0;
        leafia$expelledSPK = 0;
        leafia$coreType = leafia$coreType(core);
        if (leafia$hasCatalysts
                && (core.getItem() instanceof AMSCoreItem || core.is(ModItems.GLITCH.get()))) {
            DfcCatalyst a = (DfcCatalyst) first.getItem(), b = (DfcCatalyst) second.getItem();
            leafia$melting =
                    Math.min(
                            1500000,
                            Math.min(a.dfc$meltingTemperature(), b.dfc$meltingTemperature()));
            int corePower =
                    core.is(ModItems.GLITCH.get())
                            ? 7500
                            : ((DfcCoreItem) core.getItem()).dfc$power();
            float coreHeat =
                    core.is(ModItems.GLITCH.get())
                            ? .4F
                            : ((DfcCoreItem) core.getItem()).dfc$heatModifier();
            float coreFuel =
                    core.is(ModItems.GLITCH.get())
                            ? 3
                            : ((DfcCoreItem) core.getItem()).dfc$fuelModifier();
            long catalystPower = Math.addExact(a.dfc$absolutePower(), b.dfc$absolutePower());
            float powerModifier = a.dfc$powerModifier() * b.dfc$powerModifier();
            float heatModifier = a.dfc$heatModifier() * b.dfc$heatModifier();
            float fuelModifier = a.dfc$fuelModifier() * b.dfc$fuelModifier();
            double fillFirst = tanks[0].getFill() / (double) tanks[0].getMaxFill(),
                    fillSecond = tanks[1].getFill() / (double) tanks[1].getMaxFill();
            double fuelPower =
                    fuelCoefficient(tanks[0].getTankType())
                            * fuelCoefficient(tanks[1].getTankType());
            double temperatureRatio = leafia$temperature / leafia$melting,
                    energyRatio = leafia$contained / LEAFIA_MAX_ENERGY;
            leafia$potential = leafia$energyModifier;
            if (leafia$temperature >= 100) {
                if (!leafia$wasActive) {
                    leafia$wasActive = true;
                    if (leafia$detonationTicks < 599) {
                        DfcCoreEffects.activate(server, worldPosition, leafia$catalystColor);
                        leafia$activationParticles = 20;
                    }
                }
                if (leafia$activationParticles > 0) {
                    DfcCoreEffects.blast(server, worldPosition, leafia$catalystColor, 250);
                    leafia$activationParticles--;
                }
                double range = Math.pow(temperatureRatio, .65) * 10;
                leafia$potential +=
                        server.getRandom().nextDouble()
                                        * range
                                        / leafia$stabilizationDivAlt()
                                        / leafia$stabilizationDiv()
                                + Math.pow(leafia$collapsing, .666) * 66;
            } else leafia$wasActive = false;
            int consumption =
                    (int) Math.ceil(Math.pow(leafia$incoming * fuelModifier * coreFuel, .5));
            for (var tank : tanks) {
                int amount = Math.min(consumption, tank.getFill());
                if (amount > 0) {
                    tank.setFill(tank.getFill() - amount);
                    markChanged();
                }
            }
            double boost = powerModifier * leafia$energyModifier;
            double delta =
                    (Math.pow(Math.pow(leafia$incoming, .666 / 2) + 1, .666 / 2) - 1)
                            * 6.666
                            / 3
                            * Math.pow(1.2, leafia$potential);
            double addition0 =
                    (delta * corePower + Math.pow(Math.max(0, leafia$incoming - delta), .9))
                            * boost
                            * fillFirst
                            * fillSecond
                            / 666;
            double addition1 =
                    Math.pow(Math.min(leafia$temperature, 10000) / 100, .75)
                            * corePower
                            * leafia$potential
                            * boost
                            * fillFirst
                            * fillSecond
                            * fuelPower
                            / 20
                            * Math.pow(.9, leafia$potential);
            addition0 = Math.max(addition0, 0);
            addition1 = Math.max(addition1, 0);
            leafia$contained =
                    Math.min(
                            Math.min(leafia$contained + addition0, LEAFIA_FAILSAFE) + addition1,
                            LEAFIA_FAILSAFE);
            double targetTemperature = leafia$temperature;
            targetTemperature +=
                    Math.pow(delta * 666 * heatModifier, 2 / (1 + leafia$stabilization))
                            * (1 - temperatureRatio / 2)
                            * coreHeat
                            * Math.pow(leafia$potential, .25);
            leafia$lastAbsorberCount = leafia$absorbers.size();
            double divisor = .001;
            for (int i = 0; i < leafia$absorbers.size(); i++)
                divisor +=
                        ((com.leafia.blockentity.machine.dfc.DfcAbsorber) (leafia$absorbers.get(i)))
                                .dfc$level();
            double collapseAddition = Math.pow(leafia$collapsing, 2) * 500000;
            leafia$contained += Math.max(collapseAddition - addition0 - addition1, 0);
            leafia$contained = Math.min(leafia$contained, LEAFIA_FAILSAFE);
            leafia$gained = leafia$contained;
            double absorbed =
                    Math.pow(leafia$contained, .75 + .25 * (1 - 1 / (1 + divisor))) * divisor;
            double transferred = 0;
            while (!leafia$absorbers.isEmpty()) {
                DfcAbsorber output =
                        ((com.leafia.blockentity.machine.dfc.DfcAbsorber)
                                (leafia$absorbers.take()));
                if (leafia$finalPhase) {
                    output.dfc$explode();
                    continue;
                }
                long absorb = (long) (absorbed / divisor * output.dfc$level() * 1000000);
                leafia$contained -= absorb / 1000000D;
                transferred += absorb / 1000000D;
                double value =
                        (catalystPower * Math.pow(temperatureRatio, .1) + leafia$incoming * 2000000)
                                / divisor
                                * output.dfc$level();
                output.dfc$receiveFromCore(absorb, (long) Math.min(value, Long.MAX_VALUE));
            }
            leafia$expelledSPK = transferred;
            leafia$expelHistory[leafia$sampleIndex] = transferred;
            leafia$contained = Math.max(leafia$contained, 0);
            double reduction = 1 - energyRatio;
            targetTemperature -=
                    Math.pow(Math.abs(reduction), .5) * Math.signum(reduction) * temperatureRatio;
            targetTemperature -=
                    Math.max(
                                    0,
                                    Math.pow(leafia$temperature / leafia$melting, 4)
                                            * leafia$temperature
                                            * leafia$stabilizationDivAlt())
                            * (.5
                                    + Math.pow(Math.abs(reduction), .01)
                                            * Math.signum(reduction)
                                            / 2);
            targetTemperature = Math.clamp(targetTemperature, 0, 5000000);
            double difference = targetTemperature - leafia$temperature;
            if (!leafia$finalPhase) {
                double limit =
                        1000 + server.getRandom().nextInt(1000) + server.getRandom().nextDouble();
                leafia$temperature +=
                        Math.min(
                                Math.pow(Math.abs(difference), .5) * Math.signum(difference),
                                limit);
            } else
                leafia$temperature +=
                        server.getRandom().nextInt(5000) + 10000 + server.getRandom().nextDouble();
            leafia$temperature = Math.max(leafia$temperature, 0);
            if (leafia$shockCooldown > 0) leafia$shockCooldown--;
            double energyPerShock = 300000 * .75;
            if (leafia$contained >= 100000 * (server.getRandom().nextInt(150) + 6.66) + .5
                    && leafia$shockCooldown <= 0) {
                double count = Math.ceil(leafia$contained / energyPerShock);
                for (int i = 0; i < Math.pow(count, .25); i++)
                    DfcCoreEffects.shock(server, worldPosition);
                DfcCoreEffects.shockSound(server, worldPosition);
                leafia$contained = Math.max(leafia$contained - count * energyPerShock, 0);
                leafia$shockCooldown = 100 - (int) (90 * Math.pow(leafia$collapsing, 1.75));
            }
            double nextFirst =
                    Math.clamp(
                            firstDamage
                                    + (leafia$temperature >= a.dfc$meltingTemperature()
                                            ? .5
                                            : -5D / 30),
                            0,
                            100);
            double nextSecond =
                    Math.clamp(
                            secondDamage
                                    + (leafia$temperature >= b.dfc$meltingTemperature()
                                            ? .5
                                            : -5D / 30),
                            0,
                            100);
            if (nextFirst != firstDamage) {
                if (nextFirst == 0) first.remove(CursedDataComponents.CATALYST_DAMAGE.get());
                else first.set(CursedDataComponents.CATALYST_DAMAGE.get(), nextFirst);
                setChanged();
            }
            if (nextSecond != secondDamage) {
                if (nextSecond == 0) second.remove(CursedDataComponents.CATALYST_DAMAGE.get());
                else second.set(CursedDataComponents.CATALYST_DAMAGE.get(), nextSecond);
                setChanged();
            }
        }
        leafia$handleFault(server, firstDamage, secondDamage);
        leafia$expelling = 0;
        for (double value : leafia$expelHistory) leafia$expelling += value;
        leafia$wasBoosted = leafia$incoming > 0;
        leafia$incoming = 0;
        leafia$energyModifier = 1;
        leafia$absorbers.clear();
        if (leafia$temperature > 100)
            DfcCoreFaults.vaporize(server, (DfcChamberBlockEntity) (Object) this);
        leafia$displayStabilization = leafia$stabilization;
        heat = 0;
        field = 0;
        leafia$stabilization = 0;
        if (leafia$collapsing > 0)
            DfcCoreFaults.pull(server, (DfcChamberBlockEntity) (Object) this);
        if (leafia$temperature != oldTemperature
                || leafia$contained != oldContained
                || leafia$wasActive != oldActive
                || syncOldDetonation != leafia$detonation
                || syncOldPulsers != leafia$lastPulserCount) markChanged();
        long syncUnits = 0;
        if (syncComponentsChanged
                || !Objects.equals(syncOldJammer, leafia$jammer)
                || syncOldExpelled != leafia$expelledSPK
                || syncOldTemperature != leafia$temperature
                || syncOldDisplayStabilization != leafia$displayStabilization
                || syncOldContained != leafia$contained
                || syncOldExpelling != leafia$expelling
                || syncOldPotential != leafia$potential
                || syncOldGained != leafia$gained
                || syncOldCollapsing != leafia$collapsing
                || syncOldAbsorbers != leafia$lastAbsorberCount
                || syncOldMelting != leafia$melting
                || syncOldColor != color
                || syncOldCatalystColor != leafia$catalystColor
                || syncOldType != leafia$coreType
                || syncOldDetonationTicks != leafia$detonationTicks
                || syncOldPulsers != leafia$lastPulserCount
                || syncOldStabilizers != leafia$lastStabilizers
                || syncOldCatalysts != leafia$hasCatalysts
                || syncOldFinalPhase != leafia$finalPhase
                || syncOldDetonation != leafia$detonation) syncUnits |= 1L << LEAFIA_STATE_UNIT;
        if (syncOldColor != color) syncUnits |= 1L << 3;
        if (syncOldHeat != heat) syncUnits |= 1L << 2;
        if (syncOldField != field) syncUnits |= 1L << 1;
        if (syncUnits != 0) syncUnitsChanged(1, syncUnits);
        networkPackNT(250);
    }

    @Unique
    private boolean leafia$tickDetonation(ServerLevel server) {
        if (leafia$pulsers.isEmpty()) leafia$detonation = false;
        if (leafia$lastPulserCount != leafia$pulsers.size()) leafia$detonationTicks = 0;
        leafia$lastPulserCount = leafia$pulsers.size();
        if (!leafia$detonation) leafia$detonationTicks = 0;
        else {
            leafia$detonationTicks++;
            markChanged();
            if (leafia$detonationTicks == 480) DfcCoreEffects.overload(server, worldPosition);
            if (leafia$detonationTicks >= 480 && leafia$detonationTicks % 5 == 0)
                DfcCoreEffects.pulserShake(server, worldPosition);
            if (leafia$detonationTicks == 599) {
                leafia$temperature += 25000;
                markChanged();
            }
            if (leafia$detonationTicks == 600) {
                int count = leafia$pulsers.size();
                server.removeBlock(worldPosition, false);
                DfcCoreFaults.detonatePulsers(server, worldPosition, count);
                leafia$destroyed = true;
                leafia$pulsers.clear();
                return true;
            }
        }
        leafia$pulsers.clear();
        return false;
    }

    @Unique
    private void leafia$handleFault(ServerLevel server, double firstDamage, double secondDamage) {
        if ((firstDamage >= 100 || secondDamage >= 100) && leafia$temperature > 100
                || leafia$finalPhase) {
            if (leafia$jammer != null && !DfcCoreFaults.isJammer(server, leafia$jammer))
                leafia$jammer = null;
            int radius = 20 + (int) Math.pow(leafia$temperature, .4);
            if (leafia$jammer == null) {
                if (leafia$overloadTicks <= 120) {
                    if (leafia$overloadTicks == 0) DfcCoreEffects.overload(server, worldPosition);
                    leafia$overloadTicks++;
                    markChanged();
                } else {
                    DfcCoreEffects.collapseBurst(server, worldPosition, leafia$catalystColor);
                    DfcCoreFaults.preCollapseBlast(server, worldPosition, 50, 16, -1, false);
                    leafia$jammer = DfcCoreFaults.findJammer(server, worldPosition);
                    if (leafia$jammer == null) {
                        leafia$destroyed = true;
                        DfcCoreFaults.folkvangr(server, worldPosition, radius);
                        return;
                    }
                    if (leafia$explosionIn < 0) {
                        leafia$explosionIn = 120;
                        leafia$explosionClock = server.getGameTime();
                        DfcCoreEffects.meltdown(server, worldPosition);
                        markChanged();
                    }
                }
            }
            if (leafia$jammer != null) {
                long now = server.getGameTime();
                leafia$explosionIn =
                        Math.max(leafia$explosionIn - (now - leafia$explosionClock) / 20D, 0);
                leafia$collapsing = Math.clamp(1 - leafia$explosionIn / 120, 0, 1);
                leafia$explosionClock = now;
                markChanged();
                if (leafia$explosionIn <= 15 && !leafia$finalPhase) {
                    leafia$finalPhase = true;
                    DfcCoreEffects.finalPhase(server, worldPosition, leafia$catalystColor);
                    DfcCoreFaults.preCollapseBlast(server, worldPosition, 150, 24, 150, true);
                }
                if (leafia$finalPhase)
                    DfcCoreEffects.blast(server, worldPosition, leafia$catalystColor, 20);
                if (leafia$explosionIn <= 0) {
                    leafia$destroyed = true;
                    DfcCoreEffects.detonation(server, worldPosition);
                    DfcCoreFaults.folkvangr(server, worldPosition, radius);
                }
            }
        } else if (leafia$explosionIn >= 0) {
            leafia$jammer = null;
            leafia$explosionIn = -1;
            leafia$collapsing = 0;
            markChanged();
            DfcCoreEffects.extinguish(server, worldPosition);
        } else if (leafia$overloadTicks > 0) {
            leafia$overloadTicks = 0;
            markChanged();
            DfcCoreEffects.extinguish(server, worldPosition);
        }
    }

    @Unique
    private double leafia$stabilizationDiv() {
        return 1 + Math.sqrt(leafia$stabilization * 10);
    }

    @Unique
    private double leafia$stabilizationDivAlt() {
        return Math.pow(leafia$stabilization / 3, 2) * 3 + 1;
    }

    @Unique
    private static int leafia$mixChannel(int from, float to, double ratio) {
        double value = from / 255D + (to - from / 255D) * ratio;
        return (int) Math.clamp(Math.round(value * 255), 0, 255);
    }

    @Unique
    private static int leafia$coreType(ItemStack stack) {
        if (stack.is(ModItems.AMS_CORE_SING.get())) return 0;
        if (stack.is(ModItems.AMS_CORE_WORMHOLE.get())) return 1;
        if (stack.is(ModItems.AMS_CORE_EYEOFHARMONY.get())) return 2;
        if (stack.is(ModItems.GLITCH.get())) return 3;
        return stack.is(ModItems.AMS_CORE_THINGY.get()) ? 4 : -1;
    }

    @Inject(method = "appendReadout", at = @At("HEAD"), cancellable = true)
    private void leafia$readout(CallbackInfo callback) {
        if (DfcRuntimeData.enabled()) callback.cancel();
    }

    @Inject(method = "fuelCoefficient", at = @At("HEAD"), cancellable = true)
    private static void leafia$fuel(Fluid fluid, CallbackInfoReturnable<Float> callback) {
        if (DfcRuntimeData.enabled()) {
            var trait = NTMFluidProperties.getTrait(fluid, FT_DFCFuel.class);
            callback.setReturnValue(trait == null ? 0 : trait.getModifier());
        }
    }

    @Inject(method = "amplify", at = @At("HEAD"), cancellable = true)
    private void leafia$burn(long amount, CallbackInfoReturnable<Long> callback) {
        if (DfcRuntimeData.enabled()) {
            dfc$incomingSPK(amount);
            callback.setReturnValue(0L);
        }
    }

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void leafia$slot(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
        if (DfcRuntimeData.enabled())
            callback.setReturnValue(
                    slot == 1
                            ? stack.getItem() instanceof AMSCoreItem
                                    || stack.is(ModItems.GLITCH.get())
                            : (slot == 0 || slot == 2) && stack.getItem() instanceof CatalystItem);
    }

    @Inject(method = "createMenu", at = @At("HEAD"), cancellable = true)
    private void leafia$menu(
            int id,
            Inventory inventory,
            Player player,
            CallbackInfoReturnable<AbstractContainerMenu> callback) {
        if (DfcRuntimeData.enabled())
            callback.setReturnValue(
                    new DfcCoreMenu(id, inventory, (DfcChamberBlockEntity) (Object) this));
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void leafia$save(ValueOutput output, CallbackInfo callback) {
        var state = output.child("leafia_dfc");
        state.putInt("version", 1);
        state.putDouble("temperature", leafia$temperature);
        state.putDouble("energy", leafia$contained);
        state.putBoolean("active", leafia$wasActive);
        state.putDouble("incoming", leafia$incoming);
        state.putBoolean("detonation", leafia$detonation);
        state.putInt("detonation_ticks", leafia$detonationTicks);
        state.putInt("pulser_count", leafia$lastPulserCount);
        state.putInt("overload_ticks", leafia$overloadTicks);
        state.putDouble("explosion_in", leafia$explosionIn);
        state.putLong("explosion_clock", leafia$explosionClock);
        state.putBoolean("final_phase", leafia$finalPhase);
        if (leafia$jammer != null) state.putLong("jammer", leafia$jammer.asLong());
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$load(ValueInput input, CallbackInfo callback) {
        input.child("leafia_dfc")
                .ifPresent(
                        state -> {
                            if (state.getIntOr("version", 1) != 1)
                                throw new IllegalStateException(
                                        "Unknown Cursed DFC state version at " + worldPosition);
                            leafia$temperature = state.getDoubleOr("temperature", 0);
                            if (!Double.isFinite(leafia$temperature) || leafia$temperature < 0)
                                throw new IllegalStateException(
                                        "Invalid saved Cursed DFC temperature at " + worldPosition);
                            leafia$contained = state.getDoubleOr("energy", 0);
                            leafia$wasActive = state.getBooleanOr("active", false);
                            leafia$incoming = state.getDoubleOr("incoming", 0);
                            if (!Double.isFinite(leafia$incoming) || leafia$incoming < 0)
                                throw new IllegalStateException("Invalid saved DFC incoming pulse");
                            if (!Double.isFinite(leafia$contained) || leafia$contained < 0)
                                throw new IllegalStateException(
                                        "Invalid saved Cursed DFC energy at " + worldPosition);
                            leafia$detonation = state.getBooleanOr("detonation", false);
                            leafia$detonationTicks = state.getIntOr("detonation_ticks", 0);
                            leafia$lastPulserCount = state.getIntOr("pulser_count", 0);
                            leafia$overloadTicks = state.getIntOr("overload_ticks", 0);
                            leafia$explosionIn = state.getDoubleOr("explosion_in", -1);
                            leafia$explosionClock = state.getLongOr("explosion_clock", 0);
                            leafia$finalPhase = state.getBooleanOr("final_phase", false);
                            state.getLong("jammer")
                                    .ifPresent(value -> leafia$jammer = BlockPos.of(value));
                        });
    }

    @ModifyReturnValue(method = "syncUnitMask", at = @At("RETURN"), remap = false)
    private long leafia$mask(long original) {
        return original | 1L << LEAFIA_STATE_UNIT;
    }

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$write(int unit, ByteBuf out, CallbackInfo callback) {
        if (unit != LEAFIA_STATE_UNIT) return;
        callback.cancel();
        out.writeBoolean(leafia$jammer != null);
        if (leafia$jammer != null) out.writeLong(leafia$jammer.asLong());
        out.writeDouble(leafia$expelledSPK);
        out.writeInt(leafia$lastAbsorberCount);
        out.writeInt(leafia$previousComponents.size());
        for (long position : leafia$previousComponents) out.writeLong(position);
        out.writeDouble(leafia$temperature);
        out.writeDouble(leafia$displayStabilization);
        out.writeDouble(leafia$contained);
        out.writeDouble(leafia$expelling);
        out.writeDouble(leafia$potential);
        out.writeDouble(leafia$gained);
        out.writeDouble(leafia$collapsing);
        out.writeInt(leafia$melting);
        out.writeInt(color);
        out.writeInt(leafia$catalystColor);
        out.writeInt(leafia$coreType);
        out.writeInt(leafia$detonationTicks);
        out.writeInt(leafia$lastPulserCount);
        out.writeInt(leafia$lastStabilizers);
        out.writeBoolean(leafia$hasCatalysts);
        out.writeBoolean(leafia$finalPhase);
        out.writeBoolean(leafia$detonation);
    }

    @Inject(method = "readSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$read(int unit, ByteBuf in, CallbackInfo callback) {
        if (unit != LEAFIA_STATE_UNIT) return;
        callback.cancel();
        leafia$jammer = in.readBoolean() ? BlockPos.of(in.readLong()) : null;
        leafia$expelledSPK = in.readDouble();
        leafia$lastAbsorberCount = in.readInt();
        int components = in.readInt();
        if (components < 0 || components > in.readableBytes() / Long.BYTES)
            throw new IllegalArgumentException("Invalid DFC component list");
        leafia$previousComponents.clear();
        for (int i = 0; i < components; i++) leafia$previousComponents.add(in.readLong());
        leafia$renderComponents = leafia$previousComponents.toLongArray();
        leafia$temperature = in.readDouble();
        leafia$displayStabilization = in.readDouble();
        leafia$contained = in.readDouble();
        leafia$expelling = in.readDouble();
        leafia$potential = in.readDouble();
        leafia$gained = in.readDouble();
        leafia$collapsing = in.readDouble();
        leafia$melting = in.readInt();
        color = in.readInt();
        leafia$catalystColor = in.readInt();
        leafia$coreType = in.readInt();
        leafia$detonationTicks = in.readInt();
        leafia$lastPulserCount = in.readInt();
        leafia$lastStabilizers = in.readInt();
        leafia$hasCatalysts = in.readBoolean();
        leafia$finalPhase = in.readBoolean();
        leafia$detonation = in.readBoolean();
    }

    @Override
    public SoundHandle dfc$sound() {
        return leafia$sound;
    }

    @Override
    public void dfc$sound(SoundHandle value) {
        leafia$sound = value;
    }

    @Override
    public int dfc$soundKind() {
        return leafia$soundKind;
    }

    @Override
    public void dfc$soundKind(int value) {
        leafia$soundKind = value;
    }

    @Override
    public SoundHandle dfc$hazardSound(int kind) {
        return switch (kind) {
            case 0 -> leafia$meltdownSound;
            case 1 -> leafia$extinguishSound;
            case 2 -> leafia$overloadSound;
            case 3 -> leafia$explosionsSound;
            default -> throw new IllegalArgumentException("Unknown DFC hazard sound");
        };
    }

    @Override
    public void dfc$hazardSound(int kind, SoundHandle value) {
        switch (kind) {
            case 0 -> leafia$meltdownSound = value;
            case 1 -> leafia$extinguishSound = value;
            case 2 -> leafia$overloadSound = value;
            case 3 -> leafia$explosionsSound = value;
            default -> throw new IllegalArgumentException("Unknown DFC hazard sound");
        }
    }

    @Override
    public void setRemoved() {
        leafia$absorbers.clear();
        leafia$pulsers.clear();
        if (leafia$sound != null) leafia$sound.stop();
        for (int kind = 0; kind < 4; kind++) {
            var sound = dfc$hazardSound(kind);
            if (sound != null) sound.stop();
        }
        super.setRemoved();
    }

    @Override
    public BlockPos dfc$jammer() {
        return leafia$jammer;
    }

    @Override
    public boolean dfc$hasCatalysts() {
        return leafia$hasCatalysts;
    }

    @Override
    public double dfc$temperature() {
        return leafia$temperature;
    }

    @Override
    public void dfc$temperature(double value) {
        if (!Double.isFinite(value) || value < 0)
            throw new IllegalArgumentException("Invalid DFC temperature");
        if (leafia$temperature != value) {
            leafia$temperature = value;
            markChanged();
            syncUnitsChanged(1, 1L << LEAFIA_STATE_UNIT);
        }
    }

    @Override
    public double dfc$stabilization() {
        return level.isClientSide() ? leafia$displayStabilization : leafia$stabilization;
    }

    @Override
    public void dfc$stabilize(double strength, double modifier) {
        leafia$stabilization += strength;
        leafia$stabilizers++;
        leafia$energyModifier =
                modifier >= 1
                        ? leafia$energyModifier + modifier - 1
                        : leafia$energyModifier * modifier;
    }

    @Override
    public double dfc$containedEnergy() {
        return leafia$contained;
    }

    @Override
    public double dfc$expellingEnergy() {
        return leafia$expelling;
    }

    @Override
    public double dfc$expelledPerTick() {
        return leafia$expelledSPK;
    }

    @Override
    public int dfc$absorberCount() {
        return leafia$lastAbsorberCount;
    }

    @Override
    public double dfc$potentialGain() {
        return leafia$potential;
    }

    @Override
    public double dfc$gainedEnergy() {
        return leafia$gained;
    }

    @Override
    public double dfc$collapsing() {
        return leafia$collapsing;
    }

    @Override
    public int dfc$lastStabilizers() {
        return leafia$lastStabilizers;
    }

    @Override
    public int dfc$meltingPoint() {
        return leafia$melting;
    }

    @Override
    public int dfc$catalystColor() {
        return leafia$catalystColor;
    }

    @Override
    public int dfc$coreType() {
        return leafia$coreType;
    }

    @Override
    public double dfc$incomingSPK() {
        return leafia$incoming;
    }

    @Override
    public void dfc$incomingSPK(long value) {
        if (value < 0) throw new IllegalArgumentException("Negative DFC pulse");
        if (value != 0) {
            leafia$incoming += value / 1000000D;
            markChanged();
        }
    }

    @Override
    public void dfc$absorber(DfcReceiverBlockEntity receiver) {
        leafia$absorbers.add(receiver);
    }

    @Override
    public void dfc$pulser(CorePulserBlockEntity pulser) {
        leafia$pulsers.add(pulser);
    }

    @Override
    public void dfc$component(long position) {
        leafia$components.add(position);
    }

    @Override
    public LongOpenHashSet dfc$components() {
        return leafia$previousComponents;
    }

    @Override
    public long[] dfc$renderComponents() {
        return leafia$renderComponents;
    }

    @Override
    public boolean dfc$detonation() {
        return leafia$detonation;
    }

    @Override
    public void dfc$detonation(boolean value) {
        if (leafia$detonation != value) {
            leafia$detonation = value;
            markChanged();
            syncUnitsChanged(1, 1L << LEAFIA_STATE_UNIT);
        }
    }

    @Override
    public int dfc$detonationTicks() {
        return leafia$detonationTicks;
    }

    @Override
    public int dfc$pulserCount() {
        return leafia$lastPulserCount;
    }

    @Override
    public boolean dfc$finalPhase() {
        return leafia$finalPhase;
    }

    @Override
    public float dfc$ringAngle() {
        return leafia$ringAngle;
    }

    @Override
    public float dfc$ringSpinSpeed() {
        return leafia$ringSpinSpeed;
    }

    @Override
    public float dfc$angle() {
        return leafia$angle;
    }

    @Override
    public float dfc$ringAlpha() {
        return leafia$ringAlpha;
    }

    @Override
    public double dfc$dialMaximum() {
        return leafia$dialMaximum;
    }

    @Override
    public boolean dfc$wasBoosted() {
        return leafia$wasBoosted;
    }

    @Override
    public void dfc$recover() {
        boolean state = leafia$temperature != 0 || leafia$contained != 0,
                changed = state || tanks[0].getFill() != 0 || tanks[1].getFill() != 0;
        leafia$temperature = 0;
        leafia$contained = 0;
        tanks[0].setFill(0);
        tanks[1].setFill(0);
        if (changed) markChanged();
        if (state) syncUnitsChanged(1, 1L << LEAFIA_STATE_UNIT);
    }

    @Override
    public void tickClient() {
        if (!DfcRuntimeData.enabled()) return;
        leafia$dialMaximum = level.getRandom().nextDouble() * .08 + .9;
        if (leafia$temperature > 100 && leafia$coreType == 2) {
            leafia$angle += .75F;
            if (leafia$angle > 360) leafia$angle -= 360;
        }
        leafia$ringSpinSpeed = 18;
        if (leafia$collapsing > .95)
            leafia$ringSpinSpeed += 540 * (float) ((leafia$collapsing - .95) / .05);
        if (leafia$finalPhase) leafia$ringAlpha = Math.clamp(leafia$ringAlpha + .025F, 0, 1);
        leafia$ringAngle = (leafia$ringAngle + leafia$ringSpinSpeed) % 360;
        DfcClientEffects.coreTick((DfcChamberBlockEntity) (Object) this);
    }
}
