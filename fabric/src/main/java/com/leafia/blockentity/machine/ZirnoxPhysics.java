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

package com.leafia.blockentity.machine;

import com.hbm.inventory.fluid.NTMFluids;
import net.minecraft.world.level.material.Fluid;

public final class ZirnoxPhysics {
    private ZirnoxPhysics() {}

    public static double pressure(int coolant, double hull) {
        return (coolant * 2 + (hull - 20) * 125 * (coolant / 16000F)) / 3333;
    }

    public static int vent(double pressure) {
        return (int) Math.ceil(Math.pow(Math.max(pressure - 5, 0), 3) / 30 + 10);
    }

    public static double boiling(double hull, double steamTemperature, double feedwater) {
        return Math.pow(Math.max(hull - steamTemperature, 0), .25)
                * Math.pow(steamTemperature / 100, .75)
                * feedwater
                / 3;
    }

    public static int waterConsumed(int steam, int compression) {
        return switch (compression) {
            case 0 -> steam / 100;
            case 1 -> steam / 10;
            case 2 -> steam;
            case 3 -> steam * 10;
            default ->
                    throw new IllegalArgumentException("Invalid steam compression " + compression);
        };
    }

    public static int compressionScale(int compression) {
        return switch (compression) {
            case 0 -> 1;
            case 1 -> 10;
            case 2 -> 100;
            case 3 -> 1000;
            default ->
                    throw new IllegalArgumentException("Invalid steam compression " + compression);
        };
    }

    public static Fluid steam(int compression) {
        return switch (compression) {
            case 0 -> NTMFluids.STEAM;
            case 1 -> NTMFluids.HOTSTEAM;
            case 2 -> NTMFluids.SUPERHOTSTEAM;
            case 3 -> NTMFluids.ULTRAHOTSTEAM;
            default ->
                    throw new IllegalArgumentException("Invalid steam compression " + compression);
        };
    }
}
