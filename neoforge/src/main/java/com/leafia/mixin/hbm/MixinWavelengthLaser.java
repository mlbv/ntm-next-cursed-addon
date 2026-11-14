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
import com.hbm.blockentity.machine.SilexBlockEntity;
import com.hbm.blockentity.machine.WavelengthLaserBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.items.machine.EnumWavelengths;
import com.hbm.main.Polaroid;
import com.hbm.util.ChunkUtil;
import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.hbm.util.ContaminationUtil;
import com.leafia.blockentity.machine.dfc.DfcCore;
import com.leafia.blockentity.machine.dfc.DfcCoreEffects;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.machine.dfc.FELValues;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WavelengthLaserBlockEntity.class, remap = false)
abstract class MixinWavelengthLaser extends MachineBlockEntity {
    @Shadow public long energy;
    @Shadow public EnumWavelengths wavelength;
    @Shadow public boolean enabled, receiverMissing;
    @Shadow public int reach;

    protected MixinWavelengthLaser(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @ModifyReturnValue(method = "getMaxPower", at = @At("RETURN"))
    private long leafia$capacity(long _) {
        return FELValues.CAPACITY;
    }

    @ModifyReturnValue(method = "feedbackThreshold", at = @At("RETURN"))
    private double leafia$feedback(double _) {
        return FELValues.BASE_POWER * Math.pow(2D, wavelength.ordinal());
    }

    @ModifyReturnValue(method = "workEnergy", at = @At("RETURN"))
    private long leafia$workEnergy(long _) {
        return (long) (FELValues.BASE_POWER * Math.pow(4D, wavelength.ordinal()));
    }

    @Inject(method = "runServerOperation", at = @At("HEAD"), cancellable = true)
    private void leafia$operation(CallbackInfo callback) {
        callback.cancel();
        var laser = (WavelengthLaserBlockEntity) (Object) this;
        laser.chargeAndSelectWavelength();
        var direction = getBlockState().getValue(MultiblockCoreBlock.FACING);
        boolean received = false, spacing = false;
        if (enabled && wavelength != EnumWavelengths.NULL) {
            long demand = laser.workEnergy();
            if (energy < demand) {
                wavelength = EnumWavelengths.NULL;
                energy = 0;
            } else {
                leafia$harm(direction);
                energy -= demand;
                for (int step = 3; step < WavelengthLaserBlockEntity.RANGE; step++) {
                    var position =
                            worldPosition.offset(
                                    direction.getStepX() * step, 1, direction.getStepZ() * step);
                    var state = ChunkUtil.blockStateIfLoaded(level, position);
                    if (state == null) {
                        reach = step;
                        break;
                    }
                    if (WavelengthLaserBlockEntity.isSeparatorSurface(level, position, state)) {
                        var corePosition =
                                position.offset(direction.getStepX(), -1, direction.getStepZ());
                        if (ChunkUtil.blockEntityIfLoaded(level, corePosition)
                                instanceof SilexBlockEntity receiver) {
                            var receiverFacing =
                                    receiver.getBlockState().getValue(MultiblockCoreBlock.FACING);
                            if (WavelengthLaserBlockEntity.orientationCompatible(
                                            receiverFacing, direction)
                                    && step >= 5
                                    && !spacing) {
                                received = true;
                                if (receiver.wavelength() != wavelength) {
                                    receiver.supplyWavelength(wavelength);
                                    spacing = true;
                                }
                            } else level.destroyBlock(corePosition, true);
                        }
                        continue;
                    }
                    if (state.is(ModBlocks.DFC_CORE.get())) {
                        reach = step;
                        if (DfcRuntimeData.enabled()
                                && ChunkUtil.blockEntityIfLoaded(level, position)
                                        instanceof DfcChamberBlockEntity core)
                            leafia$core(
                                    (ServerLevel) level,
                                    position,
                                    ((com.leafia.blockentity.machine.dfc.DfcCore) (core)),
                                    demand);
                        break;
                    }
                    if (!WavelengthLaserBlockEntity.beamOpaque(state) && !state.is(Blocks.TNT)) {
                        reach = WavelengthLaserBlockEntity.RANGE;
                        spacing = false;
                        continue;
                    }
                    reach = step;
                    if (leafia$block(position, state)) break;
                }
            }
        }
        receiverMissing = !received;
    }

    @Unique
    private void leafia$harm(Direction direction) {
        int distance = reach - 1;
        double x = worldPosition.getX(), y = worldPosition.getY(), z = worldPosition.getZ();
        var bounds =
                new AABB(
                        Math.min(x, x + direction.getStepX() * distance) + .2D,
                        y + .2D,
                        Math.min(z, z + direction.getStepZ() * distance) + .2D,
                        Math.max(x, x + direction.getStepX() * distance) + .8D,
                        y + 1.8D,
                        Math.max(z, z + direction.getStepZ() * distance) + .8D);
        for (var entity :
                level.getEntitiesOfClass(
                        LivingEntity.class, bounds, EntitySelector.NO_SPECTATORS)) {
            if (wavelength == EnumWavelengths.VISIBLE)
                entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 235929600, 0));
            else if (wavelength == EnumWavelengths.UV) entity.igniteForSeconds(10);
            else if (wavelength == EnumWavelengths.GAMMA)
                ContaminationUtil.contaminate(
                        entity, HazardType.RADIATION, ContaminationType.CREATIVE, 25);
            else if (wavelength == EnumWavelengths.DRX)
                ContaminationUtil.applyDigammaData(entity, .1F);
        }
    }

    @Unique
    private boolean leafia$block(BlockPos position, BlockState state) {
        float resistance = state.getBlock().getExplosionResistance();
        var replacement = Blocks.FIRE.defaultBlockState();
        if (wavelength == EnumWavelengths.IR) return true;
        if (wavelength == EnumWavelengths.VISIBLE) {
            if (!(resistance < 10 && level.getRandom().nextInt(40) == 0)) return true;
        } else if (wavelength == EnumWavelengths.UV) {
            if (!(resistance < 100 && level.getRandom().nextInt(20) == 0)) return true;
        } else if (wavelength == EnumWavelengths.GAMMA) {
            if (!(resistance < 3000 && level.getRandom().nextInt(5) == 0)) return true;
            replacement = ModBlocks.BALEFIRE.get().defaultBlockState();
        } else if (wavelength == EnumWavelengths.DRX)
            replacement =
                    (Polaroid.isBalefireDay() ? ModBlocks.DIGAMMA_MATTER : ModBlocks.FIRE_DIGAMMA)
                            .get()
                            .defaultBlockState();
        else throw new IllegalStateException("Unknown Cursed FEL wavelength " + wavelength);
        level.playSound(null, position, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1, 1);
        level.setBlockAndUpdate(position, replacement);
        if (wavelength == EnumWavelengths.DRX)
            level.setBlockAndUpdate(
                    position.below(), ModBlocks.ASH_DIGAMMA.get().defaultBlockState());
        return false;
    }

    @Unique
    private void leafia$core(ServerLevel server, BlockPos position, DfcCore core, long demand) {
        core.dfc$incomingSPK(demand * 200);
        double heat;
        if (wavelength == EnumWavelengths.IR) heat = 15;
        else if (wavelength == EnumWavelengths.VISIBLE) heat = 7;
        else if (wavelength == EnumWavelengths.UV) heat = 8.5;
        else if (wavelength == EnumWavelengths.GAMMA) heat = 32.5;
        else if (wavelength == EnumWavelengths.DRX) heat = 75.5;
        else throw new IllegalStateException("Unknown Cursed FEL wavelength " + wavelength);
        core.dfc$temperature(core.dfc$temperature() + heat * .4);
        if (wavelength == EnumWavelengths.GAMMA) {
            DfcCoreEffects.blast(server, position, 0x66ff33, 5);
            RadiationSystemNT.incrementRad(server, position, 5, 50);
        } else if (wavelength == EnumWavelengths.DRX) {
            DfcCoreEffects.blast(server, position, 0xff3333, 10);
            leafia$digamma(server, Vec3.atCenterOf(position));
        }
    }

    @Unique
    private static void leafia$digamma(ServerLevel level, Vec3 center) {
        for (var entity :
                level.getEntitiesOfClass(
                        LivingEntity.class,
                        new AABB(center.subtract(64, 64, 64), center.add(64, 64, 64)),
                        EntitySelector.NO_SPECTATORS)) {
            if (entity instanceof Ocelot) continue;
            double length = entity.getEyePosition().distanceTo(center);
            if (length > 64) continue;
            double denominator = Math.max(length, 3.2D);
            float dose = 15F / (float) (denominator * denominator * denominator);
            ContaminationUtil.contaminate(
                    entity, HazardType.DIGAMMA, ContaminationType.DIGAMMA, dose);
        }
    }
}
