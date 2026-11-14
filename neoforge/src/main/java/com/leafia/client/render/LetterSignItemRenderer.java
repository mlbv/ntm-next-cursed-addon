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

import com.hbm.client.render.flywheel.ItemVisuals;
import com.leafia.client.render.flywheel.LetterSignItemVisual;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visual.ItemStackVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public final class LetterSignItemRenderer
        implements SpecialModelRenderer<ItemDisplayContext>,
                ItemVisuals.Factory<ItemDisplayContext> {
    private final String letter;
    private final Component text;

    public LetterSignItemRenderer(String letter) {
        this.letter = letter;
        text = LetterSignGlyphs.text(letter);
    }

    @Override
    public @Nullable ItemDisplayContext extractArgument(ItemStack stack) {
        return null;
    }

    @Override
    public void submit(
            @Nullable ItemDisplayContext display,
            PoseStack pose,
            SubmitNodeCollector collector,
            int light,
            int overlay,
            boolean foil,
            int outline) {
        int width = LetterSignGlyphs.width(letter);
        pose.pushPose();
        pose.translate(-width / 2F - .25F, 0, 0);
        collector.submitText(
                pose,
                0,
                0,
                text.getVisualOrderText(),
                false,
                Font.DisplayMode.NORMAL,
                light,
                -1,
                0,
                outline);
        pose.translate(.5F, 0, 0);
        collector.submitText(
                pose,
                0,
                0,
                text.getVisualOrderText(),
                false,
                Font.DisplayMode.NORMAL,
                light,
                -1,
                0,
                outline);
        pose.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        int width = LetterSignGlyphs.width(letter);
        for (int pass = 0; pass < 2; pass++)
            LetterSignGlyphs.extents(
                    text, LetterSignPoses.centered(new Matrix4f(), width, pass), output);
    }

    @Override
    public ItemStackVisual createVisual(
            VisualizationContext context,
            @Nullable ItemDisplayContext argument,
            ItemStack stack,
            ItemDisplayContext display,
            @Nullable ItemOwner owner) {
        return new LetterSignItemVisual(context, letter, display);
    }
}
