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

import com.hbm.client.particle.CoolingTowerParticle;
import com.leafia.blockentity.machine.CursedWind;
import com.leafia.blockentity.machine.WindTurbineMath;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CoolingTowerParticle.class)
public abstract class MixinParticleCoolingTower extends Particle {
    protected MixinParticleCoolingTower(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Redirect(
            method = "tick",
            at =
                    @At(
                            value = "FIELD",
                            target = "Lcom/hbm/client/particle/CoolingTowerParticle;windDir:Z"))
    private boolean cursed$dynamicWind(CoolingTowerParticle particle) {
        double multiplier = CursedWind.multiplier(level);
        if (multiplier > 0) {
            double acceleration =
                    WindTurbineMath.coolingAcceleration(CursedWind.clientPower(), multiplier);
            zd += Math.cos(CursedWind.clientAngle() / 180 * Math.PI) * acceleration;
            xd -= Math.sin(CursedWind.clientAngle() / 180 * Math.PI) * acceleration;
        }
        return false;
    }
}
