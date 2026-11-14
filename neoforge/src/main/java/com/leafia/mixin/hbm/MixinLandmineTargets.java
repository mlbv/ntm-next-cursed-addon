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

import com.hbm.blocks.bomb.APLandmineBlock;
import com.hbm.blocks.bomb.HELandmineBlock;
import com.hbm.blocks.bomb.NavalLandmineBlock;
import com.hbm.blocks.bomb.ShrapnelLandmineBlock;
import com.hbm.explosion.vanillant.standard.WeaponExplosionEntityProcessor;
import com.leafia.blocks.bomb.CursedLandmineProcessor;
import com.leafia.blocks.bomb.CursedLandmines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({
    APLandmineBlock.class,
    HELandmineBlock.class,
    ShrapnelLandmineBlock.class,
    NavalLandmineBlock.class
})
public abstract class MixinLandmineTargets {
    @Redirect(
            method = "explodeVariant",
            at =
                    @At(
                            value = "NEW",
                            target =
                                    "(DF)Lcom/hbm/explosion/vanillant/standard/WeaponExplosionEntityProcessor;"))
    private WeaponExplosionEntityProcessor leafia$damage(double nodeDistance, float damage) {
        return new CursedLandmineProcessor(nodeDistance, damage, CursedLandmines.playerPlaced());
    }
}
