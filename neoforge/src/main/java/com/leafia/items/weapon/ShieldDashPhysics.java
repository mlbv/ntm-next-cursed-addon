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

package com.leafia.items.weapon;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ShieldDashPhysics {
    private ShieldDashPhysics() {}

    public static Vec3 velocity(float yaw) {
        float angle = -yaw * .017453292F - (float) Math.PI;
        float x = Mth.sin(angle) * -Mth.cos(0), z = Mth.cos(angle) * -Mth.cos(0);
        return new Vec3(x, 0, z).scale(1.75).add(0, .4, 0);
    }

    public static AABB hitVolume(Player player) {
        return new AABB(
                player.getX() - .35,
                player.getY() - 1,
                player.getZ() - .35,
                player.getX() + .35,
                player.getY() + player.getEyeHeight() + .05,
                player.getZ() + .35);
    }
}
