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

package com.leafia.mixin.hbm;

import com.hbm.api.fluidmk2.FluidForwarder;
import com.hbm.api.fluidmk2.FluidHandler;
import com.hbm.api.fluidmk2.FluidNetwork;
import com.leafia.blockentity.network.AmatAdmission;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.hbm.api.fluidmk2.FluidNetwork$FluidGather")
public abstract class MixinFluidGather implements AmatAdmission.Gather {
    @Shadow Fluid fluid;
    @Shadow @Final DataComponentPatch components;
    @Shadow long round;
    @Shadow boolean serving;
    @Shadow long[] foreignViewPositions;
    @Shadow int foreignViewCount;
    @Unique private static final FluidHandler[] leafia$NO_HANDLERS = new FluidHandler[0];
    @Unique private static final long[] leafia$NO_LONGS = new long[0];
    @Unique
    private FluidHandler[] leafia$providers = leafia$NO_HANDLERS,
            leafia$receivers = leafia$NO_HANDLERS;
    @Unique private long[] leafia$positions = leafia$NO_LONGS, leafia$available = leafia$NO_LONGS;
    @Unique private int leafia$providerCount, leafia$receiverCount;
    @Unique private long leafia$face;
    @Unique private AmatAdmission.@Nullable Admission leafia$admission;
    @Unique private boolean leafia$admitted;

    @Override
    public int providers() {
        return leafia$providerCount;
    }

    @Override
    public FluidHandler provider(int index) {
        if (index < 0 || index >= leafia$providerCount) throw new IndexOutOfBoundsException(index);
        return leafia$providers[index];
    }

    @Override
    public BlockPos providerPosition(int index) {
        if (index < 0 || index >= leafia$providerCount) throw new IndexOutOfBoundsException(index);
        return BlockPos.of(leafia$positions[index]);
    }

    @Override
    public long providerAvailable(int index) {
        if (index < 0 || index >= leafia$providerCount) throw new IndexOutOfBoundsException(index);
        return leafia$available[index];
    }

    @Override
    public int receivers() {
        return leafia$receiverCount;
    }

    @Override
    public FluidHandler receiver(int index) {
        if (index < 0 || index >= leafia$receiverCount) throw new IndexOutOfBoundsException(index);
        return leafia$receivers[index];
    }

    @Override
    public void leafia$face(long position) {
        leafia$face = position;
    }

    @Override
    public AmatAdmission.@Nullable Admission leafia$admission() {
        return leafia$admission;
    }

    @Override
    public void leafia$admission(AmatAdmission.@Nullable Admission admission) {
        leafia$admission = admission;
    }

    @Override
    public boolean leafia$admitted() {
        return leafia$admitted;
    }

    @Override
    public void leafia$admitted(boolean admitted) {
        leafia$admitted = admitted;
    }

    @Override
    public long leafia$round() {
        return round;
    }

    @Override
    public boolean leafia$serving() {
        return serving;
    }

    @Override
    public Fluid leafia$fluid() {
        return fluid;
    }

    @Override
    public DataComponentPatch leafia$components() {
        return components;
    }

    @Override
    public void leafia$offer(FluidForwarder provider, long amount) {
        for (int index = 0; index < leafia$providerCount; index++) {
            if (leafia$providers[index] != provider
                    && leafia$providers[index].forwardingEndpoint() != provider) continue;
            leafia$available[index] = Math.max(leafia$available[index], amount);
            return;
        }
        leafia$record(provider, provider.getBlockPos().asLong(), amount);
    }

    @Unique
    private int leafia$record(FluidHandler provider, long position, long available) {
        if (leafia$providerCount == leafia$providers.length) {
            int size = Math.max(8, leafia$providerCount * 2);
            leafia$providers = Arrays.copyOf(leafia$providers, size);
            leafia$positions = Arrays.copyOf(leafia$positions, size);
            leafia$available = Arrays.copyOf(leafia$available, size);
        }
        leafia$providers[leafia$providerCount] = provider;
        leafia$positions[leafia$providerCount] = position;
        leafia$available[leafia$providerCount] = available;
        return leafia$providerCount++;
    }

    @Unique
    private void leafia$receive(FluidHandler receiver) {
        if (leafia$receiverCount == leafia$receivers.length)
            leafia$receivers =
                    Arrays.copyOf(leafia$receivers, Math.max(8, leafia$receiverCount * 2));
        leafia$receivers[leafia$receiverCount++] = receiver;
    }

    @Inject(
            method = "provider(Lcom/hbm/api/fluidmk2/FluidHandler;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/api/fluidmk2/FluidHandler;forwardingEndpoint()Lcom/hbm/api/fluidmk2/FluidForwarder;"))
    private void leafia$provider(FluidHandler provider, CallbackInfo ci) {
        if (leafia$admission == null) return;
        int index = leafia$record(provider, leafia$face, 0);
        if (provider.forwardingEndpoint() != null) return;
        for (int lanes = provider.providingPressureMask(fluid, components);
                lanes != 0;
                lanes &= lanes - 1)
            leafia$available[index] =
                    Math.max(
                            leafia$available[index],
                            FluidNetwork.trackedSupply(
                                    provider,
                                    fluid,
                                    components,
                                    Integer.numberOfTrailingZeros(lanes)));
    }

    @Inject(
            method = "receiver(Lcom/hbm/api/fluidmk2/FluidHandler;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/api/fluidmk2/FluidHandler;forwardingEndpoint()Lcom/hbm/api/fluidmk2/FluidForwarder;"))
    private void leafia$receiver(FluidHandler receiver, CallbackInfo ci) {
        if (leafia$admission != null && receiver.receivingPressureMask(fluid, components) != 0)
            leafia$receive(receiver);
    }

    @WrapOperation(
            method =
                    "foreign(Lcom/hbm/api/fluidmk2/FluidNetwork$FaceCache;Lcom/hbm/api/fluidmk2/ForeignFluidEndpoint;)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/api/fluidmk2/FluidNetwork;availableDemand(Lcom/hbm/api/fluidmk2/FluidHandler;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/component/DataComponentPatch;I)J"))
    private long leafia$foreign(
            FluidHandler endpoint,
            Fluid fluid,
            DataComponentPatch components,
            int lane,
            Operation<Long> original,
            @Local(ordinal = 0) long available) {
        long demand = original.call(endpoint, fluid, components, lane);
        if (leafia$admission != null) {
            if (available > 0)
                leafia$record(
                        endpoint,
                        foreignViewPositions[foreignViewCount - 1],
                        FluidNetwork.trackedSupply(endpoint, fluid, components, 0));
            if (demand > 0) leafia$receive(endpoint);
        }
        return demand;
    }

    @Inject(method = "reset", at = @At("TAIL"))
    private void leafia$reset(CallbackInfo ci) {
        Arrays.fill(leafia$providers, 0, leafia$providerCount, null);
        Arrays.fill(leafia$receivers, 0, leafia$receiverCount, null);
        leafia$providerCount = leafia$receiverCount = 0;
        leafia$admission = null;
        leafia$admitted = false;
    }
}
