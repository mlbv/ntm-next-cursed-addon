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

import com.hbm.blockentity.machine.rbmk.RBMKCraneConsoleBlockEntity;
import com.hbm.extprop.PlayerState;
import com.hbm.handler.CraneKey;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueFloat;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RBMKCraneConsoleBlockEntity.class)
public abstract class MixinBlockEntityCraneConsole implements BlockEntityControllable {
    @Unique private static final int LEAFIA_STEP_TICKS = 20;
    @Unique private static final double LEAFIA_STEP_SPEED = .05D;
    @Unique private int leafia$pending;
    @Unique private int leafia$direction;
    @Unique private int leafia$remaining;
    @Unique private int leafia$nativeKeys;
    @Unique private double leafia$beforeProgress;
    @Unique private boolean leafia$beforeLoading;

    @Shadow(remap = false)
    private boolean liftRequested;

    @Override
    public List<String> getInEvents() {
        return List.of("rbmk_crane_move", "rbmk_crane_load");
    }

    @Override
    public List<String> getOutEvents() {
        return List.of("rbmk_crane_move", "rbmk_crane_load");
    }

    @Override
    public Map<String, DataValue> getQueryData() {
        RBMKCraneConsoleBlockEntity crane = (RBMKCraneConsoleBlockEntity) (Object) this;
        return crane.rigged
                ? Map.of(
                        "posX",
                        new DataValueFloat((float) -crane.hookLeft),
                        "posY",
                        new DataValueFloat((float) crane.hookFront))
                : Map.of();
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        RBMKCraneConsoleBlockEntity crane = (RBMKCraneConsoleBlockEntity) (Object) this;
        if (!crane.rigged || crane.isLifting()) return;
        if (event.name.equals("rbmk_crane_move")) {
            int direction =
                    (event.get(ControlEvents.UP).value() ? 1 : 0)
                            | (event.get(ControlEvents.DOWN).value() ? 2 : 0)
                            | (event.get(ControlEvents.LEFT).value() ? 4 : 0)
                            | (event.get(ControlEvents.RIGHT).value() ? 8 : 0);
            direction = leafia$normalize(direction);
            if (leafia$pending != direction) {
                leafia$pending = direction;
                crane.markChanged();
            }
            leafia$broadcastMove(direction);
        } else if (event.name.equals("rbmk_crane_load") && !liftRequested) {
            crane.requestLift();
            crane.markChanged();
        }
    }

    @Unique
    private static int leafia$normalize(int direction) {
        if ((direction & 3) == 3) direction &= ~3;
        if ((direction & 12) == 12) direction &= ~12;
        return direction;
    }

    @Inject(method = "steer", at = @At("HEAD"))
    private void leafia$readControls(boolean client, CallbackInfo ci) {
        leafia$nativeKeys = 0;
    }

