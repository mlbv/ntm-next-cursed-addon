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

package com.leafia.blockentity.machine.pwr;

public record PWRShakePreset(
        float range,
        float intensity,
        float curve,
        float speed,
        float duration,
        double blurDulling,
        double bloomDulling) {
    public static PWRShakePreset source(double size, int toughness, boolean far) {
        if (!Double.isFinite(size) || size <= 0 || toughness < 0)
            throw new IllegalArgumentException("Invalid PWR shake dimensions/toughness");
        double root = Math.pow(toughness / 10000D, .5);
        float durationMultiplier = (float) root;
        float duration = 5;
        if (!far) duration /= 1.5;
        duration *= durationMultiplier;
        double bloom = 16;
        if (!far) {
            bloom *= .75;
            bloom *= (float) ((.8125 - root / 20) / .75);
        }
        return new PWRShakePreset(
                (float) (size * (far ? 9 : 4)),
                far ? 2 : 8,
                2,
                far ? 2 : 8,
                duration,
                far ? 32 : 16,
                bloom);
    }
}
