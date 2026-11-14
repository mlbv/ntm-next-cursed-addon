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

import com.hbm.client.render.ArmorHeadRenderer;
import com.hbm.main.ResourceManager;
import com.leafia.items.CursedItems;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ArmorHeadRenderer.class, remap = false)
public abstract class MixinArmorHeadRenderer {
    @Unique private static ArmorHeadRenderer.@Nullable Mask leafia$radGlasses;

    @Inject(method = "resolve", at = @At("HEAD"), cancellable = true)
    private static void leafia$radGlassesMask(
            ItemStack stack, CallbackInfoReturnable<ArmorHeadRenderer.Mask> callback) {
        if (stack.getItem() != CursedItems.RADGLASSES.get()) return;
        if (leafia$radGlasses == null)
            leafia$radGlasses =
                    new ArmorHeadRenderer.WholeMeshMask(
                            ResourceManager.armor_goggles,
                            Identifier.parse("leafia:textures/armor/goggle_rad.png"));
        callback.setReturnValue(leafia$radGlasses);
    }
}
