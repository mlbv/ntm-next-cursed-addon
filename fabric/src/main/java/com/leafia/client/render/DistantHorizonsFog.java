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

package com.leafia.client.render;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiFogFalloff;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiHeightFogMixMode;
import com.seibel.distanthorizons.api.methods.events.DhApiEventRegister;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeFogRenderEvent;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiCancelableEventParam;
import java.awt.Color;
import net.minecraft.client.Minecraft;

public final class DistantHorizonsFog extends DhApiBeforeFogRenderEvent {
    public static void install() {
        var result =
                DhApiEventRegister.on(DhApiBeforeFogRenderEvent.class, new DistantHorizonsFog());
        if (!result.success) throw new IllegalStateException(result.message);
    }

    @Override
    public void beforeRender(DhApiCancelableEventParam<EventParam> event) {
        if (!TerrainExpFog.fogEnabled) return;
        var mc = Minecraft.getInstance();
        var frame = mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState.fogData;
        TerrainFogPayload payload = ((com.leafia.client.render.TerrainFogPayload) (frame));
        float density = payload.leafia$density();
        if (density <= 0F || (payload.leafia$flags() & TerrainExpFog.DARKNESS) != 0) return;

        var fog = event.value.getFogRenderParam();
        fog.setFogColor(new Color(frame.color.x, frame.color.y, frame.color.z));
        fog.setHeightFogMixingMode(EDhApiHeightFogMixMode.SPHERICAL);
        fog.setFarFogFalloff(EDhApiFogFalloff.EXPONENTIAL);
        fog.setFarFogStartPercent(0F);
        fog.setFarFogEndPercent(1F);
        fog.setFarFogMinThickness(0F);
        fog.setFarFogMaxThickness(1F);
        fog.setFarFogDensity(
                density * DhApi.Delayed.configs.graphics().chunkRenderDistance().getValue() * 16F);
    }
}
