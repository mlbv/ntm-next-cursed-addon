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

import com.leafia.inventory.container.DfcStabilizerMenu;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DfcStabilizerScreen extends DfcScreen<DfcStabilizerMenu> {
    private EditBox watts;

    public DfcStabilizerScreen(DfcStabilizerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 170, "leafia:textures/gui/dfc/gui_stabilizer.png");
    }

    @Override
    protected void init() {
        super.init();
        watts =
                field(
                        60,
                        62,
                        24,
                        10,
                        3,
                        0xFF148EC2,
                        Integer.toString(menu.blockEntity().watts),
                        "gui.leafia.dfc.watts");
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mx, int my, float partial) {
        super.extractBackground(graphics, mx, my, partial);
        focus(graphics, watts, 53, 58, 192, 0, 32, 14);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mx, int my) {
        var machine = menu.blockEntity();
        int rate = scaled(machine.watts, 100, 35),
                power = scaled(machine.power, machine.getMaxPower(), 52);
        blit(graphics, 81, 52 - rate, 176, 87 - rate, 4, rate);
        blit(graphics, 13, 73 - power, 176, 52 - power, 16, power);
        if (((com.leafia.blockentity.machine.dfc.DfcStabilizer) (machine)).dfc$active()) {
            blit(graphics, 43, 33, 0, 170, 25, 2);
            blit(graphics, 149, 33, 176, 87, 80, 3);
        }
        if (saveCooldown > 0) blit(graphics, 115, 56, 192, 14, 18, 18);
        drawElectricityInfo(graphics, mx, my, 13, 20, 16, 52, machine.power, machine.getMaxPower());
        super.extractLabels(graphics, mx, my);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && checkClick((int) event.x(), (int) event.y(), 115, 55, 18, 18)) {
            Integer value = watts(watts);
            if (saveCooldown == 0 && value != null) {
                send(0, value);
                saveCooldown = 20;
                playClick();
            }
            return true;
        }
        return super.mouseClicked(event, twice);
    }
}
