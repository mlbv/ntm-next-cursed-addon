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

package com.leafia.blockentity.machine;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.entity.ModEntities;
import com.hbm.entity.effect.NukeTorexEntity;
import com.hbm.entity.logic.BalefireEntity;
import com.hbm.explosion.BlockConversionTable;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.leafia.blockentity.machine.pwr.LeafiaFuelNukes;
import com.leafia.items.machine.LeafiaFuelDefinition;
import com.leafia.items.machine.LeafiaFuelItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class RTGHeaterFailures {
    private RTGHeaterFailures() {}

    public static LeafiaFuelDefinition select(MachineBlockEntity heater) {
        LeafiaFuelDefinition selected = null;
        for (int slot = 0; slot < heater.getContainerSize(); slot++)
            if (heater.getItem(slot).getItem() instanceof LeafiaFuelItem rod) {
                if (selected == null || priority(rod.definition) >= priority(selected))
                    selected = rod.definition;
            }
        return selected;
    }

    private static int priority(LeafiaFuelDefinition definition) {
        return definition == LeafiaFuelDefinition.BALEFIRE
                        || definition == LeafiaFuelDefinition.BLAZINGBALEFIRE
                ? 20
                : 0;
    }

    public static void removeAndDetonate(
            MachineBlockEntity heater, LeafiaFuelDefinition definition, boolean nuclear) {
        var level = (ServerLevel) heater.getLevel();
        var position = heater.getBlockPos();
        for (int slot = 0; slot < heater.getContainerSize(); slot++)
            heater.setItem(slot, ItemStack.EMPTY);
        level.removeBlock(position, false);
        if (nuclear) {
            LeafiaFuelNukes.detonate(level, position, definition);
            return;
        }
        float radius = 2;
        if (priority(definition) == 20) {
            radius *= 2.5F;
            NukeTorexEntity.statFacBale(
                    level,
                    position.getX() + .5F,
                    position.getY() + .5F,
                    position.getZ() + .5F,
                    radius);
            var blast = new BalefireEntity(ModEntities.BALEFIRE.get(), level);
            blast.setPos(position.getX() + .5, position.getY() + .5, position.getZ() + .5);
            blast.destructionRange = (int) radius;
            level.addFreshEntity(blast);
        }
        RadiationSystemNT.incrementRad(level, position, 1000, 2000);
        level.explode(
                null,
                position.getX(),
                position.getY(),
                position.getZ(),
                radius * 1.5F,
                true,
                Level.ExplosionInteraction.BLOCK);
        BlockConversionTable.FALLOUT.sphere(level, position, (int) radius * 2, level.getRandom());
    }
}
