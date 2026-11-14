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

package com.leafia.mixin;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.Properties.class)
public abstract class MixinProperties {
    @Inject(method = "setId", at = @At("TAIL"))
    private void leafia$authoredProperties(
            ResourceKey<Block> key, CallbackInfoReturnable<BlockBehaviour.Properties> callback) {
        var id = key.identifier();
        if (id.getNamespace().equals("leafia") && id.getPath().equals("control_panel_custom")) {
            ((BlockBehaviour.Properties) (Object) this).explosionResistance(18);
            return;
        }
        if (!id.getNamespace().equals("hbm")) return;
        var properties = (BlockBehaviour.Properties) (Object) this;
        switch (id.getPath()) {
            case "dfc_core" -> properties.explosionResistance(65_000_000F);
            case "dfc_emitter", "dfc_receiver", "dfc_injector", "dfc_stabilizer" ->
                    properties.explosionResistance(30);
            case "deco_aluminium",
                    "deco_asbestos",
                    "deco_beryllium",
                    "deco_lead",
                    "deco_steel",
                    "deco_tungsten",
                    "deco_titanium",
                    "deco_red_copper",
                    "control_panel_custom",
                    "steel_corner",
                    "steel_wall",
                    "steel_roof",
                    "steel_scaffold" ->
                    properties.explosionResistance(18);
            case "steel_grate", "steel_grate_wide" -> properties.explosionResistance(9);
            case "block_corium", "block_corium_cobble" -> properties.destroyTime(12);
        }
    }
}
