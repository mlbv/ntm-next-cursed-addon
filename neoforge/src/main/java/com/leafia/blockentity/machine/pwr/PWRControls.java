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

package com.leafia.blockentity.machine.pwr;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

public final class PWRControls {
    public record Group(String name, int count, double position, double demand, boolean equal) {}

    private PWRControls() {}

    public static boolean master(PWRComponentBlockEntity part, double value) {
        var payload = part.gathered();
        if (payload == null || payload.failureInProgress()) return false;
        payload.master(value);
        apply(part, null);
        return true;
    }

    public static boolean demand(PWRComponentBlockEntity part, String name, double value) {
        var payload = part.gathered();
        if (payload == null || payload.failureInProgress()) return false;
        boolean exists = payload.demands().containsKey(name);
        if (!exists && part.topology != null)
            for (long position : part.topology.controls()) {
                if (PWRComponentBlockEntity.loaded(
                                        (ServerLevel) part.getLevel(), BlockPos.of(position))
                                instanceof PWRControlBlockEntity control
                        && control.active()
                        && control.rodName().equals(name)) {
                    exists = true;
                    break;
                }
            }
        if (!exists) return false;
        payload.demand(name, value);
        apply(part, name);
        return true;
    }

    private static void apply(PWRComponentBlockEntity part, @Nullable String name) {
        var payload = part.gathered();
        if (payload == null || part.topology == null) return;
        for (long position : part.topology.controls())
            if (PWRComponentBlockEntity.loaded((ServerLevel) part.getLevel(), BlockPos.of(position))
                            instanceof PWRControlBlockEntity control
                    && control.active()
                    && (name == null || name.equals(control.rodName())))
                control.target(payload.target(control.rodName()));
    }

    public static List<Group> groups(PWRComponentBlockEntity part) {
        var payload = part.gathered();
        if (payload == null || part.topology == null) return List.of();
        var positions = new TreeMap<String, ArrayList<Double>>();
        for (long position : part.topology.controls())
            if (PWRComponentBlockEntity.loaded((ServerLevel) part.getLevel(), BlockPos.of(position))
                            instanceof PWRControlBlockEntity control
                    && control.active())
                positions
                        .computeIfAbsent(control.rodName(), unused -> new ArrayList<>())
                        .add(control.pwrControlPosition());
        var result = new ArrayList<Group>(positions.size());
        var demands = payload.demands();
        for (var entry : positions.entrySet()) {
            double sum = 0, first = entry.getValue().getFirst();
            boolean equal = true;
            for (double position : entry.getValue()) {
                sum += position;
                if (position != first) equal = false;
            }
            result.add(
                    new Group(
                            entry.getKey(),
                            entry.getValue().size(),
                            sum / entry.getValue().size(),
                            demands.getOrDefault(entry.getKey(), 0D),
                            equal));
        }
        return List.copyOf(result);
    }
}
