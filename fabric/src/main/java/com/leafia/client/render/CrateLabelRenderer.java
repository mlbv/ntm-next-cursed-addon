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
import com.hbm.client.render.HybridBlockEntityRenderState;
import com.hbm.client.render.flywheel.WorldItem;
import com.leafia.blockentity.machine.storage.CrateLabels;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.api.visualization.ConcurrentRenderStateExtraction;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public final class CrateLabelRenderer
        implements BlockEntityRenderer<CrateBlockEntity, CrateLabelRenderer.State>,
                ConcurrentRenderStateExtraction {
    private final Font font;
    private final Matrix4f local = new Matrix4f();

    public CrateLabelRenderer(BlockEntityRendererProvider.Context context) {
        font = context.font();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
            CrateBlockEntity crate,
            State state,
            float partial,
            Vec3 camera,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(crate, state, partial, camera, breaking);
        CrateLabels labels = ((com.leafia.blockentity.machine.storage.CrateLabels) (crate));
        for (int index = 0; index < 7; index++) {
            String text = labels.label(index);
            if (!Objects.equals(state.raw[index], text)) {
                state.raw[index] = text;
                state.text[index] = Component.literal(text);
            }
        }
        state.icon = labels.labelIcon();
        state.retained =
                !state.forceNative && VisualizationManager.supportsVisualization(crate.getLevel());
        state.retainedIcon =
                state.retained && WorldItem.draws(state.icon, ItemDisplayContext.FIXED);
        if (!state.icon.isEmpty() && !state.retainedIcon)
            Minecraft.getInstance()
                    .getItemModelResolver()
                    .updateForTopItem(
                            state.item,
                            state.icon,
                            ItemDisplayContext.FIXED,
                            crate.getLevel(),
                            null,
                            0);
    }

    @Override
    public void submit(
            State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int side = 0; side < 4; side++) {
            if (!state.retained)
                for (int kind = 0; kind < 5; kind++) {
                    int index = CrateLabelPoses.labelIndex(side, kind);
                    if (state.raw[index].isEmpty() || kind == 1 && !state.icon.isEmpty()) continue;
                    CrateLabelPoses.text(
                            local,
                            side,
                            kind,
                            font.width(state.text[index]),
                            state.raw[5].length());
                    pose.pushPose();
                    pose.mulPose(local);
                    CursedTextRenderTypes.submitColorOnly(
                            collector,
                            pose,
                            font,
                            state.text[index].getVisualOrderText(),
                            -1,
                            LightCoordsUtil.FULL_BRIGHT);
                    pose.popPose();
                }
            if (!state.icon.isEmpty() && !state.retainedIcon) {
                pose.pushPose();
                pose.mulPose(CrateLabelPoses.icon(local, side));
                state.item.submit(
                        pose, collector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
        }
    }

    public static final class State extends HybridBlockEntityRenderState {
        final String[] raw = new String[7];
        final Component[] text = new Component[7];
        final ItemStackRenderState item = new ItemStackRenderState();
        ItemStack icon = ItemStack.EMPTY;
        boolean retained, retainedIcon;
    }
}
