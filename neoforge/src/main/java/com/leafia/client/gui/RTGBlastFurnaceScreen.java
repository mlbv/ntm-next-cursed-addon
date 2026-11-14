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

package com.leafia.client.gui;

import com.hbm.client.gui.InfoContainerScreen;
import com.hbm.util.TooltipStyle;
import com.leafia.blockentity.machine.RTGBlastFurnaceBlockEntity;
import com.leafia.inventory.container.RTGBlastFurnaceMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class RTGBlastFurnaceScreen extends InfoContainerScreen<RTGBlastFurnaceMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/processing/gui_rtg_difurnace.png");

    public RTGBlastFurnaceScreen(RTGBlastFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int x, int y) {
        var furnace = menu.blockEntity();
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                0,
                0,
                0,
                0,
                imageWidth,
                imageHeight,
                256,
                256);
        if (furnace.rtgPower > 0)
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 58, 36, 176, 31, 18, 16, 256, 256);
        int progress = furnace.progress * 24 / RTGBlastFurnaceBlockEntity.WORK;
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                101,
                35,
                176,
                14,
                progress + 1,
                17,
                256,
                256);
        drawInfoPanel(graphics, -15, 36, 16, 16, 3);
        super.extractLabels(graphics, x, y);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int x, int y) {
        super.extractTooltip(graphics, x, y);
        if (checkClick(x, y, -15, 36, 16, 16))
            graphics.setComponentTooltipForNextFrame(
                    font,
                    TooltipStyle.lines(
                            Component.translatable(
                                    "desc.leafia.rtg_blast_furnace",
                                    RTGBlastFurnaceBlockEntity.MAX_RTG_POWER)),
                    x,
                    y);
        else if (checkClick(x, y, 58, 36, 18, 16))
            graphics.setTooltipForNextFrame(
                    font,
                    Component.translatable(
                            "desc.leafia.rtg_blast_heat", menu.blockEntity().rtgPower),
                    x,
                    y);
    }
}
