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
import com.leafia.blockentity.machine.ams.AMSPhysics;
import com.leafia.inventory.container.AMSBaseMenu;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class AMSBaseScreen extends InfoContainerScreen<AMSBaseMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/_integrated/machines/ams/gui_base.png");

    public AMSBaseScreen(AMSBaseMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 222);
        inventoryLabelY = 128;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 176, 222, 256, 256);
        bar(graphics, 116, 206, (int) (menu.power() * 106 / AMSPhysics.BASE_MAX_POWER));
        bar(graphics, 44, 192, menu.field() * 106 / 100);
        bar(graphics, 53, 199, menu.efficiency() * 106 / 100);
        bar(graphics, 125, 213, menu.heat() * 106 / AMSPhysics.BASE_MAX_HEAT);
        if (menu.mode() > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    89,
                    18,
                    176,
                    32 + 16 * menu.mode(),
                    16,
                    16,
                    256,
                    256);
        if (menu.warning() > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    71,
                    18,
                    176,
                    -16 + 16 * menu.warning(),
                    16,
                    16,
                    256,
                    256);
        var entity = menu.blockEntity();
        if (entity.color >= 0) {
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    61,
                    44,
                    176,
                    160,
                    54,
                    54,
                    256,
                    256,
                    0xff000000 | entity.color);
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED, TEXTURE, 61, 44, 176, 106, 54, 54, 256, 256);
        }
        if (!entity.resonators) drawInfoPanel(graphics, -16, 36, 16, 16, 6);
        for (int index = 0; index < 4; index++)
            drawFluidBar(
                    graphics,
                    index % 2 == 0 ? 26 : 134,
                    index < 2 ? 18 : 72,
                    16,
                    52,
                    entity.tanks[index]);
        super.extractLabels(graphics, mouseX, mouseY);
    }

    private static void bar(GuiGraphicsExtractor graphics, int x, int u, int value) {
        if (value > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    x,
                    124 - value,
                    u,
                    106 - value,
                    7,
                    value,
                    256,
                    256);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        var entity = menu.blockEntity();
        for (int index = 0; index < 4; index++)
            drawFluidGaugeInfo(
                    graphics,
                    mouseX,
                    mouseY,
                    index % 2 == 0 ? 26 : 134,
                    index < 2 ? 18 : 72,
                    16,
                    52,
                    entity.tanks[index]);
        drawElectricityInfo(
                graphics, mouseX, mouseY, 116, 20, 7, 104, menu.power(), AMSPhysics.BASE_MAX_POWER);
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                44,
                18,
                7,
                106,
                List.of(
                        Component.translatable("gui.leafia.ams.field"),
                        Component.literal(menu.field() + "%")));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                53,
                18,
                7,
                106,
                List.of(
                        Component.translatable("gui.leafia.ams.efficiency"),
                        Component.literal(menu.efficiency() + "%")));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                125,
                18,
                7,
                106,
                List.of(
                        Component.translatable("gui.leafia.ams.heat"),
                        Component.literal(menu.heat() + "/" + AMSPhysics.BASE_MAX_HEAT)));
        if (!entity.resonators)
            drawCustomInfoStat(
                    graphics,
                    mouseX,
                    mouseY,
                    -16,
                    36,
                    16,
                    16,
                    -8,
                    52,
                    resolveLines(
                            "gui.leafia.ams.resonator_error.0",
                            "gui.leafia.ams.resonator_error.1",
                            "gui.leafia.ams.resonator_error.2"));
    }
}
