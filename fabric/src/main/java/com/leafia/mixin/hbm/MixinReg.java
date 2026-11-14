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

import com.hbm.client.model.BlockModel;
import com.hbm.registration.Reg;
import com.leafia.client.ForeignBakedBy;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Reg.class)
public abstract class MixinReg {
    @ModifyReturnValue(
            method = "bakedBy(Lnet/minecraft/resources/Identifier;)Ljava/util/function/Supplier;",
            at = @At("RETURN"))
    private static Supplier<BlockModel<?>> leafia$foreignModel(
            Supplier<BlockModel<?>> model, @Local(argsOnly = true) Identifier block) {
        return model != null ? model : ForeignBakedBy.get(block);
    }

    @ModifyReturnValue(method = "bakedBy()Ljava/util/Map;", at = @At("RETURN"))
    private static Map<Identifier, Supplier<BlockModel<?>>> leafia$foreignModels(
            Map<Identifier, Supplier<BlockModel<?>>> models) {
        return ForeignBakedBy.merge(models);
    }
}
