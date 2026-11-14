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

package com.leafia.items.weapon.grenade;

import com.hbm.config.BombConfig;
import com.hbm.entity.ModEntities;
import com.hbm.entity.effect.CloudSoliniumEntity;
import com.hbm.entity.grenade.GrenadeUniversalEntity;
import com.hbm.entity.logic.NukeExplosionMK3Entity;
import com.hbm.items.weapon.grenade.GrenadeFillingDefinition;
import com.hbm.items.weapon.grenade.GrenadeFillingItem;
import com.hbm.items.weapon.grenade.GrenadeShellItem.EnumGrenadeShell;
import com.leafia.entity.effect.Annihilation;
import com.leafia.items.CursedItems;
import java.util.Locale;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public enum CursedGrenadeFilling implements GrenadeFillingDefinition {
    NULL(0xc2c2c2, 0x383838, EnumGrenadeShell.FRAG) {
        @Override
        protected void detonate(ServerLevel level, GrenadeUniversalEntity grenade) {
            Annihilation.startCube(level, grenade.blockPosition(), 3).advance();
        }
    },
    SOL(0x114eaf, 0x000000, EnumGrenadeShell.NUKE) {
        @Override
        protected void detonate(ServerLevel level, GrenadeUniversalEntity grenade) {
            level.playSound(
                    null,
                    grenade.getX(),
                    grenade.getY(),
                    grenade.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(),
                    SoundSource.BLOCKS,
                    10,
                    level.getRandom().nextFloat() * .1F + .9F);
            var blast = new NukeExplosionMK3Entity(ModEntities.NUKE_EXPLOSION_MK3.get(), level);
            blast.setPos(grenade.position());
            blast.destructionRange = 25;
            blast.speed = BombConfig.blastSpeed;
            blast.coefficient = 1;
            blast.extType = 1;
            level.addFreshEntity(blast);
            level.addFreshEntity(
                    CloudSoliniumEntity.statFac(
                            level, 25, grenade.getX(), grenade.getY(), grenade.getZ()));
        }
    };
    private final int bodyColor, labelColor;
    private final EnumGrenadeShell shell;
    private final Identifier id;

    CursedGrenadeFilling(int bodyColor, int labelColor, EnumGrenadeShell shell) {
        this.bodyColor = bodyColor;
        this.labelColor = labelColor;
        this.shell = shell;
        this.id = Identifier.fromNamespaceAndPath("leafia", name().toLowerCase(Locale.ROOT));
    }

    @Override
    public Identifier id() {
        return id;
    }

    @Override
    public int bodyColor() {
        return bodyColor;
    }

    @Override
    public int labelColor() {
        return labelColor;
    }

    @Override
    public boolean compatible(EnumGrenadeShell shell) {
        return this.shell == shell;
    }

    @Override
    public GrenadeFillingItem item() {
        return CursedItems.GRENADE_FILLINGS.get(this);
    }

    @Override
    public void explode(GrenadeUniversalEntity grenade) {
        if (grenade.level() instanceof ServerLevel level) detonate(level, grenade);
    }

    protected abstract void detonate(ServerLevel level, GrenadeUniversalEntity grenade);
}
