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
import com.leafia.blockentity.machine.RTGHeaterBlockEntity;
import com.leafia.inventory.container.RTGHeaterMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class RTGHeaterScreen extends InfoContainerScreen<RTGHeaterMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/heat/gui_heater_rtg.png");

    public RTGHeaterScreen(RTGHeaterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 176);
        inventoryLabelY = 82;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int x, int y) {
        var heater = menu.blockEntity();
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 176, 176, 256, 256);
        if (heater.heatGeneration > 0) {
            int pixels =
                    Math.clamp(
                            (int) (Math.log(heater.heatGeneration) * 52 / Math.log(90000)), 0, 52);
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    134,
                    74 - pixels,
                    176,
                    52 - pixels,
                    16,
                    pixels,
                    256,
                    256);
        }
        if (heater.heatEnergy > 0) {
            int pixels = heater.heatEnergy * 52 / RTGHeaterBlockEntity.MAX_HEAT;
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    152,
                    74 - pixels,
                    192,
                    52 - pixels,
                    16,
                    pixels,
                    256,
                    256);
        }
        super.extractLabels(graphics, x, y);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int x, int y) {
        super.extractTooltip(graphics, x, y);
        var heater = menu.blockEntity();
        if (checkClick(x, y, 152, 21, 16, 52))
            graphics.setTooltipForNextFrame(
                    font,
                    Component.translatable(
                            "leafia.heat.storage",
                            String.format(
                                    "%,d",
                                    Math.min(heater.heatEnergy, RTGHeaterBlockEntity.MAX_HEAT)),
                            String.format("%,d", RTGHeaterBlockEntity.MAX_HEAT)),
                    x,
                    y);
        else if (checkClick(x, y, 134, 21, 16, 52))
            graphics.setTooltipForNextFrame(
                    font,
                    Component.translatable(
                            "leafia.heat.rate", String.format("%,d", heater.heatGeneration)),
                    x,
                    y);
    }
}
