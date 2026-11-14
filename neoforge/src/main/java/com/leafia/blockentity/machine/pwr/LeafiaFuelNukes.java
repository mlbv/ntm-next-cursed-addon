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

package com.leafia.blockentity.machine.pwr;

import com.hbm.entity.ModEntities;
import com.hbm.entity.effect.CloudFleijaEntity;
import com.hbm.entity.effect.NukeTorexEntity;
import com.hbm.entity.logic.BalefireEntity;
import com.hbm.entity.logic.NukeExplosionMK3Entity;
import com.hbm.entity.logic.NukeExplosionMK5Entity;
import com.hbm.extprop.LivingHazards;
import com.leafia.advancement.PWRAdvancements;
import com.leafia.entity.effect.DigammaFallout;
import com.leafia.entity.effect.LeafiaTorexes;
import com.leafia.items.machine.LeafiaFuelDefinition;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public final class LeafiaFuelNukes {
    private LeafiaFuelNukes() {}

    public static void detonate(
            ServerLevel level, BlockPos position, LeafiaFuelDefinition definition) {
        float x = position.getX() + .5F, y = position.getY() + .5F, z = position.getZ() + .5F;
        switch (definition) {
            case BALEFIRE, BLAZINGBALEFIRE -> {
                NukeTorexEntity.statFacBale(level, x, y, z, 180);
                var blast = new BalefireEntity(ModEntities.BALEFIRE.get(), level);
                blast.setPos(x, y, z);
                blast.destructionRange = 280;
                level.addFreshEntity(blast);
            }
            case DGOMEGA -> {
                var livingEntities = new ArrayList<LivingEntity>();
                for (var entity : level.getAllEntities())
                    if (entity instanceof LivingEntity living && !living.isSpectator())
                        livingEntities.add(living);
                for (var living : livingEntities) {
                    double dx = living.getX() - x, dy = living.getY() - y, dz = living.getZ() - z;
                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    double before = LivingHazards.digamma(living),
                            after = Math.max(before, Math.min(50 - distance / 20, 9.99999999));
                    LivingHazards.setDigamma(living, after);
                    if (after > before && living instanceof ServerPlayer player)
                        PWRAdvancements.emit(player, PWREventTrigger.Kind.DIGAMMA_FUEL);
                }
                LeafiaTorexes.digamma(level, x, y, z, 50);
                var blast = NukeExplosionMK5Entity.statFac(level, 50, x, y, z);
                DigammaFallout.apply(blast);
                level.addFreshEntity(blast);
            }
            case SA326 -> {
                var blast = NukeExplosionMK3Entity.statFacFleija(level, x, y, z, 50);
                if (!blast.isRemoved()) {
                    level.addFreshEntity(blast);
                    level.addFreshEntity(CloudFleijaEntity.statFac(level, 50, x, y, z));
                }
            }
            default -> {
                NukeTorexEntity.statFac(level, x, y, z, 100);
                level.addFreshEntity(NukeExplosionMK5Entity.statFac(level, 100, x, y, z));
            }
        }
    }
}
