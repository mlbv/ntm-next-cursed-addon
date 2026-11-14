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

package com.leafia.fabric.mixin;

import com.hbm.platform.FabricTrEnergyOutbound;
import com.leafia.fabric.capability.CursedFabricEnergyFaces;
import java.util.function.BiFunction;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import team.reborn.energy.api.EnergyStorage;

@Mixin(FabricTrEnergyOutbound.class)
public abstract class MixinFabricTrEnergyOutbound {
    @ModifyArg(
            method = "registerMachineType",
            index = 1,
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/platform/Caps;registerForBlockEntity(Lnet/fabricmc/fabric/api/lookup/v1/block/BlockApiLookup;Ljava/util/function/BiFunction;Lnet/minecraft/world/level/block/entity/BlockEntityType;)V"))
    @SuppressWarnings("unchecked")
    private static BiFunction<?, ?, ?> leafia$ownedEnergy(BiFunction<?, ?, ?> projection) {
        return CursedFabricEnergyFaces.wrap(
                (BiFunction<BlockEntity, Direction, EnergyStorage>) projection);
    }
}
