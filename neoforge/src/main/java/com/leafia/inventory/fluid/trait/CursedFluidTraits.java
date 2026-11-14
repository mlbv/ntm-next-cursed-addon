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

package com.leafia.inventory.fluid.trait;

import com.hbm.inventory.fluid.trait.FluidTraitCodecs;
import com.hbm.inventory.fluid.trait.FluidTraitRegistry;
import com.hbm.util.RegistryUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;

public final class CursedFluidTraits {
    private static final Codec<Fluid> FLUID =
            Identifier.CODEC.comapFlatMap(
                    id -> {
                        try {
                            return DataResult.success(RegistryUtil.fluid(id));
                        } catch (IllegalStateException missing) {
                            return DataResult.error(missing::getMessage);
                        }
                    },
                    BuiltInRegistries.FLUID::getKey);

    private CursedFluidTraits() {}

    public static void register() {
        FluidTraitRegistry.insertAfter("gastank", "dfceff", FT_DFCFuel.class);
        FluidTraitRegistry.insertAfter("dfceff", "desc", FT_Description.class);
        FluidTraitRegistry.insertAfter("desc", "lftrcoolant", FT_LFTRCoolant.class);
        FluidTraitRegistry.insertAfter("lftrcoolant", "magnetic", FT_Magnetic.class);
        FluidTraitRegistry.insertAfter("magnetic", "aprcoolant", FT_APRCoolant.class);
        FluidTraitRegistry.insertAfter("aprcoolant", "aprcoolable", FT_APRCoolable.class);
        FluidTraitCodecs.register(
                "dfceff",
                RecordCodecBuilder.<FT_DFCFuel>mapCodec(
                        i ->
                                i.group(
                                                Codec.FLOAT
                                                        .fieldOf("dfc_modifier")
                                                        .forGetter(FT_DFCFuel::getModifier))
                                        .apply(i, FT_DFCFuel::new)));
        FluidTraitCodecs.register(
                "desc",
                RecordCodecBuilder.<FT_Description>mapCodec(
                        i ->
                                i.group(
                                                Codec.STRING
                                                        .fieldOf("description")
                                                        .forGetter(t -> t.description),
                                                Codec.BOOL
                                                        .fieldOf("hidden")
                                                        .forGetter(t -> t.hidden))
                                        .apply(i, FT_Description::new)));
        FluidTraitCodecs.register(
                "lftrcoolant",
                RecordCodecBuilder.<FT_LFTRCoolant>mapCodec(
                        i ->
                                i.group(
                                                Codec.FLOAT
                                                        .fieldOf("multiplier")
                                                        .forGetter(t -> t.multiplier))
                                        .apply(i, FT_LFTRCoolant::new)));
        FluidTraitCodecs.registerFlag("magnetic", FT_Magnetic.INSTANCE);
        FluidTraitCodecs.register(
                "aprcoolant",
                RecordCodecBuilder.<FT_APRCoolant>mapCodec(
                        i ->
                                i.group(
                                                FLUID.fieldOf("conversion")
                                                        .forGetter(t -> t.conversion),
                                                ExtraCodecs.POSITIVE_INT
                                                        .fieldOf("in")
                                                        .forGetter(t -> t.in),
                                                ExtraCodecs.POSITIVE_INT
                                                        .fieldOf("out")
                                                        .forGetter(t -> t.out))
                                        .apply(i, FT_APRCoolant::new)));
        FluidTraitCodecs.register(
                "aprcoolable",
                RecordCodecBuilder.<FT_APRCoolable>mapCodec(
                        i ->
                                i.group(
                                                FLUID.fieldOf("conversion")
                                                        .forGetter(t -> t.conversion),
                                                ExtraCodecs.POSITIVE_INT
                                                        .fieldOf("in")
                                                        .forGetter(t -> t.in),
                                                ExtraCodecs.POSITIVE_INT
                                                        .fieldOf("out")
                                                        .forGetter(t -> t.out))
                                        .apply(i, FT_APRCoolable::new)));
    }
}
