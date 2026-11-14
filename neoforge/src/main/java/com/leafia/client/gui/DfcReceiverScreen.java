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
import com.leafia.blockentity.machine.dfc.DfcAbsorber;
import com.leafia.inventory.container.DfcReceiverMenu;
import com.mojang.blaze3d.platform.InputConstants;
import java.math.BigDecimal;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DfcReceiverScreen extends DfcScreen<DfcReceiverMenu> {
    private EditBox level;

    public DfcReceiverScreen(DfcReceiverMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 205, 167, "leafia:textures/gui/dfc/gui_receiver.png");
        inventoryLabelY = 75;
        inventoryLabelX = 197;
    }

    @Override
    protected int titleCenterX() {
        return 114;
    }

    @Override
    protected void init() {
        super.init();
        level =
                field(
                        15,
                        71,
                        24,
                        10,
                        32,
                        0xFF5BBC00,
                        percentage(
                                ((com.leafia.blockentity.machine.dfc.DfcAbsorber)
                                                (menu.blockEntity()))
                                        .dfc$level()),
                        "gui.leafia.dfc.level");
        inventoryLabelX = 197 - font.width(playerInventoryTitle);
    }

    private static String percentage(double value) {
        return BigDecimal.valueOf(value * 100).stripTrailingZeros().toPlainString();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mx, int my, float partial) {
        super.extractBackground(graphics, mx, my, partial);
        focus(graphics, level, 7, 67, 221, 0, 32, 14);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mx, int my) {
        var machine = menu.blockEntity();
        DfcAbsorber absorber = ((com.leafia.blockentity.machine.dfc.DfcAbsorber) (machine));
        int px = (int) Math.round(35 * absorber.dfc$level());
        blit(graphics, 192 - px, 9, 256 - px, 32, px, 4);
        int pulse = scaled(absorber.dfc$received(), 100_000_000_000L, 52);
        blit(graphics, 46, 58 - pulse, 205, 52 - pulse, 16, pulse);
        if (saveCooldown > 0) blit(graphics, 50, 65, 221, 14, 18, 18);
        drawFluidBar(graphics, 10, 6, 16, 52, machine.tank);
        drawFluidGaugeInfo(graphics, mx, my, 10, 5, 16, 52, machine.tank);
        info(
                graphics,
                mx,
                my,
                46,
                6,
                16,
                52,
                "gui.leafia.dfc.stored_he",
                NumberFormatter.formatCompact(machine.power));
        label(
                graphics,
                "gui.leafia.dfc.input",
                NumberFormatter.formatCompact(absorber.dfc$received()),
                21,
                0xFF4EB3DB);
        label(
                graphics,
                "gui.leafia.dfc.relaying",
                NumberFormatter.formatCompact(absorber.dfc$cableTransfer()),
                41,
                0xFF4EB3DB);
        long output = (long) Math.min(Long.MAX_VALUE, absorber.dfc$joulesPerSecond() * 5000 * 20);
        label(
                graphics,
                "gui.leafia.dfc.output_he",
                NumberFormatter.formatCompact(output),
                61,
                0xFFD84EDB);
        super.extractLabels(graphics, mx, my);
    }

    private void label(GuiGraphicsExtractor graphics, String key, String value, int y, int color) {
        Component label = Component.translatable(key + ".label"),
                number = Component.translatable(key, value);
        graphics.text(
                font, label, (y == 61 ? 98 : 103) - font.width(label) / 2, y, 0xFF404040, false);
        graphics.text(font, number, 190 - font.width(number), y, color, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && checkClick((int) event.x(), (int) event.y(), 50, 65, 18, 18)) {
            if (saveCooldown == 0)
                try {
                    double value = Double.parseDouble(level.getValue()) / 100;
                    if (Double.isFinite(value)) {
                        value = Math.clamp(value, 0, 1);
                        level.setValue(percentage(value));
                        send(0, 0, value, "");
                        saveCooldown = 20;
                        playClick();
                    }
                } catch (NumberFormatException invalid) {
                }
            return true;
        }
        return super.mouseClicked(event, twice);
    }
}
