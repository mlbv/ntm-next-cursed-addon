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

import com.hbm.blockentity.machine.ControlCurve;
import com.hbm.client.gui.InfoContainerScreen;
import com.hbm.packet.PacketWire;
import com.hbm.packet.layout.RBMKAutoCurveLayout;
import com.hbm.packet.layout.RBMKAutoFunctionLayout;
import com.hbm.util.GameTime;
import com.leafia.inventory.container.CursedRBMKAutoMenu;
import com.leafia.packet.CursedRBMKAcknowledgePayload;
import com.leafia.sound.CursedSounds;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import net.minecraft.world.entity.player.Inventory;

public final class CursedRBMKAutoScreen extends InfoContainerScreen<CursedRBMKAutoMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/reactors/rbmk_control_auto_az5able.png");
    private final EditBox[] fields = new EditBox[4];

    public CursedRBMKAutoScreen(CursedRBMKAutoMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 186);
    }

    @Override
    protected void init() {
        String[] edits = new String[fields.length];
        for (int i = 0; i < fields.length; i++)
            if (fields[i] != null) edits[i] = fields[i].getValue();
        super.init();
        var column = menu.blockEntity();
        double[] values = {
            column.levelUpper, column.levelLower, column.heatUpper, column.heatLower
        };
        for (int i = 0; i < fields.length; i++) {
            var field =
                    new EditBox(font, leftPos + 17, topPos + 27 + i * 11, 26, 6, Component.empty());
            field.setBordered(false);
            field.setMaxLength(i < 2 ? 3 : 4);
            field.setTextColor(CommonColors.WHITE);
            field.setValue(edits[i] == null ? Integer.toString((int) values[i]) : edits[i]);
            fields[i] = field;
            addRenderableWidget(field);
        }
    }

    @Override
    public void extractBackground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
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
        var column = menu.blockEntity();
        boolean scrammed =
                ((com.leafia.blockentity.machine.rbmk.CursedRBMKAutoControl) (column))
                        .cursed$scrammed();
        if (scrammed && GameTime.millis() % 500 < 250)
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 144, 26, 0, 186, 24, 25, 256, 256);
        int height = (int) (56 * (1 - column.extraction));
        if (height > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    108,
                    29,
                    176,
                    56 - height,
                    8,
                    height,
                    256,
                    256);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                46,
                27,
                184,
                column.function.ordinal() * 19,
                26,
                19,
                256,
                256);
        if (column.isPowered())
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    136,
                    21,
                    210,
                    column.powerAvailable ? 16 : 0,
                    16,
                    16,
                    256,
                    256);
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                108,
                29,
                16,
                56,
                List.of(Component.literal((int) (column.extraction * 100) + "%")));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                45,
                26,
                28,
                19,
                List.of(
                        Component.translatable(
                                "desc.gui.rbmkControlAuto.function",
                                Component.translatable(column.function.nameKey()))));
        for (ControlCurve curve : ControlCurve.VALUES)
            drawCustomInfoStat(
                    graphics,
                    mouseX,
                    mouseY,
                    48,
                    48 + curve.ordinal() * 11,
                    22,
                    10,
                    List.of(Component.translatable(curve.selectKey())));
        String[] parameters = {"levelUpper", "levelLower", "heatUpper", "heatLower"};
        for (int i = 0; i < parameters.length; i++)
            drawCustomInfoStat(
                    graphics,
                    mouseX,
                    mouseY,
                    15,
                    26 + i * 11,
                    30,
                    10,
                    lineArray("desc.gui.rbmkControlAuto." + parameters[i]));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                15,
                70,
                30,
                10,
                List.of(Component.translatable("desc.gui.rbmkControlAuto.save")));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                151,
                34,
                10,
                11,
                List.of(
                        scrammed
                                ? Component.translatable("rbmk.leafia.control.scrammed")
                                        .withStyle(ChatFormatting.GOLD)
                                : Component.translatable("rbmk.leafia.control.active")));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                151,
                54,
                10,
                10,
                List.of(Component.translatable("rbmk.leafia.control.acknowledge_all")));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                151,
                70,
                10,
                10,
                List.of(Component.translatable("rbmk.leafia.control.acknowledge")));
        super.extractLabels(graphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            int x = (int) event.x(), y = (int) event.y();
            if (checkClick(x, y, 151, 70, 10, 10)) {
                if (((com.leafia.blockentity.machine.rbmk.CursedRBMKAutoControl)
                                (menu.blockEntity()))
                        .cursed$scrammed()) {
                    acknowledge(false);
                    playClick();
                } else
                    minecraft
                            .getSoundManager()
                            .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
                return true;
            }
            if (checkClick(x, y, 151, 54, 10, 10)) {
                acknowledge(true);
                playClick();
                return true;
            }
            if (checkClick(x, y, 15, 70, 30, 10)) {
                if (save()) playClick();
                else
                    minecraft
                            .getSoundManager()
                            .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
                return true;
            }
            for (ControlCurve curve : ControlCurve.VALUES)
                if (checkClick(x, y, 48, 48 + curve.ordinal() * 11, 22, 10)) {
                    PacketWire.sendToServer(RBMKAutoFunctionLayout.encode(menu.containerId, curve));
                    playClick();
                    return true;
                }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void acknowledge(boolean all) {
        PacketWire.sendToServer(new CursedRBMKAcknowledgePayload(menu.containerId, all));
    }

    private boolean save() {
        double[] values = new double[4];
        for (int i = 0; i < values.length; i++) {
            double value = 0;
            try {
                double parsed = Double.parseDouble(fields[i].getValue());
                if (Double.isFinite(parsed)) value = Math.clamp(parsed, 0, i < 2 ? 100 : 9999);
            } catch (NumberFormatException ignored) {
            }
            values[i] = (int) value;
            fields[i].setValue(Integer.toString((int) value));
        }
        if (values[2] <= values[3]) return false;
        PacketWire.sendToServer(
                RBMKAutoCurveLayout.encode(
                        menu.containerId, values[1], values[0], values[3], values[2]));
        return true;
    }
}
