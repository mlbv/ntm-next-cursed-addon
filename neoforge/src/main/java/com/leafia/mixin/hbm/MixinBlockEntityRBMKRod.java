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

import com.hbm.blockentity.machine.rbmk.RBMKBaseBlockEntity;
import com.hbm.blockentity.machine.rbmk.RBMKRodBlockEntity;
import com.hbm.data.MachineData;
import com.hbm.entity.projectile.RBMKDebrisEntity;
import com.hbm.items.machine.RBMKRodItem;
import com.leafia.blockentity.machine.rbmk.CursedRBMKDamage;
import com.leafia.blockentity.machine.rbmk.CursedRBMKFuelColor;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RBMKRodBlockEntity.class)
abstract class MixinBlockEntityRBMKRod extends RBMKBaseBlockEntity implements CursedRBMKFuelColor {
    @Shadow public boolean hasRod;

    protected MixinBlockEntityRBMKRod(
            BlockEntityType<?> type, BlockPos position, BlockState state) {
        super(type, position, state, 1);
    }

    @Redirect(
            method = "tickServer",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/blockentity/machine/rbmk/RBMKRodBlockEntity;maxHeat()D"),
            require = 1,
            remap = false)
    private double cursed$progressiveHeatLimit(RBMKRodBlockEntity rod) {
        if (((com.leafia.blockentity.machine.rbmk.CursedRBMKDamage) (rod)).cursed$damage()
                > CursedRBMKDamage.LIMIT) return -100;
        return MachineData.RBMK_DISABLE_MELTDOWNS.get() ? maxHeat() : Double.POSITIVE_INFINITY;
    }

    @Redirect(
            method = "tickServer",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/blockentity/machine/rbmk/RBMKRodBlockEntity;meltdown()V"),
            require = 1,
            remap = false)
    private void cursed$baseOwnsMeltdown(RBMKRodBlockEntity rod) {}

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$validFuelFlag(int unit, ByteBuf output, CallbackInfo callback) {
        if (unit == 6) {
            output.writeBoolean(hasRod && getItem(0).getItem() instanceof RBMKRodItem);
            callback.cancel();
        }
    }

    @Inject(method = "onMelt", at = @At("HEAD"), remap = false)
    private void cursed$extraModeratedGraphite(int reduce, CallbackInfo callback) {
        if (isModerated()) {
            int count = 2 + getLevel().getRandom().nextInt(2);
            for (int i = 0; i < count; i++) spawnDebris(RBMKDebrisEntity.DebrisType.GRAPHITE);
        }
    }

    @Unique private int cursed$glowProfile;

    @Override
    public int cursed$glowProfile() {
        return cursed$glowProfile;
    }

    @ModifyReturnValue(method = "syncUnitMask", at = @At("RETURN"), remap = false)
    private long cursed$glowMask(long mask) {
        return mask | CursedRBMKFuelColor.SYNC_MASK;
    }

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$writeGlow(int unit, ByteBuf output, CallbackInfo callback) {
        if (unit == CursedRBMKFuelColor.SYNC_UNIT) {
            output.writeByte(CursedRBMKFuelColor.profile(getItem(0)));
            callback.cancel();
        }
    }

    @Inject(method = "readSyncUnit", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$readGlow(int unit, ByteBuf input, CallbackInfo callback) {
        if (unit == CursedRBMKFuelColor.SYNC_UNIT) {
            int profile = input.readUnsignedByte();
            if (profile > 4)
                throw new IllegalArgumentException("Invalid RBMK glow profile " + profile);
            cursed$glowProfile = profile;
            callback.cancel();
        }
    }

    static {
        com.hbm.packet.SyncInventory.slots(
                MixinBlockEntityRBMKRod.class,
                new int[] {0},
                CursedRBMKFuelColor.SYNC_MASK,
                false,
                false);
    }
}
