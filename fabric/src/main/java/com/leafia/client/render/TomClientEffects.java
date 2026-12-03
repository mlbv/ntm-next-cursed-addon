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

import com.hbm.handler.ImpactWorldHandler;
import com.hbm.util.GameTime;
import com.leafia.client.CursedClientLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public final class TomClientEffects {
    public static final class LevelState {
        private long lastTick = Long.MIN_VALUE;
        private int exposureTicks;
    }

    private TomClientEffects() {}

    public static void clear() {
        TomPostEffects.close();
    }

    public static void tick() {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null || client.player == null || client.isPaused()) return;
        var state = CursedClientLevel.of(level).leafia$tom();
        if (GameTime.ticks() == state.lastTick) return;
        state.lastTick = GameTime.ticks();
        boolean exposed =
                ImpactWorldHandler.getDustForClient(level) > 0
                        && level.canSeeSky(BlockPos.containing(client.player.getEyePosition()));
        state.exposureTicks = Mth.clamp(state.exposureTicks + (exposed ? 1 : -1), 0, 30);
    }

    public static int exposureTicks() {
        return CursedClientLevel.of(Minecraft.getInstance().level).leafia$tom().exposureTicks;
    }

    public static float intensity() {
        var level = Minecraft.getInstance().level;
        if (level == null) return 0;
        int exposure = CursedClientLevel.of(level).leafia$tom().exposureTicks;
        return ImpactWorldHandler.getDustForClient(level) * (exposure / 30F);
    }

    public static void applyFog(FogData fog, ClientLevel world, boolean ranges) {
        float factor = (float) (1 - Math.pow(intensity(), .1));
        if (ranges) {
            float start = factor * .75F + .25F, end = factor * .5F + .5F;
            fog.environmentalStart *= start;
            fog.environmentalEnd *= end;
            fog.renderDistanceStart *= start;
            fog.renderDistanceEnd *= end;
            fog.skyEnd *= end;
            fog.cloudEnd *= end;
            var payload = (TerrainFogPayload) ((java.lang.Object) (fog));
            if ((payload.leafia$flags() & TerrainExpFog.EXP) != 0)
                payload.leafia$payload(
                        Math.max((1 - factor) * 4, payload.leafia$density()),
                        payload.leafia$flags());
        }
        double fire =
                (1 - ImpactWorldHandler.getDustForClient(world))
                        * ImpactWorldHandler.getFireForClient(world);
        fog.color.x = (float) Mth.clamp(fog.color.x + fire * .7 / 1.5, 0, 1);
        fog.color.y = (float) Mth.clamp(fog.color.y + fire * .4 / 1.5, 0, 1);
        fog.color.z = (float) Mth.clamp(fog.color.z + fire * .1 / 1.5, 0, 1);
    }
}
