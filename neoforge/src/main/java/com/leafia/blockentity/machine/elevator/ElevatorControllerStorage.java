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

package com.leafia.blockentity.machine.elevator;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.OptionalDouble;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class ElevatorControllerStorage {
    private ElevatorControllerStorage() {}

    public static void save(ValueOutput output, ElevatorController state) {
        output.putString("chip", state.chip.name());
        output.putInt("floor", state.floor);
        output.putInt("park", state.parkFloor);
        output.putInt("arrow", state.arrow);
        output.putInt("started", state.timeSinceStart);
        output.putBoolean("down", state.down);
        output.putBoolean("open", state.doorOpen);
        output.putBoolean("braking", state.braking);
        state.targetHeight.ifPresent(height -> output.putDouble("target", height));
        output.putFloat("inner", state.innerDoor);
        output.putFloat("outer", state.outerDoor);
        output.putFloat("inner_level", state.innerLevel);
        output.putFloat("outer_level", state.outerLevel);
        output.putInt("bell", state.bellTimer);
        output.putInt("open_delay", state.doorOpenTimer);
        output.putInt("ping_delay", state.pingpongTimer);
        output.putInt("cooldown", state.cooldown);
        output.putInt("close_delay", state.closeTimer);
        output.putInt("move_delay", state.moveCooldown);
        output.putBoolean("closing", state.closing);
        output.putBoolean("dinged", state.dinged);
        output.putBoolean("should_open", state.shouldOpen);
        output.putBoolean("route_stopped", state.routeStopped);
        output.store("requests", Codec.INT.listOf(), List.copyOf(state.requests));
    }

    public static void load(ValueInput input, ElevatorController state) {
        state.chip = ElevatorController.Chip.valueOf(input.getStringOr("chip", "S6"));
        state.floor = input.getIntOr("floor", 1);
        state.parkFloor = input.getIntOr("park", 1);
        state.arrow = input.getIntOr("arrow", 1);
        state.timeSinceStart = input.getIntOr("started", 0);
        state.down = input.getBooleanOr("down", false);
        state.doorOpen = input.getBooleanOr("open", false);
        state.braking = input.getBooleanOr("braking", false);
        var target = input.read("target", Codec.DOUBLE);
        state.targetHeight =
                target.isPresent() ? OptionalDouble.of(target.get()) : OptionalDouble.empty();
        state.innerDoor = input.getFloatOr("inner", 0);
        state.outerDoor = input.getFloatOr("outer", 0);
        state.innerLevel = input.getFloatOr("inner_level", 0);
        state.outerLevel = input.getFloatOr("outer_level", 0);
        state.bellTimer = input.getIntOr("bell", 0);
        state.doorOpenTimer = input.getIntOr("open_delay", 0);
        state.pingpongTimer = input.getIntOr("ping_delay", 0);
        state.cooldown = input.getIntOr("cooldown", 0);
        state.closeTimer = input.getIntOr("close_delay", 0);
        state.moveCooldown = input.getIntOr("move_delay", 0);
        state.closing = input.getBooleanOr("closing", false);
        state.dinged = input.getBooleanOr("dinged", false);
        state.shouldOpen = input.getBooleanOr("should_open", false);
        state.routeStopped = input.getBooleanOr("route_stopped", false);
        state.requests.clear();
        state.requests.addAll(input.read("requests", Codec.INT.listOf()).orElseGet(List::of));
    }
}
