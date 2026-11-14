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
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.packet.PacketWire;
import com.hbm.util.TooltipStyle;
import com.leafia.blockentity.machine.CoolantHeatexBlockEntity;
import com.leafia.client.CursedTaggedFluidTooltip;
import com.leafia.client.render.CursedTaggedFluidGauge;
import com.leafia.inventory.container.CoolantHeatexMenu;
import com.leafia.inventory.fluid.TaggedFluidTank;
import com.leafia.items.machine.FuzzyIdentifierItem;
import com.leafia.packet.CoolantHeatexConfigurationPayload;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluid;

public final class CoolantHeatexScreen extends InfoContainerScreen<CoolantHeatexMenu> {
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/lftr/gui_heatex.png");
    private EditBox fieldCycles, fieldDelay;
    private int handledButton = -1;

    public CoolantHeatexScreen(CoolantHeatexMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 204);
        inventoryLabelY = 110;
    }

    @Override
    protected int titleCenterX() {
        return 94;
    }

    @Override
    protected int titleColor() {
        return 0xFFC7C1A3;
    }

    @Override
    protected void init() {
        String cycles =
                fieldCycles == null
                        ? Integer.toString(menu.blockEntity().amountToCool)
                        : fieldCycles.getValue();
        String delay =
                fieldDelay == null
                        ? Integer.toString(menu.blockEntity().tickDelay)
                        : fieldDelay.getValue();
        super.init();
        fieldCycles = field(31, "gui.leafia.heatex.amount", cycles);
        fieldDelay = field(49, "gui.leafia.heatex.cycle", delay);
        fieldCycles.setResponder(value -> configure());
        fieldDelay.setResponder(value -> configure());
    }

    private EditBox field(int y, String name, String value) {
        var field =
                addWidget(
                        new EditBox(
                                font,
                                leftPos + 67,
                                topPos + y,
                                30,
                                10,
                                Component.translatable(name)));
        field.setTextColor(0xFF00FF00);
        field.setTextColorUneditable(0xFF00FF00);
        field.setBordered(false);
        field.setMaxLength(5);
        field.setValue(value);
        return field;
    }

    private static int positive(String value) {
        try {
            return Math.max(Integer.parseInt(value), 1);
        } catch (NumberFormatException invalid) {
            return 1;
        }
    }

    private void configure() {
        PacketWire.sendToServer(
                new CoolantHeatexConfigurationPayload(
                        menu.containerId,
                        positive(fieldCycles.getValue()),
                        positive(fieldDelay.getValue())));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        var exchanger = menu.blockEntity();
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 176, 204, 256, 256);
        if (menu.power() >= CoolantHeatexBlockEntity.POWER_CONSUMPTION)
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 156, 4, 176, 52, 9, 12, 256, 256);
        int power = (int) (menu.power() * 52 / CoolantHeatexBlockEntity.MAX_POWER);
        if (power > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    152,
                    70 - power,
                    176,
                    52 - power,
                    16,
                    power,
                    256,
                    256);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                exchanger.ntmfMode ? 71 : 60,
                72,
                192,
                0,
                10,
                16,
                256,
                256);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                107,
                78,
                202 + 14 * exchanger.coolantMode,
                0,
                14,
                18,
                256,
                256);
        drawFluidBar(graphics, 107, 18, 16, 52, exchanger.ntmfInputB);
        drawFluidBar(graphics, 124, 79, 10, 16, exchanger.ntmfOutputB);
        if (exchanger.ntmfMode) {
            drawFluidBar(graphics, 17, 18, 16, 52, exchanger.ntmfInputA);
            drawFluidBar(graphics, 41, 18, 16, 52, exchanger.ntmfOutputA);
        } else {
            CursedTaggedFluidGauge.vertical(graphics, 17, 18, 16, 52, exchanger.ffInputA);
            CursedTaggedFluidGauge.vertical(graphics, 41, 18, 16, 52, exchanger.ffOutputA);
        }
        super.extractLabels(graphics, mouseX, mouseY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float partial) {
        super.extractRenderState(graphics, x, y, partial);
        fieldCycles.extractRenderState(graphics, x, y, partial);
        fieldDelay.extractRenderState(graphics, x, y, partial);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int x, int y) {
        super.extractTooltip(graphics, x, y);
        var exchanger = menu.blockEntity();
        drawElectricityInfo(
                graphics, x, y, 152, 18, 16, 52, menu.power(), CoolantHeatexBlockEntity.MAX_POWER);
        if (checkClick(x, y, 50, 72, 51, 16)) {
            graphics.setComponentTooltipForNextFrame(
                    font,
                    List.of(
                            Component.translatable("gui.leafia.coolant_heatex.ntmfswitch.title")
                                    .withStyle(ChatFormatting.LIGHT_PURPLE),
                            Component.literal(" ")
                                    .append(
                                            Component.translatable(
                                                    "gui.leafia.coolant_heatex.ntmfswitch.desc.ff"))
                                    .withStyle(ChatFormatting.LIGHT_PURPLE),
                            Component.literal(" ")
                                    .append(
                                            Component.translatable(
                                                    "gui.leafia.coolant_heatex.ntmfswitch.desc.ntmf"))
                                    .withStyle(ChatFormatting.LIGHT_PURPLE),
                            Component.literal(" ")
                                    .append(
                                            Component.translatable(
                                                    "gui.leafia.coolant_heatex.ntmfswitch",
                                                    exchanger.ntmfMode ? "NTMF" : "FF"))),
                    x,
                    y);
        } else if (checkClick(x, y, 107, 78, 14, 18)) {
            graphics.setComponentTooltipForNextFrame(
                    font,
                    TooltipStyle.lines(
                            Component.translatable(
                                    "gui.leafia.coolant_heatex.coolant",
                                    NTMFluidProperties.getDisplayName(
                                            exchanger.ntmfInputB.getTankType()))),
                    x,
                    y);
        } else if (checkClick(x, y, 64, 26, 36, 18)) {
            graphics.setTooltipForNextFrame(
                    font, Component.translatable("gui.leafia.heatex.amount"), x, y);
        } else if (checkClick(x, y, 64, 44, 36, 18)) {
            graphics.setTooltipForNextFrame(
                    font, Component.translatable("gui.leafia.heatex.cycle"), x, y);
        }
        drawFluidGaugeInfo(graphics, x, y, 107, 18, 16, 52, exchanger.ntmfInputB);
        drawFluidGaugeInfo(graphics, x, y, 124, 79, 10, 16, exchanger.ntmfOutputB);
        if (exchanger.ntmfMode) {
            drawFluidGaugeInfo(graphics, x, y, 17, 18, 16, 52, exchanger.ntmfInputA);
            drawFluidGaugeInfo(graphics, x, y, 41, 18, 16, 52, exchanger.ntmfOutputA);
        } else {
            taggedInfo(graphics, x, y, 17, exchanger.ffInputA, exchanger.inputFilter());
            taggedInfo(graphics, x, y, 41, exchanger.ffOutputA, exchanger.outputFilter());
        }
    }

    private void taggedInfo(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int left,
            TaggedFluidTank tank,
            Fluid empty) {
        if (checkClick(x, y, left, 18, 16, 52))
            graphics.setComponentTooltipForNextFrame(
                    font, CursedTaggedFluidTooltip.lines(tank, empty), x, y);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        handledButton = -1;
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            int x = (int) event.x(), y = (int) event.y();
            if (!menu.blockEntity().ntmfMode
                    && menu.getCarried().getItem() instanceof FuzzyIdentifierItem) {
                int button =
                        checkClick(x, y, 17, 18, 16, 52)
                                ? CoolantHeatexMenu.LEARN_INPUT_A
                                : checkClick(x, y, 41, 18, 16, 52)
                                        ? CoolantHeatexMenu.LEARN_OUTPUT_A
                                        : -1;
                if (button >= 0) {
                    super.mouseClicked(event, false);
                    handledButton = event.button();
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
                    return true;
                }
            }
            int button =
                    checkClick(x, y, 50, 72, 51, 16)
                            ? 0
                            : checkClick(x, y, 107, 78, 14, 18) ? 1 : -1;
            if (button >= 0) {
                super.mouseClicked(event, false);
                handledButton = event.button();
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
                playClick();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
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
