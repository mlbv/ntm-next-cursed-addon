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

import com.hbm.platform.FabricFluidOutbound;
import com.leafia.fabric.capability.CursedFabricFluidFaces;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FabricFluidOutbound.class)
public abstract class MixinFabricFluidOutbound {
    @ModifyArg(
            method = "register",
            index = 1,
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/platform/Caps;registerForBlocks(Lnet/fabricmc/fabric/api/lookup/v1/block/BlockApiLookup;Lnet/fabricmc/fabric/api/lookup/v1/block/BlockApiLookup$BlockApiProvider;[Lnet/minecraft/world/level/block/Block;)V"))
    @SuppressWarnings("unchecked")
    private static BlockApiLookup.BlockApiProvider<?, ?> leafia$fluidSurfaces(
            BlockApiLookup.BlockApiProvider<?, ?> projection) {
        return CursedFabricFluidFaces.wrap(
                (BlockApiLookup.BlockApiProvider<Storage<FluidVariant>, Direction>) projection);
    }
}
