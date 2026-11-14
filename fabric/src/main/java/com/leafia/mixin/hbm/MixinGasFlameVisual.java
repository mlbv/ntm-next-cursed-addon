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

import com.hbm.client.particle.GasFlameVisual;
import com.hbm.client.particle.ParticleModels;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.engine_room.flywheel.api.model.Model;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GasFlameVisual.class, remap = false)
public abstract class MixinGasFlameVisual {
    @ModifyExpressionValue(
            method = "<init>",
            at =
                    @At(
                            value = "FIELD",
                            target =
                                    "Lcom/hbm/client/particle/ParticleModels;UNLIT:Ldev/engine_room/flywheel/api/model/Model;"))
    private Model leafia$additive(Model original) {
        return ParticleModels.ADDITIVE;
    }
}
