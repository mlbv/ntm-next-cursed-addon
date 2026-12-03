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

package com.leafia.client;

import com.leafia.client.render.DfcClientEffects;
import com.leafia.client.render.NullApparitions;
import com.leafia.client.render.TomClientEffects;
import com.leafia.client.render.TurbineHighlights;
import com.leafia.client.sound.AMRifleAudio;
import net.minecraft.client.multiplayer.ClientLevel;

public interface CursedClientLevel {
    static CursedClientLevel of(ClientLevel level) {
        return ((com.leafia.client.CursedClientLevel) (level));
    }

    FalloutFieldsClient.LevelState leafia$fallout();

    DigammaClientEffects.LevelState leafia$digamma();

    SeismicPresentation.LevelState leafia$seismic();

    RBMKJumpEffects.LevelState leafia$rbmkJumps();

    DfcClientEffects.LevelState leafia$dfc();

    NullApparitions.LevelState leafia$apparitions();

    TomClientEffects.LevelState leafia$tom();

    TurbineHighlights.LevelState leafia$turbineHighlights();

    AMRifleAudio.LevelState leafia$amRifleFans();
}
