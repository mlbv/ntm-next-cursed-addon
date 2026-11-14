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

import com.hbm.client.render.HybridBlockEntityRenderState;
import com.leafia.blockentity.LetterSignBlockEntity;
import com.leafia.blocks.generic.LetterSignBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class LetterSignRenderer
        implements BlockEntityRenderer<LetterSignBlockEntity, LetterSignRenderer.State> {
    private final Font font;
    private final Matrix4f local = new Matrix4f();

    public LetterSignRenderer(BlockEntityRendererProvider.Context context) {
        font = context.font();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            LetterSignBlockEntity entity,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, breaking);
        var block = (LetterSignBlock) entity.getBlockState().getBlock();
        if (state.letter != block.letter()) {
            state.letter = block.letter();
            state.text = LetterSignGlyphs.text(state.letter);
        }
        state.facing = entity.getBlockState().getValue(LetterSignBlock.FACING);
        state.color = entity.color().getTextureDiffuseColor();
        state.retained =
                !state.forceNative && VisualizationManager.supportsVisualization(entity.getLevel());
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.retained) return;
        int width = LetterSignGlyphs.width(state.letter);
        for (int pass = 0; pass < 2; pass++) {
            pose.pushPose();
            pose.mulPose(LetterSignPoses.world(local, state.facing, width, pass));
            CursedTextRenderTypes.submitTwoSided(
                    collector,
                    pose,
                    font,
                    state.text.getVisualOrderText(),
                    state.color,
                    state.lightCoords);
            pose.popPose();
        }
    }

    public static final class State extends HybridBlockEntityRenderState {
        String letter;
        Component text;
        Direction facing;
        int color;
        boolean retained;
    }
}
