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

import com.hbm.client.render.flywheel.LaunchPadVisual;
import com.leafia.blocks.bomb.CustomNukeMissileContent;
import com.leafia.items.CursedItems;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = LaunchPadVisual.class, remap = false)
public abstract class MixinLaunchPadVisual {
    @ModifyReturnValue(method = "textureFor", at = @At("TAIL"))
    private static @Nullable Identifier leafia$customNuke(
            @Nullable Identifier original, Item item) {
        return item == CursedItems.MISSILE_CUSTOMNUKE.get()
                ? CustomNukeMissileContent.TEXTURE
                : original;
    }
}
