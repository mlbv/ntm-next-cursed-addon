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
import com.hbm.util.GameTime;
import com.leafia.inventory.container.HPBoilerMenu;
import com.leafia.packet.HPBoilerConfigurationPayload;
import com.leafia.sound.CursedSounds;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class HPBoilerScreen extends InfoContainerScreen<HPBoilerMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/_integrated/fluids/ntmf/ngf_hpboiler/gui.png");
    private EditBox field;
    private boolean pending;
    private long nextSaveTick;
    private int handledButton = -1;

    public HPBoilerScreen(HPBoilerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 185);
        inventoryLabelY = 91;
    }

    @Override
    protected void init() {
        String value =
                field == null
                        ? Integer.toString(menu.blockEntity().compression())
                        : field.getValue();
        super.init();
        field = addWidget(new EditBox(font, leftPos + 81, topPos + 40, 24, 10, Component.empty()));
        field.setMaxLength(2);
        field.setBordered(false);
        field.setTextColor(0xFF5BBC00);
        field.setTextColorUneditable(0xFF499500);
        field.setValue(value);
    }

    public static void result(int menu, boolean accepted, int compression) {
        var mc = Minecraft.getInstance();
        if (mc.gui.screen() instanceof HPBoilerScreen screen
                && screen.menu.containerId == menu
                && screen.pending) {
            screen.pending = false;
            if (accepted) {
                screen.field.setValue(Integer.toString(compression));
                screen.nextSaveTick = GameTime.ticks() + 20;
                playClick();
            } else denied();
        }
    }

    private static void denied() {
        Minecraft.getInstance()
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
    }

    private void submit() {
        if (pending || GameTime.ticks() < nextSaveTick) return;
        int compression;
        try {
            compression = Integer.parseInt(field.getValue());
        } catch (NumberFormatException invalid) {
            denied();
            return;
        }
        if (compression < 1 || compression > 99) {
            denied();
            return;
        }
        pending = true;
        PacketWire.sendToServer(new HPBoilerConfigurationPayload(menu.containerId, compression));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int x, int y) {
        var boiler = menu.blockEntity();
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 176, 185, 256, 256);
        int pixels = Math.min(boiler.heat * 16 / boiler.heatRequired(), 16);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                85,
                33 - pixels,
                194,
                30 - pixels,
                6,
                pixels,
                256,
                256);
        if (pending || GameTime.ticks() < nextSaveTick)
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 88, 52, 176, 14, 18, 18, 256, 256);
        if (field.isFocused())
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 72, 36, 176, 0, 32, 14, 256, 256);
        drawFluidBar(graphics, 44, 17, 16, 52, boiler.input);
        drawFluidBar(graphics, 116, 17, 16, 52, boiler.output);
        super.extractLabels(graphics, x, y);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float partial) {
        super.extractRenderState(graphics, x, y, partial);
        field.extractRenderState(graphics, x, y, partial);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int x, int y) {
        super.extractTooltip(graphics, x, y);
        var boiler = menu.blockEntity();
        drawFluidGaugeInfo(graphics, x, y, 44, 17, 16, 52, boiler.input);
        drawFluidGaugeInfo(graphics, x, y, 116, 17, 16, 52, boiler.output);
        if (checkClick(x, y, 84, 16, 8, 18))
            graphics.setTooltipForNextFrame(
                    font, Component.translatable("leafia.heat.tu", boiler.heat), x, y);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        handledButton = -1;
        boolean consumed = super.mouseClicked(event, doubleClick);
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && checkClick((int) event.x(), (int) event.y(), 88, 52, 18, 18)) {
            handledButton = event.button();
            submit();
            return true;
        }
        return consumed;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == handledButton) {
            handledButton = -1;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        handledButton = -1;
        super.removed();
    }
}
