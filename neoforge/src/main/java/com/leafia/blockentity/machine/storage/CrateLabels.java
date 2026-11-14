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

package com.leafia.blockentity.machine.storage;

import com.hbm.blockentity.machine.storage.CrateBlockEntity;
import com.hbm.blockentity.machine.storage.CrateType;
import com.hbm.registration.ItemStates;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;

public interface CrateLabels {
    String label(int index);

    void label(int index, String text);

    ItemStack labelIcon();

    void labelIcon(ItemStack source);

    CompoundTag labelsNBT();

    void readLabelsNBT(CompoundTag tag);

    static boolean supported(CrateBlockEntity crate) {
        return crate.crateType != CrateType.SAFE;
    }

    static int sideIndex(Direction side) {
        if (!side.getAxis().isHorizontal())
            throw new IllegalArgumentException("Crate labels require a horizontal face");
        return Math.floorMod(3 - side.get2DDataValue(), 4);
    }

    static boolean validLabel(int index, String text) {
        if (index < 0 || index > 6 || text.length() > (index == 5 ? 2 : 32)) return false;
        for (int offset = 0; offset < text.length(); offset++)
            if (!StringUtil.isAllowedChatCharacter(text.charAt(offset))) return false;
        return true;
    }

    static ItemStack projectIcon(ItemStack source) {
        if (source.isEmpty()) return ItemStack.EMPTY;
        ItemStack result = new ItemStack(source.getItem());
        var damage = source.getTyped(DataComponents.DAMAGE);
        if (damage != null) result.set(damage);
        for (var type : ItemStates.of(source.getItem())) {
            var value = source.getTyped(type);
            if (value == null) result.remove(type);
            else result.set(value);
        }
        return result;
    }
}
