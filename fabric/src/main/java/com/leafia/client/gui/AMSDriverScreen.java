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
import com.leafia.inventory.container.AMSDriverMenu;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class AMSDriverScreen extends InfoContainerScreen<AMSDriverMenu> {
    private static final Identifier
            EMITTER = Identifier.parse("leafia:textures/_integrated/machines/ams/gui_emitter.png"),
            STABILIZER =
                    Identifier.parse("leafia:textures/_integrated/machines/ams/gui_stabilizer.png");

    public AMSDriverScreen(AMSDriverMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
        inventoryLabelY = 72;
    }

    private Identifier texture() {
        return menu.blockEntity().emitter ? EMITTER : STABILIZER;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        var texture = texture();
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0, 0, 176, 166, 256, 256);
        bar(
                graphics,
                texture,
                134,
                192,
                (int) (menu.power() * 52 / menu.blockEntity().getMaxPower()));
        bar(graphics, texture, 152, 208, menu.efficiency() * 52 / 100);
        bar(graphics, texture, 8, 176, menu.heat() * 52 / AMSPhysics.DRIVER_MAX_HEAT);
        if (!menu.blockEntity().emitter && menu.mode() > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    texture,
                    98,
                    17,
                    176,
                    84 + 16 * menu.mode(),
                    16,
                    16,
                    256,
                    256);
        if (menu.warning() > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    texture,
                    80,
                    17,
                    176,
                    36 + 16 * menu.warning(),
                    16,
                    16,
                    256,
                    256);
        drawFluidBar(graphics, 26, 17, 16, 52, menu.blockEntity().tank);
        super.extractLabels(graphics, mouseX, mouseY);
    }

    private static void bar(
            GuiGraphicsExtractor graphics, Identifier texture, int x, int u, int value) {
        if (value > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    texture,
                    x,
                    69 - value,
                    u,
                    52 - value,
                    16,
                    value,
                    256,
                    256);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        drawFluidGaugeInfo(graphics, mouseX, mouseY, 26, 17, 16, 52, menu.blockEntity().tank);
        drawElectricityInfo(
                graphics,
                mouseX,
                mouseY,
                134,
                17,
                16,
                52,
                menu.power(),
                menu.blockEntity().getMaxPower());
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                152,
                17,
                16,
                52,
                List.of(
                        Component.translatable(
                                menu.blockEntity().emitter
                                        ? "gui.leafia.ams.power"
                                        : "gui.leafia.ams.efficiency"),
                        Component.literal(menu.efficiency() + "%")));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                8,
                17,
                16,
                52,
                List.of(
                        Component.translatable("gui.leafia.ams.heat"),
                        Component.literal(menu.heat() + "/" + AMSPhysics.DRIVER_MAX_HEAT)));
    }
}
