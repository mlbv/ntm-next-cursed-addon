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

package com.leafia.hazard;

import com.hbm.hazard.HazardRegistry;
import com.hbm.hazard.type.HazardKind;
import com.hbm.items.ModItems;
import com.hbm.util.ContaminationUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public final class CursedDigamma {
    public static final HazardKind CARRY = new CursedDigammaHazard();

    private CursedDigamma() {}

    public static void register() {
        HazardRegistry.registerType(Identifier.parse("leafia:digamma"), CARRY);
    }

    public static void radiate(
            ServerLevel level, double x, double y, double z, double range, float source) {
        for (LivingEntity entity :
                level.getEntitiesOfClass(
                        LivingEntity.class,
                        new AABB(
                                x - range, y - range, z - range, x + range, y + range,
                                z + range))) {
            if (entity.getType() == EntityTypes.OCELOT || entity.getType() == EntityTypes.CAT)
                continue;
            if (entity instanceof Player player
                    && (player.isCreative() || player.isSpectator() || euphemium(player))) continue;
            double dx = entity.getX() - x, dy = entity.getEyeY() - y, dz = entity.getZ() - z;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance > range) continue;
            double effective = Math.max(distance, range * 0.05D);
            float dose = source / (float) (effective * effective * effective);
            ContaminationUtil.applyDigammaData(entity, dose);
        }
    }

    private static boolean euphemium(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.EUPHEMIUM_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.EUPHEMIUM_PLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.EUPHEMIUM_LEGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.EUPHEMIUM_BOOTS.get());
    }
}
