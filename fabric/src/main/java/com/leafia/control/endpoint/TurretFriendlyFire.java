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

package com.leafia.control.endpoint;

import com.hbm.blockentity.turret.TurretBaseNTBlockEntity;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class TurretFriendlyFire {
    private TurretFriendlyFire() {}

    public static boolean blocked(TurretBaseNTBlockEntity turret) {
        Entity target = turret.target;
        if (target == null) return false;
        Vec3 from = turret.getTurretPos();
        Vec3 to = turret.getEntityPos(target);
        var block =
                DfcAiming.segment(
                        turret.getLevel(),
                        from,
                        to,
                        null,
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE);
        if (block.getType() != HitResult.Type.MISS
                || from.distanceToSqr(block.getLocation()) < from.distanceToSqr(to))
            to = block.getLocation();
        Entity closest = null;
        double distance = from.distanceToSqr(to);
        for (Entity entity :
                turret.getLevel()
                        .getEntities(
                                target,
                                new AABB(from, to).inflate(.3),
                                candidate ->
                                        candidate instanceof LivingEntity
                                                && candidate.isAlive()
                                                && !candidate.isSpectator())) {
            AABB bounds = entity.getBoundingBox().inflate(.3);
            var hit = bounds.clip(from, to);
            double candidateDistance =
                    bounds.contains(from)
                            ? 0
                            : hit.map(from::distanceToSqr).orElse(Double.POSITIVE_INFINITY);
            if (candidateDistance < distance) {
                closest = entity;
                distance = candidateDistance;
            }
        }
        return closest != null && !turret.entityAcceptableTarget(closest);
    }
}
