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

import com.hbm.blocks.generic.SellafieldSlakedBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SellafieldSlakedBlock.class)
public abstract class MixinBlockSellafieldSlaked {
    @Inject(method = "tint", at = @At("HEAD"), cancellable = true, remap = false)
    private static void leafia$shade(int shade, CallbackInfoReturnable<Integer> callback) {
        float brightness = 1F - (float) Math.pow(Math.min(shade, 9) / 11F, .75);
        int channel = (int) (brightness * 255F + .5F);
        callback.setReturnValue(0xFF000000 | channel << 16 | channel << 8 | channel);
    }
}
