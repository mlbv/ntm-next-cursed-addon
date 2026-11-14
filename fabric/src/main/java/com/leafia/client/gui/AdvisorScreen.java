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
import com.leafia.inventory.container.AdvisorMenu;
import com.leafia.items.special.AdvisorHistoryEntry;
import com.leafia.packet.AdvisorDismissPayload;
import com.leafia.sound.CursedSounds;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class AdvisorScreen extends InfoContainerScreen<AdvisorMenu> {
    private static final Identifier
            MAIN = Identifier.parse("leafia:textures/_integrated/items/advisor/ui/main.png"),
            MESSAGE = Identifier.parse("leafia:textures/_integrated/items/advisor/ui/message.png");
    private int scroll;
    private long selected = -1;
    private AdvisorHistoryEntry reading;
    private boolean dragging, activated;

    public AdvisorScreen(AdvisorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 195, 145);
    }

    @Override
    protected void init() {
        super.init();
        if (!activated) {
            minecraft
                    .getSoundManager()
                    .play(SimpleSoundInstance.forUI(CursedSounds.ACTIVATE.get(), 1));
            activated = true;
        }
    }

    public int scroll() {
        return scroll;
    }

    public long selected() {
        return selected;
    }

    public boolean reading() {
        return reading != null;
    }

    private int maxScroll() {
        return Math.max(0, menu.history().size() - 6);
    }

    private AdvisorHistoryEntry entry(int index) {
        return menu.history().get(menu.history().size() - 1 - index);
    }

    private AdvisorHistoryEntry selection() {
        for (var entry : menu.history()) if (entry.id() == selected) return entry;
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || menu.revision() < 0)
            return super.mouseClicked(event, doubleClick);
        int x = (int) event.x(), y = (int) event.y();
        if (reading != null) {
            if (checkClick(x, y, 8, 123, 48, 17)) {
                reading = null;
                playClick();
            }
            return true;
        }
        if (checkClick(x, y, 175, 18, 12, 106)) {
            dragging = true;
            drag(event.y());
            return true;
        }
        if (checkClick(x, y, 90, 127, 48, 13)) {
            if (selection() != null) {
                PacketWire.sendToServer(
                        new AdvisorDismissPayload(menu.containerId, menu.revision(), selected));
                selected = -1;
                playClick();
            } else playDenied();
            return true;
        }
        if (checkClick(x, y, 140, 127, 48, 13)) {
            reading = selection();
            if (reading != null) playClick();
            else playDenied();
            return true;
        }
        selected = -1;
        for (int row = 0; row < 6 && row + scroll < menu.history().size(); row++)
            if (checkClick(x, y, 8, 17 + 18 * row, 162, 18)) {
                selected = entry(row + scroll).id();
                playClick();
                break;
            }
        return true;
    }

    private void playDenied() {
        minecraft
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
    }

    private void drag(double y) {
        scroll =
                Math.clamp(
                        (int) (Math.clamp((y - topPos - 18 - 7.5) / 91, 0, 1) * maxScroll() + .5),
                        0,
                        maxScroll());
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging) {
            drag(event.y());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        if (reading == null && maxScroll() > 0) {
            scroll = Math.clamp(scroll - (int) Math.signum(sy), 0, maxScroll());
            return true;
        }
        return super.mouseScrolled(x, y, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (reading != null
                && (event.isEscape() || minecraft.options.keyInventory.matches(event))) {
            reading = null;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        if (reading != null) {
            reading = null;
            return;
        }
        super.onClose();
    }

    private void image(
            GuiGraphicsExtractor graphics,
            Identifier texture,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height,
            int color) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, 256, 256, color);
    }

    private void button(
            GuiGraphicsExtractor graphics,
            Identifier texture,
            String key,
            int x,
            int y,
            int width,
            int height,
            int mouseX,
            int mouseY,
            int offset) {
        if (checkClick(mouseX, mouseY, x, y, width, height))
            image(graphics, texture, x, y, x, y, width, height, 0xFFE5E5E5);
        var text = Component.translatable(key);
        graphics.text(
                font, text, x + width / 2 - font.width(text) / 2, y + offset, 0xFF404040, false);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        var texture = reading == null ? MAIN : MESSAGE;
        image(graphics, texture, 0, 0, 0, 0, 195, 145, menu.revision() < 0 ? 0xFFE5E5E5 : -1);
        graphics.text(font, title, 195 / 2 - font.width(title) / 2, 5, 0xFF404040, false);
        if (menu.revision() < 0) {
            var loading = Component.translatable("gui.leafia.advisor.loading");
            graphics.text(font, loading, 97 - font.width(loading) / 2, 66, -1, true);
            return;
        }
        if (reading != null) {
            int row = 0;
            for (var line : font.split(reading.warning().message(), 152))
                graphics.text(font, line, 13, 22 + 11 * row++, 0xFFA0A0A0, true);
            button(
                    graphics,
                    MESSAGE,
                    "item.advisor.gui.message.close",
                    8,
                    123,
                    48,
                    17,
                    mouseX,
                    mouseY,
                    5);
            return;
        }
        scroll = Math.clamp(scroll, 0, maxScroll());
        int bar = maxScroll() == 0 ? 0 : (int) (scroll * 91D / maxScroll());
        image(graphics, MAIN, 175, 18 + bar, maxScroll() > 0 ? 195 : 207, 0, 12, 15, -1);
        for (int row = 0; row < 6 && row + scroll < menu.history().size(); row++) {
            var entry = entry(row + scroll);
            int y = 17 + 18 * row;
            image(
                    graphics,
                    MAIN,
                    8,
                    y,
                    0,
                    entry.id() == selected ? 163 : 145,
                    162,
                    18,
                    checkClick(mouseX, mouseY, 8, y, 162, 18) ? 0xFFE5E5E5 : -1);
            graphics.text(font, entry.warning().title(), 13, y + 5, 0xFFA6A6A6, true);
        }
        button(graphics, MAIN, "item.advisor.gui.main.dismiss", 90, 127, 48, 13, mouseX, mouseY, 3);
        button(graphics, MAIN, "item.advisor.gui.main.read", 140, 127, 48, 13, mouseX, mouseY, 3);
    }
}
