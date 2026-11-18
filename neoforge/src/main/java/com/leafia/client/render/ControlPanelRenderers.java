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

import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.render.flywheel.ControlPanelVisual;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public final class ControlPanelRenderers {
    private ControlPanelRenderers() {}

    public static BlockEntityRendererProvider<ControlPanelBlockEntity, ControlPanelRenderer.State>
            nativeRenderer() {
        return ControlPanelRenderer::new;
    }

    public static void registerRetained() {
        InstrumentTriangleInstance.initTypes();
        SimpleBlockEntityVisualizer.builder(CursedBlockEntities.CONTROL_PANEL.get())
                .factory(ControlPanelVisual::new)
                .apply();
    }

    public static void forEachPipeline(Consumer<RenderPipeline> registrar) {
        InstrumentRenderTypes.forEach(registrar);
    }

    public static void reload() {
        InstrumentCanvas.clearModels();
        InstrumentCanvas.preloadModels(Minecraft.getInstance().getResourceManager());
        InstrumentFrames.clear();
    }
}