    @WrapOperation(
            method = "steer",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/extprop/PlayerState;held(Lcom/hbm/handler/CraneKey;)Z"))
    private boolean leafia$nativeControl(
            PlayerState player, CraneKey key, Operation<Boolean> original) {
        boolean pressed = original.call(player, key);
        if (pressed)
            leafia$nativeKeys |=
                    switch (key) {
                        case UP -> 1;
                        case DOWN -> 2;
                        case LEFT -> 4;
                        case RIGHT -> 8;
                        case LOAD -> 16;
                    };
        return pressed;
    }

    @Inject(method = "steer", at = @At("TAIL"))
    private void leafia$advanceRemote(boolean client, CallbackInfo ci) {
        if (client) return;
        RBMKCraneConsoleBlockEntity crane = (RBMKCraneConsoleBlockEntity) (Object) this;
        boolean changed = false;
        if (leafia$nativeKeys != 0 || !crane.rigged || crane.isLifting() || liftRequested) {
            changed = leafia$pending != 0 || leafia$direction != 0 || leafia$remaining != 0;
            leafia$pending = leafia$direction = leafia$remaining = 0;
            leafia$broadcastMove(leafia$normalize(leafia$nativeKeys & 15));
        } else {
            if (leafia$remaining == 0 && leafia$pending != 0) {
                leafia$direction = leafia$pending;
                leafia$pending = 0;
                leafia$remaining = LEAFIA_STEP_TICKS;
            }
            if (leafia$remaining > 0) {
                int front = (leafia$direction & 1) - ((leafia$direction & 2) >> 1);
                int left = ((leafia$direction & 4) >> 2) - ((leafia$direction & 8) >> 3);
                crane.hbm$syncSet$RBMKCraneConsoleBlockEntity$hookFront(
                        Math.clamp(
                                crane.hookFront + front * LEAFIA_STEP_SPEED,
                                -crane.spanBack,
                                crane.spanFront));
                crane.hbm$syncSet$RBMKCraneConsoleBlockEntity$hookLeft(
                        Math.clamp(
                                crane.hookLeft + left * LEAFIA_STEP_SPEED,
                                -crane.spanRight,
                                crane.spanLeft));
                crane.tiltFront = front * 30;
                crane.tiltLeft = left * 30;
                if (--leafia$remaining == 0) leafia$direction = 0;
                changed = true;
            }
        }
        if (changed) crane.markChanged();
    }

    @Unique
    private void leafia$broadcastMove(int direction) {
        if (direction == 0) return;
        ControlEventSystem.get(getControlWorld())
                .broadcastToSubscribed(
                        this,
                        ControlEvent.newEvent("rbmk_crane_move")
                                .set(ControlEvents.UP, new DataValueBoolean((direction & 1) != 0))
                                .set(ControlEvents.DOWN, new DataValueBoolean((direction & 2) != 0))
                                .set(ControlEvents.LEFT, new DataValueBoolean((direction & 4) != 0))
                                .set(
                                        ControlEvents.RIGHT,
                                        new DataValueBoolean((direction & 8) != 0)));
    }

    @Inject(method = "tickServer", at = @At("HEAD"))
    private void leafia$beforeTick(CallbackInfo ci) {
        leafia$beforeProgress = ((RBMKCraneConsoleBlockEntity) (Object) this).lift;
        leafia$beforeLoading = liftRequested;
    }

    @Inject(
            method = "tickServer",
            at =
                    @At(
                            value = "FIELD",
                            target =
                                    "Lcom/hbm/blockentity/machine/rbmk/RBMKCraneConsoleBlockEntity;liftRequested:Z",
                            opcode = Opcodes.PUTFIELD,
                            shift = At.Shift.AFTER))
    private void leafia$loadFinished(CallbackInfo ci) {
        ControlEventSystem.get(getControlWorld())
                .broadcastToSubscribed(this, ControlEvent.newEvent("rbmk_crane_load"));
    }

    @Inject(method = "tickServer", at = @At("TAIL"))
    private void leafia$afterTick(CallbackInfo ci) {
        RBMKCraneConsoleBlockEntity crane = (RBMKCraneConsoleBlockEntity) (Object) this;
        if (leafia$beforeProgress != crane.lift || leafia$beforeLoading != liftRequested)
            crane.markChanged();
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$loaded(ValueInput input, CallbackInfo ci) {
        leafia$pending = input.getIntOr("leafiaCranePending", 0);
        leafia$direction = input.getIntOr("leafiaCraneDirection", 0);
        leafia$remaining = input.getIntOr("leafiaCraneRemaining", 0);
        if (leafia$pending != leafia$normalize(leafia$pending)
                || (leafia$pending & ~15) != 0
                || leafia$direction != leafia$normalize(leafia$direction)
                || (leafia$direction & ~15) != 0
                || leafia$remaining < 0
                || leafia$remaining > LEAFIA_STEP_TICKS
                || (leafia$remaining == 0) != (leafia$direction == 0))
            throw new IllegalArgumentException("Invalid remote crane step");
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void leafia$saved(ValueOutput output, CallbackInfo ci) {
        output.putInt("leafiaCranePending", leafia$pending);
        output.putInt("leafiaCraneDirection", leafia$direction);
        output.putInt("leafiaCraneRemaining", leafia$remaining);
    }
}
