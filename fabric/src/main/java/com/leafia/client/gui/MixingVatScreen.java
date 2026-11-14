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
import com.leafia.blockentity.machine.lftr.MixingVatBlockEntity;
import com.leafia.client.CursedTaggedFluidTooltip;
import com.leafia.client.render.CursedTaggedFluidGauge;
import com.leafia.inventory.container.MixingVatMenu;
import com.leafia.inventory.fluid.TaggedFluidTank;
import com.leafia.items.machine.FuzzyIdentifierItem;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class MixingVatScreen extends InfoContainerScreen<MixingVatMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/processing/mixingvat_nuclear.png");

    public MixingVatScreen(MixingVatMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 210, 203);
        inventoryLabelY = 109;
    }

    @Override
    protected int titleCenterX() {
        return 88;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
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
        int power = (int) (menu.power() * 35 / MixingVatBlockEntity.MAX_POWER);
        if (power > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    186,
                    53 - power,
                    210,
                    35 - power,
                    16,
                    power,
                    256,
                    256);
        if (menu.power() >= 50)
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 190, 4, 210, 35, 9, 12, 256, 256);
        int progress = menu.progress() * 54 / MixingVatBlockEntity.MAX_PROGRESS;
        if (progress > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED, TEXTURE, 70, 54, 0, 203, progress, 16, 256, 256);
        tank(graphics, 26, menu.blockEntity().input);
        tank(graphics, 134, menu.blockEntity().output);
        drawElectricityInfo(
                graphics,
                mouseX,
                mouseY,
                186,
                18,
                16,
                35,
                menu.power(),
                MixingVatBlockEntity.MAX_POWER);
        super.extractLabels(graphics, mouseX, mouseY);
    }

    private void tank(GuiGraphicsExtractor graphics, int x, TaggedFluidTank tank) {
        CursedTaggedFluidGauge.vertical(graphics, x, 17, 16, 52, tank);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (checkClick(mouseX, mouseY, 156, 39, 8, 8))
            graphics.setTooltipForNextFrame(
                    font, Component.translatable("gui.leafia.mixer.voidcontents"), mouseX, mouseY);
        else if (checkClick(mouseX, mouseY, 26, 17, 16, 52))
            tankInfo(graphics, mouseX, mouseY, menu.blockEntity().input);
        else if (checkClick(mouseX, mouseY, 134, 17, 16, 52))
            tankInfo(graphics, mouseX, mouseY, menu.blockEntity().output);
    }

    private void tankInfo(GuiGraphicsExtractor graphics, int x, int y, TaggedFluidTank tank) {
        graphics.setTooltipForNextFrame(
                font,
                CursedTaggedFluidTooltip.lines(tank, menu.blockEntity().inputType()).stream()
                        .map(Component::getVisualOrderText)
                        .toList(),
                x,
                y);
    }

    private int handledFuzzyButton = -1;

    private boolean fuzzyPress(MouseButtonEvent event, int button) {
        super.mouseClicked(event, false);
        handledFuzzyButton = event.button();
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == handledFuzzyButton) {
            handledFuzzyButton = -1;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        handledFuzzyButton = -1;
        super.removed();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        handledFuzzyButton = -1;
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && menu.getCarried().getItem() instanceof FuzzyIdentifierItem) {
            int button =
                    checkClick((int) event.x(), (int) event.y(), 26, 17, 16, 52)
                            ? 1
                            : checkClick((int) event.x(), (int) event.y(), 134, 17, 16, 52)
                                    ? 2
                                    : -1;
            if (button >= 0) return fuzzyPress(event, button);
        }
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && checkClick((int) event.x(), (int) event.y(), 156, 39, 8, 8)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            playClick();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
