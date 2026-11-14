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

import com.hbm.packet.PacketWire;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.machine.ControlUpgradeItem;
import com.leafia.packet.ControlUpgradePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class ControlUpgradeScreen extends Screen {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/upgrade_control.png");
    private static final int X_SIZE = 125;
    private static final int Y_SIZE = 42;

    private final String startingFrequency;
    private int guiLeft;
    private int guiTop;
    private EditBox frequency;

    public ControlUpgradeScreen(ItemStack stack) {
        super(Component.translatable("item.leafia.upgrade_control"));
        startingFrequency = ControlUpgradeItem.frequency(stack);
    }

    public static void register() {
        ControlUpgradeItem.OPEN_SCREEN =
                stack -> Minecraft.getInstance().gui.setScreen(new ControlUpgradeScreen(stack));
    }

    @Override
    protected void init() {
        guiLeft = (width - X_SIZE) / 2;
        guiTop = (height - Y_SIZE) / 2;
        frequency = new EditBox(font, guiLeft + 25 + 4, guiTop + 18 + 4, 90 - 4 * 2, 14, title);
        frequency.setTextColor(0xFF00FF00);
        frequency.setTextColorUneditable(0xFF00FF00);
        frequency.setBordered(false);
        frequency.setMaxLength(CursedDataComponents.MAX_FREQUENCY);
        frequency.setValue(startingFrequency);
        addRenderableWidget(frequency);
    }

    @Override
    public void extractBackground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                guiLeft,
                guiTop,
                0.0F,
                0.0F,
                X_SIZE,
                Y_SIZE,
                256,
                256);
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(
                font,
                title,
                guiLeft + X_SIZE / 2 - font.width(title) / 2,
                guiTop + 6,
                0xFF404040,
                false);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (minecraft != null
                && minecraft.options.keyInventory.matches(event)
                && !(getFocused() instanceof EditBox box && box.canConsumeInput())) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void removed() {
        PacketWire.sendToServer(new ControlUpgradePayload(frequency.getValue()));
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
