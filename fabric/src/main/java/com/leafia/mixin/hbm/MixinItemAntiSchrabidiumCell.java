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

import com.hbm.entity.effect.CloudFleijaEntity;
import com.hbm.items.special.AntiSchrabidiumCellItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AntiSchrabidiumCellItem.class)
public abstract class MixinItemAntiSchrabidiumCell {
    @ModifyExpressionValue(
            method = "updateDroppedItem",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/entity/effect/CloudFleijaEntity;statFac(Lnet/minecraft/world/level/Level;IDDD)Lcom/hbm/entity/effect/CloudFleijaEntity;"))
    private CloudFleijaEntity leafia$antiCloud(CloudFleijaEntity cloud) {
        ((com.leafia.entity.effect.FolkvangrCloud) (cloud)).dfc$antischrab(true);
        return cloud;
    }
}
