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

package com.leafia.entity.missile;

import com.hbm.blockentity.ordnance.launch.LaunchPlatformBlockEntity;
import com.hbm.entity.missile.MissileTier0Entity;
import com.hbm.explosion.ExplosionNukeCustom;
import com.hbm.explosion.assembly.ChargeYield;
import com.hbm.items.ModItems;
import com.leafia.entity.CursedEntities;
import com.leafia.items.CursedItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public final class CustomNukeMissileEntity extends MissileTier0Entity implements Airburst.Fuze {
    private static final ChargeYield UNARMED = new ChargeYield(0, 0, 0, 0, 0, 0, 0);

    public static final LaunchPlatformBlockEntity.ProjectileFactory LAUNCHER =
            level ->
                    new CustomNukeMissileEntity(
                            CursedEntities.ENTITY_MISSILE_CUSTOMNUKE.get(), level);

    private ChargeYield warhead = UNARMED;

    public CustomNukeMissileEntity(
            EntityType<? extends CustomNukeMissileEntity> type, Level level) {
        super(type, level);
    }

    public void arm(ChargeYield warhead) {
        this.warhead = warhead;
    }

    @Override
    public boolean detonatesInAir() {
        return (warhead.nuclear() > 0 || warhead.conventional() >= 75)
                && warhead.schrabidium() <= 0
                && warhead.antiMass() <= 0;
    }

    @Override
    public boolean survivesInterception() {
        return warhead.conventional() >= 75 || warhead.nuclear() > 0;
    }

    @Override
    public void detonate(@Nullable BlockHitResult mop) {
        ExplosionNukeCustom.explodeCustom(
                level(),
                getX(),
                getY(),
                getZ(),
                warhead.conventional(),
                warhead.nuclear(),
                warhead.thermonuclear(),
                warhead.antimatter(),
                warhead.fallout(),
                warhead.schrabidium(),
                warhead.antiMass());
    }

    @Override
    public Item missileItem() {
        return CursedItems.MISSILE_CUSTOMNUKE.get();
    }

    @Override
    public ItemStack rareDebris() {
        return new ItemStack(ModItems.CIRCUIT_CONTROLLER_ADVANCED.get(), 3);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        warhead =
                new ChargeYield(
                        input.getFloatOr("custom_tnt", 0),
                        input.getFloatOr("custom_nuke", 0),
                        input.getFloatOr("custom_hydro", 0),
                        input.getFloatOr("custom_amat", 0),
                        input.getFloatOr("custom_dirty", 0),
                        input.getFloatOr("custom_schrab", 0),
                        input.getFloatOr("custom_euph", 0));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putFloat("custom_tnt", warhead.conventional());
        output.putFloat("custom_nuke", warhead.nuclear());
        output.putFloat("custom_hydro", warhead.thermonuclear());
        output.putFloat("custom_amat", warhead.antimatter());
        output.putFloat("custom_dirty", warhead.fallout());
        output.putFloat("custom_schrab", warhead.schrabidium());
        output.putFloat("custom_euph", warhead.antiMass());
    }
}
