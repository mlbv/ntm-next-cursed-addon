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
import com.hbm.blockentity.processing.ChemicalPlantBlockEntity;
import com.hbm.handler.threading.TargetPoint;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.inventory.fluid.trait.CombustibleTrait;
import com.hbm.inventory.fluid.trait.FlammableTrait;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Gaseous;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Liquid;
import com.hbm.modules.machine.ModuleMachineBase;
import com.hbm.packet.ClientEventConstants;
import com.hbm.packet.PacketWire;
import com.hbm.packet.layout.GasFlameLayout;
import com.leafia.blockentity.machine.Firestorm;
import com.leafia.blockentity.machine.FirestormPlant;
import com.leafia.blockentity.machine.WelderFire;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChemicalPlantBlockEntity.class, remap = false)
abstract class MixinBlockEntityMachineChemicalPlant extends MachineBlockEntity
        implements FirestormPlant {
    @Shadow @Final public FluidTankNTM[] inputTanks;
    @Shadow @Final public FluidTankNTM[] outputTanks;
    @Unique private boolean leafia$onFire;

    protected MixinBlockEntityMachineChemicalPlant(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Override
    public boolean firestorm$destroyed() {
        return getBlockState().getValue(Firestorm.DESTROYED);
    }

    @Override
    public boolean firestorm$burning() {
        return leafia$onFire;
    }

    @Override
    public void firestorm$ignite() {
        if (firestorm$destroyed()) return;
        var server = (ServerLevel) level;
        for (int slot = 0; slot < 6; slot++) {
            var tank = slot < 3 ? inputTanks[slot] : outputTanks[slot - 3];
            var type = tank.getTankType();
            if (tank.getFill() <= 0
                    || !(NTMFluidProperties.hasTrait(type, FlammableTrait.class)
                            || NTMFluidProperties.hasTrait(type, CombustibleTrait.class))) continue;
            int chance = NTMFluidProperties.hasTrait(type, FT_Gaseous.class) ? 15 : 200;
            if (server.getRandom().nextInt(chance / 5) != 0) continue;
            for (var input : inputTanks) input.setFill(0);
            for (var output : outputTanks) output.setFill(0);
            leafia$onFire = NTMFluidProperties.hasTrait(type, FT_Liquid.class);
            server.setBlock(
                    worldPosition,
                    getBlockState().setValue(Firestorm.DESTROYED, true),
                    Block.UPDATE_CLIENTS);
            markChanged();
            syncUnitsChanged(-1, 1L << 6);
            syncToTracking();
            server.explode(
                    null,
                    worldPosition.getX() + .5,
                    worldPosition.getY() + .5,
                    worldPosition.getZ() + .5,
                    5,
                    Level.ExplosionInteraction.NONE);
            break;
        }
    }

    @WrapOperation(
            method = "tickServer",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/modules/machine/ModuleMachineBase;update(DDZLnet/minecraft/world/item/ItemStack;)V"))
    private void leafia$processing(
            ModuleMachineBase module,
            double speed,
            double power,
            boolean condition,
            ItemStack blueprint,
            Operation<Void> original) {
        if (!firestorm$destroyed()) {
            original.call(module, speed, power, condition, blueprint);
            return;
        }
        module.markDirty = false;
        module.didProcess = false;
        module.hbm$syncSet$ModuleMachineBase$progress(0);
        if (!leafia$onFire) return;
        var server = (ServerLevel) level;
        var random = server.getRandom();
        double x = worldPosition.getX() + random.nextDouble(),
                y = worldPosition.getY() + .5 + random.nextDouble(),
                z = worldPosition.getZ() + random.nextDouble();
        PacketWire.sendToAllAround(
                GasFlameLayout.encode(
                        x,
                        y,
                        z,
                        random.nextGaussian() * .2,
                        .1,
                        random.nextGaussian() * .2,
                        ClientEventConstants.GAS_FLAME_DEFAULT_SCALE),
                new TargetPoint(server, x, y, z, 150));
        for (var entity :
                server.getEntities(
                        null,
                        new AABB(
                                worldPosition.getX() - 1.5,
                                worldPosition.getY(),
                                worldPosition.getZ() - 1.5,
                                worldPosition.getX() + 2.5,
                                worldPosition.getY() + 5,
                                worldPosition.getZ() + 2.5))) entity.igniteForSeconds(5);
        if (random.nextInt(3) == 0) WelderFire.spread(server, worldPosition, 4);
    }

    @Override
    public void tryExtinguish(Level level, BlockPos position, Agent type) {
        if (!leafia$onFire) return;
        leafia$onFire = false;
        markChanged();
        syncUnitsChanged(-1, 1L << 6);
        syncToTracking();
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void leafia$save(ValueOutput output, CallbackInfo callback) {
        output.putBoolean("firestorm_onFire", leafia$onFire);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$load(ValueInput input, CallbackInfo callback) {
        leafia$onFire = input.getBooleanOr("firestorm_onFire", false);
    }

    @ModifyReturnValue(method = "syncUnitMask", at = @At("RETURN"))
    private long leafia$units(long original) {
        return original | 1L << 6;
    }

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$write(int unit, ByteBuf output, CallbackInfo callback) {
        if (unit == 6) {
            output.writeBoolean(leafia$onFire);
            callback.cancel();
        }
    }

    @Inject(method = "readSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$read(int unit, ByteBuf input, CallbackInfo callback) {
        if (unit == 6) {
            leafia$onFire = input.readBoolean();
            callback.cancel();
        }
    }
}
