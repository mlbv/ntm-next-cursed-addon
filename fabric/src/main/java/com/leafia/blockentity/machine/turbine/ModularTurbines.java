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

package com.leafia.blockentity.machine.turbine;

import com.hbm.items.CreativeContents;
import com.hbm.registration.Reg;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.machine.turbine.TurbineComponentBlock;
import com.leafia.client.model.TurbineBakedModel.Family;
import com.leafia.items.CursedCreativeContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModularTurbines {

    private ModularTurbines() {}

    public static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .strength(5, 30)
                .requiresCorrectToolForDrops()
                .noOcclusion();
    }

    public static <B extends TurbineComponentBlock> Reg.Handle<B> declaration(
            Reg.Handle<B> handle, String name, TurbinePart part) {
        var declared = handle.bakedBy(() -> new Family());
        switch (part.role()) {
            case SHAFT, FLYWHEEL -> {}
            case BLADES -> {}
            default -> {}
        }
        if (part.role() == TurbinePart.Role.CORE)
            ;
        else
            ;
        return declared;
    }

    public static void register() {
        TurbineConfig.register();
        TurbineEffects.register();
        for (var handle : CursedBlocks.MODULAR_TURBINES)
            CursedCreativeContents.insertBefore(
                    CreativeContents.Tab.MACHINES,
                    Identifier.parse("leafia:wind_turbine_medium"),
                    () -> new ItemStack(handle.get()));
    }
}
