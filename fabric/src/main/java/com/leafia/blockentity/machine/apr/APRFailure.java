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

package com.leafia.blockentity.machine.apr;

import com.hbm.advancement.AwardRegions;
import com.hbm.data.MobData;
import com.hbm.extprop.PlayerState;
import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

public final class APRFailure {
    public static final RegistryHandle<APRFailureTrigger> TRIGGER =
            Registrar.registerCriterionTrigger("leafia:apr_failure", new APRFailureTrigger());

    private APRFailure() {}

    public static void register() {}

    public static void trigger(ServerLevel level, BlockPos position) {
        AwardRegions.nearby(
                level,
                new AABB(position).inflate(200),
                player -> {
                    TRIGGER.get().trigger(player);
                    if (MobData.ENABLE_ELEMENTALS.get())
                        PlayerState.getOrCreate(player).radMark = true;
                });
    }
}
