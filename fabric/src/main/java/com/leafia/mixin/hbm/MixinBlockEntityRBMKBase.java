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
import com.hbm.blockentity.machine.rbmk.RBMKBaseBlockEntity;
import com.hbm.blockentity.machine.rbmk.RBMKManualControlBlockEntity;
import com.hbm.blockentity.machine.rbmk.RodGroup;
import com.hbm.blocks.machine.rbmk.RBMKBlock;
import com.hbm.data.MachineData;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.rbmk.CursedRBMKDamage;
import com.leafia.blockentity.machine.rbmk.CursedRBMKEffects;
import com.leafia.blockentity.machine.rbmk.CursedRBMKMotion;
import com.leafia.blocks.machine.pwr.RBMKSmokeContent;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.ControlProblem;
import com.leafia.control.EndpointRefusalException;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.endpoint.CEControlQueries;
import com.leafia.control.types.DataValue;
import com.leafia.sound.CursedSounds;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RBMKBaseBlockEntity.class)
abstract class MixinBlockEntityRBMKBase extends MachineBlockEntity
        implements BlockEntityControllable, CursedRBMKDamage, CursedRBMKMotion {
    @Override
    public Map<String, DataValue> getQueryData() {
        return CEControlQueries.rbmk((RBMKBaseBlockEntity) (Object) this);
    }

    @Override
    public List<String> getInEvents() {
        return (Object) this instanceof RBMKManualControlBlockEntity
                ? List.of("rbmk_ctrl_set_level", "rbmk_ctrl_set_color")
                : List.of();
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (!((Object) this instanceof RBMKManualControlBlockEntity rod)) return;
        if (event.name.equals("rbmk_ctrl_set_level")) {
            double target =
                    Math.clamp(CEControlQueries.number(event, ControlEvents.LEVEL) / 100D, 0D, 1D);
            rod.setTarget(target);
        } else if (event.name.equals("rbmk_ctrl_set_color")) {
            float value = CEControlQueries.number(event, ControlEvents.COLOR);
            if (value != (int) value || value < -1 || value >= RodGroup.VALUES.length) {
                throw new EndpointRefusalException(
                        ControlProblem.INVALID_COLOR, Float.toString(value));
            }
            RodGroup color = value == -1 ? null : RodGroup.VALUES[(int) value];
            rod.setGroup(color);
        }
    }

    @Inject(
            method = "meltdown()V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/sound/WorldSounds;machine(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private void leafia$smokeAfterMeltdown(
            CallbackInfo callback,
            @Local(name = "minX") int minX,
            @Local(name = "maxX") int maxX,
            @Local(name = "minZ") int minZ,
            @Local(name = "maxZ") int maxZ,
            @Local(name = "avgX") double centerX,
            @Local(name = "avgZ") double centerZ) {
        RBMKSmokeContent.afterMeltdown(
                (ServerLevel) level, worldPosition, minX, maxX, minZ, maxZ, centerX, centerZ);
    }

    @Shadow public double heat;

    @Shadow
    public abstract double maxHeat();

    @Shadow
    public abstract void meltdown();

    @Unique private int cursed$damage;
    @Unique private double cursed$lastHeat = 20;
    @Unique private double cursed$jumpHeight;
    @Unique private boolean cursed$falling;
    @Unique private float cursed$downwardSpeed;

    protected MixinBlockEntityRBMKBase(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Override
    public int cursed$damage() {
        return cursed$damage;
    }

    @Override
    public double cursed$jumpHeight() {
        return cursed$jumpHeight;
    }

    @Inject(method = "tickServer", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$overheat(CallbackInfo callback) {
        int before = cursed$damage;
        if (heat > maxHeat() && !MachineData.RBMK_DISABLE_MELTDOWNS.get()) {
            if (heat >= cursed$lastHeat || heat >= 2000) {
                int extra = (int) (Math.max(0, heat - 3000) / 2000);
                cursed$damage =
                        (int) Math.min(Integer.MAX_VALUE, (long) cursed$damage + INCREMENT + extra);
            }
        } else cursed$damage = Math.max(0, cursed$damage - 1);
        if (before != cursed$damage) markChanged();
        if (cursed$damage > LIMIT) {
            meltdown();
            callback.cancel();
            return;
        }
        cursed$lastHeat = heat;
        double previous = cursed$jumpHeight;
        cursed$jump((ServerLevel) getLevel());
        if (previous != cursed$jumpHeight) syncUnitsChanged(-1, SYNC_MASK);
    }

    @Unique
    private boolean cursed$surrounded(ServerLevel level, BlockPos position) {
        for (var direction : Direction.Plane.HORIZONTAL) {
            var state = ChunkUtil.blockStateIfLoaded(level, position.relative(direction));
            if (state == null
                    || !(state.getBlock() instanceof RBMKBlock)
                            && !(state.isSolidRender()
                                    && state.getRenderShape() == RenderShape.MODEL)) return false;
        }
        return true;
    }

    @Unique
    private void cursed$jump(ServerLevel level) {
        if (cursed$damage <= 0 && !cursed$falling && cursed$jumpHeight <= 0) return;
        var top = worldPosition;
        var block = level.getBlockState(worldPosition).getBlock();
        while (level.getBlockState(top.above()).getBlock() == block) top = top.above();
        if (!cursed$surrounded(level, worldPosition)
                || !cursed$surrounded(level, worldPosition.above())
                || !cursed$surrounded(level, top)) return;
        if (!cursed$falling) {
            if (cursed$damage > 0) {
                int chance =
                        level.getRandom().nextInt(Math.max(1, (LIMIT - cursed$damage) / 3 + 5));
                if (cursed$jumpHeight > 0 || chance == 0) {
                    if (cursed$jumpHeight == 0)
                        CursedRBMKEffects.jump(
                                level, worldPosition, 20 + level.getRandom().nextInt(10));
                    int amount = (int) (Math.pow(cursed$damage / (double) LIMIT, .5) * 100);
                    double change = amount * .0005D, limit = amount * .005D;
                    cursed$jumpHeight += change;
                    if (cursed$jumpHeight > limit) {
                        cursed$jumpHeight = limit;
                        cursed$falling = true;
                    }
                }
            } else cursed$falling = true;
        } else if (cursed$jumpHeight > 0) {
            cursed$downwardSpeed = cursed$downwardSpeed + 1 * .05F;
            cursed$jumpHeight = Math.max(cursed$jumpHeight - cursed$downwardSpeed, 0);
        } else {
            cursed$jumpHeight = 0;
            cursed$downwardSpeed = 0;
            cursed$falling = false;
            level.playSound(
                    null,
                    worldPosition.getX(),
                    worldPosition.getY() + 4,
                    worldPosition.getZ(),
                    CursedSounds.RBMK_LID.get(),
                    SoundSource.BLOCKS,
                    2,
                    1);
        }
    }

    @ModifyReturnValue(method = "syncUnitMask", at = @At("RETURN"), remap = false)
    private long cursed$motionMask(long mask) {
        return mask | SYNC_MASK;
    }

    @Inject(method = "writeSyncUnit", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$writeMotion(int unit, ByteBuf output, CallbackInfo callback) {
        if (unit == SYNC_UNIT) {
            output.writeDouble(cursed$jumpHeight);
            callback.cancel();
        }
    }

    @Inject(method = "readSyncUnit", at = @At("HEAD"), cancellable = true, remap = false)
    private void cursed$readMotion(int unit, ByteBuf input, CallbackInfo callback) {
        if (unit == SYNC_UNIT) {
            double height = input.readDouble();
            if (!Double.isFinite(height) || height < 0)
                throw new IllegalArgumentException("Invalid RBMK jump height");
            cursed$jumpHeight = height;
            callback.cancel();
        }
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void cursed$saveDamage(ValueOutput output, CallbackInfo callback) {
        output.putInt("leafia_damage", cursed$damage);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void cursed$loadDamage(ValueInput input, CallbackInfo callback) {
        cursed$damage = input.getIntOr("leafia_damage", 0);
        if (cursed$damage < 0)
            throw new IllegalArgumentException("Negative saved RBMK column damage");
    }
}
