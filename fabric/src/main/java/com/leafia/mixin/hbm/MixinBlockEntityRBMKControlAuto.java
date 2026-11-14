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

import com.hbm.blockentity.machine.ControlCurve;
import com.hbm.blockentity.machine.rbmk.ColumnSnapshot;
import com.hbm.blockentity.machine.rbmk.RBMKControlAutoBlockEntity;
import com.hbm.blockentity.machine.rbmk.RBMKControlBlockEntity;
import com.leafia.blockentity.machine.rbmk.CursedRBMKAutoControl;
import com.leafia.blockentity.machine.rbmk.CursedRBMKControlSnapshot;
import com.leafia.blockentity.machine.rbmk.CursedRBMKParameters;
import com.leafia.inventory.container.CursedRBMKAutoMenu;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RBMKControlAutoBlockEntity.class)
abstract class MixinBlockEntityRBMKControlAuto extends RBMKControlBlockEntity
        implements CursedRBMKAutoControl {
    @Unique private static final int CURSED_SCRAM_UNIT = 13;
    @Unique private boolean cursed$scrammed;

    protected MixinBlockEntityRBMKControlAuto(
            BlockEntityType<?> type, BlockPos position, BlockState state) {
        super(type, position, state);
    }

    @Override
    public boolean cursed$scrammed() {
        return cursed$scrammed;
    }

    @Override
    public void cursed$scrammed(boolean value) {
        if (cursed$scrammed == value) return;
        cursed$scrammed = value;
        markChanged();
        syncUnitsChanged(-1, 1L << CURSED_SCRAM_UNIT);
    }

    @Inject(method = "tickServer", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$holdScram(CallbackInfo callback) {
        if (!cursed$scrammed) return;
        if (target != 0) {
            hbm$syncSet$RBMKControlBlockEntity$target(0);
            markChanged();
            syncUnitsChanged(-1, 1L << 5);
        }
        super.tickServer();
        callback.cancel();
    }

    @Inject(method = "setFunction", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$function(ControlCurve function, CallbackInfo callback) {
        var column = (RBMKControlAutoBlockEntity) (Object) this;
        CursedRBMKParameters.apply(
                column,
                function.ordinal(),
                column.levelLower,
                column.levelUpper,
                column.heatLower,
                column.heatUpper);
        callback.cancel();
    }

    @Inject(method = "setCurve", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$curve(
            double levelLower,
            double levelUpper,
            double heatLower,
            double heatUpper,
            CallbackInfo callback) {
        var column = (RBMKControlAutoBlockEntity) (Object) this;
        CursedRBMKParameters.apply(
                column, column.function.ordinal(), levelLower, levelUpper, heatLower, heatUpper);
        callback.cancel();
    }

    @Inject(method = "pasteSettings", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$paste(
            CompoundTag data,
            int index,
            Level world,
            Player player,
            BlockPos position,
            CallbackInfo callback) {
        CursedRBMKParameters.apply((RBMKControlAutoBlockEntity) (Object) this, data);
        callback.cancel();
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void cursed$save(ValueOutput output, CallbackInfo callback) {
        output.putBoolean("cursed_scrammed", cursed$scrammed);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void cursed$load(ValueInput input, CallbackInfo callback) {
        cursed$scrammed = input.getBooleanOr("cursed_scrammed", false);
    }

    @ModifyReturnValue(method = "syncUnitMask", at = @At("RETURN"), remap = false)
    private long cursed$mask(long original) {
        return original | 1L << CURSED_SCRAM_UNIT;
    }

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$write(int unit, ByteBuf output, CallbackInfo callback) {
        if (unit == CURSED_SCRAM_UNIT) {
            output.writeBoolean(cursed$scrammed);
            callback.cancel();
        }
    }

    @Inject(method = "readSyncUnit", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$read(int unit, ByteBuf input, CallbackInfo callback) {
        if (unit == CURSED_SCRAM_UNIT) {
            cursed$scrammed = input.readBoolean();
            callback.cancel();
        }
    }

    @Override
    public ColumnSnapshot getConsoleData(ColumnSnapshot reuse) {
        var snapshot = super.getConsoleData(reuse);
        ((CursedRBMKControlSnapshot) (Object) snapshot).cursed$scrammed(cursed$scrammed);
        return snapshot;
    }

    @Inject(method = "createMenu", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$menu(
            int id,
            Inventory inventory,
            Player player,
            CallbackInfoReturnable<AbstractContainerMenu> callback) {
        callback.setReturnValue(
                new CursedRBMKAutoMenu(id, inventory, (RBMKControlAutoBlockEntity) (Object) this));
    }
}
