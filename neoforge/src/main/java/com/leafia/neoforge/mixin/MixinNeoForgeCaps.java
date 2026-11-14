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

package com.leafia.neoforge.mixin;

import com.hbm.platform.Caps;
import com.leafia.neoforge.capability.CursedNeoForgeCaps;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.IBlockCapabilityProvider;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Caps.class)
public abstract class MixinNeoForgeCaps {
    @ModifyArg(
            method = "registerFluidBlocks",
            index = 2,
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/platform/Caps;registerBlock(Lnet/neoforged/neoforge/capabilities/RegisterCapabilitiesEvent;Lnet/neoforged/neoforge/capabilities/BlockCapability;Lnet/neoforged/neoforge/capabilities/IBlockCapabilityProvider;[Lnet/minecraft/world/level/block/Block;)V"))
    @SuppressWarnings("unchecked")
    private static IBlockCapabilityProvider<?, ?> leafia$fluidSurfaces(
            IBlockCapabilityProvider<?, ?> projection) {
        return CursedNeoForgeCaps.fluid(
                (IBlockCapabilityProvider<ResourceHandler<FluidResource>, Direction>) projection);
    }

    @ModifyArg(
            method = "registerEnergy0",
            index = 3,
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/platform/Caps;registerBlockEntity(Lnet/neoforged/neoforge/capabilities/RegisterCapabilitiesEvent;Lnet/neoforged/neoforge/capabilities/BlockCapability;Lnet/minecraft/world/level/block/entity/BlockEntityType;Lnet/neoforged/neoforge/capabilities/ICapabilityProvider;)V"))
    @SuppressWarnings("unchecked")
    private static ICapabilityProvider<?, ?, ?> leafia$ownedEnergy(
            ICapabilityProvider<?, ?, ?> projection) {
        return CursedNeoForgeCaps.ownedEnergy(
                (ICapabilityProvider<BlockEntity, Direction, EnergyHandler>) projection);
    }

    @WrapMethod(method = "registerBlock")
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void leafia$nativeEnergy(
            RegisterCapabilitiesEvent event,
            BlockCapability cap,
            IBlockCapabilityProvider provider,
            Block[] blocks,
            Operation<Void> original) {
        original.call(
                event,
                cap,
                cap == Capabilities.Energy.BLOCK
                        ? CursedNeoForgeCaps.energy(
                                (IBlockCapabilityProvider<EnergyHandler, Direction>) provider)
                        : provider,
                blocks);
    }
}
