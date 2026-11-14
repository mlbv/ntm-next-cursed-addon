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

import com.hbm.entity.effect.CloudFleijaRainbowEntity;
import com.hbm.util.GameTime;
import com.leafia.entity.effect.DfcRainbowCloud;
import com.leafia.entity.effect.FolkvangrCloud;
import java.util.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.Entity;

public record DfcCloudSnapshot(List<Draw> draws) {
    public enum Material {
        OPAQUE_CULL,
        OPAQUE,
        ADDITIVE_CULL,
        ADDITIVE
    }

    public record Draw(
            float scale, int color, Material material, float r, float g, float b, float a) {
        Draw(float scale, int color, Material material) {
            this(
                    scale,
                    color,
                    material,
                    ARGB.redFloat(color),
                    ARGB.greenFloat(color),
                    ARGB.blueFloat(color),
                    ARGB.alphaFloat(color));
        }

        static Draw rgba(float scale, float r, float g, float b, float a, Material material) {
            return new Draw(scale, ARGB.colorFromFloat(a, r, g, b), material, r, g, b, a);
        }
    }

    public static DfcCloudSnapshot extract(Entity entity, float partial) {
        var cloud = (FolkvangrCloud) entity;
        float scale = cloud.dfc$scale() + partial * cloud.dfc$tickrate();
        var draws = new ArrayList<Draw>();
        if (entity instanceof CloudFleijaRainbowEntity) {
            synchronized (entity) {
                var rainbow = (DfcRainbowCloud) entity;
                long tick = GameTime.ticks();
                int layer = 0;
                draws.add(
                        new Draw(
                                scale * .5F,
                                rainbow.dfc$renderColor(tick, layer++),
                                Material.OPAQUE_CULL));
                for (float i = .6F; i <= 1; i += .1F)
                    draws.add(
                            new Draw(
                                    scale * i,
                                    rainbow.dfc$renderColor(tick, layer++),
                                    Material.ADDITIVE_CULL));
            }
        } else {
            float alpha = 1;
            if (cloud.dfc$finished()) {
                double elapsed = Math.max(0, cloud.dfc$finishTicks() - 1) + partial,
                        ratio = Math.clamp(elapsed / (10 + Math.sqrt(cloud.dfc$radius())), 0, 1),
                        shrink = ratio == 0 ? 1 : 1 - Math.pow(2, 10 * ratio - 10);
                alpha = (float) Math.pow(1 - Math.clamp(elapsed / 20, 0, 1), 2);
                draws.add(
                        Draw.rgba(
                                scale * (float) shrink,
                                (float)
                                        (Math.pow(.20, 1 - Math.pow(alpha, 2) * .75)
                                                * Math.pow(alpha, 2)),
                                (float)
                                        (Math.pow(.92F, 1 - Math.pow(alpha, 2) * .75)
                                                * Math.pow(alpha, 2)),
                                (float)
                                        (Math.pow(.83F, 1 - Math.pow(alpha, 2) * .75)
                                                * Math.pow(alpha, 2)),
                                1,
                                Material.OPAQUE));
            } else
                draws.add(
                        Draw.rgba(
                                scale,
                                (float) Math.pow(.20, .25),
                                (float) Math.pow(.92F, .25),
                                (float) Math.pow(.83F, .25),
                                1,
                                Material.OPAQUE));
            for (int i = 1; i <= 3; i++)
                draws.add(
                        Draw.rgba(
                                scale * (1 + i * .1F),
                                .20F,
                                .92F,
                                .83F,
                                (float) Math.pow(1 - i / 3F, 1.5) * alpha,
                                Material.ADDITIVE));
            if (alpha >= 1)
                draws.add(
                        Draw.rgba(
                                scale,
                                (float) Math.pow(.20, .5),
                                (float) Math.pow(.92F, .5),
                                (float) Math.pow(.83F, .5),
                                1,
                                Material.ADDITIVE));
            if (cloud.dfc$antischrab()) {
                int tint =
                        ARGB.colorFromFloat(
                                (float)
                                        Math.pow(
                                                1
                                                        - Math.clamp(
                                                                        entity.tickCount
                                                                                + partial
                                                                                - 5,
                                                                        0,
                                                                        20)
                                                                / 20,
                                                2),
                                1,
                                .149F,
                                0);
                draws.add(
                        new Draw(
                                scale * 4,
                                tint,
                                Material.ADDITIVE,
                                1,
                                .149F,
                                0,
                                (float)
                                        Math.pow(
                                                1
                                                        - Math.clamp(
                                                                        entity.tickCount
                                                                                + partial
                                                                                - 5,
                                                                        0,
                                                                        20)
                                                                / 20,
                                                2)));
                draws.add(
                        new Draw(
                                -scale * 4,
                                tint,
                                Material.ADDITIVE,
                                1,
                                .149F,
                                0,
                                (float)
                                        Math.pow(
                                                1
                                                        - Math.clamp(
                                                                        entity.tickCount
                                                                                + partial
                                                                                - 5,
                                                                        0,
                                                                        20)
                                                                / 20,
                                                2)));
            }
        }
        return new DfcCloudSnapshot(List.copyOf(draws));
    }
}
