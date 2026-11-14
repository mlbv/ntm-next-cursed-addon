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

import com.hbm.config.BalanceConfig;
import com.hbm.data.RadiationData;
import com.hbm.hazard.helper.HazardHelper;
import com.hbm.hazard.type.HazardTypeHot;
import com.leafia.hazard.CursedAdvisorWarnings;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HazardTypeHot.class)
public abstract class MixinHazardTypeHot {
    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void advisor$hot(
            LivingEntity target, float level, ItemStack stack, CallbackInfo callback) {
        if (target instanceof ServerPlayer player
                && !player.isCreative()
                && level > 0
                && !RadiationData.DISABLE_HOT.get()
                && !target.isInWaterOrRain()
                && (BalanceConfig.enable528 || !HazardHelper.isHoldingReacher(target)))
            CursedAdvisorWarnings.emit(player, 0);
    }
}
