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

import com.hbm.api.energymk2.EnergyCaps;
import com.hbm.api.energymk2.EnergyConversion.Carry;
import com.hbm.api.energymk2.EnergyConversion;
import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.energymk2.PowerNetwork;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.capability.MachineCaps;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.packet.SyncUnitSchema;
import com.hbm.platform.BlockLookupCache;
import com.hbm.platform.Caps;
import com.hbm.platform.FabricTrEnergyBridge;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.saveddata.CursedWindData;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

public final class WindTurbineBlockEntity extends MachineBlockEntity
        implements EnergyHandler, SyncUnitSchema {
    public long generated;
    public boolean obstructed;
    public final FluidTankNTM lube =
            new FluidTankNTM(NTMFluids.LUBRICANT, WindTurbineMath.LUBE_CAPACITY);
    private float bladeAngle, bladeAnglePrev;
    public volatile long bladeAngles;
    private long power;
    private boolean firstTick = true;
    private int lubeTimer;
    private @Nullable WindObstructionQuery query;
    private @Nullable BlockLookupCache<EnergyHandler> receiver;
    private @Nullable BlockLookupCache<EnergyStorage> foreignOutput;
    private final Carry foreignCarry = new Carry();
    private final ArrayList<EnergyHandler> flush = new ArrayList<>(1);

    public WindTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(CursedBlockEntities.WIND_TURBINE_MEDIUM.get(), pos, state, 0);
        lube.bindOwner(this);
    }

    @Override
    public void tickServer() {
        ServerLevel server = (ServerLevel) level;
        if (query == null && (server.getRandom().nextInt(100) == 0 || firstTick))
            query =
                    new WindObstructionQuery(
                            server, worldPosition, CursedWindData.get(server.getServer()).angle);
        if (query != null) {
            WindObstructionQuery.Result result = query.poll();
            if (result != WindObstructionQuery.Result.PENDING) {
                boolean next = result == WindObstructionQuery.Result.OBSTRUCTED;
                if (next != obstructed) {
                    hbm$syncSet$WindTurbineBlockEntity$obstructed(next);
                    markChanged();
                }
                firstTick = false;
                query = null;
            }
        }
        hbm$syncSet$WindTurbineBlockEntity$generated(
                firstTick
                        ? 0
                        : WindTurbineMath.generation(
                                CursedWindData.get(server.getServer()).power,
                                CursedWind.multiplier(server),
                                lube.getFill(),
                                obstructed));
        power = generated;
        if (generated > 10) {
            if (++lubeTimer > 60) {
                lubeTimer = 0;
                lube.setFill(Math.max(0, lube.getFill() - 1));
            }
            markChanged();
        }
        if (receiver == null)
            receiver =
                    Caps.createCache(
                            EnergyCaps.RECEIVER, server, worldPosition.below(), Direction.UP);
        if (power > 0) {
            EnergyHandler target = receiver.find();
            if (target != null && target != this && target.canReceiveDirectly()) {
                flush.add(target);
                try {
                    PowerNetwork.provideDirect(this, flush);
                } finally {
                    flush.clear();
                }
            } else if (target == null) provideForeign(server);
        }
        networkPackNTTracking();
    }

    private void provideForeign(ServerLevel server) {
        BlockPos contact = worldPosition.below();
        var owner = ChunkUtil.blockEntityIfLoaded(server, contact);
        var state = ChunkUtil.blockStateIfLoaded(server, contact);
        if (state == null) return;
        if (owner == null && MultiblockSurface.isFoldedCell(state))
            owner = MultiblockSurface.resolveOwner(server, contact, state, null);
        if (owner != null && (MachineCaps.declaredDomains(owner) & MachineCaps.POWER_IN) != 0)
            return;
        if (foreignOutput == null)
            foreignOutput = Caps.createEnergyStoreCache(server, contact, Direction.UP);
        var store = foreignOutput.find();
        if (store == null) return;
        long budget = Math.min(power, EnergyConversion.heFromFe(Caps.insertable(store)));
        if (budget <= 0) return;
        long offered = foreignCarry.feFromHe(budget);
        long accepted =
                offered > 0 ? FabricTrEnergyBridge.transfer(store, offered, 1L, false, true) : 0;
        long refund = accepted < offered ? foreignCarry.refundFe(offered - accepted, budget) : 0;
        usePower(budget - refund);
    }

    @Override
    public void tickClient() {
        bladeAnglePrev = bladeAngle;
        bladeAngle += WindTurbineMath.bladeStep(generated);
        if (bladeAngle >= 360) {
            bladeAngle -= 360;
            bladeAnglePrev -= 360;
        }
        bladeAngles =
                (Float.floatToRawIntBits(bladeAnglePrev) & 0xffffffffL)
                        | ((long) Float.floatToRawIntBits(bladeAngle) << 32);
    }

    public void cancelQuery() {
        if (query != null) {
            query.close();
            query = null;
        }
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public void setPower(long power) {
        this.power = Math.clamp(power, 0, getMaxPower());
    }

    @Override
    public long getMaxPower() {
        return 100000;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        hbm$syncSet$WindTurbineBlockEntity$obstructed(input.getBooleanOr("obstructed", false));
        lubeTimer = input.getIntOr("lubeTimer", 0);
        foreignCarry.restore(input.getLongOr("heToFe", 0), input.getLongOr("feToHe", 0));
        input.child("lube").ifPresent(lube::deserialize);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("obstructed", obstructed);
        output.putInt("lubeTimer", lubeTimer);
        output.putLong("heToFe", foreignCarry.heToFeRemainder());
        output.putLong("feToHe", foreignCarry.feToHeRemainder());
        lube.serialize(output.child("lube"));
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 1L;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit != 0) {
            super.writeSyncUnit(unit, output);
            return;
        }
        output.writeLong(generated).writeBoolean(obstructed);
        lube.packetSerialize(output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit != 0) {
            super.readSyncUnit(unit, input);
            return;
        }
        hbm$syncSet$WindTurbineBlockEntity$generated(input.readLong());
        hbm$syncSet$WindTurbineBlockEntity$obstructed(input.readBoolean());
        lube.packetDeserialize(input);
    }

    public final void hbm$syncSet$WindTurbineBlockEntity$generated(long next) {
        if (this.generated != next) {
            this.generated = next;
            if ((1L) == 0L) syncChanged(3);
            else syncUnitsChanged(3, 1L);
        }
    }

    public final void hbm$syncSet$WindTurbineBlockEntity$obstructed(boolean next) {
        if (this.obstructed != next) {
            this.obstructed = next;
            if ((1L) == 0L) syncChanged(3);
            else syncUnitsChanged(3, 1L);
        }
    }

    static {
        com.hbm.packet.SyncBindings.field(WindTurbineBlockEntity.class, "lube", 3, 1L);
    }
}
