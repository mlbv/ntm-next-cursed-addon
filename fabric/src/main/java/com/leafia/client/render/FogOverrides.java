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

import java.util.Arrays;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import org.jspecify.annotations.Nullable;

public final class FogOverrides {
    @FunctionalInterface
    public interface Provider {
        @Nullable Selection select(ClientLevel level, Camera camera);
    }

    public record Selection(
            float red,
            float green,
            float blue,
            float density,
            boolean baseColor,
            boolean replacesColor) {
        public Selection(float red, float green, float blue, float density, boolean baseColor) {
            this(red, green, blue, density, baseColor, true);
        }

        public static Selection density(float density) {
            return new Selection(0, 0, 0, density, false, false);
        }

        public Selection {
            if (!Float.isFinite(red)
                    || red < 0
                    || red > 1
                    || !Float.isFinite(green)
                    || green < 0
                    || green > 1
                    || !Float.isFinite(blue)
                    || blue < 0
                    || blue > 1
                    || !Float.isFinite(density))
                throw new IllegalArgumentException("Invalid fog override");
        }

        public void applyColor(FogData data) {
            if (replacesColor) data.color.set(red, green, blue, data.color.w);
        }
    }

    private static Provider[] providers = new Provider[0];

    private FogOverrides() {}

    public static void register(Provider provider) {
        providers = Arrays.copyOf(providers, providers.length + 1);
        providers[providers.length - 1] = provider;
    }

    public static @Nullable Selection select(ClientLevel level, Camera camera) {
        for (int i = providers.length - 1; i >= 0; i--) {
            Selection selected = providers[i].select(level, camera);
            if (selected != null) return selected;
        }
        return null;
    }
}
