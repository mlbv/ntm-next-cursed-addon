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

import com.leafia.blockentity.machine.pwr.PWRDebrisKind;
import com.leafia.items.CursedDataComponents;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class PWRDebrisItem extends Item {
    public final PWRDebrisKind kind;
    public final boolean canRestore;
    private final String typeName;

    public PWRDebrisItem(
            Properties properties, PWRDebrisKind kind, boolean canRestore, String typeName) {
        super(properties);
        this.kind = kind;
        this.canRestore = canRestore;
        this.typeName = typeName;
    }

    @Override
    public Component getName(ItemStack stack) {
        Component type = Component.translatable(typeName);
        var origin = stack.get(CursedDataComponents.ORIGIN.get());
        if (origin == null) return type;
        String block = origin.state().getBlock().getName().getString(),
                switchWord =
                        Component.translatable("item.lwrdebris.conjunctive.switch").getString();
        String key =
                "item.lwrdebris.conjunctive"
                        + (block.toLowerCase(Locale.ROOT)
                                        .contains(switchWord.toLowerCase(Locale.ROOT))
                                ? ".alt"
                                : "");
        return Component.literal(
                Component.translatable(key)
                        .getString()
                        .replace("{type}", type.getString())
                        .replace("{block}", block));
    }
}
