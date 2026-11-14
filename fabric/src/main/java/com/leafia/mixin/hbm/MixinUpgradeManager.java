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

import com.hbm.blockentity.UpgradeInfoProvider;
import com.hbm.items.machine.upgrade.UpgradeManager;
import com.leafia.items.machine.ControlUpgradeItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(UpgradeManager.class)
public abstract class MixinUpgradeManager {
    @Shadow @Final private UpgradeInfoProvider provider;
    @Shadow @Final private int[] levels;

    @Inject(method = "scan", at = @At("TAIL"))
    private void leafia$capByRadio(Container container, int start, int end, CallbackInfo ci) {
        if (!(provider instanceof BlockEntity owner)
                || !(owner.getLevel() instanceof ServerLevel level)) return;
        int cap = ControlUpgradeItem.cap(level, container, start, end);
        if (cap == ControlUpgradeItem.NO_CAP) return;
        for (int type = 0; type < levels.length; type++) levels[type] = Math.min(levels[type], cap);
    }
}
