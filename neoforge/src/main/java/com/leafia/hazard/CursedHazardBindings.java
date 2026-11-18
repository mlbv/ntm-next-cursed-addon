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
import com.hbm.hazard.HazardData;
import com.hbm.hazard.HazardEntry;
import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.HazardSystem;
import com.hbm.hazard.type.HazardKind;
import com.hbm.hazard.type.HazardTypeHydroactive;
import com.hbm.hazard.type.HazardTypeRadiation;
import com.hbm.registration.Registrar;
import com.leafia.hazard.modifier.NBTModifier.NBTKey;
import com.leafia.hazard.modifier.NBTModifier;
import com.leafia.hazard.type.CursedRadiationHazard;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class CursedHazardBindings {
    private static final List<Transform> TRANSFORMS = new ArrayList<>();

    private CursedHazardBindings() {}

    @FunctionalInterface
    public interface Transform {
        void apply(
                RegistryAccess registries,
                Map<Item, HazardData> items,
                Map<TagKey<Item>, HazardData> tags);
    }

    public static void add(Transform transform) {
        Registrar.assertOpen("CursedHazardBindings.add");
        TRANSFORMS.add(transform);
    }

    public static void transform(
            RegistryAccess registries,
            Map<Item, HazardData> items,
            Map<TagKey<Item>, HazardData> tags) {
        for (Transform transform : TRANSFORMS) transform.apply(registries, items, tags);
    }

    public static void apply(
            RegistryAccess registries,
            Map<Item, HazardData> items,
            Map<TagKey<Item>, HazardData> tags) {
        CursedHazardData.applyDataPack(registries);
        var profiles =
                registries.lookupOrThrow(CursedRadiationProfile.REGISTRY).listElements().toList();
        for (var holder : profiles) {
            var profile = holder.value();
            profile.targets()
                    .unwrap()
                    .ifLeft(
                            tag ->
                                    tags.computeIfPresent(
                                            tag,
                                            (_, data) ->
                                                    addContaminating(data, profile)))
                    .ifRight(
                            members -> {
                                for (var member : members)
                                    items.computeIfPresent(
                                            member.value(),
                                            (_, data) ->
                                                    addContaminating(data, profile));
                            });
        }
        Map<TagKey<Item>, HazardData> baseTags = new HashMap<>();
        for (var holder : profiles)
            holder.value().baseTag().ifPresent(tag -> baseTags.put(tag, tags.get(tag)));
        Map<TagKey<Item>, Identifier> claimedTags = new HashMap<>();
        Map<Item, Identifier> claimedItems = new HashMap<>();
        for (var holder : profiles) {
            CursedRadiationProfile profile = holder.value();
            Identifier id = holder.key().identifier();
            profile.targets()
                    .unwrap()
                    .ifLeft(
                            tag -> {
                                claim(claimedTags, tag, id);
                                tags.compute(
                                        tag,
                                        (key, data) -> {
                                            if (!active(profile)) return data;
                                            if (data == null)
                                                data =
                                                        profile.baseTag()
                                                                .map(baseTags::get)
                                                                .orElse(null);
                                            return applyProfile(
                                                    data == null
                                                            ? new HazardData().setMutex(1)
                                                            : data,
                                                    profile);
                                        });
                            })
                    .ifRight(
                            members -> {
                                for (var member : members) {
                                    claim(claimedItems, member.value(), id);
                                    items.compute(
                                            member.value(),
                                            (key, data) -> applyProfile(data, profile));
                                }
                            });
        }
    }

    private static <T> void claim(Map<T, Identifier> claimed, T target, Identifier id) {
        Identifier previous = claimed.putIfAbsent(target, id);
        if (previous != null)
            throw new IllegalStateException(
                    "Duplicate Cursed hazard target " + target + " in " + previous + " and " + id);
    }

    private static boolean active(CursedRadiationProfile profile) {
        return CursedHazardData.ENABLE_CLASSIFICATION.get() && profile.radiation().isPresent()
                || profile.additions().stream().anyMatch(CursedHazardBindings::ordinaryAddition);
    }

    private static boolean ordinaryAddition(HazardAssignment.Entry entry) {
        return entry.type() != CursedHazards.CONTAMINATING;
    }

    private static HazardData addContaminating(
            HazardData original, CursedRadiationProfile profile) {
        if (original == null
                || !CursedHazardData.ENABLE_CONTAMINATION_ON_GROUND.get()
                || profile.additions().stream().allMatch(CursedHazardBindings::ordinaryAddition))
            return original;
        HazardData result = copy(original);
        for (var entry : profile.additions())
            if (!ordinaryAddition(entry)) result.addEntry(entry.type(), entry.level());
        return result;
    }

    public static HazardData applyProfile(HazardData original, CursedRadiationProfile profile) {
        boolean classify =
                CursedHazardData.ENABLE_CLASSIFICATION.get() && profile.radiation().isPresent();
        if (!classify
                && profile.additions().stream().noneMatch(CursedHazardBindings::ordinaryAddition))
            return original;
        HazardData result =
                classify ? replace(original, profile.radiation().orElseThrow()) : copy(original);
        for (var entry : profile.additions())
            if (ordinaryAddition(entry)) result.addEntry(entry.type(), entry.level());
        profile.mutex().ifPresent(result::setMutex);
        return result;
    }

    public static void removeLegacyHydroactive() {
        HazardSystem.itemMap.replaceAll((item, data) -> removeHydroactive(data));
        HazardSystem.tagMap.replaceAll((tag, data) -> removeHydroactive(data));
    }

    private static HazardData removeHydroactive(HazardData original) {
        if (original.entries.stream()
                .noneMatch(entry -> entry.type instanceof HazardTypeHydroactive)) return original;
        HazardData copy = copy(original);
        copy.entries.removeIf(entry -> entry.type instanceof HazardTypeHydroactive);
        return copy;
    }

    private static HazardData copy(HazardData original) {
        HazardData result = new HazardData();
        if (original != null) {
            result.setMutex(original.getMutex()).setPriority(original.priority);
            for (HazardEntry entry : original.entries) result.addEntry(entry.clone());
        }
        return result;
    }

    public static HazardData replace(HazardData original, RadiationSpectrum spectrum) {
        HazardData result = new HazardData();
        if (original != null) {
            result.setMutex(original.getMutex()).setPriority(original.priority);
            boolean removed = false;
            for (HazardEntry entry : original.entries) {
                if (!removed && entry.type instanceof HazardTypeRadiation) {
                    removed = true;
                    continue;
                }
                result.addEntry(entry.clone());
            }
        }
        add(result, CursedRadiationHazard.ALPHA, spectrum.alpha(), NBTKey.ALPHA);
        add(result, CursedRadiationHazard.BETA, spectrum.beta(), NBTKey.BETA);
        add(result, CursedRadiationHazard.GAMMA, spectrum.gamma(), NBTKey.GAMMA);
        add(result, CursedRadiationHazard.NEUTRONS, spectrum.neutrons(), NBTKey.NEUTRONS);
        add(result, CursedRadiationHazard.XRAY, spectrum.xray(), NBTKey.XRAY);
        add(result, CursedRadiationHazard.RADON, spectrum.radon(), NBTKey.RADON);
        add(result, HazardRegistry.RADIATION, spectrum.activation(), NBTKey.ACTIVATION);
        return result;
    }

    private static void add(HazardData data, HazardKind type, double value, NBTKey key) {
        if (value > 0) data.addEntry(new HazardEntry(type, value).addMod(new NBTModifier(key)));
    }
}
