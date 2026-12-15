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

import com.leafia.blockentity.machine.ams.AMSBaseBlockEntity;
import com.leafia.blockentity.machine.ams.AMSDriverBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.CursedItemVisuals;
import com.leafia.client.render.flywheel.AMSBaseVisual;
import com.leafia.client.render.flywheel.AMSDriverVisual;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.serialization.MapCodec;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;

public final class AMSRenderers {
    private AMSRenderers() {}

    public static BlockEntityRendererProvider<AMSBaseBlockEntity, AMSBaseRenderer.State> base() {
        return context -> new AMSBaseRenderer();
    }

    public static BlockEntityRendererProvider<AMSDriverBlockEntity, AMSDriverRenderer.State>
            driver() {
        return context -> new AMSDriverRenderer();
    }

    public static void registerRetained() {
        SourceFloatTintInstance.initTypes();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.AMS_BASE.get())
                .factory(AMSBaseVisual::new)
                .skipVanillaRender(base -> true)
                .apply();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.AMS_EMITTER.get())
                .factory(AMSDriverVisual::new)
                .skipVanillaRender(driver -> true)
                .apply();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.AMS_LIMITER.get())
                .factory(AMSDriverVisual::new)
                .skipVanillaRender(driver -> true)
                .apply();
    }

    public static void registerItemModel(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        var id = Identifier.parse("leafia:ams_body");
        registrar.accept(id, AMSItemModel.MAP_CODEC);
        CursedItemVisuals.include(id);
    }

    public static void forEachPipeline(Consumer<RenderPipeline> registrar) {
        AMSRenderTypes.forEach(registrar);
    }
}
