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

import com.leafia.blockentity.machine.pwr.PWRControlBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRFuelBlockEntity;
import com.leafia.client.render.PWRBobbleFigure;
import com.leafia.client.render.RBMKSmokeRenderers;
import com.leafia.client.sound.PWRControlAudio;
import com.leafia.client.sound.PWRFuelAudio;

public final class PWRClient {
    private PWRClient() {}

    public static void initialize() {
        PWRControlBlockEntity.CLIENT_AUDIO = PWRControlAudio::new;
        PWRFuelBlockEntity.CLIENT_AUDIO = PWRFuelAudio::new;
        PWRBobbleFigure.register();
        PWRDebrisEffects.register();
        RBMKSmokeRenderers.initialize();
    }
}
