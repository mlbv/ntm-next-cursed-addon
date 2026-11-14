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

package com.leafia.control.endpoint;

import com.hbm.blockentity.machine.rbmk.*;
import com.hbm.blockentity.machine.rbmk.*;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.items.machine.RBMKRodItem;
import com.leafia.control.ControlEvent;
import com.leafia.control.EventKey;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.control.types.DataValueString;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

public final class CEControlQueries {
    private CEControlQueries() {}

    public static float number(ControlEvent event, EventKey<DataValueFloat> key) {
        float value = event.get(key).value();
        return value;
    }

    public static String fluidName(Fluid fluid) {
        String legacy = NTMFluids.legacyName(fluid);
        return legacy == null ? BuiltInRegistries.FLUID.getKey(fluid).toString() : legacy;
    }

    public static Map<String, DataValue> rbmk(RBMKBaseBlockEntity base) {
        Map<String, DataValue> data = new LinkedHashMap<>();
        data.put("heat", new DataValueFloat((float) base.heat));
        data.put("RSIM_feed", new DataValueFloat(base.reasimWater));
        data.put("RSIM_steam", new DataValueFloat(base.reasimSteam));
        if (base instanceof RBMKBoilerBlockEntity boiler) {
            data.put("feed", new DataValueFloat(boiler.feed.getFill()));
            data.put("steam", new DataValueFloat(boiler.steam.getFill()));
            data.put("steamType", new DataValueString(fluidName(boiler.steam.getTankType())));
        }
        if (base instanceof RBMKControlBlockEntity control) {
            data.put("level", new DataValueFloat((float) control.extraction * 100));
            data.put("targetLevel", new DataValueFloat((float) control.target * 100));
            if (control instanceof RBMKManualControlBlockEntity manual && manual.group != null) {
                data.put("color", new DataValueFloat(manual.group.ordinal()));
            }
        }
        if (base instanceof RBMKCoolerBlockEntity cooler) {
            data.put("t0_fluidType", new DataValueString(fluidName(cooler.coolant.getTankType())));
            data.put("t0_fluidAmount", new DataValueFloat(cooler.coolant.getFill()));
            data.put("t1_fluidType", new DataValueString(fluidName(cooler.product.getTankType())));
            data.put("t1_fluidAmount", new DataValueFloat(cooler.product.getFill()));
        }
        if (base instanceof RBMKHeaterBlockEntity heater) {
            data.put("t0_fluidType", new DataValueString(fluidName(heater.feed.getTankType())));
            data.put("t0_fluidAmount", new DataValueFloat(heater.feed.getFill()));
            data.put("t1_fluidType", new DataValueString(fluidName(heater.steam.getTankType())));
            data.put("t1_fluidAmount", new DataValueFloat(heater.steam.getFill()));
        }
        if (base instanceof RBMKIrradiationColumnBlockEntity outgasser) {
            data.put("gas", new DataValueFloat(outgasser.gas.getFill()));
            data.put("progress", new DataValueFloat((float) outgasser.progress));
            data.put("maxProgress", new DataValueFloat(outgasser.threshold));
        }
        if (base instanceof RBMKRodBlockEntity rod) {
            ItemStack stack = rod.getItem(0);
            RBMKRodItem fuel = stack.getItem() instanceof RBMKRodItem item ? item : null;
            data.put(
                    "enrichment",
                    new DataValueFloat(
                            fuel == null ? 0 : (float) RBMKRodItem.getEnrichment(stack)));
            data.put(
                    "xenon",
                    new DataValueFloat(fuel == null ? 0 : (float) RBMKRodItem.getPoison(stack)));
            data.put(
                    "c_heat",
                    new DataValueFloat(fuel == null ? 0 : (float) RBMKRodItem.getHullHeat(stack)));
            data.put(
                    "c_coreHeat",
                    new DataValueFloat(fuel == null ? 0 : (float) RBMKRodItem.getCoreHeat(stack)));
            data.put("c_maxHeat", new DataValueFloat(fuel == null ? 0 : (float) fuel.meltingPoint));
        }
        return data;
    }
}
