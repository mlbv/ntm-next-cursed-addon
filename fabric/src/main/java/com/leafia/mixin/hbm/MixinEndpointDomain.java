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

import com.hbm.api.fluidmk2.PipeData;
import com.hbm.blocks.network.FluidDuctBlock;
import com.hbm.uninos.graph.EdgeFaces;
import com.hbm.uninos.graph.EndpointDomain;
import com.hbm.uninos.graph.GatherFace;
import com.hbm.uninos.graph.LevelNodeGraph;
import com.hbm.uninos.graph.NodeNetwork;
import com.leafia.blockentity.network.AmatAdmission;
import com.leafia.blockentity.network.AmatGraph;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndpointDomain.class)
public abstract class MixinEndpointDomain {
    @Inject(
            method = "present",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/server/level/ServerLevel;hbm$endpoints()Lcom/hbm/uninos/graph/EndpointRegistry;"),
            cancellable = true)
    private void leafia$chargedEndpoint(
            ServerLevel level,
            LevelNodeGraph<?> graph,
            long cell,
            LevelChunk cellChunk,
            @Nullable EdgeFaces faces,
            int faceIndex,
            CallbackInfoReturnable<Long> cir,
            @Local(ordinal = 1) LevelChunk faceChunk,
            @Local BlockPos position) {
        if (graph != AmatGraph.TYPE.loaded(level)) return;
        var block = faceChunk.getBlockState(position).getBlock();
        if (!(block instanceof FluidDuctBlock) || AmatGraph.isCharged(block)) return;
        if (faces != null) faces.attachments[faceIndex] = null;
        cir.setReturnValue(LevelNodeGraph.ABSENT);
    }

    @Inject(method = "gather", at = @At("HEAD"))
    @SuppressWarnings("unchecked")
    private void leafia$capture(
            ServerLevel level,
            LevelNodeGraph<?> graph,
            NodeNetwork<?> net,
            Iterable<?> faces,
            EndpointDomain.Gatherer<?, ?, ?> gatherer,
            CallbackInfo ci) {
        if (gatherer instanceof AmatAdmission.Gather gather)
            gather.leafia$admission(
                    AmatAdmission.of(
                            level, (LevelNodeGraph<PipeData>) graph, (NodeNetwork<PipeData>) net));
    }

    @Inject(method = "gather", at = @At("RETURN"))
    @SuppressWarnings("unchecked")
    private void leafia$admit(
            ServerLevel level,
            LevelNodeGraph<?> graph,
            NodeNetwork<?> net,
            Iterable<?> faces,
            EndpointDomain.Gatherer<?, ?, ?> gatherer,
            CallbackInfo ci) {
        if (!(gatherer instanceof AmatAdmission.Gather gather)) return;
        var admission = gather.leafia$admission();
        gather.leafia$admitted(
                admission == null
                        || admission.allow(
                                level,
                                (LevelNodeGraph<PipeData>) graph,
                                (NodeNetwork<PipeData>) net,
                                gather.leafia$fluid(),
                                gather));
    }

    @WrapOperation(
            method = "gather",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/uninos/graph/EndpointDomain$Gatherer;provider(Ljava/lang/Object;)V"))
    private void leafia$providerFace(
            EndpointDomain.Gatherer<?, ?, ?> gatherer,
            Object provider,
            Operation<Void> original,
            @Local GatherFace<?, ?, ?> face) {
        if (!(gatherer instanceof AmatAdmission.Gather gather)) {
            original.call(gatherer, provider);
            return;
        }
        gather.leafia$face(face.posKey);
        try {
            original.call(gatherer, provider);
        } finally {
            gather.leafia$face(0);
        }
    }
}
