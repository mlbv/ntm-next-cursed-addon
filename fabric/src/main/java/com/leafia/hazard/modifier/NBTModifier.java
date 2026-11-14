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

package com.leafia.hazard.modifier;

import com.hbm.hazard.modifier.HazardModifier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jspecify.annotations.Nullable;

public final class NBTModifier implements HazardModifier {
    private final NBTKey key;

    public NBTModifier(NBTKey key) {
        this.key = key;
    }

    @Override
    public double modify(ItemStack stack, @Nullable LivingEntity holder, double level) {
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).tag;
        if (data.contains(key.absKey)) return data.getDoubleOr(key.absKey, 0);
        if (data.contains(key.modKey)) return data.getDoubleOr(key.modKey, 0) * level;
        return level;
    }

    public void setAbsolute(ItemStack stack, double value) {
        setAbsolute(stack, key, value);
    }

    public void setMod(ItemStack stack, double value) {
        setMod(stack, key, value);
    }

    public static void setAbsolute(ItemStack stack, NBTKey key, double value) {
        set(stack, key.absKey, value);
    }

    public static void setMod(ItemStack stack, NBTKey key, double value) {
        set(stack, key.modKey, value);
    }

    private static void set(ItemStack stack, String key, double value) {
        if (DoubleTag.valueOf(value)
                .equals(
                        stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                                .tag
                                .get(key))) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putDouble(key, value));
    }

    public enum NBTKey {
        ALPHA("alpha"),
        BETA("beta"),
        GAMMA("gamma"),
        NEUTRONS("neutrons"),
        ACTIVATION("activation"),
        RADON("radon"),
        XRAY("xray");
        private final String absKey, modKey;

        NBTKey(String key) {
            absKey = key + "_abs";
            modKey = key + "_mod";
        }

        public String getAbsKey() {
            return absKey;
        }

        public String getModKey() {
            return modKey;
        }
    }
}
