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

package com.leafia.blockentity.machine.turbine;

import com.hbm.api.energymk2.EnergyCaps;
import com.hbm.api.energymk2.EnergyConversion;
import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.energymk2.PowerNetwork;
import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blockentity.GraphResident;
import com.hbm.blockentity.TransitionWatch;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.ContractLink;
import com.hbm.capability.MachineCaps;
import com.hbm.platform.BlockLookupCache;
import com.hbm.platform.Caps;
import com.hbm.platform.FabricTrEnergyBridge;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.turbine.TurbinePowerPortBlock;
import com.leafia.capability.OwnedEnergyPort;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

public final class TurbinePowerPortBlockEntity extends BlockEntity
        implements BlockEntityTicks, OwnedEnergyPort.StorageView, GraphResident {
    private static final int[] NONE = new int[0], OUTPUT = {0};
    private final ContractLink<BlockEntity> support =
            new ContractLink<>(TurbinePowerPortBlockEntity::supportAt);
    private final ArrayList<EnergyHandler> flush = new ArrayList<>(1);
    private final EnergyConversion.Carry carry = new EnergyConversion.Carry();
    private @Nullable TurbineCoreBlockEntity boundCore;
    private final TransitionWatch.Watcher binding =
            (be, _) -> {
                unbind();
                if (be != this) publishBinding();
            };
    private OwnedEnergyPort view = OwnedEnergyPort.none();
    private @Nullable BlockLookupCache<EnergyHandler> receiver;
    private @Nullable BlockLookupCache<EnergyStorage> foreign;
    private BlockState linkedState;
    private BlockPos supportPosition, outputPosition;

    public TurbinePowerPortBlockEntity(BlockPos pos, BlockState state) {
        super(CursedBlockEntities.MODULAR_TURBINE_PORT.get(), pos, state);
    }

    public Direction direction() {
        return getBlockState().getValue(TurbinePowerPortBlock.FACING);
    }

    private static @Nullable BlockEntity supportAt(Level level, BlockPos pos) {
        BlockState state = ChunkUtil.blockStateIfLoaded(level, pos);
        if (state == null) return null;
        BlockPos owner = MultiblockSurface.coreOfAny(level, pos, state);
        BlockEntity entity = owner == null ? null : ChunkUtil.blockEntityIfLoaded(level, owner);
        return entity instanceof TurbineCoreBlockEntity
                        || entity instanceof TurbineComponentBlockEntity
                ? entity
                : null;
    }

    public void refreshSupport() {
        BlockState state = getBlockState();
        if (linkedState != state) {
            retireBinding();
            linkedState = state;
            supportPosition = worldPosition.relative(direction().getOpposite());
            outputPosition = worldPosition.relative(direction());
            receiver = null;
            foreign = null;
        }
        support.refresh(level, supportPosition);
        refreshBinding();
    }

    private void refreshBinding() {
        BlockEntity entity = support.get(level, supportPosition);
        TurbineCoreBlockEntity next =
                entity instanceof TurbineCoreBlockEntity core
                        ? core
                        : entity instanceof TurbineComponentBlockEntity component
                                ? component.controller()
                                : null;
        if (next != null && !next.assembled()) next = null;
        if (boundCore == next) return;
        retireBinding();
        if (next == null) return;
        boundCore = next;
        view = OwnedEnergyPort.owned(next, this, next.powerBuffers, NONE, OUTPUT);
        next.powerPorts.add(this);
        var transitions =
                ((com.hbm.interfaces.injected.ServerLevelExtension) (((ServerLevel) level)))
                        .hbm$transitions();
        transitions.watch(next.getBlockPos().asLong(), binding);
        transitions.watch(worldPosition.asLong(), binding);
        publishBinding();
    }

    void retireCore(TurbineCoreBlockEntity core) {
        if (boundCore == core) retireBinding();
    }

    public void retireBinding() {
        if (boundCore == null) return;
        unbind();
        publishBinding();
    }

    private void unbind() {
        view.retire();
        boundCore.powerPorts.remove(this);
        var transitions =
                ((com.hbm.interfaces.injected.ServerLevelExtension) (((ServerLevel) level)))
                        .hbm$transitions();
        transitions.unwatch(boundCore.getBlockPos().asLong(), binding);
        transitions.unwatch(worldPosition.asLong(), binding);
        boundCore = null;
        view = OwnedEnergyPort.none();
    }

    private void publishBinding() {
        if (level instanceof ServerLevel) Caps.invalidateCaps(level, worldPosition);
    }

    @Override
    public void tickServer() {
        if (linkedState != getBlockState()) refreshSupport();
        else refreshBinding();
        if (getPower() <= 0) return;
        var server = (ServerLevel) level;
        Direction incoming = direction().getOpposite();
        if (receiver == null)
            receiver = Caps.createCache(EnergyCaps.RECEIVER, server, outputPosition, incoming);
        EnergyHandler target = receiver.find();
        if (target != null && target != this && target.canReceiveDirectly()) {
            flush.add(target);
            try {
                PowerNetwork.provideDirect(this, flush);
            } finally {
                flush.clear();
            }
        } else if (target == null) provideForeign(server, incoming);
    }

    private void provideForeign(ServerLevel server, Direction incoming) {
        BlockState state = ChunkUtil.blockStateIfLoaded(server, outputPosition);
        if (state == null) return;
        BlockEntity owner = ChunkUtil.blockEntityIfLoaded(server, outputPosition);
        if (owner == null && MultiblockSurface.isFoldedCell(state))
            owner = MultiblockSurface.resolveOwner(server, outputPosition, state, null);
        if (owner != null && (MachineCaps.declaredDomains(owner) & MachineCaps.POWER_IN) != 0)
            return;
        if (foreign == null)
            foreign = Caps.createEnergyStoreCache(server, outputPosition, incoming);
        var store = foreign.find();
        if (store == null) return;
        long budget = Math.min(getPower(), EnergyConversion.heFromFe(Caps.insertable(store)));
        if (budget <= 0) return;
        long oldHe = carry.heToFeRemainder(), oldFe = carry.feToHeRemainder();
        long offered = carry.feFromHe(budget),
                accepted =
                        offered > 0
                                ? FabricTrEnergyBridge.transfer(store, offered, 1L, false, true)
                                : 0;
        long refund = accepted < offered ? carry.refundFe(offered - accepted, budget) : 0;
        usePower(budget - refund);
        if (carry.heToFeRemainder() != oldHe || carry.feToHeRemainder() != oldFe)
            ChunkUtil.markUnsaved(this);
    }

    @Override
    public OwnedEnergyPort energyStorage() {
        return view;
    }

    @Override
    public long getPower() {
        return boundCore != null && view.storageReadable() ? boundCore.getPower() : 0;
    }

    @Override
    public long getMaxPower() {
        return getPower();
    }

    @Override
    public long getReceiveRate() {
        return 0;
    }

    @Override
    public long transferPower(long amount) {
        return amount;
    }

    @Override
    public void setPower(long amount) {
        if (boundCore != null && view.storageReadable()) boundCore.setPower(amount);
    }

    @Override
    public void onEnergyChanged() {}

    @Override
    public void onGraphLoad(ServerLevel server) {
        refreshSupport();
    }

    @Override
    public void onGraphDetach(ServerLevel server) {
        retireBinding();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        support.release();
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        support.save(out, "connected");
        out.putLong("heToFe", carry.heToFeRemainder());
        out.putLong("feToHe", carry.feToHeRemainder());
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        support.load(in, "connected");
        carry.restore(in.getLongOr("heToFe", 0), in.getLongOr("feToHe", 0));
    }
}
