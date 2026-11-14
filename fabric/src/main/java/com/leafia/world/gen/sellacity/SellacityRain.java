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

package com.leafia.world.gen.sellacity;

import com.hbm.util.ContaminationUtil.ContaminationType;
import com.hbm.util.ContaminationUtil.HazardType;
import com.hbm.util.ContaminationUtil;
import com.leafia.world.CursedWorldServerConfig;
import com.leafia.world.biome.CursedBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public final class SellacityRain {
    private SellacityRain() {}

    public static void tick(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level) || entity.isSpectator()) return;
        var position =
                BlockPos.containing(
                        entity.getX() + .5,
                        entity.getY() + entity.getBbHeight() - .1,
                        entity.getZ() + .5);
        for (int x = (position.getX() - 2) >> 4; x <= ((position.getX() + 2) >> 4); x++)
            for (int z = (position.getZ() - 2) >> 4; z <= ((position.getZ() + 2) >> 4); z++)
                if (level.getChunkSource().getChunkNow(x, z) == null) return;
        var biome = level.getBiome(position);
        if (biome.is(CursedBiomes.BARRENS) || biome.is(CursedBiomes.RUINS)) {
            if (!level.isRainingAt(position)) return;
            var poison = entity.getEffect(MobEffects.POISON);
            if (poison == null || poison.getDuration() <= 5)
                entity.addEffect(new MobEffectInstance(MobEffects.POISON, 35, 1, false, false));
            ContaminationUtil.contaminate(
                    entity, HazardType.RADIATION, ContaminationType.CREATIVE, .5);
        } else if ((biome.is(CursedBiomes.DIGAMMA_CRATER)
                        || CursedWorldServerConfig.globalDigamma())
                && Math.floorMod(level.getServer().getTickCount() - 1, 70) == 0
                && level.canSeeSky(position)) {
            ContaminationUtil.contaminate(
                    entity,
                    HazardType.DIGAMMA,
                    ContaminationType.CREATIVE,
                    .01F + level.getRandom().nextFloat() * .02F);
        }
    }
}
