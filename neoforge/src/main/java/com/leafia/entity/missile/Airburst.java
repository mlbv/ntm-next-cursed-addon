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

import com.hbm.entity.missile.Missile;
import com.hbm.items.ModItems;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public final class Airburst {
    public static final double REACH = 20;
    public static final double HEIGHT = 50;
    private static @Nullable Set<Item> table;

    private Airburst() {}

    public interface Fuze {
        boolean detonatesInAir();

        boolean survivesInterception();
    }

    public static boolean detonatesInAir(Missile missile) {
        return missile instanceof Fuze fuze
                ? fuze.detonatesInAir()
                : inTable(missile.missileItem());
    }

    public static boolean survivesInterception(Missile missile) {
        return missile instanceof Fuze fuze ? fuze.survivesInterception() : detonatesInAir(missile);
    }

    public static boolean inTable(Item item) {
        Set<Item> items = table;
        if (items == null) {
            items =
                    Set.of(
                            ModItems.MISSILE_MICRO.get(),
                            ModItems.MISSILE_NUCLEAR.get(),
                            ModItems.MISSILE_NUCLEAR_CLUSTER.get(),
                            ModItems.MISSILE_DOOMSDAY.get(),
                            ModItems.MISSILE_EMP.get(),
                            ModItems.MISSILE_EMP_STRONG.get());
            table = items;
        }
        return items.contains(item);
    }

    public static boolean inWindow(Missile missile) {
        int ground =
                missile.level()
                        .getHeight(
                                Heightmap.Types.MOTION_BLOCKING,
                                Mth.floor(missile.getX()),
                                Mth.floor(missile.getZ()));
        return Math.abs(missile.targetX - missile.getX()) < REACH
                && Math.abs(missile.targetZ - missile.getZ()) < REACH
                && missile.getY() - ground < HEIGHT;
    }

    public static void detonate(Missile missile) {
        missile.detonate(
                new BlockHitResult(
                        missile.position(), Direction.UP, missile.blockPosition(), false));
    }
}
