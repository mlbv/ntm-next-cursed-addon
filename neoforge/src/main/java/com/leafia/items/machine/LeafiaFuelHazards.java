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

package com.leafia.items.machine;

import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.type.HazardKind;
import com.leafia.hazard.CursedHazardBindings;
import com.leafia.hazard.CursedRadiationValues;
import com.leafia.hazard.RadiationSpectrum;
import com.leafia.hazard.type.CursedRadiationHazard;
import com.leafia.items.CursedItems;

public final class LeafiaFuelHazards {
    private static final RadiationSpectrum EMPTY = new RadiationSpectrum(0, 0, 0, 0, 0);

    private LeafiaFuelHazards() {}

    public static RadiationSpectrum spectrum(LeafiaFuelDefinition definition) {
        return switch (definition) {
            case U238 -> CursedRadiationValues.uranium238.multiply(.5);
            case NU -> CursedRadiationValues.uranium.multiply(.5);
            case MEU235 -> CursedRadiationValues.uraniumFuel.multiply(.5);
            case HEU233 -> CursedRadiationValues.uranium233.multiply(.5);
            case HEU235 -> CursedRadiationValues.uranium235.multiply(.5);
            case THMEU -> CursedRadiationValues.thoriumFuel.multiply(.5);
            case LEPU239 -> CursedRadiationValues.plutoniumFuel.multiply(.5);
            case MEPU239 -> CursedRadiationValues.plutoniumRG.multiply(.5);
            case HEPU239 -> CursedRadiationValues.plutonium239.multiply(.5);
            case HEPU241 -> CursedRadiationValues.plutonium241.multiply(.5);
            case LEAM242 -> CursedRadiationValues.americiumFuel.multiply(.5);
            case MEAM242 -> CursedRadiationValues.americiumRG.multiply(.5);
            case HEAM241 -> CursedRadiationValues.americium241.multiply(.5);
            case HEAM242 -> CursedRadiationValues.americium242.multiply(.5);
            case MENP237 -> CursedRadiationValues.neptuniumFuel.multiply(.5);
            case HENP237 -> CursedRadiationValues.neptunium237.multiply(.5);
            case MOX -> CursedRadiationValues.moxie.multiply(.5);
            case LESA326 -> CursedRadiationValues.schrabidiumLow.multiply(.5);
            case MESA326 -> CursedRadiationValues.schrabidiumMedium.multiply(.5);
            case HESA326 -> CursedRadiationValues.schrabidiumHigh.multiply(.5);
            case SA326 -> CursedRadiationValues.schrabidium326.multiply(.5);
            case LEAUS -> EMPTY.multiply(.5);
            case HEAUS -> EMPTY.multiply(.5);
            case RA226BE -> CursedRadiationValues.radium226be.multiply(.5);
            case PO210BE -> CursedRadiationValues.polonium210be.multiply(.5);
            case PU238BE -> CursedRadiationValues.plutonium238be.multiply(.5);
            case PU238 -> CursedRadiationValues.plutonium238.multiply(.5);
            case PO210 -> CursedRadiationValues.polonium210.multiply(.5);
            case SA327 -> CursedRadiationValues.solinium327.multiply(.5);
            case LITHIUM -> EMPTY.multiply(.5);
            case PU240 -> CursedRadiationValues.plutonium240.multiply(.5);
            case DEPLETEDURANIUM -> CursedRadiationValues.wasteUranium.multiply(.5);
            case DEPLETEDNATURALURANIUM -> CursedRadiationValues.wasteUranium.multiply(.5);
            case DEPLETEDURANIUM233 -> CursedRadiationValues.wasteUranium.multiply(.5);
            case DEPLETEDURANIUM235 -> CursedRadiationValues.wasteUranium.multiply(.5);
            case DEPLETEDURANIUM238 -> CursedRadiationValues.wasteUranium.multiply(.5);
            case DEPLETEDPLUTONIUM -> CursedRadiationValues.wastePlutonium.multiply(.5);
            case DEPLETEDTHORIUM -> CursedRadiationValues.wasteThorium.multiply(.5);
            case DEPLETEDMOX -> CursedRadiationValues.wasteMOX.multiply(.5);
            case DEPLETEDSCHRABIDIUM -> CursedRadiationValues.wasteSchrabidium.multiply(.5);
            case DEPLETEDMESA326 -> CursedRadiationValues.wasteSchrabidium.multiply(.5);
            case DEPLETEDHESA326 -> CursedRadiationValues.wasteSchrabidium.multiply(.5);
            case DEPLETEDSA326 -> CursedRadiationValues.wasteSchrabidium.multiply(.5);
            case DEPLETEDSA327 -> CursedRadiationValues.wasteSchrabidium.multiply(.5);
            case LEAD -> EMPTY.multiply(.5);
            case BALEFIRE -> CursedRadiationValues.balefire.multiply(.5);
            case BLAZINGBALEFIRE -> CursedRadiationValues.balefire.multiply(2).multiply(.5);
            case NPU -> CursedRadiationValues.plutonium.multiply(.5);
            case TH232 -> CursedRadiationValues.thorium232.multiply(.5);
            case AU198 -> CursedRadiationValues.gold198.multiply(.5);
            case PB209 -> CursedRadiationValues.lead209.multiply(.5);
            case POTENTIALINSTANTBLOWOUTAPPLICATOR -> EMPTY.multiply(.5);
            case YHXXX -> EMPTY.multiply(.5);
            case DGOMEGA -> EMPTY.multiply(.5);
            case KYS3000 -> EMPTY.multiply(.5);
            case SHITFUCKIUM -> EMPTY.multiply(.5);
            case CATSMILIUM -> EMPTY.multiply(.5);
            case CONFUSIUM -> EMPTY.multiply(.5);
        };
    }

