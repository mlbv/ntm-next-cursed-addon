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

package com.leafia.control;

import com.leafia.control.types.*;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueBoolean;
import com.leafia.control.types.DataValueEnum;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;

public final class ControlEvents {
    public static final EventKey<DataValueBoolean> IS_ON = bool("isOn"),
            IS_BLACKLIST_FILTER = bool("isBlacklistFilter", true),
            PLAYERS = bool("players"),
            PASSIVE = bool("passive"),
            HOSTILE = bool("hostile", true),
            MACHINES = bool("machines", true),
            IS_SNEAKING = bool("isSneaking"),
            UP = bool("up"),
            DOWN = bool("down"),
            LEFT = bool("left"),
            RIGHT = bool("right"),
            IS_POWERED = bool("isPowered"),
            IS_WEAKLY_POWERED = bool("isWeaklyPowered"),
            IS_STRONGLY_POWERED = bool("isStronglyPowered");
    public static final EventKey<DataValueFloat> TIME = number("time"),
            STATE = number("state"),
            PASSCODE = number("passcode"),
            MODE = number("mode"),
            COLOR = number("color"),
            LEVEL = number("level"),
            POWER = number("power"),
            WEAK = number("weak"),
            STRONG = number("strong"),
            SIZE = number("size"),
            PU = number("pu"),
            PRIORITY = number("priority", 2),
            HEAT_PER_TICK = number("heatPerTick"),
            FROM_INDEX = number("from index"),
            TO_INDEX = number("to index");
    public static final EventKey<DataValueFloat> BOOSTER_ACTIVE = number("active");
    public static final EventKey<DataValueFloat> TORCH_IS_ON = number("isOn"),
            PULSER_ACTIVE = number("active"),
            PULSER_CHARGE = number("charge");
    public static final EventKey<DataValueBoolean> TURRET_IS_ON = bool("isOn", true);
    public static final EventKey<DataValueString> NAME = text("name"),
            CODE = text("code"),
            TAG = text("tag");
    public static final EventKey<DataValue> VALUE =
            new EventKey<>("value", ValueType.ANY, new DataValueString(""));
    public static final EventKey<DataValueEnum<Direction>> FACING =
            new EventKey<>(
                    "facing",
                    ValueType.enumeration(Direction.class),
                    new DataValueEnum<>(Direction.NORTH));

    private static final Map<String, Definition> DEFINITIONS = definitions();

    private ControlEvents() {}

    public record Definition(String name, List<EventKey<?>> fields) {
        public Definition {
            fields = List.copyOf(fields);
        }

        public EventKey<?> field(String name) {
            for (var field : fields) if (field.name().equals(name)) return field;
            return switch (name) {
                case "tag" -> TAG;
                case "from index" -> FROM_INDEX;
                case "to index" -> TO_INDEX;
                default ->
                        throw new PanelFormatException(
                                "Unknown field " + name + " in event " + this.name);
            };
        }
    }

    public static Definition definition(String name) {
        var definition = DEFINITIONS.get(name);
        if (definition == null) throw new PanelFormatException("Unknown control event: " + name);
        return definition;
    }

    public static List<String> names() {
        return List.copyOf(DEFINITIONS.keySet());
    }

    private static Map<String, Definition> definitions() {
        Map<String, Definition> events = new LinkedHashMap<>();
        define(events, "tick", TIME);
        define(events, "door_open_state", STATE);
        define(events, "door_toggle", PASSCODE);
        define(events, "turret_set_target", PLAYERS, PASSIVE, HOSTILE, MACHINES);
        define(events, "turret_switch", TURRET_IS_ON, IS_BLACKLIST_FILTER);
        define(events, "lever_toggle", IS_ON);
        define(events, "spinny_light_power", IS_ON);
        define(events, "siren_set_state", IS_ON);
        define(events, "tank_set_mode", MODE);
        define(events, "rbmk_ctrl_set_color", COLOR);
        define(events, "rbmk_ctrl_set_level", LEVEL);
        define(events, "rbmk_crane_move", UP, DOWN, LEFT, RIGHT);
        define(events, "rbmk_crane_load");
        define(events, "ctrl_press", IS_SNEAKING);
        define(
                events,
                "redstone_input",
                FACING,
                POWER,
                WEAK,
                STRONG,
                IS_POWERED,
                IS_WEAKLY_POWERED,
                IS_STRONGLY_POWERED);
        define(events, "initialize");
        define(events, "set_booster_level", LEVEL);
        define(events, "set_booster_active", BOOSTER_ACTIVE);
        define(events, "set_absorber_level", LEVEL);
        define(events, "set_stabilizer_level", LEVEL);
        define(events, "torch_set_state", TORCH_IS_ON);
        define(events, "pwr_ctrl_set_level", LEVEL);
        define(events, "lftr_ctrl_set_level", LEVEL);
        define(events, "pwr_computer_set_master", LEVEL);
        define(events, "pwr_computer_set_level", NAME, LEVEL);
        define(events, "set_pump_buffer", SIZE);
        define(events, "set_pump_pressure", PU);
        define(events, "set_pump_priority", PRIORITY);
        define(events, "zirnox_ctrl_set_level", LEVEL);
        define(events, "setGlobalVar", NAME, VALUE);
        define(events, "setIOMode", MODE);
        define(events, "heater_set", HEAT_PER_TICK);
        define(events, "burner_set", IS_ON);
        define(events, "set_pulser_active", PULSER_ACTIVE, CODE);
        define(events, "set_pulser_detonation", PULSER_CHARGE, CODE);
        return Collections.unmodifiableMap(events);
    }

    private static void define(Map<String, Definition> events, String name, EventKey<?>... fields) {
        if (events.put(name, new Definition(name, List.of(fields))) != null)
            throw new IllegalStateException("Duplicate event: " + name);
    }

    private static EventKey<DataValueFloat> number(String name) {
        return number(name, 0);
    }

    private static EventKey<DataValueFloat> number(String name, float initial) {
        return new EventKey<>(name, ValueType.NUMBER, new DataValueFloat(initial));
    }

    private static EventKey<DataValueBoolean> bool(String name) {
        return bool(name, false);
    }

    private static EventKey<DataValueBoolean> bool(String name, boolean initial) {
        return new EventKey<>(name, ValueType.BOOLEAN, new DataValueBoolean(initial));
    }

    private static EventKey<DataValueString> text(String name) {
        return new EventKey<>(name, ValueType.STRING, new DataValueString(""));
    }
}
