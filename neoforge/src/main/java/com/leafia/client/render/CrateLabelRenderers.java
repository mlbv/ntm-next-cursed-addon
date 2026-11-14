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

import com.hbm.blockentity.machine.storage.CrateBlockEntity;
import com.hbm.blocks.ModBlockEntities;
import com.hbm.client.render.flywheel.WorldItem;
import com.leafia.client.render.flywheel.CrateLabelVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class CrateLabelRenderers {
    private CrateLabelRenderers() {}

    public static BlockEntityRendererProvider<CrateBlockEntity, CrateLabelRenderer.State>
            nativeRenderer() {
        return CrateLabelRenderer::new;
    }

    public static void registerRetained() {
        register(ModBlockEntities.CRATE_IRON.get());
        register(ModBlockEntities.CRATE_STEEL.get());
        register(ModBlockEntities.CRATE_DESH.get());
        register(ModBlockEntities.CRATE_HOT.get());
    }

    private static <T extends CrateBlockEntity> void register(BlockEntityType<T> type) {
        SimpleBlockEntityVisualizer.builder(type)
                .factory(CrateLabelVisual::new)
                .skipVanillaRender(
                        crate ->
                                WorldItem.draws(
                                        ((com.leafia.blockentity.machine.storage.CrateLabels)
                                                        (crate))
                                                .labelIcon(),
                                        ItemDisplayContext.FIXED))
                .apply();
    }
}
