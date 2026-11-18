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

import com.leafia.client.gui.PWRGuiDraw;
import com.leafia.client.render.PWRGuiFuel;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.StagedVertexBuffer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "net.minecraft.client.gui.render.GuiRenderer$Draw")
public abstract class MixinGuiRendererDraw implements PWRGuiDraw {
    @Unique private @Nullable PWRGuiFuel leafia$guiFuel;

    @Shadow
    public abstract StagedVertexBuffer.Draw draw();

    @Shadow
    public abstract RenderPipeline pipeline();

    @Shadow
    public abstract TextureSetup textureSetup();

    @Shadow
    public abstract @Nullable ScreenRectangle scissorArea();

    @Override
    public @Nullable PWRGuiFuel leafia$guiFuel() {
        return leafia$guiFuel;
    }

    @Override
    public void leafia$guiFuel(PWRGuiFuel fuel) {
        leafia$guiFuel = fuel;
    }
}
