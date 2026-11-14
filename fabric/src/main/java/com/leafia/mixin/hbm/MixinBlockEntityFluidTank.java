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

import com.hbm.api.fluidmk2.PipeData;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.storage.FluidTankBlockEntity;
import com.hbm.blockentity.machine.storage.TransferMode;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.uninos.graph.PhysicalGraph;
import com.leafia.blockentity.network.AmatGraph;
import com.leafia.blockentity.network.AmatTankBridge;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.endpoint.CEControlQueries;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.LinkedHashMap;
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
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FluidTankBlockEntity.class, remap = false)
abstract class MixinBlockEntityFluidTank extends MachineBlockEntity
        implements BlockEntityControllable, AmatTankBridge {
    @Unique private TransferMode leafia$reportedMode = TransferMode.RECEIVE;

    @Override
    public List<String> getInEvents() {
        return List.of("tank_set_mode");
    }

    @Override
    public List<String> getOutEvents() {
        return List.of("tank_set_mode");
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        FluidTankBlockEntity tank = (FluidTankBlockEntity) (Object) this;
        Map<String, DataValue> data = new LinkedHashMap<>();
        if (tank.tank.getTankType() != null && tank.tank.getTankType() != Fluids.EMPTY) {
            data.put(
                    "t0_fluidType",
                    new DataValueString(
                            NTMFluidProperties.getDisplayName(tank.tank.getTankType())
                                    .getString()));
        }
        data.put("t0_fluidAmount", new DataValueFloat(tank.tank.getFill()));
        data.put("mode", new DataValueFloat(tank.getMode().code()));
        return data;
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (!event.name.equals("tank_set_mode")) return;
        FluidTankBlockEntity tank = (FluidTankBlockEntity) (Object) this;
        TransferMode mode =
                TransferMode.of(
                        (int)
                                (CEControlQueries.number(event, ControlEvents.MODE)
                                        % (TransferMode.NONE.code() + 1)));
        if (tank.getMode() != mode) {
            tank.setMode(mode);
            if (tank.getLevel() instanceof ServerLevel server)
                ((com.leafia.blockentity.network.AmatTankBridge) (tank))
                        .refreshChargedBridge(server);
        }
        leafia$broadcast();
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$loaded(ValueInput input, CallbackInfo ci) {
        leafia$reportedMode = ((FluidTankBlockEntity) (Object) this).getMode();
    }

    @Inject(
            method = {"tickServer", "cycleMode"},
            at = @At("TAIL"))
    private void leafia$changed(CallbackInfo ci) {
        leafia$checkMode();
    }

    @Inject(method = "runRadioFunction", at = @At("RETURN"))
    private void leafia$radioChanged(CallbackInfo ci) {
        leafia$checkMode();
    }

    @Unique
    private void leafia$checkMode() {
        if (((FluidTankBlockEntity) (Object) this).getMode() != leafia$reportedMode)
            leafia$broadcast();
    }

    @Unique
    private void leafia$broadcast() {
        FluidTankBlockEntity tank = (FluidTankBlockEntity) (Object) this;
        leafia$reportedMode = tank.getMode();
        if (tank.getLevel() instanceof ServerLevel level) {
            ControlEventSystem.get(level)
                    .broadcastToSubscribed(
                            this,
                            ControlEvent.newEvent("tank_set_mode")
                                    .set(
                                            ControlEvents.MODE,
                                            new DataValueFloat(tank.getMode().code())));
        }
    }

    @Shadow @Final public FluidTankNTM tank;

    @Shadow
    public abstract boolean isDamaged();

    @Unique private long leafia$credit;
    @Unique private boolean leafia$published;
    @Unique private boolean leafia$attached;
    @Unique private @Nullable Fluid leafia$type;
    @Unique private @Nullable Direction leafia$facing;
    @Unique private long[] leafia$cells = new long[0];

    protected MixinBlockEntityFluidTank(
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
            throw new IllegalArgumentException("Invalid charged-tank debit");
        if (amount == 0) return;
        leafia$credit -= amount;
        markChanged();
    }

    @Inject(method = "onGraphLoad", at = @At("RETURN"))
    private void leafia$graphLoaded(ServerLevel server, CallbackInfo callback) {
        var block = (MultiblockCoreBlock) getBlockState().getBlock();
        leafia$cells =
                leafia$masks(block, getBlockState().getValue(MultiblockCoreBlock.FACING))
                        .keySet()
                        .toLongArray();
        refreshChargedBridge(server);
        leafia$invalidateOwners(server);
    }

    @Inject(method = "onGraphDetach", at = @At("RETURN"))
    private void leafia$graphDetached(ServerLevel server, CallbackInfo callback) {
        leafia$detach(server);
    }

    @Inject(method = "preRemoveSideEffects", at = @At("HEAD"))
    private void leafia$removeChargedNodes(CallbackInfo callback) {
        if (level instanceof ServerLevel server) leafia$detach(server);
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel server) leafia$invalidateOwners(server);
        super.setRemoved();
    }

    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        if (level instanceof ServerLevel server && !isRemoved()) refreshChargedBridge(server);
    }

    @Inject(method = "tickServer", at = @At("HEAD"))
    private void leafia$refreshBeforeTick(CallbackInfo callback) {
        refreshChargedBridge((ServerLevel) level);
    }

    @Inject(method = "cycleMode", at = @At("TAIL"))
    private void leafia$modeCommand(CallbackInfo callback) {
        refreshChargedBridge((ServerLevel) level);
    }

    @Inject(method = "runRadioFunction", at = @At("RETURN"))
    private void leafia$radioMode(CallbackInfo callback) {
        refreshChargedBridge((ServerLevel) level);
    }

    @Override
    public void refreshChargedBridge(ServerLevel server) {
        Fluid type = tank.getDeclaredFluid();
        BlockState state = getBlockState();
        if (isDamaged()
                || ((FluidTankBlockEntity) (Object) this).getMode() != TransferMode.BUFFER
                || type == null
                || type == Fluids.EMPTY) {
            leafia$detach(server);
            return;
        }
        Direction facing = state.getValue(MultiblockCoreBlock.FACING);
        if (leafia$attached && type == leafia$type && facing == leafia$facing) return;
        try (var batch = PhysicalGraph.begin(server)) {
            leafia$detach(server);
            var block = (MultiblockCoreBlock) state.getBlock();
            var masks = leafia$masks(block, facing);
            var graph = AmatGraph.get(server);
            var data = new PipeData(type);
            boolean isolated = true;
            for (var entry : masks.long2IntEntrySet())
                for (var side : Direction.VALUES) {
                    if ((entry.getIntValue() & (1 << side.ordinal())) == 0) continue;
                    long adjacent = BlockPos.of(entry.getLongKey()).relative(side).asLong();
                    if (masks.containsKey(adjacent)) continue;
                    var neighbor = graph.dataAt(adjacent);
                    if (data.equals(neighbor) && graph.isOpenAt(adjacent, side.getOpposite()))
                        isolated = false;
                }
            if (!leafia$published) {
                leafia$published = true;
                if (isolated) leafia$credit = AmatGraph.TARGET;
                markChanged();
            }
            long core = worldPosition.asLong();
            graph.addMachineNode(core, data, 0, true);
            for (var entry : masks.long2IntEntrySet()) {
                long cell = entry.getLongKey();
                graph.addMachineNode(cell, data, entry.getIntValue(), cell == core);
                if (cell != core) graph.addRemoteLink(core, cell);
            }
            leafia$cells = masks.keySet().toLongArray();
            leafia$type = type;
            leafia$facing = facing;
            leafia$attached = true;
            leafia$invalidateOwners(server);
        }
    }

    @Unique
    private Long2IntOpenHashMap leafia$masks(MultiblockCoreBlock block, Direction facing) {
        var masks = new Long2IntOpenHashMap();
        masks.put(worldPosition.asLong(), 0);
        MultiblockSurface.forEachActiveFace(
                block,
                worldPosition,
                facing,
                CapRole.FLUID_OUT,
                (cell, side) ->
                        masks.mergeInt(
                                cell.asLong(),
                                1 << side.ordinal(),
                                (first, second) -> first | second));
        return masks;
    }

    @Unique
    private void leafia$detach(ServerLevel server) {
        if (!leafia$attached && leafia$cells.length == 0) return;
        var graph = AmatGraph.TYPE.loaded(server);
        if (graph != null) {
            leafia$invalidateOwners(server);
            for (long cell : leafia$cells) {
                var node = graph.getNode(cell);
                if (node != null && node.machineOwned) graph.removeNode(cell);
            }
        }
        leafia$cells = new long[0];
        leafia$attached = false;
        leafia$type = null;
        leafia$facing = null;
    }

    @Unique
    private void leafia$invalidateOwners(ServerLevel server) {
        var graph = AmatGraph.TYPE.loaded(server);
        if (graph == null) return;
        for (long cell : leafia$cells) {
            var net = graph.networkAt(cell);
            if (net != null) net.attachment = null;
        }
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
            throw new IllegalArgumentException("Negative saved charged-tank credit");
    }
}