    public static HazardData data(LeafiaFuelDefinition definition) {
        RadiationSpectrum s = spectrum(definition);
        HazardData data = new HazardData();
        add(data, CursedRadiationHazard.ALPHA, s.alpha());
        add(data, CursedRadiationHazard.BETA, s.beta());
        add(data, CursedRadiationHazard.XRAY, s.xray());
        add(data, CursedRadiationHazard.GAMMA, s.gamma());
        add(data, CursedRadiationHazard.RADON, s.radon());
        add(data, HazardRegistry.RADIATION, s.activation());
        data.addEntry(CursedRadiationHazard.NEUTRONS, s.neutrons());
        switch (definition) {
            case LEAD -> {
                data.addEntry(HazardRegistry.TOXIC, 2);
            }
            case DGOMEGA -> {
                data.addEntry(HazardRegistry.DIGAMMA, 0.333);
            }
            default -> {}
        }
        return data;
    }

    private static void add(HazardData data, HazardKind type, double level) {
        if (level != 0) data.addEntry(type, level);
    }

    public static void register() {
        CursedHazardBindings.add(
                (registries, items, tags) -> {
                    for (var handle : CursedItems.LEAFIA_RODS) {
                        HazardData original = items.get(handle.get());
                        HazardData copy =
                                new HazardData()
                                        .setMutex(original.getMutex())
                                        .setPriority(original.priority);
                        for (HazardEntry entry : original.entries) {
                            HazardEntry owned = new HazardEntry(entry.type, entry.baseLevel);
                            for (var modifier : entry.getMods()) owned.addMod(modifier);
                            if (entry.type == CursedRadiationHazard.NEUTRONS)
                                owned.addMod(
                                        (stack, owner, level) ->
                                                Math.max(level, 0)
                                                        + Math.pow(
                                                                        LeafiaFuelItem.data(stack)
                                                                                .incoming(),
                                                                        .65)
                                                                / 2);
                            copy.addEntry(owned);
                        }
                        items.put(handle.get(), copy);
                    }
                });
    }
}
