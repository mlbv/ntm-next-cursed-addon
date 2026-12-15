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

import com.leafia.world.gen.sellacity.SellacityStructures;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Structure.class)
public abstract class MixinStructure {
    @Inject(method = "generate", at = @At("HEAD"), cancellable = true)
    private void leafia$naturalStructures(
            Holder<Structure> selected,
            ResourceKey<Level> dimension,
            RegistryAccess registries,
            ChunkGenerator generator,
            BiomeSource source,
            Climate.Sampler sampler,
            RandomState random,
            StructureTemplateManager templates,
            long seed,
            ChunkPos chunk,
            int references,
            LevelHeightAccessor height,
            Predicate<Holder<Biome>> validBiome,
            CallbackInfoReturnable<StructureStart> ci) {
        var key = selected.unwrapKey();
        if (key.isEmpty() || !SellacityStructures.structure(key.get().identifier())) return;
        int x = QuartPos.fromBlock(chunk.getMiddleBlockX()),
                y = QuartPos.fromBlock(65),
                z = QuartPos.fromBlock(chunk.getMiddleBlockZ());
        var biome = source.createResolver(sampler).getNoiseBiome(x, y, z);
        if (SellacityStructures.blockedBiome(biome))
            ci.setReturnValue(StructureStart.INVALID_START);
    }
}
