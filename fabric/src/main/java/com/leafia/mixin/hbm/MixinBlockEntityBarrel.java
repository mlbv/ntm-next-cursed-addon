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

import com.hbm.api.fluidmk2.FluidFace;
import com.hbm.api.fluidmk2.PipeData;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.storage.FluidBarrelBlockEntity;
import com.hbm.blockentity.machine.storage.TransferMode;
import com.hbm.capability.MachineCaps;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.uninos.graph.PhysicalGraph;
import com.leafia.blockentity.network.AmatGraph;
import com.leafia.blockentity.network.AmatTankBridge;
import com.leafia.blockentity.network.CursedBarrelFaces;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.endpoint.CEControlQueries;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FluidBarrelBlockEntity.class, remap = false)
abstract class MixinBlockEntityBarrel extends MachineBlockEntity
        implements BlockEntityControllable, AmatTankBridge {
    @Override
    public List<String> getInEvents() {
        return List.of("setIOMode");
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (event.name.equals("setIOMode"))
            ((FluidBarrelBlockEntity) (Object) this)
                    .setMode(
                            TransferMode.of(
                                    (int)
                                            Math.clamp(
                                                    CEControlQueries.number(
                                                            event, ControlEvents.MODE),
                                                    0,
                                                    3)));
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        FluidBarrelBlockEntity barrel = (FluidBarrelBlockEntity) (Object) this;
        return Map.of(
                "fill",
                new DataValueFloat(barrel.tank.getFill()),
                "maxFill",
                new DataValueFloat(barrel.tank.getMaxFill()),
                "ioMode",
                new DataValueFloat(barrel.getMode().code()));
    }

    @Shadow @Final public FluidTankNTM tank;

    @Shadow
    public abstract TransferMode getMode();

    @Unique private long leafia$credit;
    @Unique private boolean leafia$published;
    @Unique private boolean leafia$attached;
    @Unique private @Nullable Fluid leafia$type;
    @Unique private int leafia$mask;

    protected MixinBlockEntityBarrel(
            BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state, slots);
    }

    @Override
    public long credit() {
        return leafia$credit;
    }

    @Override
    public void consumeCredit(long amount) {
        if (amount < 0 || amount > leafia$credit)
            throw new IllegalArgumentException("Invalid charged-barrel debit");
        if (amount == 0) return;
        leafia$credit -= amount;
        markChanged();
    }

    @Inject(method = "onGraphLoad", at = @At("RETURN"))
    private void leafia$publishCharged(ServerLevel server, CallbackInfo callback) {
        refreshChargedBridge(server);
        leafia$invalidateOwners(server);
    }

    @Inject(method = "onGraphDetach", at = @At("RETURN"))
    private void leafia$retireCharged(ServerLevel server, CallbackInfo callback) {
        leafia$detach(server);
    }

    @Inject(method = "setMode", at = @At("RETURN"))
    private void leafia$modeChanged(TransferMode next, CallbackInfo callback) {
        if (level instanceof ServerLevel server && !isRemoved()) refreshChargedBridge(server);
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel server) leafia$invalidateOwners(server);
        super.setRemoved();
    }

    @Override
    public void refreshChargedBridge(ServerLevel server) {
        Fluid type = tank.getDeclaredFluid();
        long core = worldPosition.asLong();
        var graph = AmatGraph.TYPE.loaded(server);
        if (getMode() != TransferMode.BUFFER || type == null || type == Fluids.EMPTY) {
            leafia$detach(server);
            return;
        }
        int mask = 0;
        for (var side : Direction.VALUES)
            if (MachineCaps.accepts(this, FluidFace.of(side, type), CapRole.FLUID_OUT))
                mask |= 1 << side.ordinal();
        if (leafia$attached && type == leafia$type && mask == leafia$mask) return;
        try (var batch = PhysicalGraph.begin(server)) {
            leafia$detach(server);
            graph = AmatGraph.get(server);
            var data = new PipeData(type);
            boolean isolated = true;
            for (var side : Direction.VALUES) {
                if ((mask & (1 << side.ordinal())) == 0) continue;
                long adjacent = worldPosition.relative(side).asLong();
                if (data.equals(graph.dataAt(adjacent))
                        && graph.isOpenAt(adjacent, side.getOpposite())) isolated = false;
            }
            if (!leafia$published) {
                leafia$published = true;
                if (isolated) leafia$credit = AmatGraph.TARGET;
                markChanged();
            }
            graph.addMachineNode(core, data, mask, true);
            leafia$attached = true;
            leafia$type = type;
            leafia$mask = mask;
            leafia$invalidateOwners(server);
        }
    }

    @Unique
    private void leafia$detach(ServerLevel server) {
        var graph = AmatGraph.TYPE.loaded(server);
        if (graph != null) {
            leafia$invalidateOwners(server);
            var node = graph.getNode(worldPosition.asLong());
            if (node != null && node.machineOwned) graph.removeNode(worldPosition.asLong());
        }
        leafia$attached = false;
        leafia$type = null;
        leafia$mask = 0;
    }

    @Unique
    private void leafia$invalidateOwners(ServerLevel server) {
        var graph = AmatGraph.TYPE.loaded(server);
        if (graph == null) return;
        var net = graph.networkAt(worldPosition.asLong());
        if (net != null) net.attachment = null;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void leafia$saveCharge(ValueOutput output, CallbackInfo callback) {
        output.putLong("leafiaAmatCredit", leafia$credit);
        output.putBoolean("leafiaAmatPublished", leafia$published);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$loadCharge(ValueInput input, CallbackInfo callback) {
        leafia$credit = input.getLongOr("leafiaAmatCredit", 0);
        leafia$published = input.getBooleanOr("leafiaAmatPublished", true);
        if (leafia$credit < 0)
            throw new IllegalArgumentException("Negative saved charged-barrel credit");
    }

    @ModifyConstant(method = "joinFluidGraph", constant = @Constant(intValue = 0x3F))
    private int leafia$bufferFaces(int original) {
        return CursedBarrelFaces.mask((FluidBarrelBlockEntity) (Object) this);
    }

    @ModifyExpressionValue(
            method = "arm",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/uninos/graph/PhysicalGraph;fluidContact(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/level/material/Fluid;)Z"))
    private boolean leafia$ownArmFace(boolean contact, @Local(argsOnly = true) Direction side) {
        return contact && CursedBarrelFaces.contact((FluidBarrelBlockEntity) (Object) this, side);
    }
}
