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

import com.hbm.handler.radio.RadioChannel;
import com.hbm.handler.radio.RadioSignal;
import com.hbm.handler.radio.RadioSystem;
import com.leafia.control.ic10.IC10Host;
import com.leafia.control.ic10.ScriptValue;
import com.leafia.control.ic10.ScriptValueConversions;
import com.leafia.control.types.DataValue;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public final class PanelIC10Host implements IC10Host {
    private final Control control;

    public PanelIC10Host(Control control) {
        this.control = control;
    }

    @Override
    public @Nullable PanelStateLedger stateLedger() {
        return control.panel.stateLedger();
    }

    @Override
    public double random() {
        return control.panel.parent.getControlWorld().getRandom().nextDouble();
    }

    @Override
    public @Nullable ScriptValue radioListen(String frequency) {
        RadioChannel channel = RadioSystem.read(control.panel.parent.getControlWorld(), frequency);
        if (channel == null) return null;
        return switch (channel.signal()) {
            case RadioSignal.Text text -> ScriptValue.text(text.text());
            case RadioSignal.Char character -> ScriptValue.text(character.text());
            case RadioSignal.Int32 number -> ScriptValue.integral(number.value());
            case RadioSignal.Int64 number -> ScriptValue.integral(number.value());
            case RadioSignal.Decimal number -> ScriptValue.decimal(number.value());
            case RadioSignal.Value raw ->
                    switch (raw.value()) {
                        case String text -> ScriptValue.text(text);
                        case Character character -> ScriptValue.text(character.toString());
                        case Byte number -> ScriptValue.integral(number.longValue());
                        case Short number -> ScriptValue.integral(number.longValue());
                        case Integer number -> ScriptValue.integral(number.longValue());
                        case Long number -> ScriptValue.integral(number);
                        case Float number -> ScriptValue.decimal(number.doubleValue());
                        case Double number -> ScriptValue.decimal(number);
                        case null -> null;
                        case Object unsupported ->
                                throw new PanelFormatException(
                                        "Unsupported RTTY signal type: "
                                                + unsupported.getClass().getName());
                    };
        };
    }

    @Override
    public void radioBroadcast(String frequency, ScriptValue value) {
        switch (value) {
            case ScriptValue.Integral number ->
                    RadioSystem.send(
                            control.panel.parent.getControlWorld(), frequency, number.value());
            case ScriptValue.Decimal number ->
                    RadioSystem.send(
                            control.panel.parent.getControlWorld(), frequency, number.value());
            case ScriptValue.Text text ->
                    RadioSystem.send(
                            control.panel.parent.getControlWorld(), frequency, text.value());
            case ScriptValue.Panel _ ->
                    throw new PanelFormatException(
                            "Radio output requires an explicit numeric or text conversion");
        }
    }

    @Override
    public DataValue local(String name) {
        return control.getVar(name);
    }

    @Override
    public DataValue global(String name) {
        return control.getGlobalVar(name);
    }

    @Override
    public void local(String name, DataValue value) {
        if (control.vars.containsKey(name)) control.setVariableDynamic(name, value);
        else control.addCustomVariable(name, value);
    }

    @Override
    public void global(String name, DataValue value) {
        control.panel.setVar(name, value);
    }

    @Override
    public @Nullable DataValue query(String link, String property) {
        if (!control.taggedLinks.containsKey(link)) return null;
        ControlProvider target =
                ControlEventSystem.get(control.panel.parent.getControlWorld())
                        .getControllable(control.taggedLinks.get(link));
        return target == null ? null : target.getQueryData().get(property);
    }

    @Override
    public Iterable<Map<String, DataValue>> linkedQueryData() {
        ControlEventSystem system = ControlEventSystem.get(control.panel.parent.getControlWorld());
        ArrayList<Map<String, DataValue>> data = new ArrayList<>(control.taggedLinks.size());
        for (BlockPos position : control.taggedLinks.values()) {
            ControlProvider target = system.getControllable(position);
            if (target != null) data.add(target.getQueryData());
        }
        return data;
    }

    @Override
    public void print(String prefix, ScriptValue value) {
        Component message =
                Component.literal(prefix + ": ")
                        .withStyle(ChatFormatting.GREEN)
                        .append(
                                Component.literal(ScriptValueConversions.printedValue(value))
                                        .withStyle(ChatFormatting.RESET));
        for (ServerPlayer player :
                control.panel
                        .parent
                        .getControlWorld()
                        .getEntitiesOfClass(
                                ServerPlayer.class,
                                new AABB(control.panel.parent.getControlPos()).inflate(1.25),
                                EntitySelector.ENTITY_STILL_ALIVE)) {
            player.sendSystemMessage(message);
        }
    }
}
