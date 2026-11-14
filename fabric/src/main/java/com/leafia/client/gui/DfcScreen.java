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
import com.hbm.inventory.container.BlockEntityMenu;
import com.hbm.packet.PacketWire;
import com.leafia.packet.DfcSettingsPayload;
import java.math.BigDecimal;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.Nullable;

abstract class DfcScreen<T extends BlockEntityMenu<?>> extends InfoContainerScreen<T> {
    final Identifier texture;
    int saveCooldown;

    DfcScreen(T menu, Inventory inventory, Component title, int width, int height, String texture) {
        super(menu, inventory, title, width, height);
        this.texture = Identifier.parse(texture);
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (saveCooldown > 0) saveCooldown--;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int x, int y, float partial) {
        super.extractBackground(graphics, x, y, partial);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                texture,
                leftPos,
                topPos,
                0,
                0,
                imageWidth,
                imageHeight,
                256,
                256);
    }

    final void blit(
            GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height) {
        if (width > 0 && height > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, 256, 256);
    }

    final EditBox field(
            int x, int y, int width, int height, int length, int color, String value, String key) {
        var box =
                new EditBox(
                        font, leftPos + x, topPos + y, width, height, Component.translatable(key));
        box.setBordered(false);
        box.setMaxLength(length);
        box.setTextColor(color);
        box.setTextColorUneditable(color);
        box.setValue(value);
        return addRenderableWidget(box);
    }

    final void focus(
            GuiGraphicsExtractor graphics,
            EditBox field,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height) {
        if (field.isFocused())
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    texture,
                    leftPos + x,
                    topPos + y,
                    u,
                    v,
                    width,
                    height,
                    256,
                    256);
    }

    final void send(int action, long integer, double decimal, String text) {
        PacketWire.sendToServer(
                new DfcSettingsPayload(menu.containerId, action, integer, decimal, text));
    }

    final void send(int action, long integer) {
        send(action, integer, 0, "");
    }

    final void info(
            GuiGraphicsExtractor graphics,
            int mx,
            int my,
            int x,
            int y,
            int width,
            int height,
            String key,
            Object... arguments) {
        drawCustomInfoStat(
                graphics,
                mx,
                my,
                x,
                y,
                width,
                height,
                List.of(Component.translatable(key, arguments)));
    }

    static int scaled(double value, double maximum, int length) {
        return (int) (Math.clamp(value / maximum, 0, 1) * length);
    }

    static @Nullable Integer positive(EditBox field) {
        try {
            int value = Integer.parseInt(field.getValue());
            return value > 0 ? value : null;
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    static @Nullable Integer watts(EditBox field) {
        try {
            int value = Math.clamp(Integer.parseInt(field.getValue()), 1, 100);
            field.setValue(Integer.toString(value));
            return value;
        } catch (NumberFormatException invalid) {
            return null;
        }
    }

    static long pulse(String text) {
        text = text.trim();
        if (text.isEmpty()) throw new NumberFormatException("Empty DFC pulse");
        int suffix = "kMGTPEZYRQ".indexOf(text.charAt(text.length() - 1));
        BigDecimal value =
                new BigDecimal(suffix < 0 ? text : text.substring(0, text.length() - 1).trim());
        if (suffix >= 0) value = value.scaleByPowerOfTen(3 * (suffix + 1));
        long result = value.longValueExact();
        if (result < 0) throw new NumberFormatException("Negative DFC pulse");
        return result;
    }

    static String pulseText(long pulse) {
        String suffix = "kMGTPE";
        long divisor = 1_000_000_000_000_000_000L;
        for (int i = suffix.length() - 1; i >= 0; i--, divisor /= 1000)
            if (pulse >= divisor) {
                String text =
                        BigDecimal.valueOf(pulse)
                                        .movePointLeft(3 * (i + 1))
                                        .stripTrailingZeros()
                                        .toPlainString()
                                + suffix.charAt(i);
                if (text.length() <= 5) return text;
            }
        return Long.toString(pulse);
    }
}
