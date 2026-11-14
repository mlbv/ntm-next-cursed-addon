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

import com.leafia.world.gen.sellacity.SellacitySurface;
import com.leafia.world.gen.sellacity.SellacitySurfaceRule;
import com.leafia.world.gen.sellacity.SellacityTerrainSettings;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class MixinNoiseBasedChunkGenerator {
    @Shadow @Final @Mutable private Holder<NoiseGeneratorSettings> settings;
    @Unique private boolean leafia$prepared;

    @Inject(method = "generatorSettings", at = @At("HEAD"))
    private void leafia$generatorProfile(
            CallbackInfoReturnable<Holder<NoiseGeneratorSettings>> ci) {
        if (leafia$prepared || !settings.isBound()) return;
        synchronized (this) {
            if (leafia$prepared) return;
            settings =
                    SellacityTerrainSettings.apply(
                            ((NoiseBasedChunkGenerator) (Object) this).getBiomeSource(), settings);
            leafia$prepared = true;
        }
    }

    @Inject(
            method =
                    "buildSurface(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/WorldGenerationContext;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/biome/BiomeManager;Lnet/minecraft/world/level/levelgen/blending/Blender;Ljava/util/Set;)V",
            at = @At("HEAD"))
    private void leafia$ruins(
            ChunkAccess chunk,
            WorldGenerationContext context,
            RandomState random,
            StructureManager structures,
            BiomeManager biomes,
            Blender blender,
            Set<Holder<Biome>> possible,
            CallbackInfo ci) {
        SellacitySurface.flatten(chunk, biomes);
    }

    @ModifyExpressionValue(
            method = {
                "buildSurface(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/WorldGenerationContext;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/biome/BiomeManager;Lnet/minecraft/world/level/levelgen/blending/Blender;Ljava/util/Set;)V",
                "applyCarvers"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/levelgen/NoiseGeneratorSettings;surfaceRule()Lnet/minecraft/world/level/levelgen/SurfaceRules$RuleSource;"))
    private SurfaceRules.RuleSource leafia$wasteSurface(SurfaceRules.RuleSource rule) {
        return new SellacitySurfaceRule(rule);
    }

    @ModifyExpressionValue(
            method = "doCreateBiomes",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/levelgen/NoiseChunk;cachedClimateSampler(Lnet/minecraft/world/level/levelgen/NoiseRouter;Ljava/util/List;)Lnet/minecraft/world/level/biome/Climate$Sampler;"))
    private Climate.Sampler leafia$seededBiomes(
            Climate.Sampler sampler, @Local(argsOnly = true) RandomState random) {
        ((com.leafia.world.gen.sellacity.SellacityClimateSampler) (java.lang.Object) (sampler))
                .leafia$sellacityInherit(random.sampler());
        return sampler;
    }
}
