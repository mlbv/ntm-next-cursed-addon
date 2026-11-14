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

package com.leafia.blockentity.network;

import com.hbm.inventory.recipes.ingredient.ComponentStatePredicate;
import com.hbm.items.ModDataComponents;
import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.world.item.ItemStack;

public enum FFPipeSelectionPredicate implements ComponentStatePredicate {
    INSTANCE;
    public static final Codec<FFPipeSelectionPredicate> CODEC = MapCodec.unitCodec(INSTANCE);
    public static RegistryHandle<DataComponentPredicate.Type<FFPipeSelectionPredicate>> TYPE;

    public static void register() {
        TYPE = Registrar.registerDataComponentPredicate("leafia:ff_pipe_selection", CODEC);
    }

    @Override
    public boolean matches(DataComponentGetter components) {
        var selected = components.get(ModDataComponents.FLUID_CONTENT.get());
        return selected == null || selected.amount() == 0 && selected.pressure() == 0;
    }

    @Override
    public boolean claims(DataComponentType<?> component, ItemStack stack) {
        return component == ModDataComponents.FLUID_CONTENT.get() && matches(stack);
    }
}
