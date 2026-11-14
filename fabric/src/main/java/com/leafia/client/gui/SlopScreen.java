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
import com.leafia.blockentity.machine.SlopFuel;
import com.leafia.inventory.container.SlopMenu;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class SlopScreen extends InfoContainerScreen<SlopMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/reactors/slop.png");

    public SlopScreen(SlopMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
        inventoryLabelY = 72;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 176, 166, 256, 256);
        if (menu.on())
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 7, 52, 208, 0, 18, 18, 256, 256);
        bar(graphics, 44, 192, menu.fuel() * 52 / 27);
        bar(graphics, 152, 176, (int) (menu.power() * 52 / SlopFuel.MAX_POWER));
        if (menu.budget() > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    80,
                    17,
                    176,
                    52,
                    52 * menu.partial() / menu.budget(),
                    16,
                    256,
                    256);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                98,
                53,
                176,
                68,
                34 * menu.damage() / SlopFuel.MAX_DAMAGE,
                16,
                256,
                256);
        super.extractLabels(graphics, mouseX, mouseY);
    }

    private static void bar(GuiGraphicsExtractor graphics, int x, int u, int level) {
        if (level > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    x,
                    69 - level,
                    u,
                    52 - level,
                    16,
                    level,
                    256,
                    256);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        drawElectricityInfo(
                graphics, mouseX, mouseY, 152, 17, 16, 52, menu.power(), SlopFuel.MAX_POWER);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && checkClick((int) event.x(), (int) event.y(), 7, 52, 18, 18)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            playClick();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
