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

package com.leafia.saveddata;

import com.leafia.handler.fallout.FalloutDeposition;
import com.leafia.handler.fallout.FalloutField;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class FalloutSavedData extends SavedData {
    public static final Codec<FalloutSavedData> CODEC =
            FalloutField.CODEC
                    .listOf()
                    .fieldOf("fields")
                    .xmap(FalloutSavedData::new, FalloutSavedData::fields)
                    .codec();
    public static final SavedDataType<FalloutSavedData> TYPE =
            new SavedDataType<>(
                    Identifier.parse("leafia:fallout_fields"), FalloutSavedData::new, CODEC, null);
    private final ArrayList<Entry> fields = new ArrayList<>();
    private int syncTicks;

    public FalloutSavedData() {}

    private FalloutSavedData(List<FalloutField> saved) {
        for (var field : saved) fields.add(new Entry(field));
    }

    public List<FalloutField> fields() {
        var snapshot = new ArrayList<FalloutField>(fields.size());
        for (var field : fields) snapshot.add(field.snapshot());
        return List.copyOf(snapshot);
    }

    public void add(FalloutField field) {
        fields.add(new Entry(field));
        setDirty();
        syncTicks = 200;
    }

    public boolean expireCovering(double x, double z) {
        boolean changed =
                fields.removeIf(field -> Math.hypot(field.x - x, field.z - z) <= field.radius);
        if (changed) {
            setDirty();
            syncTicks = 200;
        }
        return changed;
    }

    public boolean tick(ServerLevel level) {
        boolean removed = false;
        if (!fields.isEmpty()) {
            setDirty();
            var visited = new LongOpenHashSet();
            var random = level.getRandom();
            for (int i = 0; i < fields.size(); ) {
                var field = fields.get(i);
                field.elapsed++;
                double lifetime = 600 + field.radius / 100 * (12000 * 10);
                if (field.elapsed > lifetime) {
                    fields.remove(i);
                    removed = true;
                } else {
                    i++;
                    if (random.nextInt(50) <= field.elapsed / lifetime * 10) {
                        FalloutDeposition.deposit(
                                level, field.x, field.z, field.radius, visited, random);
                    }
                }
            }
        }
        if (removed) syncTicks = 200;
        return ++syncTicks >= 200;
    }

    public void synchronizedNow() {
        syncTicks = 0;
    }

    private static final class Entry {
        final double x, z, radius;
        long elapsed;

        Entry(FalloutField field) {
            x = field.x();
            z = field.z();
            radius = field.radius();
            elapsed = field.elapsed();
        }

        FalloutField snapshot() {
            return new FalloutField(x, z, radius, elapsed);
        }
    }
}
