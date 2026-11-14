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

package com.leafia.blockentity.machine.dfc;

import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.inventory.container.DfcExchangerMenu;
import io.netty.buffer.ByteBuf;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class CoreExchangerBlockEntity extends DfcTargetMachine implements FluidTankHandler {
    public static final int CAPACITY = 2_560_000;
    public final FluidTankNTM input = new FluidTankNTM(NTMFluids.COOLANT, CAPACITY),
            output = new FluidTankNTM(NTMFluids.COOLANT_HOT, CAPACITY);
    private final FluidTankNTM[] receiving = {input}, sending = {output};
    public int compression = 1, amountToHeat = 1, tickDelay = 1;
    private long inputBatch = 1, outputBatch = 1;
    private int timer;

    public CoreExchangerBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.DFC_EXCHANGER.get(), position, state, 1);
    }

    public void setInput(Fluid fluid, int requested) {
        var chain = DfcHeatingChain.resolve(fluid, requested);
        if (chain == null) return;
        boolean changed =
                compression != chain.compression()
                        || input.getTankType() != fluid
                        || output.getTankType() != chain.output()
                        || inputBatch != chain.inputBatch()
                        || outputBatch != chain.outputBatch();
        if (input.getTankType() != fluid) {
            input.setFill(0);
            input.setTankType(fluid);
        }
        if (output.getTankType() != chain.output()) {
            output.setFill(0);
            output.setTankType(chain.output());
        }
        compression = chain.compression();
        inputBatch = chain.inputBatch();
        outputBatch = chain.outputBatch();
        if (changed) {
            markChanged();
            syncUnitsChanged(1, 1L << 18);
        }
    }

    public void amount(int value) {
        if (value < 1) throw new IllegalArgumentException("Nonpositive DFC exchanger amount");
        if (amountToHeat != value) {
            amountToHeat = value;
            markChanged();
            syncUnitsChanged(1, 1L << 18);
        }
    }

    public void delay(int value) {
        if (value < 1) throw new IllegalArgumentException("Nonpositive DFC exchanger delay");
        if (tickDelay != value) {
            tickDelay = value;
            markChanged();
            syncUnitsChanged(1, 1L << 18);
        }
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        if (stack.getItem() instanceof FluidIdentifierItem) {
            var fluid =
                    stack.getOrDefault(
                                    ModDataComponents.FLUID_IDENTIFIER.get(),
                                    FluidIdentifierData.EMPTY)
                            .primary();
            setInput(NTMFluidProperties.kindOf(fluid), compression);
        }
    }

    @Override
    public void tickServer() {
        if (!DfcRuntimeData.enabled()) return;
        var core = resolveCore();
        int oldTimer = timer;
        timer++;
        if (timer >= tickDelay) {
            timer = 0;
            if (core != null) {
                DfcCore producer = ((com.leafia.blockentity.machine.dfc.DfcCore) (core));
                int cold = NTMFluidProperties.get(input.getTankType()).temperature(),
                        hot = NTMFluidProperties.get(output.getTankType()).temperature();
                long batches =
                        DfcHeatingChain.affordableBatches(
                                producer.dfc$temperature(),
                                cold,
                                hot,
                                amountToHeat,
                                input.getFill(),
                                output.getMaxFill() - output.getFill(),
                                inputBatch,
                                outputBatch);
                if (batches > 0) {
                    int drain = Math.toIntExact(batches * inputBatch),
                            fill = Math.toIntExact(batches * outputBatch);
                    input.setFill(input.getFill() - drain);
                    output.setFill(output.getFill() + fill);
                    producer.dfc$temperature(
                            DfcHeatingChain.temperatureAfter(
                                    producer.dfc$temperature(), drain, cold, hot));
                    markChanged();
                }
            }
        }
        if (oldTimer != timer) markChanged();
        networkPackNT(250);
    }

    @Override
    public int tankCount() {
        return receiving.length + sending.length;
    }

    @Override
    public FluidTankNTM tank(int index) {
        return index < receiving.length ? receiving[index] : sending[index - receiving.length];
    }

    @Override
    public FluidTankNTM[] getReceivingTanks() {
        return receiving;
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return sending;
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        input.serialize(out.child("input"));
        output.serialize(out.child("output"));
        out.putInt("compression", compression);
        out.putInt("amount", amountToHeat);
        out.putInt("delay", tickDelay);
        out.putInt("timer", timer);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        in.child("input").ifPresent(input::deserialize);
        in.child("output").ifPresent(output::deserialize);
        compression = in.getIntOr("compression", 1);
        amountToHeat = in.getIntOr("amount", 1);
        tickDelay = in.getIntOr("delay", 1);
        timer = in.getIntOr("timer", 0);
        if (compression < 1 || amountToHeat < 1 || tickDelay < 1 || timer < 0)
            throw new IllegalArgumentException("Invalid saved DFC exchanger settings");
        var chain = DfcHeatingChain.resolve(input.getTankType(), compression);
        if (chain != null) {
            if (chain.output() != output.getTankType())
                throw new IllegalArgumentException("Saved DFC output mismatches heating chain");
            inputBatch = chain.inputBatch();
            outputBatch = chain.outputBatch();
            compression = chain.compression();
        }
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | 1L << 18;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf out) {
        if (unit == 18) {
            input.packetSerialize(out);
            output.packetSerialize(out);
            out.writeInt(compression);
            out.writeInt(amountToHeat);
            out.writeInt(tickDelay);
        } else super.writeSyncUnit(unit, out);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf in) {
        if (unit == 18) {
            input.packetDeserialize(in);
            output.packetDeserialize(in);
            compression = in.readInt();
            amountToHeat = in.readInt();
            tickDelay = in.readInt();
        } else super.readSyncUnit(unit, in);
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new DfcExchangerMenu(id, inventory, this);
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        return DfcRuntimeData.enabled()
                ? Map.of(
                        "input",
                        new DataValueFloat(input.getFill()),
                        "output",
                        new DataValueFloat(output.getFill()))
                : Map.of();
    }

    static {
        com.hbm.packet.SyncBindings.field(CoreExchangerBlockEntity.class, "input", 3, 1L << 18);
        com.hbm.packet.SyncBindings.field(CoreExchangerBlockEntity.class, "output", 3, 1L << 18);
    }
}
