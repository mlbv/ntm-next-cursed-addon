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

package com.leafia.mixin;

import com.leafia.blockentity.machine.elevator.ElevatorCollision;
import com.leafia.entity.logic.ElevatorCabinEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityGetter.class)
public interface MixinEntityGetter {
    @Inject(method = "getEntityCollisions", at = @At("RETURN"), cancellable = true)
    private void leafia$elevatorShell(
            @Nullable Entity source, AABB area, CallbackInfoReturnable<List<VoxelShape>> callback) {
        if (area.getSize() < 1E-7) return;
        ArrayList<VoxelShape> result = null;
        for (var cabin :
                ((EntityGetter) this).getEntitiesOfClass(ElevatorCabinEntity.class, area)) {
            if (cabin == source || source != null && source.isPassengerOfSameVehicle(cabin))
                continue;
            var shapes = ElevatorCollision.shapes(cabin, area);
            if (shapes.isEmpty()) continue;
            if (result == null) result = new ArrayList<>(callback.getReturnValue());
            result.addAll(shapes);
        }
        if (result != null) callback.setReturnValue(List.copyOf(result));
    }
}
