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

import com.hbm.client.render.flywheel.ItemVisuals;
import com.leafia.Cursed;
import com.leafia.client.CursedItemVisuals;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ItemVisuals.class, remap = false)
public abstract class MixinItemVisuals {
    @ModifyExpressionValue(
            method = "register",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;equals(Ljava/lang/Object;)Z"))
    private static boolean leafia$namespace(boolean original, @Local Identifier id) {
        return original || id.getNamespace().equals(Cursed.MOD_ID);
    }

    @ModifyExpressionValue(
            method = "declares(Lcom/google/gson/JsonElement;)Z",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Ljava/lang/String;equals(Ljava/lang/Object;)Z",
                            ordinal = 1))
    private static boolean leafia$typeNamespace(boolean original, @Local Identifier type) {
        return original || CursedItemVisuals.declares(type);
    }

    @ModifyExpressionValue(
            method = "declares(Lcom/google/gson/JsonElement;)Z",
            at = @At(value = "INVOKE", target = "Ljava/util/Set;contains(Ljava/lang/Object;)Z"))
    private static boolean leafia$typePath(boolean original, @Local Identifier type) {
        return original || CursedItemVisuals.declares(type);
    }
}
