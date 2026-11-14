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

import com.hbm.blockentity.machine.reactor.ResearchReactorBlockEntity;
import com.leafia.blockentity.machine.ResearchLeafiaFuel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ResearchReactorBlockEntity.class, remap = false)
public abstract class MixinResearchColumn {
    @Inject(
            method = "tickServer",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/blockentity/machine/reactor/ResearchReactorBlockEntity;reactPlates()V",
                            shift = At.Shift.AFTER),
            cancellable = true,
            require = 1)
    private void leafia$react(CallbackInfo callback) {
        var reactor = (ResearchReactorBlockEntity) (Object) this;
        var outcome = ResearchLeafiaFuel.tick(reactor);
        if (outcome == ResearchLeafiaFuel.Outcome.SPILLAGE) reactor.failColumn();
        if (outcome != ResearchLeafiaFuel.Outcome.CONTINUE) callback.cancel();
    }
}
