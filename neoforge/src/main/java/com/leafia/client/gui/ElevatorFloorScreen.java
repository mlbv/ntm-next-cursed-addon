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
import com.hbm.packet.PacketWire;
import com.leafia.inventory.container.ElevatorFloorMenu;
import com.leafia.packet.ElevatorFloorActionPayload;
import com.leafia.sound.CursedSounds;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class ElevatorFloorScreen extends InfoContainerScreen<ElevatorFloorMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/elevators/floor.png");
    private EditBox field;
    private int clicked;

    public ElevatorFloorScreen(ElevatorFloorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 66, 36);
    }

    @Override
    protected void init() {
        String value =
                field == null ? Integer.toString(menu.blockEntity().floor()) : field.getValue();
        super.init();
        field =
                addWidget(
                        new EditBox(
                                font,
                                leftPos + 19,
                                topPos + 19,
                                20,
                                10,
                                Component.translatable("gui.leafia.evcab.floor")));
        field.setBordered(false);
        field.setTextColor(0xFF5BBC00);
        field.setTextColorUneditable(0xFF499500);
        field.setMaxLength(11);
        field.setValue(value);
    }

    @Override
    protected void containerTick() {
        if (clicked > 0) clicked--;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && clicked == 0
                && checkClick((int) event.x(), (int) event.y(), 43, 13, 18, 18)) {
            try {
                int floor = Integer.parseInt(field.getValue());
                PacketWire.sendToServer(
                        new ElevatorFloorActionPayload(
                                menu.containerId, menu.blockEntity().getBlockPos(), floor));
                clicked = 20;
                field.setValue(Integer.toString(floor));
                playClick();
            } catch (NumberFormatException invalid) {
                minecraft
                        .getSoundManager()
                        .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 66, 36, 256, 256);
        if (field.isFocused())
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 7, 15, 84, 0, 32, 14, 256, 256);
        if (clicked > 0)
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 43, 13, 66, 0, 18, 18, 256, 256);
        var text = Component.translatable("gui.leafia.evfloor", menu.blockEntity().floor());
        graphics.text(font, text, 33 - font.width(text) / 2, 4, 0xFF404040, false);
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        super.extractRenderState(graphics, mouseX, mouseY, partial);
        field.extractRenderState(graphics, mouseX, mouseY, partial);
    }
}
