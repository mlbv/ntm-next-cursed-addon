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

package com.leafia.client.render;

import com.hbm.blocks.fluid.ClassicFluid;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Gaseous;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Viscous;
import com.leafia.blocks.fluid.CursedFiniteFluid;
import com.leafia.inventory.fluid.CursedNativeFluidSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

public final class CursedNativeFluidDisplay {
    private CursedNativeFluidDisplay() {}

    private static @Nullable Fluid nativeForm(Fluid fluid) {
        if (fluid == Fluids.WATER || fluid == Fluids.LAVA || !NTMFluidProperties.isOwn(fluid))
            return fluid;
        var equivalents = NTMFluidProperties.equivalents(fluid);
        for (var equivalent : equivalents)
            if (equivalent instanceof ClassicFluid || equivalent instanceof CursedFiniteFluid)
                return equivalent;
        for (var equivalent : equivalents)
            if (equivalent == Fluids.WATER || equivalent == Fluids.LAVA) return equivalent;
        return null;
    }

    private static FluidModel model(Fluid fluid) {
        return Minecraft.getInstance()
                .getModelManager()
                .getFluidStateModelSet()
                .get(fluid.defaultFluidState());
    }

    public static @Nullable TextureAtlasSprite still(Fluid fluid) {
        if (fluid == Fluids.EMPTY) return null;
        var nativeFluid = nativeForm(fluid);
        if (nativeFluid != null) return model(nativeFluid).stillMaterial().sprite();
        var property = NTMFluidProperties.get(fluid);
        var sprite =
                property.hasTrait(FT_Gaseous.class)
                        ? CursedNativeFluidSprites.GAS
                        : property.hasTrait(FT_Viscous.class)
                                ? CursedNativeFluidSprites.VISCOUS
                                : CursedNativeFluidSprites.LIQUID;
        return Minecraft.getInstance()
                .getAtlasManager()
                .get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, sprite));
    }

    public static int nativeColor(Fluid fluid) {
        var nativeFluid = nativeForm(fluid);
        if (nativeFluid == null) return NTMFluidProperties.get(fluid).colorARGB();
        var model = model(nativeFluid);
        return model.tintSource() == null
                ? -1
                : model.tintSource().color(nativeFluid.defaultFluidState().createLegacyBlock());
    }
}
