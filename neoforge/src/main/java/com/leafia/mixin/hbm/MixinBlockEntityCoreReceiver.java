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

import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcReceiverBlockEntity;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.leafia.blockentity.machine.dfc.DfcAbsorber;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.blockentity.machine.dfc.DfcComponentFaults;
import com.leafia.blockentity.machine.dfc.DfcCoolant;
import com.leafia.blockentity.machine.dfc.DfcEnergy;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.network.SPKProvider;
import com.leafia.blockentity.network.SPKReceiver;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.ControlProblem;
import com.leafia.control.EndpointRefusalException;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.endpoint.CEControlQueries;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.inventory.container.DfcReceiverMenu;
import com.leafia.inventory.fluid.CursedFluids;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value = DfcReceiverBlockEntity.class, remap = false)
abstract class MixinBlockEntityCoreReceiver extends MachineBlockEntity
        implements DfcAbsorber, SPKReceiver, SPKProvider, BlockEntityControllable {
    @Shadow public long power, joules;
    @Shadow @Final public FluidTankNTM tank;

    @Unique
    private final FluidTankNTM leafia$output = new FluidTankNTM(CursedFluids.pyrogel(), 64000);

    @Unique private final FluidTankNTM[] leafia$sending = {leafia$output};
    @Unique private double leafia$level = 1;
    @Unique private final RandomSource leafia$renderRandom = RandomSource.create();
    @Unique private long leafia$renderTick = Long.MIN_VALUE;
    @Unique private double leafia$renderMultiplier;
    @Unique private int leafia$stress, leafia$fan, leafia$sample;
    @Unique private long leafia$received, leafia$cable, leafia$lastCable;
    @Unique private double leafia$joulesPerSecond;
    @Unique private final long[] leafia$history = new long[20], leafia$cableHistory = new long[20];

    protected MixinBlockEntityCoreReceiver(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Inject(method = "tickServer", at = @At("HEAD"), cancellable = true)
    private void leafia$tick(CallbackInfo callback) {
        if (!DfcRuntimeData.enabled()) return;
        callback.cancel();
        ServerLevel server = (ServerLevel) level;
        long oldReceived = leafia$received, oldLastCable = leafia$lastCable;
        long oldPower = power, oldJoules = joules;
        int oldStress = leafia$stress,
                oldFill = tank.getFill(),
                oldOutput = leafia$output.getFill();
        Direction output = DfcAiming.front(worldPosition, dfc$target()).getOpposite();
        if (power >= 5000) tryProvideSPK(server, worldPosition.relative(output), output, false);
        dfc$lastCore(
                DfcAiming.core(
                        level, worldPosition, dfc$target(), DfcRuntimeData.COMPONENT_RANGE.get()));
        if (dfc$lastCore() != null) {
            ((com.leafia.blockentity.machine.dfc.DfcCore) (dfc$lastCore()))
                    .dfc$absorber((DfcReceiverBlockEntity) (Object) this);
            ((com.leafia.blockentity.machine.dfc.DfcCore) (dfc$lastCore()))
                    .dfc$component(worldPosition.asLong());
        }
        if (joules >= 100_000_000_000L && getBlockState().is(ModBlocks.DFC_RECEIVER.get())) {
            leafia$stress = Math.min(400, leafia$stress + server.getRandom().nextInt(2) + 1);
            if (leafia$stress > 300 && server.getRandom().nextInt(100) == 0) {
                dfc$explode();
                return;
            }
        } else leafia$stress = Math.max(0, leafia$stress - 1);
        power = DfcEnergy.convertSaturated(power, joules);
        if (joules > 0 && !DfcCoolant.consume(level, worldPosition, tank, leafia$output)) return;
        leafia$received = joules;
        leafia$lastCable = leafia$cable;
        leafia$cable = 0;
        joules = 0;
        if (oldPower != power
                || oldJoules != joules
                || oldStress != leafia$stress
                || oldFill != tank.getFill()
                || oldOutput != leafia$output.getFill()) markChanged();
        long units = oldJoules != joules ? 1 : 0;
        if (oldPower != power
                || oldStress != leafia$stress
                || oldReceived != leafia$received
                || oldLastCable != leafia$lastCable) units |= 1L << 18;
        if (units != 0) syncUnitsChanged(1, units);
        networkPackNT(250);
    }

    @Override
    public double dfc$level() {
        return leafia$level;
    }

    @Override
    public synchronized double dfc$renderMultiplier(long tick) {
        if (leafia$renderTick != tick) {
            leafia$renderMultiplier = leafia$renderRandom.nextDouble() * 99 + 1;
            leafia$renderTick = tick;
        }
        return leafia$renderMultiplier;
    }

    @Override
    public void dfc$level(double value) {
        if (!Double.isFinite(value) || value < 0 || value > 1)
            throw new IllegalArgumentException("DFC absorber level outside 0..1");
        if (leafia$level != value) {
            leafia$level = value;
            markChanged();
            syncUnitsChanged(1, 1L << 18);
        }
    }

    @Override
    public void dfc$receiveFromCore(long absorbed, long produced) {
        setSPK(DfcEnergy.addSaturated(DfcEnergy.addSaturated(joules, absorbed), produced));
    }

    @Override
    public void dfc$explode() {
        if (!level.isClientSide())
            DfcComponentFaults.absorber((ServerLevel) level, worldPosition, dfc$target());
    }

    @Override
    public FluidTankNTM dfc$exhaust() {
        return leafia$output;
    }

    @Override
    public long dfc$received() {
        return leafia$received;
    }

    @Override
    public long dfc$cableTransfer() {
        return leafia$lastCable;
    }

    @Override
    public int dfc$stress() {
        return leafia$stress;
    }

    @Override
    public int dfc$fanAngle() {
        return leafia$fan;
    }

    @Override
    public double dfc$joulesPerSecond() {
        return leafia$joulesPerSecond;
    }

    @Override
    public long getSPK() {
        return joules;
    }

    @Override
    public void setSPK(long value) {
        if (value < 0) throw new IllegalArgumentException("Negative DFC SPK");
        if (joules != value) {
            joules = value;
            markChanged();
            syncUnitsChanged(1, 1);
        }
    }

    @Inject(method = "setPower", at = @At("HEAD"))
    private void leafia$power(long value, CallbackInfo callback) {
        if (DfcRuntimeData.enabled() && power != value) {
            markChanged();
            syncUnitsChanged(1, 1L << 18);
        }
    }

    @Override
    public long getMaxSPK() {
        return DfcRuntimeData.enabled() ? Long.MAX_VALUE : 0;
    }

    @Override
    public long getSendable() {
        return power / 5000;
    }

    @Override
    public boolean canConnectSPK(@Nullable Direction face) {
        return DfcRuntimeData.enabled() && face != null;
    }

    @Override
    public boolean isInputPreferrable(@Nullable Direction face) {
        if (face == null) return false;
        var unit = DfcAiming.direction(worldPosition, dfc$target());
        return face.getAxis().choose(unit.x, unit.y, unit.z) * face.getAxisDirection().getStep()
                > .707;
    }

    @Override
    public void setTransferredSpk(long amount) {
        if (amount < 0 || amount > power / 5000)
            throw new IllegalArgumentException("DFC cable debit exceeds HE supply");
        if (amount != 0) {
            power -= amount * 5000;
            leafia$cable = DfcEnergy.addSaturated(leafia$cable, amount);
            markChanged();
            syncUnitsChanged(1, 1L << 18);
        }
    }

    public FluidTankNTM[] getSendingTanks() {
        return DfcRuntimeData.enabled() ? leafia$sending : FluidTankHandler.NO_TANKS;
    }

    @Inject(method = "appendReadout", at = @At("HEAD"), cancellable = true)
    private void leafia$readout(CallbackInfo callback) {
        if (DfcRuntimeData.enabled()) callback.cancel();
    }

    @Inject(method = "receiveLaserEnergy", at = @At("HEAD"), cancellable = true)
    private void leafia$beam(
            Level world, BlockPos position, long amount, Direction travel, CallbackInfo callback) {
        if (!DfcRuntimeData.enabled()) return;
        callback.cancel();
        if (isInputPreferrable(travel.getOpposite())) transferSPK(amount, false);
        else dfc$explode();
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void leafia$save(ValueOutput output, CallbackInfo callback) {
        leafia$output.serialize(output.child("leafia_exhaust"));
        output.putDouble("leafia_level", leafia$level);
        output.putInt("leafia_stress", leafia$stress);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$load(ValueInput input, CallbackInfo callback) {
        input.child("leafia_exhaust").ifPresent(leafia$output::deserialize);
        leafia$level = input.getDoubleOr("leafia_level", 1);
        leafia$stress = input.getIntOr("leafia_stress", 0);
        if (!Double.isFinite(leafia$level)
                || leafia$level < 0
                || leafia$level > 1
                || leafia$stress < 0
                || leafia$stress > 400)
            throw new IllegalArgumentException("Invalid saved DFC absorber state");
    }

    @ModifyReturnValue(method = "syncUnitMask", at = @At("RETURN"), remap = false)
    private long leafia$mask(long original) {
        return original | 1L << 18;
    }

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$write(int unit, ByteBuf out, CallbackInfo callback) {
        if (unit != 18) return;
        out.writeLong(power);
        out.writeLong(leafia$received);
        out.writeLong(leafia$lastCable);
        out.writeDouble(leafia$level);
        out.writeInt(leafia$stress);
        leafia$output.packetSerialize(out);
        callback.cancel();
    }

    @Inject(method = "readSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$read(int unit, ByteBuf in, CallbackInfo callback) {
        if (unit != 18) return;
        power = in.readLong();
        leafia$received = in.readLong();
        leafia$lastCable = in.readLong();
        leafia$level = in.readDouble();
        leafia$stress = in.readInt();
        leafia$output.packetDeserialize(in);
        callback.cancel();
    }

    @Inject(method = "createMenu", at = @At("HEAD"), cancellable = true)
    private void leafia$menu(
            int id,
            Inventory inventory,
            Player player,
            CallbackInfoReturnable<AbstractContainerMenu> callback) {
        if (DfcRuntimeData.enabled())
            callback.setReturnValue(
                    new DfcReceiverMenu(id, inventory, (DfcReceiverBlockEntity) (Object) this));
    }

    @Override
    public void dfc$clientSample() {
        if (!DfcRuntimeData.enabled()) return;
        leafia$history[leafia$sample] = leafia$received;
        leafia$cableHistory[leafia$sample] = leafia$lastCable;
        leafia$sample = (leafia$sample + 1) % 20;
        leafia$joulesPerSecond = 0;
        for (int i = 0; i < 20; i++)
            leafia$joulesPerSecond += Math.max(0, leafia$history[i] - leafia$cableHistory[i]) / 20D;
        leafia$fan = (leafia$fan + 36) % 360;
    }

    @Override
    public List<String> getInEvents() {
        return DfcRuntimeData.enabled() ? List.of("set_absorber_level") : List.of();
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (!DfcRuntimeData.enabled() || !event.name.equals("set_absorber_level")) return;
        double value = CEControlQueries.number(event, ControlEvents.LEVEL) / 100D;
        if (value < 0 || value > 1)
            throw new EndpointRefusalException(
                    ControlProblem.DFC_LEVEL_RANGE, Double.toString(value * 100));
        dfc$level(value);
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        if (!DfcRuntimeData.enabled()) return Map.of();
        return Map.of(
                "level",
                new DataValueFloat((float) (leafia$level * 100)),
                "stress",
                new DataValueFloat(leafia$stress * 100 / 300F),
                "received",
                new DataValueFloat(leafia$received),
                "power",
                new DataValueFloat(power));
    }

    static {
        com.hbm.packet.SyncBindings.field(
                MixinBlockEntityCoreReceiver.class, "leafia$output", 3, 1L << 18);
    }
}
