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
import com.leafia.blockentity.machine.storage.CrateLabels;
import com.leafia.inventory.container.CrateLabelMenu;
import com.leafia.packet.CrateLabelPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class CrateLabelScreen extends AbstractContainerScreen<CrateLabelMenu> {
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/crate_labelling.png");
    private final EditBox[] fields = new EditBox[4];
    private boolean closing;

    public CrateLabelScreen(CrateLabelMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 185);
    }

    @Override
    protected void init() {
        super.init();
        CrateLabels labels =
                ((com.leafia.blockentity.machine.storage.CrateLabels) (menu.blockEntity()));
        int[] x = {61, 61, 79, 61}, y = {21, 32, 41, 50}, widths = {54, 54, 36, 54};
        int[] indices = {menu.sideIndex, 4, 5, 6};
        for (int index = 0; index < fields.length; index++) {
            int field = index, key = indices[index];
            EditBox box =
                    new EditBox(
                            font,
                            leftPos + x[index],
                            topPos + y[index],
                            widths[index],
                            5,
                            Component.translatable("gui.leafia.crate.field." + index));
            box.setBordered(false);
            box.setMaxLength(index == 2 ? 2 : 32);
            box.setValue(labels.label(key));
            box.setResponder(
                    text -> {
                        if (font.width(text) > font.width("handle with care")) {
                            box.setValue(text.substring(0, text.length() - 1));
                            return;
                        }
                        PacketWire.sendToServer(new CrateLabelPayload(menu.containerId, key, text));
                    });
            fields[field] = addWidget(box);
        }
    }

    @Override
    public void extractBackground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        super.extractBackground(graphics, mouseX, mouseY, partial);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                leftPos,
                topPos,
                0,
                0,
                imageWidth,
                imageHeight,
                256,
                256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        Component title = Component.translatable("gui.label_crate");
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, 6, 0xFF404040, false);
        graphics.text(font, playerInventoryTitle, 8, imageHeight - 94, 0xFF404040, false);
        var state = menu.blockEntity().getBlockState();
        var sprite =
                minecraft
                        .getModelManager()
                        .getBlockStateModelSet()
                        .get(state)
                        .particleMaterial()
                        .sprite();
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, 71, 26, 34, 34);
        for (int index = 0; index < fields.length; index++) {
            EditBox box = fields[index];
            int x = box.getX() - leftPos, y = box.getY() - topPos;
            if (mouseX >= box.getX()
                    && mouseX < box.getX() + box.getWidth()
                    && mouseY >= box.getY()
                    && mouseY < box.getY() + 5)
                graphics.fill(x, y, x + box.getWidth(), y + 5, 0x59FFFFFF);
            graphics.pose().pushMatrix();
            graphics.pose().translate(x + box.getWidth() / 2F, y + 2.5F);
            graphics.pose().scale(.5F, .5F);
            graphics.text(
                    font,
                    box.getValue(),
                    -font.width(box.getValue()) / 2,
                    -4,
                    index == 0 ? 0xFF404040 : 0xFFFFFFFF,
                    false);
            graphics.pose().popMatrix();
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (getFocused() instanceof EditBox box && box.canConsumeInput() && !event.isEscape())
            return box.keyPressed(event);
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        if (closing) return;
        closing = true;
        PacketWire.sendToServer(new CrateLabelPayload(menu.containerId, 255, ""));
    }
}
