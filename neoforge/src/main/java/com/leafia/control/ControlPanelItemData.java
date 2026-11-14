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

package com.leafia.control;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.component.CustomData;
import org.slf4j.Logger;

public final class ControlPanelItemData {
    public static final int FORMAT_VERSION = 1;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<CustomData> CODEC =
            Codec.PASSTHROUGH.xmap(
                    ControlPanelItemData::read,
                    data -> new Dynamic<>(NbtOps.INSTANCE, data.copyTag()));

    private ControlPanelItemData() {}

    private static CustomData read(Dynamic<?> input) {
        Tag value =
                input.getValue() instanceof Tag tag
                        ? tag
                        : input.convert(NbtOps.INSTANCE).getValue();
        if (!(value instanceof CompoundTag tag)) return unusable(EditError.INVALID_DOCUMENT);
        if (!(tag.get("format") instanceof IntTag version) || version.value() != FORMAT_VERSION)
            return unusable(EditError.INVALID_DOCUMENT);
        if (isUnusable(tag)) return CustomData.of(tag);
        if (!(tag.get("panel") instanceof CompoundTag)
                || !(tag.keySet().equals(Set.of("format", "panel"))
                        || tag.keySet().equals(Set.of("format", "panel", "skin")))
                || tag.contains("skin") && !(tag.get("skin") instanceof StringTag))
            return unusable(EditError.INVALID_DOCUMENT);
        try {
            PanelWireBudget.requireNetworkTag(tag, EditPath.of(EditPath.Field.DOCUMENT), 0);
            return CustomData.of(tag);
        } catch (PanelFormatException invalid) {
            return unusable(invalid.error());
        }
    }

    public static boolean isUnusable(CompoundTag tag) {
        if (!tag.keySet().equals(Set.of("format", "unusable"))
                || !(tag.get("format") instanceof IntTag version)
                || version.value() != FORMAT_VERSION
                || !(tag.get("unusable") instanceof StringTag code)) return false;
        return code.value().equals(EditError.INVALID_DOCUMENT.id())
                || code.value().equals(EditError.LIMIT_EXCEEDED.id());
    }

    private static CustomData unusable(EditError reason) {
        EditError code = reason == EditError.LIMIT_EXCEEDED ? reason : EditError.INVALID_DOCUMENT;
        LOGGER.warn(
                "Quarantine saved control-panel item component: code={} path={}",
                code,
                EditPath.ROOT.displayValue());
        var marker = new CompoundTag();
        marker.putInt("format", FORMAT_VERSION);
        marker.putString("unusable", code.id());
        return CustomData.of(marker);
    }

    public static void requireUsable(CompoundTag tag) {
        if (isUnusable(tag)) {
            var code = tag.getString("unusable").orElseThrow();
            throw new PanelFormatException(
                    EditError.fromId(code), EditPath.ROOT, "Quarantined panel item component");
        }
        if (!(tag.get("format") instanceof IntTag version) || version.value() != FORMAT_VERSION)
            throw new PanelFormatException("Unsupported panel item component format");
        PanelWireBudget.requireNetworkTag(tag, EditPath.of(EditPath.Field.DOCUMENT), 0);
    }
}
