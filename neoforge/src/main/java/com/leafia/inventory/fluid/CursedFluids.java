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

package com.leafia.inventory.fluid;

import com.hbm.inventory.fluid.NTMFluids;
import com.leafia.Cursed;
import com.leafia.inventory.fluid.trait.CursedFluidTraits;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class CursedFluids {
    public static final List<String> SOURCE_ORDER =
            List.of(
                    "FLIBE",
                    "UF6_233",
                    "UF6_235",
                    "HOT_WATER",
                    "HOT_AIR",
                    "RADSPICE_SLOP",
                    "COOLANT_MAL",
                    "DEATHSTEAM",
                    "HF",
                    "N2O",
                    "FLUORINE",
                    "PYROGEL",
                    "CRYOINTER",
                    "OXYGEN_GAS");
    private static final Set<String> CUSTOM_NAMES = new LinkedHashSet<>();
    private static final List<Identifier> MODEL_SPRITES = new ArrayList<>();
    private static final Map<String, Identifier> SPRITE_ALIASES = new HashMap<>(),
            MODEL_SPRITE_BY_PATH = new HashMap<>();

    private CursedFluids() {}

    public static void register() {
        CursedFluidTraits.register();
        String after = "PHEROMONE_M";
        for (String name : SOURCE_ORDER) {
            Identifier sprite =
                    switch (name) {
                        case "UF6_233", "UF6_235" -> Identifier.parse("hbm:uf6");
                        case "HOT_WATER" -> Identifier.parse("hbm:water");
                        case "HOT_AIR" -> Identifier.parse("hbm:air");
                        default -> null;
                    };
            Identifier modelSprite =
                    sprite == null
                            ? Identifier.fromNamespaceAndPath(
                                    Cursed.MOD_ID, "gui/fluids/" + name.toLowerCase(Locale.ROOT))
                            : sprite.withPrefix("gui/fluids/");
            if (name.equals("FLUORINE")) NTMFluids.registerShared(Cursed.MOD_ID, 0, name, after);
            else NTMFluids.register(Cursed.MOD_ID, name, after);
            String path = name.toLowerCase(Locale.ROOT);
            if (sprite != null) SPRITE_ALIASES.put(path, sprite);
            MODEL_SPRITE_BY_PATH.put(path, modelSprite);
            MODEL_SPRITES.add(modelSprite);
            CUSTOM_NAMES.add(name);
            after = name;
        }
    }

    public static @Nullable Identifier sprite(Fluid fluid, String prefix, String suffix) {
        if (!NTMFluids.namespace(fluid).equals(Cursed.MOD_ID)) return null;
        Identifier id = BuiltInRegistries.FLUID.getKey(fluid);
        if (prefix.equals("block/fluid/") && suffix.isEmpty()) {
            Identifier model = MODEL_SPRITE_BY_PATH.get(id.getPath());
            if (model != null) return model;
        }
        Identifier alias = SPRITE_ALIASES.get(id.getPath());
        return alias == null
                ? null
                : Identifier.fromNamespaceAndPath(
                        alias.getNamespace(), prefix + alias.getPath() + suffix);
    }

    public static List<Identifier> modelSprites() {
        if (MODEL_SPRITES.isEmpty())
            throw new IllegalStateException("Cursed fluid model declarations precede registration");
        return List.copyOf(MODEL_SPRITES);
    }

    public static boolean usesWhiteTank(Fluid fluid) {
        return NTMFluids.namespace(fluid).equals(Cursed.MOD_ID)
                && CUSTOM_NAMES.contains(NTMFluids.legacyName(fluid));
    }

    public static Fluid fluoride() {
        return NTMFluids.byName("FLIBE");
    }

    public static Fluid uf6U233() {
        return NTMFluids.byName("UF6_233");
    }

    public static Fluid uf6U235() {
        return NTMFluids.byName("UF6_235");
    }

    public static Fluid hotWater() {
        return NTMFluids.byName("HOT_WATER");
    }

    public static Fluid hotAir() {
        return NTMFluids.byName("HOT_AIR");
    }

    public static Fluid radspiceSlop() {
        return NTMFluids.byName("RADSPICE_SLOP");
    }

    public static Fluid coolantMal() {
        return NTMFluids.byName("COOLANT_MAL");
    }

    public static Fluid deathsteam() {
        return NTMFluids.byName("DEATHSTEAM");
    }

    public static Fluid hf() {
        return NTMFluids.byName("HF");
    }

    public static Fluid n2o() {
        return NTMFluids.byName("N2O");
    }

    public static Fluid fluorine() {
        return NTMFluids.byName("FLUORINE");
    }

    public static Fluid pyrogel() {
        return NTMFluids.byName("PYROGEL");
    }

    public static Fluid cryointer() {
        return NTMFluids.byName("CRYOINTER");
    }

    public static Fluid oxygenGas() {
        return NTMFluids.byName("OXYGEN_GAS");
    }
}
