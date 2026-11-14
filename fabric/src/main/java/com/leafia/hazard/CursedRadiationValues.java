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

package com.leafia.hazard;

public final class CursedRadiationValues {
    private CursedRadiationValues() {}

    public static final RadiationSpectrum actinium227 = new RadiationSpectrum(0, 30, 0, 0, 0);
    public static final RadiationSpectrum americium241 = new RadiationSpectrum(8.5, 0, 0, 0, 0);
    public static final RadiationSpectrum americium242 = new RadiationSpectrum(0, 9.5, 0, 0, 0);
    public static final RadiationSpectrum americiumRG = new RadiationSpectrum(0, 9, 0, 0, 0);
    public static final RadiationSpectrum americiumFuel = new RadiationSpectrum(0, 4.75, 0, 0, 0);
    public static final RadiationSpectrum balefire = new RadiationSpectrum(0, 0, 0, 300000, 0);
    public static final RadiationSpectrum cobalt60 =
            new RadiationSpectrum(0, 30, 30, 60, 0).multiply(1 / 3f);
    public static final RadiationSpectrum corium = new RadiationSpectrum(30, 30, 30, 30, 50, 50, 0);
    public static final RadiationSpectrum fissium = new RadiationSpectrum(0, 0, 0, 10, 30);
    public static final RadiationSpectrum fissite = fissium.multiply(0.1);
    public static final RadiationSpectrum flashlead =
            new RadiationSpectrum(0, 500 + 10000 + 2000, 500, 500, 0).multiply(1 / 2f);
    public static final RadiationSpectrum francium =
            new RadiationSpectrum(150000, 0, 0, 1400000, 0);
    public static final RadiationSpectrum gold198 =
            new RadiationSpectrum(0, 500, 500, 500, 0).multiply(1 / 2f);
    public static final RadiationSpectrum lead209 = new RadiationSpectrum(0, 10000, 0, 0, 0);
    public static final RadiationSpectrum moxie = new RadiationSpectrum(2.5, 0, 0, 0, 0);
    public static final RadiationSpectrum neptunium237 = new RadiationSpectrum(2.5, 0, 0, 0, 0);
    public static final RadiationSpectrum neptuniumFuel = new RadiationSpectrum(1.5, 0, 0, 0, 0);
    public static final RadiationSpectrum nuclium279 = new RadiationSpectrum(0, 250, 0, 70, 0);
    public static final RadiationSpectrum plutonium = new RadiationSpectrum(7.5, 0, 0, 0, 0);
    public static final RadiationSpectrum plutoniumRG = new RadiationSpectrum(6.25, 0, 0, 0, 0);
    public static final RadiationSpectrum plutoniumFuel = new RadiationSpectrum(4.25, 0, 0, 0, 0);
    public static final RadiationSpectrum plutonium238 = new RadiationSpectrum(10, 0, 0, 0, 0);
    public static final RadiationSpectrum plutonium239 = new RadiationSpectrum(5, 0, 0, 0, 0);
    public static final RadiationSpectrum plutonium240 = new RadiationSpectrum(7, 0, 0, 0, 0);
    public static final RadiationSpectrum plutonium241 =
            new RadiationSpectrum(0, 25f, 25f, 0, 0).multiply(1 / 2f);
    public static final RadiationSpectrum plutonium238be = plutonium238.multiply(0.5);
    public static final RadiationSpectrum polonium210 = new RadiationSpectrum(75, 0, 0, 0, 0);
    public static final RadiationSpectrum polonium210be = polonium210.multiply(0.5);
    public static final RadiationSpectrum radium226 = new RadiationSpectrum(7.5, 0, 0, 0, 0, 5, 0);
    public static final RadiationSpectrum radium226be = radium226.multiply(0.5);
    public static final RadiationSpectrum schrabidium326 = new RadiationSpectrum(15, 0, 0, 0, 0);
    public static final RadiationSpectrum solinium327 = new RadiationSpectrum(17.5, 0, 0, 0, 0);
    public static final RadiationSpectrum schrabidate = new RadiationSpectrum(1.5, 0, 0, 0, 0);
    public static final RadiationSpectrum schraranium = new RadiationSpectrum(1.5, 0, 0, 0, 0);
    public static final RadiationSpectrum schrabidiumLow = new RadiationSpectrum(2.52, 0, 0, 0, 0);
    public static final RadiationSpectrum schrabidiumMedium =
            new RadiationSpectrum(5.85, 0, 0, 0, 0);
    public static final RadiationSpectrum schrabidiumHigh = new RadiationSpectrum(8.8, 0, 0, 0, 0);
    public static final RadiationSpectrum technetium99 = new RadiationSpectrum(0, 2.75, 0, 0, 0);
    public static final RadiationSpectrum tritium = new RadiationSpectrum(0, 0, 0.5f, 0, 0);
    public static final RadiationSpectrum thorium232 = new RadiationSpectrum(0.1, 0, 0, 0, 0);
    public static final RadiationSpectrum thoriumFuel = new RadiationSpectrum(1.75, 0, 0, 0, 0);
    public static final RadiationSpectrum uranium =
            new RadiationSpectrum(0.35, 0, 0, 0, 0, 0.5 / 2, 0);
    public static final RadiationSpectrum uranium233 =
            new RadiationSpectrum(5, 0, 0, 0, 0, 0.85 / 2, 0);
    public static final RadiationSpectrum uranium235 =
            new RadiationSpectrum(1, 0, 0, 0, 0, 0.75 / 2, 0);
    public static final RadiationSpectrum uranium238 =
            new RadiationSpectrum(0.25, 0, 0, 0, 0, 0.1, 0);
    public static final RadiationSpectrum uraniumFuel =
            new RadiationSpectrum(0.5, 0, 0, 0, 0, 0.65, 0);
    public static final RadiationSpectrum waste = new RadiationSpectrum(0, 125, 125, 50, 25);
    public static final RadiationSpectrum waste_v = waste.multiply(1 / 2f);
    public static final RadiationSpectrum wasteUranium = waste;
    public static final RadiationSpectrum wastePlutonium = waste;
    public static final RadiationSpectrum wasteThorium = waste;
    public static final RadiationSpectrum wasteMOX = waste;
    public static final RadiationSpectrum wasteSchrabidium = waste;
    public static final RadiationSpectrum xanaxium = new RadiationSpectrum(0, 0, 0, 2.2, 0, 0, 0);
    public static final RadiationSpectrum bismuth209zfb = uranium235.multiply(0.35f);
    public static final RadiationSpectrum plutonium241zfb = plutonium241.multiply(0.5f);
    public static final RadiationSpectrum americium242zfb = americiumRG.multiply(0.5f);
}
