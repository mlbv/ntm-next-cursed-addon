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

import com.hbm.util.NumberFormatter;
import com.leafia.inventory.container.DfcCreativeEmitterMenu;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DfcCreativeEmitterScreen extends DfcScreen<DfcCreativeEmitterMenu> {
    private final EditBox[] fields = new EditBox[4];
    private final long[] observed = new long[4];

    public DfcCreativeEmitterScreen(
            DfcCreativeEmitterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 170, "leafia:textures/gui/dfc/gui_cemitter.png");
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < 4; i++) {
            observed[i] = menu.blockEntity().pulses[i];
            fields[i] =
                    field(
                            12,
                            20 + 14 * i,
                            29,
                            7,
                            32,
                            0xFF5BBC00,
                            pulseText(observed[i]),
                            "gui.leafia.dfc.preset");
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        for (int i = 0; i < 4; i++)
            if (observed[i] != menu.blockEntity().pulses[i]) {
                observed[i] = menu.blockEntity().pulses[i];
                if (!fields[i].isFocused()) fields[i].setValue(pulseText(observed[i]));
            }
    }

    private boolean commit(int index) {
        try {
            long value = pulse(fields[index].getValue());
            if (value != observed[index]) send(index + 1, value);
            return true;
        } catch (NumberFormatException | ArithmeticException invalid) {
            fields[index].setTextColor(0xFFFF5555);
            return false;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
        int focused = -1;
        for (int i = 0; i < 4; i++) if (fields[i].isFocused()) focused = i;
        if (focused >= 0 && !fields[focused].isMouseOver(event.x(), event.y())) commit(focused);
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            int x = (int) event.x(), y = (int) event.y();
            for (int i = 0; i < 4; i++)
                if (checkClick(x, y, 61, 17 + 14 * i, 10, 13)) {
                    send(0, i);
                    playClick();
                    return true;
                }
            if (checkClick(x, y, 75, 56, 18, 18)) {
                send(5, 0);
                playClick();
                return true;
            }
        }
        return super.mouseClicked(event, twice);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_RETURN
                || event.key() == InputConstants.KEY_NUMPADENTER) {
            for (int i = 0; i < 4; i++)
                if (fields[i].isFocused()) {
                    if (commit(i)) {
                        fields[i].setFocused(false);
                        setFocused(null);
                    }
                    return true;
                }
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        for (int i = 0; i < 4; i++) if (fields[i].isFocused()) commit(i);
        super.onClose();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mx, int my, float partial) {
        super.extractBackground(graphics, mx, my, partial);
        for (int i = 0; i < 4; i++) focus(graphics, fields[i], 11, 19 + 14 * i, 194, 0, 31, 9);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mx, int my) {
        var machine = menu.blockEntity();
        blit(graphics, 61, 17 + 14 * machine.selected, 194, 9, 10, 13);
        if (machine.isOn) blit(graphics, 75, 56, 176, 0, 18, 18);
        int power = scaled(machine.power, machine.getMaxPower(), 52),
                rate = scaled(machine.watts, 100, 35);
        blit(graphics, 49, 73 - power, 176, 52 - power, 16, power);
        blit(graphics, 81, 52 - rate, 176, 87 - rate, 4, rate);
        if (machine.isOn && machine.power > 500000) blit(graphics, 151, 33, 176, 53, 80, 3);
        drawFluidBar(graphics, 13, 49, 16, 52, machine.tank);
        info(
                graphics,
                mx,
                my,
                81,
                14,
                8,
                39,
                "gui.leafia.dfc.output_spk",
                NumberFormatter.formatCompact(machine.prev));
        super.extractLabels(graphics, mx, my);
    }
}
