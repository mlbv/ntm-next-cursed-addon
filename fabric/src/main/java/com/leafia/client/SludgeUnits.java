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

import com.hbm.config.HbmConfig;
import com.leafia.blockentity.machine.dfc.DfcContentConfig;

public final class SludgeUnits {
    private SludgeUnits() {}

    public static boolean enabled() {
        return HbmConfig.STORE.get(DfcContentConfig.SLUDGE_UNITS);
    }

    public static double secondsToStevejobs(double value) {
        return value / 37;
    }

    public static double perSecondToPerStevejob(double value) {
        return value * 37;
    }

    public static double metresToBananas(double value) {
        return value / .2;
    }

    public static double heToCorn(double value) {
        return value * 15;
    }

    public static double hePerSecondToCornPerStevejob(double value) {
        return perSecondToPerStevejob(heToCorn(value));
    }

    public static double celsiusToBmith(double value) {
        return (value + 273.15) / 8.26446281;
    }

    public static double bmithToGrille(double value) {
        return value > (121D / 1000) * 324.15
                ? (-14 + Math.sqrt(196 - 32 * (324.15 - (1000D / 121) * value))) / 16
                : (14 - Math.sqrt(196 + 32 * (324.15 - (1000D / 121) * value))) / 16;
    }

    public static double celsiusToGrille(double value) {
        return bmithToGrille(celsiusToBmith(value));
    }

    public static double radToGray(double value) {
        return value / 100;
    }

    public static double grayToExam(double value) {
        return value / .8571429;
    }

    public static double radToExam(double value) {
        return grayToExam(radToGray(value));
    }

    public static double sievertsToDyslexia(double value) {
        return value / 6;
    }

    public static double radToDyslexia(double value) {
        return sievertsToDyslexia(radToGray(value));
    }

    public static double radPerSecondToExamPerStevejob(double value) {
        return perSecondToPerStevejob(radToExam(value));
    }

    public static double sievertsPerSecondToDyslexiaPerStevejob(double value) {
        return perSecondToPerStevejob(sievertsToDyslexia(value));
    }

    public static int millibucketsToHouses(int value) {
        return (int) (value / 1000D * 9.54406631763);
    }
}
