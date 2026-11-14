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
import com.leafia.inventory.container.DuctGaugeMenu;
import com.leafia.packet.DuctGaugeMaximumPayload;
import com.leafia.sound.CursedSounds;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DuctGaugeScreen extends InfoContainerScreen<DuctGaugeMenu> {
    private EditBox field;
    private boolean closing;

    public DuctGaugeScreen(DuctGaugeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 0, 0);
    }

    @Override
    protected void init() {
        String value =
                field == null ? Long.toString(menu.blockEntity().maximum()) : field.getValue();
        super.init();
        field =
                new EditBox(
                        font,
                        width / 2 - 50,
                        100,
                        90,
                        20,
                        Component.translatable("gui.leafia.fluid_duct_gauge.maximum"));
        field.setMaxLength(32);
        field.setValue(value);
        addWidget(field);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(
                font,
                Component.translatable("gui.leafia.fluid_duct_gauge.maximum"),
                -50,
                80 - topPos,
                0xffa0a0a0,
                false);
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        super.extractRenderState(graphics, mouseX, mouseY, partial);
        field.extractRenderState(graphics, mouseX, mouseY, partial);
    }

    @Override
    public void onClose() {
        commit();
        super.onClose();
    }

    @Override
    public void removed() {
        commit();
        super.removed();
    }

    private void commit() {
        if (closing) return;
        closing = true;
        try {
            long value = Long.parseLong(field.getValue());
            if (value <= 0) throw new NumberFormatException("Nonpositive gauge scale");
            PacketWire.sendToServer(new DuctGaugeMaximumPayload(menu.containerId, value));
            playClick();
        } catch (NumberFormatException invalid) {
            minecraft
                    .getSoundManager()
                    .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
        }
    }
}
