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

import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

public final class SeismicWorldData extends SavedData {
    public static final SavedDataType<SeismicWorldData> TYPE =
            new SavedDataType<>(
                    Identifier.parse("leafia:seismic"),
                    () -> new SeismicWorldData(0),
                    Codec.FLOAT
                            .fieldOf("seismic")
                            .codec()
                            .xmap(SeismicWorldData::new, SeismicWorldData::value),
                    null);
    private float seismic;

    private SeismicWorldData(float value) {
        seismic = value;
    }

    public static SeismicWorldData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public static @Nullable SeismicWorldData existing(ServerLevel level) {
        return level.getDataStorage().get(TYPE);
    }

    public float value() {
        return seismic;
    }

    public void value(float value) {
        if (Float.compare(seismic, value) != 0) {
            seismic = value;
            setDirty();
        }
    }

    public void settle(boolean fire) {
        value(fire ? 1 : Math.max(0, seismic - 1F / 9600000F));
    }
}
