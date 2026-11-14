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

import com.hbm.client.gui.GUIElements;
import com.hbm.client.gui.GUIScreenRecipeSelector;
import com.hbm.client.gui.InfoContainerScreen;
import com.hbm.items.ModItems;
import com.hbm.items.machine.BlueprintsItem;
import com.hbm.packet.PacketWire;
import com.leafia.client.CursedTaggedFluidTooltip;
import com.leafia.client.render.CursedTaggedFluidGauge;
import com.leafia.inventory.container.SaltSeparatorMenu;
import com.leafia.inventory.fluid.TaggedFluidTank;
import com.leafia.inventory.recipes.SaltSeparatorRecipes;
import com.leafia.items.machine.FuzzyIdentifierItem;
import com.leafia.packet.SaltSeparatorRecipePayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class SaltSeparatorScreen extends InfoContainerScreen<SaltSeparatorMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/lftr/gui_separator.png");

    public SaltSeparatorScreen(SaltSeparatorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 256);
        inventoryLabelY = 162;
    }

    @Override
    protected int titleCenterX() {
        return 70;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        var entity = menu.blockEntity();
        var recipe = entity.module.getRecipe();
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 176, 256, 256, 256);
        int power = (int) (menu.power() * 61 / menu.maxPower());
        if (power > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    152,
                    79 - power,
                    176,
                    61 - power,
                    16,
                    power,
                    256,
                    256);
        if (entity.module.progress > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    62,
                    126,
                    176,
                    61,
                    (int) Math.ceil(70 * entity.module.progress),
                    16,
                    256,
                    256);
        if (entity.didProcess) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 51, 121, 195, 0, 3, 6, 256, 256);
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 56, 121, 195, 0, 3, 6, 256, 256);
        } else if (recipe != null) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 51, 121, 192, 0, 3, 6, 256, 256);
            if (menu.power() >= recipe.power)
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED, TEXTURE, 56, 121, 192, 0, 3, 6, 256, 256);
        }
        graphics.item(
                recipe == null ? new ItemStack(ModItems.TEMPLATE_FOLDER) : recipe.getIcon(),
                8,
                126);
        for (int i = 0; i < 2; i++)
            drawFluidBar(graphics, 26 + i * 18, 18, 16, 34, entity.inputTanks[i]);
        for (int i = 0; i < 3; i++)
            drawFluidBar(graphics, 80 + i * 18, 18, 16, 34, entity.outputTanks[i]);
        CursedTaggedFluidGauge.vertical(graphics, 8, 18, 16, 70, entity.salt);
        CursedTaggedFluidGauge.horizontal(graphics, 8, 99, 52, 7, entity.bufferInput);
        CursedTaggedFluidGauge.horizontal(graphics, 80, 99, 52, 7, entity.bufferOutput);
        drawFluidBarH(graphics, 8, 108, 52, 7, entity.concentrationInput);
        drawFluidBarH(graphics, 80, 108, 52, 7, entity.concentrationOutput);
        drawElectricityInfo(
                graphics, mouseX, mouseY, 152, 18, 16, 61, menu.power(), menu.maxPower());
        super.extractLabels(graphics, mouseX, mouseY);
    }

    private void taggedInfo(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int width,
            int height,
            TaggedFluidTank tank) {
        if (checkClick(mouseX, mouseY, x, y, width, height))
            graphics.setTooltipForNextFrame(
                    font,
                    CursedTaggedFluidTooltip.lines(tank, menu.blockEntity().saltType()).stream()
                            .map(Component::getVisualOrderText)
                            .toList(),
                    mouseX,
                    mouseY);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        var entity = menu.blockEntity();
        for (int i = 0; i < 2; i++)
            drawFluidGaugeInfo(
                    graphics, mouseX, mouseY, 26 + i * 18, 18, 16, 34, entity.inputTanks[i]);
        for (int i = 0; i < 3; i++)
            drawFluidGaugeInfo(
                    graphics, mouseX, mouseY, 80 + i * 18, 18, 16, 34, entity.outputTanks[i]);
        taggedInfo(graphics, mouseX, mouseY, 8, 18, 16, 70, entity.salt);
        taggedInfo(graphics, mouseX, mouseY, 8, 99, 52, 7, entity.bufferInput);
        taggedInfo(graphics, mouseX, mouseY, 80, 99, 52, 7, entity.bufferOutput);
        drawFluidGaugeInfo(graphics, mouseX, mouseY, 8, 108, 52, 7, entity.concentrationInput);
        drawFluidGaugeInfo(graphics, mouseX, mouseY, 80, 108, 52, 7, entity.concentrationOutput);
        if (checkClick(mouseX, mouseY, 7, 125, 18, 18)) {
            var recipe = entity.module.getRecipe();
            if (recipe == null)
                graphics.setTooltipForNextFrame(
                        font,
                        Component.translatable("gui.recipe.setRecipe")
                                .withStyle(ChatFormatting.YELLOW),
                        mouseX,
                        mouseY);
            else
                GUIElements.drawHoveringTextRecipe(
                        graphics, font, recipe.print(), mouseX, mouseY, width, height);
        }
    }

    private int handledFuzzyButton = -1;

    private boolean fuzzyPress(MouseButtonEvent event, int button) {
        super.mouseClicked(event, false);
        handledFuzzyButton = event.button();
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == handledFuzzyButton) {
            handledFuzzyButton = -1;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        handledFuzzyButton = -1;
        super.removed();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        handledFuzzyButton = -1;
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && menu.getCarried().getItem() instanceof FuzzyIdentifierItem) {
            int button = -1, x = (int) event.x(), y = (int) event.y();
            if (checkClick(x, y, 8, 18, 16, 70)) button = 0;
            else if (checkClick(x, y, 8, 99, 52, 7)) button = 1;
            else if (checkClick(x, y, 80, 99, 52, 7)) button = 2;
            if (button >= 0) return fuzzyPress(event, button);
        }
        if (checkClick((int) event.x(), (int) event.y(), 7, 125, 18, 18)) {
            var entity = menu.blockEntity();
            GUIScreenRecipeSelector.openSelector(
                    SaltSeparatorRecipes.INSTANCE,
                    entity.getBlockPos(),
                    entity.module.getRecipeName().isEmpty() ? null : entity.module.getRecipeName(),
                    0,
                    BlueprintsItem.grabPool(entity.getItem(1)),
                    this,
                    (pos, index, selection) ->
                            PacketWire.sendToServer(
                                    new SaltSeparatorRecipePayload(menu.containerId, selection)));
            playClick();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
