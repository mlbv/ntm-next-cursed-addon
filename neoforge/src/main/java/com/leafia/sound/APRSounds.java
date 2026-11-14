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

package com.leafia.sound;

import com.leafia.blockentity.machine.apr.APRPhysics;

public final class APRSounds {

    private APRSounds() {}

    public static void register() {}

    public static float turbineVolume(double rotation) {
        return (float) Math.pow(rotation / 60, .75);
    }

    public static float turbineAtDistance(float volume, double distance, int radius) {
        return (float) (Math.pow(1 - Math.clamp((distance - radius) / 30, 0, 1), 2) * .25 * volume);
    }

    public static float pipeVolume(double rotation) {
        return (float) (Math.pow(Math.max(rotation - 65, 0) / 35, 3) * .8);
    }

    public static double stressStep(int damage) {
        return Math.pow(damage / (double) APRPhysics.MAX_DAMAGE, .9) * 64;
    }

    public static float stressVolume(int damage) {
        return (float)
                (.25
                        + (14 - .25)
                                * Math.clamp(
                                        Math.pow(damage / (double) APRPhysics.MAX_DAMAGE, 4),
                                        0,
                                        1));
    }
}
