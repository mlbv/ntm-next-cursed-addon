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

package com.leafia.blocks.bomb;

import com.hbm.explosion.vanillant.ComposableExplosion;
import com.hbm.explosion.vanillant.standard.WeaponExplosionEntityProcessor;
import com.hbm.items.weapon.sedna.factory.ConfettiUtil;
import com.hbm.lib.ModifiedDamageSource;
import com.leafia.lib.LandmineDamageTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class CursedLandmineProcessor extends WeaponExplosionEntityProcessor {
    private final boolean playerPlaced;

    public CursedLandmineProcessor(double nodeDistance, float damage, boolean playerPlaced) {
        super(nodeDistance, playerPlaced ? 600_000 : damage * 4.5F);
        this.playerPlaced = playerPlaced;
    }

    @Override
    public void attack(Entity entity, ComposableExplosion source, float amount) {
        if (!entity.isAlive()) return;
        if (!playerPlaced) {
            amount *= .5F;
            if (amount <= 22) amount = Math.min(amount, 11);
        }
        DamageSource damage =
                new DamageSource(
                        source.level()
                                .registryAccess()
                                .lookupOrThrow(Registries.DAMAGE_TYPE)
                                .getOrThrow(
                                        playerPlaced
                                                ? LandmineDamageTypes.PLAYER_MINE
                                                : LandmineDamageTypes.MINE));
        if (entity instanceof LivingEntity living) {
            living.hurtServer(
                    source.level(),
                    ModifiedDamageSource.of(damage, true, 0, pierceThreshold(), pierceResistance()),
                    amount);
            if (!living.isAlive()) ConfettiUtil.decideConfetti(living, damage);
        } else if (source.level() instanceof ServerLevel server) {
            entity.hurtServer(server, damage, amount);
        }
    }
}
