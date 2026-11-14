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

package com.leafia.world;

import com.hbm.blocks.ModBlocks;
import com.leafia.client.ForeignBakedBy;
import com.leafia.client.model.SellafieldModel.Family;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public final class SellafieldAppearance {
    public static final Identifier SPRITE_SOURCE = Identifier.parse("leafia:sellafield");
    private static final int[][] SOURCE_COLORS = {
        {0x4C7939, 0x41463F}, {0x418223, 0x3E443B}, {0x338C0E, 0x3B5431},
        {0x1C9E00, 0x394733}, {0x02B200, 0x37492F}, {0x00D300, 0x324C26}
    };
    private static final int[] LIGHT = new int[6], DARK = new int[6];

    static {
        for (int level = 0; level < 6; level++) {
            LIGHT[level] = endpoint(SOURCE_COLORS[level][0], (level + 1) / 6D * .85);
            DARK[level] = endpoint(SOURCE_COLORS[level][1], (level + 1) / 6D * .35);
        }
    }

    private SellafieldAppearance() {}

    private static int endpoint(int rgb, double temperature) {
        double green = (rgb >>> 8 & 255) / 255D, blue = (rgb & 255) / 255D;
        int r = (int) Math.round(green * 255);
        int g = (int) Math.round((blue + (green - blue) * Math.pow(temperature, .75) * .65) * 255);
        int b = (int) Math.round(blue * 255);
        return r << 16 | g << 8 | b;
    }

    public static int remap(int argb, int level) {
        int light = LIGHT[level], dark = DARK[level];
        int r = channel(argb >>> 16 & 255, 133, 67, light >>> 16 & 255, dark >>> 16 & 255);
        int g = channel(argb >>> 8 & 255, 131, 67, light >>> 8 & 255, dark >>> 8 & 255);
        int b = channel(argb & 255, 132, 67, light & 255, dark & 255);
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static int channel(
            int component, int sourceLight, int sourceDark, int light, int dark) {
        return (int)
                        (light
                                + (component - sourceLight)
                                        / (double) (sourceDark - sourceLight)
                                        * (dark - light))
                & 255;
    }

    public static int variant(BlockPos position) {
        long value =
                position.getX() * 3129871L
                        ^ (long) position.getY() * 116129781L
                        ^ (long) position.getZ();
        value = value * value * 42317861L + value * 11L;
        return (int) (value >> 16 & 3L);
    }

    public static Identifier source(int variant) {
        if (variant < 0 || variant >= 4)
            throw new IllegalArgumentException("Sellafield texture variant " + variant);
        return Identifier.parse(
                "leafia:block/sellafield_slaked" + (variant == 0 ? "" : "_" + variant));
    }

    public static Identifier sprite(int level, int variant) {
        return source(variant).withSuffix("-" + level + "-" + variant);
    }

    public static void register() {
        ForeignBakedBy.declare(ModBlocks.SELLAFIELD, () -> new Family(true));
        ForeignBakedBy.declare(ModBlocks.SELLAFIELD_SLAKED, () -> new Family(false));
        ForeignBakedBy.declare(ModBlocks.SELLAFIELD_BEDROCK, () -> new Family(false));
    }
}
