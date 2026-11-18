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

import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.type.HazardKind;
import com.hbm.registration.Registrar;
import com.leafia.hazard.type.CursedAlkalineHazard;
import com.leafia.hazard.type.CursedContaminatingHazard;
import com.leafia.hazard.type.CursedEndothermicHazard;
import com.leafia.hazard.type.CursedRadiationHazard;
import com.leafia.hazard.type.CursedSharpHazard;
import com.leafia.potion.CursedSkinDamage;
import java.util.Locale;
import net.minecraft.resources.Identifier;

public final class CursedHazards {
    public static final HazardKind SHARP = new CursedSharpHazard();
    public static final HazardKind ALKALINE = new CursedAlkalineHazard();
    public static final HazardKind CONTAINER_ENDO = new CursedEndothermicHazard();
    public static final HazardKind CONTAMINATING = new CursedContaminatingHazard();

    private CursedHazards() {}

    public static void register() {
        CursedHazardData.register();
        CursedDigamma.register();
        Registrar.registerSyncedDataPackRegistry(
                CursedRadiationProfile.REGISTRY, CursedRadiationProfile.CODEC);
        for (CursedRadiationHazard type : CursedRadiationHazard.values())
            HazardRegistry.registerType(
                    Identifier.fromNamespaceAndPath("leafia", type.name().toLowerCase(Locale.ROOT)),
                    type);
        HazardRegistry.registerType(Identifier.parse("leafia:sharp"), SHARP);
        HazardRegistry.registerType(Identifier.parse("leafia:alkaline"), ALKALINE);
        HazardRegistry.registerType(Identifier.parse("leafia:container_endo"), CONTAINER_ENDO);
        HazardRegistry.registerType(Identifier.parse("leafia:contaminating"), CONTAMINATING);
        HazardSystem.addon(CursedHazardBindings::removeLegacyHydroactive);
        CursedHazardBindings.add(CursedHazardBindings::apply);
        CursedSkinDamage.register();
        CursedSharpDamage.register();
    }
}
