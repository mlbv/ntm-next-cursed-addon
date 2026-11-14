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

import com.leafia.inventory.fluid.TaggedFluidTank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.joml.Matrix3x2f;

public final class CursedTaggedFluidGauge {
    private CursedTaggedFluidGauge() {}

    public static void vertical(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height,
            TaggedFluidTank tank) {
        var stack = tank.contents();
        int filled = (int) ((long) stack.amount() * height / tank.capacity());
        if (filled > 0)
            tile(
                    graphics,
                    x,
                    y + height - filled,
                    width,
                    filled,
                    CursedNativeFluidDisplay.still(stack.fluid()),
                    CursedNativeFluidDisplay.nativeColor(stack.fluid()));
    }

    public static void horizontal(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height,
            TaggedFluidTank tank) {
        var stack = tank.contents();
        int filled = (int) ((long) stack.amount() * width / tank.capacity());
        if (filled <= 0) return;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y).rotate((float) Math.PI / 2);
        tile(
                graphics,
                0,
                -filled,
                height,
                filled,
                CursedNativeFluidDisplay.still(stack.fluid()),
                CursedNativeFluidDisplay.nativeColor(stack.fluid()));
        graphics.pose().popMatrix();
    }

    private static void tile(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int width,
            int height,
            TextureAtlasSprite sprite,
            int color) {
        var atlas = Minecraft.getInstance().getTextureManager().getTexture(sprite.atlasLocation());
        var setup = TextureSetup.singleTexture(atlas.getTextureView(), atlas.getSampler());
        var pose = new Matrix3x2f(graphics.pose());
        for (int px = 0; px < width; px += 16) {
            int tileW = Math.min(16, width - px);
            float u0 = sprite.getU(0F), u1 = sprite.getU(tileW / 16F);
            for (int py = 0; py < height; py += 16) {
                int tileH = Math.min(16, height - py), ty = y + height - py - tileH;
                graphics.guiRenderState.addGuiElement(
                        new BlitRenderState(
                                RenderPipelines.GUI_TEXTURED,
                                setup,
                                pose,
                                x + px,
                                ty,
                                x + px + tileW,
                                ty + tileH,
                                u0,
                                u1,
                                sprite.getV(1F - tileH / 16F),
                                sprite.getV(1F),
                                color,
                                null));
            }
        }
    }
}
