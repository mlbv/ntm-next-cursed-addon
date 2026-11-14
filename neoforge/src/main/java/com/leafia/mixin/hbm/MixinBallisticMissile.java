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

import com.hbm.entity.missile.Missile;
import com.leafia.entity.missile.Airburst;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Missile.class, remap = false)
public abstract class MixinBallisticMissile {
    @Unique private byte leafia$tableFuze;

    @Shadow
    protected abstract void killMissile();

    @Unique
    private boolean leafia$detonatesInAir() {
        var missile = (Missile) (Object) this;
        if (missile instanceof Airburst.Fuze fuze) return fuze.detonatesInAir();
        if (leafia$tableFuze == 0)
            leafia$tableFuze = Airburst.detonatesInAir(missile) ? (byte) 1 : (byte) 2;
        return leafia$tableFuze == 1;
    }

    @Inject(
            method = "fly",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/util/ChunkUtil;holdOwnChunk(Lnet/minecraft/world/entity/Entity;)V"),
            cancellable = true)
    private void leafia$airburst(CallbackInfo callback) {
        var missile = (Missile) (Object) this;
        if (!leafia$detonatesInAir() || !Airburst.inWindow(missile)) return;
        Airburst.detonate(missile);
        missile.discard();
        callback.cancel();
    }

    @Inject(method = "onFlightImpact", at = @At("HEAD"), cancellable = true)
    private void leafia$contact(BlockHitResult hit, CallbackInfo callback) {
        if (!leafia$detonatesInAir()) return;
        killMissile();
        callback.cancel();
    }

    @Inject(method = "killMissile", at = @At("HEAD"), cancellable = true)
    private void leafia$interception(CallbackInfo callback) {
        var missile = (Missile) (Object) this;
        if (missile.isRemoved()) return;
        if (missile instanceof Airburst.Fuze fuze
                ? fuze.survivesInterception()
                : leafia$detonatesInAir()) return;
        missile.discard();
        Airburst.detonate(missile);
        callback.cancel();
    }
}
