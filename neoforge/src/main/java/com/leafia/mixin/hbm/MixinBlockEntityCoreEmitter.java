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
import com.hbm.blockentity.machine.dfc.DfcEmitterBlockEntity;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.blockentity.machine.dfc.DfcCoolant;
import com.leafia.blockentity.machine.dfc.DfcEmitter;
import com.leafia.blockentity.machine.dfc.DfcEnergy;
import com.leafia.blockentity.machine.dfc.DfcLaser;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.network.SPKReceiver;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.endpoint.CEControlQueries;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import com.leafia.inventory.container.DfcEmitterMenu;
import com.leafia.inventory.fluid.CursedFluids;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value = DfcEmitterBlockEntity.class, remap = false)
abstract class MixinBlockEntityCoreEmitter extends MachineBlockEntity
        implements BlockEntityControllable, DfcEmitter, SPKReceiver {
    @Override
    public List<String> getInEvents() {
        return DfcRuntimeData.enabled()
                ? List.of("set_booster_level", "set_booster_active")
                : List.of();
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (!DfcRuntimeData.enabled()) return;
        DfcEmitterBlockEntity emitter = (DfcEmitterBlockEntity) (Object) this;
        if (event.name.equals("set_booster_active")) {
            boolean active = event.get(ControlEvents.BOOSTER_ACTIVE).value() >= 1F;
            if (emitter.isOn != active) {
                emitter.hbm$syncSet$DfcEmitterBlockEntity$isOn(active);
                emitter.markChanged();
            }
        } else if (event.name.equals("set_booster_level")) {
            int level = Math.round(CEControlQueries.number(event, ControlEvents.LEVEL));
            if (emitter.watts != level) {
                emitter.hbm$syncSet$DfcEmitterBlockEntity$watts(level);
                emitter.markChanged();
            }
        }
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        if (!DfcRuntimeData.enabled()) return Map.of();
        DfcEmitterBlockEntity emitter = (DfcEmitterBlockEntity) (Object) this;
        return Map.of(
                "active",
                new DataValueBoolean(emitter.isOn),
                "level",
                new DataValueFloat(emitter.watts),
                "emitted",
                new DataValueFloat(emitter.prev));
    }

    @Shadow public long power;
    @Shadow public long joules;
    @Shadow public long prev;
    @Shadow public int watts;
    @Shadow public int beam;
    @Shadow public boolean isOn;
    @Shadow @Final public FluidTankNTM tank;

    @Unique
    private final FluidTankNTM leafia$output = new FluidTankNTM(CursedFluids.pyrogel(), 64000);

    @Unique private final FluidTankNTM[] leafia$sending = {leafia$output};
    @Unique private boolean leafia$active;
    @Unique private @Nullable BlockHitResult leafia$ray;
    @Unique private long leafia$accepted, leafia$dissipated;

    protected MixinBlockEntityCoreEmitter(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Inject(method = "tickServer", at = @At("HEAD"), cancellable = true)
    private void leafia$tick(CallbackInfo callback) {
        if (!DfcRuntimeData.enabled()) return;
        callback.cancel();
        networkPackNT(250);
        boolean oldActive = leafia$active;
        long oldAccepted = leafia$accepted, oldDissipated = leafia$dissipated;
        int oldBeam = beam;
        long oldPower = power, oldJoules = joules, oldPrev = prev;
        int oldFill = tank.getFill(), oldOutput = leafia$output.getFill(), oldWatts = watts;
        watts = Math.clamp(watts, 1, 100);
        long demand = DfcEmitterBlockEntity.MAX_POWER * watts / 2000;
        leafia$active = false;
        leafia$accepted = leafia$dissipated = 0;
        beam = 0;
        if ((joules > 0 || prev > 0)
                && !DfcCoolant.consume(level, worldPosition, tank, leafia$output)) return;
        if (isOn) {
            if (power >= demand) {
                power -= demand;
                joules = DfcEnergy.addSaturated(joules, watts * 100L);
            }
            prev = joules;
            if (joules > 0) {
                leafia$active = true;
                var result = DfcLaser.fire(level, worldPosition, dfc$target(), joules);
                leafia$ray = result.hit();
                leafia$accepted = result.accepted();
                leafia$dissipated = result.dissipated();
                beam = (int) Math.round(Vec3Distance(leafia$ray));
                joules = 0;
            }
        } else {
            joules = 0;
            prev = 0;
        }
        if (oldPower != power
                || oldJoules != joules
                || oldPrev != prev
                || oldFill != tank.getFill()
                || oldOutput != leafia$output.getFill()
                || oldWatts != watts) markChanged();
        long units = 0;
        if (oldPower != power) units |= 1;
        if (oldWatts != watts) units |= 1L << 1;
        if (oldPrev != prev) units |= 1L << 2;
        if (oldBeam != beam) units |= 1L << 3;
        if (oldActive != leafia$active
                || oldAccepted != leafia$accepted
                || oldDissipated != leafia$dissipated) units |= 1L << 18;
        if (units != 0) syncUnitsChanged(1, units);
    }

    @Unique
    private double Vec3Distance(BlockHitResult hit) {
        return Vec3.atCenterOf(worldPosition).distanceTo(hit.getLocation());
    }

    @Override
    public boolean dfc$active() {
        return leafia$active;
    }

    @Override
    public @Nullable BlockHitResult dfc$ray() {
        return leafia$ray;
    }

    @Override
    public void dfc$ray(BlockHitResult hit) {
        leafia$ray = hit;
    }

    @Override
    public FluidTankNTM dfc$exhaust() {
        return leafia$output;
    }

    @Override
    public long dfc$accepted() {
        return leafia$accepted;
    }

    @Override
    public long dfc$dissipated() {
        return leafia$dissipated;
    }

    @Override
    public long getSPK() {
        return joules;
    }

    @Override
    public long getMaxSPK() {
        return DfcRuntimeData.enabled() ? Long.MAX_VALUE : 0;
    }

    @Override
    public void setSPK(long value) {
        if (value < 0) throw new IllegalArgumentException("Negative DFC SPK");
        if (joules != value) {
            joules = value;
            markChanged();
        }
    }

    @Override
    public boolean canConnectSPK(@Nullable Direction face) {
        return DfcRuntimeData.enabled() && face != null;
    }

    @Override
    public boolean isInputPreferrable(@Nullable Direction face) {
        return face != null && face != DfcAiming.front(worldPosition, dfc$target());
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
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void leafia$save(ValueOutput output, CallbackInfo callback) {
        leafia$output.serialize(output.child("leafia_exhaust"));
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$load(ValueInput input, CallbackInfo callback) {
        input.child("leafia_exhaust").ifPresent(leafia$output::deserialize);
    }

    @ModifyReturnValue(method = "syncUnitMask", at = @At("RETURN"), remap = false)
    private long leafia$mask(long original) {
        return original | 1L << 18;
    }

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$write(int unit, ByteBuf out, CallbackInfo callback) {
        if (unit != 18) return;
        out.writeBoolean(leafia$active);
        out.writeLong(leafia$accepted);
        out.writeLong(leafia$dissipated);
        leafia$output.packetSerialize(out);
        callback.cancel();
    }

    @Inject(method = "readSyncUnit", at = @At("HEAD"), cancellable = true)
    private void leafia$read(int unit, ByteBuf in, CallbackInfo callback) {
        if (unit != 18) return;
        leafia$active = in.readBoolean();
        leafia$accepted = in.readLong();
        leafia$dissipated = in.readLong();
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
                    new DfcEmitterMenu(id, inventory, (DfcEmitterBlockEntity) (Object) this));
    }

    static {
        com.hbm.packet.SyncBindings.field(
                MixinBlockEntityCoreEmitter.class, "leafia$output", 3, 1L << 18);
    }
}
