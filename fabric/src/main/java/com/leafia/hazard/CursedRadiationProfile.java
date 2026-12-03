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

import com.hbm.hazard.HazardAssignment;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public record CursedRadiationProfile(
        HolderSet<Item> targets,
        Optional<RadiationSpectrum> radiation,
        List<HazardAssignment.Entry> additions,
        Optional<TagKey<Item>> baseTag,
        Optional<Integer> mutex) {
    public static final ResourceKey<Registry<CursedRadiationProfile>> REGISTRY =
            ResourceKey.createRegistryKey(Identifier.parse("leafia:radiation_profile"));
    public static final Codec<CursedRadiationProfile> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            RegistryCodecs.<Item>holderSet(
                                                            (ResourceKey<? extends Registry<Item>>)
                                                                    Registries.ITEM)
                                                    .fieldOf("targets")
                                                    .forGetter(CursedRadiationProfile::targets),
                                            RadiationSpectrum.CODEC
                                                    .optionalFieldOf("radiation")
                                                    .forGetter(CursedRadiationProfile::radiation),
                                            HazardAssignment.Entry.CODEC
                                                    .listOf()
                                                    .optionalFieldOf("additions", List.of())
                                                    .forGetter(CursedRadiationProfile::additions),
                                            TagKey.codec(Registries.ITEM)
                                                    .optionalFieldOf("base_tag")
                                                    .forGetter(CursedRadiationProfile::baseTag),
                                            Codec.INT
                                                    .optionalFieldOf("mutex")
                                                    .forGetter(CursedRadiationProfile::mutex))
                                    .apply(instance, CursedRadiationProfile::new));

    public CursedRadiationProfile(HolderSet<Item> targets, RadiationSpectrum radiation) {
        this(targets, Optional.of(radiation), List.of(), Optional.empty(), Optional.empty());
    }

    public CursedRadiationProfile {
        additions = List.copyOf(additions);
    }
}
