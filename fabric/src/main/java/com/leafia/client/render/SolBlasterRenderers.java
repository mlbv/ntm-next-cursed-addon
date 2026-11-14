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

import com.leafia.blockentity.machine.SolBlasterBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.CursedItemVisuals;
import com.leafia.client.render.flywheel.SolBlasterVisual;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModel.Unbaked;
import net.minecraft.resources.Identifier;

public final class SolBlasterRenderers {
    private SolBlasterRenderers() {}

    public static void registerItemModels(
            BiConsumer<Identifier, MapCodec<? extends Unbaked>> registrar) {
        registrar.accept(Identifier.parse("leafia:sol_blaster"), SolBlasterItemModel.MAP_CODEC);
        registrar.accept(Identifier.parse("leafia:steel_shield"), CursedShieldModel.STEEL);
        registrar.accept(Identifier.parse("leafia:titanium_shield"), CursedShieldModel.TITANIUM);
        registrar.accept(Identifier.parse("leafia:elec_shield"), CursedShieldModel.ELEC);
        registrar.accept(Identifier.parse("leafia:pu238_shield"), CursedShieldModel.PU238);
        CursedItemVisuals.include(
                Identifier.parse("leafia:sol_blaster"),
                Identifier.parse("leafia:fissite_shield"),
                Identifier.parse("leafia:mysticite_shield"),
                Identifier.parse("leafia:steel_shield"),
                Identifier.parse("leafia:titanium_shield"),
                Identifier.parse("leafia:elec_shield"),
                Identifier.parse("leafia:pu238_shield"));
        registrar.accept(Identifier.parse("leafia:fissite_shield"), CursedShieldModel.FISSITE);
        registrar.accept(Identifier.parse("leafia:mysticite_shield"), CursedShieldModel.MYSTICITE);
    }

    public static void initializeClient() {
        SourceFloatTintInstance.initTypes();
    }

    public static BlockEntityRendererProvider<SolBlasterBlockEntity, SolBlasterRenderer.State>
            nativeRenderer() {
        return SolBlasterRenderer::new;
    }

    public static void registerRetained() {
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.SOL_BLASTER.get())
                .factory(SolBlasterVisual::new)
                .skipVanillaRender(entity -> true)
                .apply();
    }
}
