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

package com.leafia.mixin.hbm;

import com.hbm.client.model.Meshes;
import com.hbm.client.render.PadMissiles;
import com.leafia.blocks.bomb.CustomNukeMissileContent;
import com.leafia.items.CursedItems;
import java.util.Map;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PadMissiles.class, remap = false)
public abstract class MixinPadMissiles {
    @Inject(method = "fill", at = @At("TAIL"))
    private static void leafia$customNuke(
            Map<Item, PadMissiles.Missile> out, CallbackInfo callback) {
        out.put(
                CursedItems.MISSILE_CUSTOMNUKE.get(),
                new PadMissiles.Missile(
                        Meshes.load(CustomNukeMissileContent.MESH),
                        RenderTypes.entityCutoutCull(CustomNukeMissileContent.TEXTURE),
                        1F));
    }
}
