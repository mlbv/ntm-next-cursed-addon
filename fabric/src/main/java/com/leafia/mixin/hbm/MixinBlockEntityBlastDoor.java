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

import com.hbm.blockentity.door.BlastDoorBlockEntity;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEventSystem;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.types.DataValueFloat;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlastDoorBlockEntity.class)
public abstract class MixinBlockEntityBlastDoor implements BlockEntityControllable {
    @Unique private int leafia$reportedState;

    @Override
    public List<String> getInEvents() {
        return List.of("door_toggle");
    }

    @Override
    public List<String> getOutEvents() {
        return List.of("door_open_state");
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        if (event.name.equals("door_toggle"))
            ((BlastDoorBlockEntity) (Object) this).requestToggle(null);
    }

    @Unique
    private int leafia$eventState() {
        var door = (BlastDoorBlockEntity) (Object) this;
        return switch (door.phase) {
            case BlastDoorBlockEntity.SEALED -> 0;
            case BlastDoorBlockEntity.RETRACTED -> 1;
            case BlastDoorBlockEntity.TRAVELLING -> door.retracting ? 3 : 2;
            default -> throw new IllegalStateException("Invalid blast-door phase " + door.phase);
        };
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$loaded(ValueInput input, CallbackInfo ci) {
        leafia$reportedState = leafia$eventState();
    }

    @Inject(
            method = {"beginOpening", "beginClosing", "tickServer"},
            at = @At("TAIL"))
    private void leafia$changed(CallbackInfo ci) {
        var door = (BlastDoorBlockEntity) (Object) this;
        int state = leafia$eventState();
        if (!(door.getLevel() instanceof ServerLevel level) || state == leafia$reportedState)
            return;
        leafia$reportedState = state;
        ControlEventSystem.get(level)
                .broadcastToSubscribed(
                        this,
                        ControlEvent.newEvent("door_open_state")
                                .set(ControlEvents.STATE, new DataValueFloat(state)));
    }
}
