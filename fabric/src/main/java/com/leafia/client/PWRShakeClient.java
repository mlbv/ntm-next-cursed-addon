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

import com.leafia.blockentity.machine.pwr.PWRShakePreset;
import com.leafia.client.render.DfcCameraEffects;
import com.leafia.packet.PWRShakePayload;
import net.minecraft.world.phys.Vec3;

public final class PWRShakeClient {
    private PWRShakeClient() {}

    public static void receive(PWRShakePayload payload) {
        var source = PWRShakePreset.source(payload.size, payload.toughness, payload.far);
        DfcCameraEffects.sourceShake(
                Vec3.atCenterOf(payload.position),
                true,
                source.range(),
                source.intensity(),
                source.curve(),
                source.speed(),
                source.duration(),
                source.blurDulling(),
                source.bloomDulling());
    }
}
