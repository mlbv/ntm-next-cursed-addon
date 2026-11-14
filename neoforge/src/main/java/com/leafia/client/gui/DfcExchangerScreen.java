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

import com.leafia.inventory.container.DfcExchangerMenu;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DfcExchangerScreen extends DfcScreen<DfcExchangerMenu> {
    private final EditBox[] fields = new EditBox[3];
    private final int[] observed = new int[3];

    public DfcExchangerScreen(DfcExchangerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 184, "leafia:textures/gui/dfc/gui_exchanger.png");
    }

    @Override
    protected void init() {
        super.init();
        var machine = menu.blockEntity();
        int[] values = {machine.amountToHeat, machine.tickDelay, machine.compression},
                x = {74, 74, 90},
                y = {28, 46, 72},
                widths = {30, 24, 24};
        for (int i = 0; i < 3; i++) {
            observed[i] = values[i];
            fields[i] =
                    field(
                            x[i],
                            y[i],
                            widths[i],
                            10,
                            10,
                            0xFF5BBC00,
                            Integer.toString(values[i]),
                            "gui.leafia.dfc.exchanger." + i);
        }
        fields[0].setResponder(value -> edit(0));
        fields[1].setResponder(value -> edit(1));
    }

    private void edit(int index) {
        if (fields[index].isFocused()) {
            Integer value = positive(fields[index]);
            if (value != null) send(index, value);
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        var machine = menu.blockEntity();
        int[] values = {machine.amountToHeat, machine.tickDelay, machine.compression};
        for (int i = 0; i < 3; i++)
            if (observed[i] != values[i]) {
                observed[i] = values[i];
                if (!fields[i].isFocused()) fields[i].setValue(Integer.toString(values[i]));
            }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mx, int my, float partial) {
        super.extractBackground(graphics, mx, my, partial);
        focus(graphics, fields[0], 72, 24, 176, 0, 32, 14);
        focus(graphics, fields[1], 72, 42, 176, 0, 32, 14);
        focus(graphics, fields[2], 81, 68, 176, 0, 32, 14);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mx, int my) {
        var machine = menu.blockEntity();
        if (saveCooldown > 0) blit(graphics, 115, 66, 176, 14, 18, 18);
        drawFluidBar(graphics, 24, 31, 16, 52, machine.input);
        drawFluidBar(graphics, 136, 31, 16, 52, machine.output);
        drawFluidGaugeInfo(graphics, mx, my, 24, 30, 16, 52, machine.input);
        drawFluidGaugeInfo(graphics, mx, my, 136, 30, 16, 52, machine.output);
        info(graphics, mx, my, 70, 22, 36, 18, "gui.heatex.amount");
        info(graphics, mx, my, 70, 40, 36, 18, "gui.heatex.cycle");
        super.extractLabels(graphics, mx, my);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && checkClick((int) event.x(), (int) event.y(), 115, 66, 18, 18)) {
            Integer value = positive(fields[2]);
            if (saveCooldown == 0 && value != null) {
                send(2, value);
                saveCooldown = 20;
                playClick();
            }
            return true;
        }
        return super.mouseClicked(event, twice);
    }
}
