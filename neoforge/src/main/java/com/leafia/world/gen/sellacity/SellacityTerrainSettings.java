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

package com.leafia.world.gen.sellacity;

import com.leafia.world.biome.SellacityBiomeSource;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;

public final class SellacityTerrainSettings {
    private SellacityTerrainSettings() {}

    private record Profile(String other, boolean offset, boolean amplified) {}

    private static Profile profile(String id) {
        return switch (id) {
            case "minecraft:overworld/offset" ->
                    new Profile("minecraft:overworld/factor", true, false);
            case "minecraft:overworld/factor" ->
                    new Profile("minecraft:overworld/offset", false, false);
            case "minecraft:overworld_amplified/offset" ->
                    new Profile("minecraft:overworld_amplified/factor", true, true);
            case "minecraft:overworld_amplified/factor" ->
                    new Profile("minecraft:overworld_amplified/offset", false, true);
            case "minecraft:overworld_large_biomes/offset" ->
                    new Profile("minecraft:overworld_large_biomes/factor", true, false);
            case "minecraft:overworld_large_biomes/factor" ->
                    new Profile("minecraft:overworld_large_biomes/offset", false, false);
            default -> null;
        };
    }

    private static DensityFunction[] functions(NoiseRouter router) {
        return new DensityFunction[] {
            router.barrierNoise(),
            router.fluidLevelFloodednessNoise(),
            router.fluidLevelSpreadNoise(),
            router.lavaNoise(),
            router.temperature(),
            router.vegetation(),
            router.continents(),
            router.erosion(),
            router.depth(),
            router.ridges(),
            router.preliminarySurfaceLevel(),
            router.finalDensity(),
            router.veinToggle(),
            router.veinRidged(),
            router.veinGap()
        };
    }

    public static Holder<NoiseGeneratorSettings> apply(
            BiomeSource source, Holder<NoiseGeneratorSettings> original) {
        boolean active = source instanceof SellacityBiomeSource && SellacityWorldConfig.enabled();
        if (!original.isBound()) return original;
        var settings = original.value();
        var scan = new Scan();
        var router = settings.noiseRouter();
        for (var function : functions(router)) scan.add(function);
        scan.finish();
        if (!active && !scan.hasOwned) return original;
        var rewrite = new Rewrite(active, scan.functions);
        var changed =
                new NoiseRouter(
                        rewrite.get(router.barrierNoise()),
                        rewrite.get(router.fluidLevelFloodednessNoise()),
                        rewrite.get(router.fluidLevelSpreadNoise()),
                        rewrite.get(router.lavaNoise()),
                        rewrite.get(router.temperature()),
                        rewrite.get(router.vegetation()),
                        rewrite.get(router.continents()),
                        rewrite.get(router.erosion()),
                        rewrite.get(router.depth()),
                        rewrite.get(router.ridges()),
                        rewrite.get(router.preliminarySurfaceLevel()),
                        rewrite.get(router.finalDensity()),
                        rewrite.get(router.veinToggle()),
                        rewrite.get(router.veinRidged()),
                        rewrite.get(router.veinGap()));
        return Holder.direct(
                new NoiseGeneratorSettings(
                        settings.noiseSettings(),
                        settings.defaultBlock(),
                        settings.defaultFluid(),
                        changed,
                        settings.surfaceRule(),
                        settings.spawnTarget(),
                        settings.seaLevel(),
                        settings.disableMobGeneration(),
                        settings.aquifersEnabled(),
                        settings.oreVeinsEnabled(),
                        settings.useLegacyRandomSource()));
    }

    private static final class Scan {
        final ArrayDeque<DensityFunction> pending = new ArrayDeque<>();
        final Set<DensityFunction> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        final Map<String, DensityFunction> functions = new HashMap<>();
        boolean hasOwned;

        void add(DensityFunction function) {
            pending.addLast(function);
        }

        void finish() {
            while (!pending.isEmpty()) {
                var function = pending.removeFirst();
                if (!visited.add(function)) continue;
                if (function instanceof SellacityHeight) hasOwned = true;
                if (function instanceof DensityFunctions.HolderHolder holder) {
                    holder.function()
                            .unwrapKey()
                            .ifPresent(
                                    key -> {
                                        if (profile(key.identifier().toString()) != null)
                                            functions.put(
                                                    key.identifier().toString(),
                                                    holder.function().value());
                                    });
                    add(holder.function().value());
                } else
                    function.mapChildren(
                            child -> {
                                add(child);
                                return child;
                            });
            }
        }
    }

    private static final class Rewrite {
        final boolean active;
        final Map<String, DensityFunction> functions;
        final Map<DensityFunction, DensityFunction> rewritten = new IdentityHashMap<>();
        final Set<DensityFunction> visiting = Collections.newSetFromMap(new IdentityHashMap<>());

        Rewrite(boolean active, Map<String, DensityFunction> functions) {
            this.active = active;
            this.functions = functions;
        }

        DensityFunction get(DensityFunction function) {
            var cached = rewritten.get(function);
            if (cached != null) return cached;
            if (!visiting.add(function))
                throw new IllegalStateException("Cyclic Sellacity generator density graph");
            DensityFunction result;
            if (function instanceof SellacityHeight owned)
                result = active ? owned : get(owned.offsetPart() ? owned.offset() : owned.factor());
            else if (function instanceof DensityFunctions.HolderHolder holder) {
                var key = holder.function().unwrapKey();
                var spec =
                        active && key.isPresent()
                                ? profile(key.get().identifier().toString())
                                : null;
                if (spec != null) {
                    var other = functions.get(spec.other());
                    if (other == null)
                        throw new IllegalStateException(
                                "Missing Sellacity native profile counterpart " + spec.other());
                    var value = holder.function().value();
                    result =
                            spec.offset()
                                    ? new SellacityHeight(value, other, true, spec.amplified())
                                    : new SellacityHeight(other, value, false, spec.amplified());
                } else {
                    var value = holder.function().value();
                    var child = get(value);
                    result = child == value ? function : child;
                }
            } else result = function.mapChildren(this::get);
            visiting.remove(function);
            rewritten.put(function, result);
            return result;
        }
    }
}
