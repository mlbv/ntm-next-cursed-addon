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

import com.leafia.client.render.DfcCameraEffects;
import com.leafia.packet.MeteorShakePayload;
import net.minecraft.world.phys.Vec3;

public final class MeteorShakeClient {
    private MeteorShakeClient() {}

    public static void receive(MeteorShakePayload payload) {
        Vec3 at = Vec3.atCenterOf(payload.position);
        if (payload.impact) {
            DfcCameraEffects.sourceShake(at, true, 250, 12, 2, 4, 2.5F, 32, 16);
            DfcCameraEffects.sourceShake(at, false, 250, 12, 2, 8, 5, 64, 16);
        } else {
            DfcCameraEffects.sourceShake(at, true, 200, 2, 2, 4, 1.25F, 32, 16);
        }
    }
}
