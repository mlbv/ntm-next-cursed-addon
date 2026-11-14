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
import com.hbm.client.gui.InfoContainerScreen;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.inventory.fluid.trait.FluidTraitTooltip;
import com.hbm.packet.PacketWire;
import com.hbm.util.NumberFormatter;
import com.hbm.util.TooltipStyle;
import com.leafia.client.FuzzyTankWidgets;
import com.leafia.client.SludgeUnits;
import com.leafia.client.render.APRGraph;
import com.leafia.inventory.container.APRMainMenu;
import com.leafia.packet.APRControlPayload;
import com.leafia.sound.CursedSounds;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluids;

public final class APRMainScreen extends InfoContainerScreen<APRMainMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/_integrated/machines/reactors/apr/gui_main.png");
    private boolean draggingControl;
    private double lastSent = Double.NaN;

    public APRMainScreen(APRMainMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 211, 220);
        titleLabelY = 4;
        inventoryLabelX = 25;
        inventoryLabelY = 126;
    }

    public static int leverOffset(double value) {
        return (int) ((value - 10) / 90 * 33);
    }

    public static double controlAt(double localX) {
        return Math.clamp((localX - 138 - 2) / 33 * 90 + 10, 10, 100);
    }

    private void control(double mouseX) {
        double value = controlAt(mouseX - leftPos);
        if (value != lastSent) {
            PacketWire.sendToServer(new APRControlPayload(menu.containerId, value));
            lastSent = value;
        }
    }

    private void denied() {
        minecraft
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        var core = menu.blockEntity();
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 211, 220, 256, 256);
        int filled =
                core.particleCapacity() == 0
                        ? 0
                        : (int) (52 * core.particles() / core.particleCapacity());
        if (filled > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED, TEXTURE, 153, 96, 0, 231, filled, 16, 256, 256);
        APRGraph.draw(graphics, font, core);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                138 + leverOffset(core.targetControl()),
                59,
                211,
                0,
                4,
                19,
                256,
                256);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                138 + leverOffset(core.control()),
                59,
                211,
                0,
                4,
                19,
                256,
                256,
                0x66FFFFFF);
        if (checkClick(mouseX, mouseY, 65, 95, 18, 18))
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 65, 95, 219, 0, 18, 18, 256, 256);
        if (checkClick(mouseX, mouseY, 83, 95, 18, 18))
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 83, 95, 237, 0, 18, 18, 256, 256);
        if (core.page() <= 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    65,
                    95,
                    65,
                    95,
                    18,
                    18,
                    256,
                    256,
                    0xFFBFBFBF);
        if (core.page() >= core.chamberCount() - 1)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    83,
                    95,
                    83,
                    95,
                    18,
                    18,
                    256,
                    256,
                    0xFFBFBFBF);
        int hull =
                Math.clamp(
                        (int) Math.ceil((core.hullTemperature() - 20) * 52 / (1538 - 20)), 0, 52);
        if (hull > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    77,
                    25 + 52 - hull,
                    215,
                    52 - hull,
                    4,
                    hull,
                    256,
                    256);
        int damage = core.damage() * 126 / 600;
        if (damage > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED, TEXTURE, 77, 80, 0, 247, damage, 2, 256, 256);
        int rps = (int) Math.round(core.rotation()), x = 194;
        boolean first = true;
        while (first || rps > 0) {
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    x,
                    63,
                    6 * (rps % 10),
                    220,
                    6,
                    11,
                    256,
                    256);
            x -= 7;
            first = false;
            rps /= 10;
        }
        drawFluidBar(graphics, 102, 25, 16, 52, core.coolant);
        drawFluidBar(graphics, 120, 25, 16, 52, core.coldCoolant);
        if (core.chamberCount() > 0) {
            drawFluidBar(graphics, 26, 25, 16, 52, core.chamberInput(core.page()));
            drawFluidBar(graphics, 44, 25, 16, 52, core.chamberOutput(core.page()));
            drawInfoPanel(graphics, -16, 21, 16, 16, 2);
            drawInfoPanel(graphics, -16, 37, 16, 16, 2);
            drawInfoPanel(graphics, -16, 53, 16, 16, 3);
        }
        super.extractLabels(graphics, mouseX, mouseY);
        graphics.text(
                font,
                Component.translatable("block.leafia.apr_core.gui.output"),
                138,
                24,
                0xFF404040,
                false);
        graphics.text(
                font,
                Component.translatable("block.leafia.apr_core.gui.control"),
                138,
                51,
                0xFF404040,
                false);
        graphics.text(
                font,
                Component.translatable("block.leafia.apr_core.gui.rps"),
                176,
                51,
                0xFF404040,
                false);
        var power =
                Component.translatable(
                        "gui.leafia.dfc.output_he",
                        NumberFormatter.formatCompact(core.powerOutput() * 20));
        graphics.text(font, power, 202 - font.width(power), 37, 0xFFD84EDB, false);
    }

    private Component temperature(double value) {
        return Component.translatable(
                "desc.leafia.msr.temperature", String.format(Locale.ROOT, "%.1f", value));
    }

    private List<Component> tankInfo(FluidTankNTM tank) {
        var type = tank.getTankType() == null ? Fluids.EMPTY : tank.getTankType();
        var result = new ArrayList<Component>();
        result.add(NTMFluidProperties.getDisplayName(type));
        result.add(
                SludgeUnits.enabled()
                        ? Component.translatable(
                                "gui.leafia.units.house",
                                SludgeUnits.millibucketsToHouses(tank.getFill()),
                                SludgeUnits.millibucketsToHouses(tank.getMaxFill()))
                        : Component.translatable(
                                "leafia.gui.fluid_amount", tank.getFill(), tank.getMaxFill()));
        if (tank.getPressure() != 0)
            result.add(
                    Component.translatable("desc.gui.infoContainer.pressure", tank.getPressure())
                            .withStyle(ChatFormatting.RED));
        FluidTraitTooltip.describe(type, result::add);
        return result;
    }

    private void tooltip(GuiGraphicsExtractor graphics, List<Component> lines, int x, int y) {
        graphics.setComponentTooltipForNextFrame(font, lines, x, y);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        var core = menu.blockEntity();
        var fuzzy = (FuzzyTankWidgets) ((java.lang.Object) (this));
        fuzzy.fuzzy$tank(102, 25, 16, 52, core.coolant.getFluid());
        fuzzy.fuzzy$tank(120, 25, 16, 52, core.coldCoolant.getFluid());
        if (core.chamberCount() > 0) {
            fuzzy.fuzzy$tank(26, 25, 16, 52, core.chamberInput(core.page()).getFluid());
            fuzzy.fuzzy$tank(44, 25, 16, 52, core.chamberOutput(core.page()).getFluid());
        }
        if (checkClick(mouseX, mouseY, 138, 59, 37, 19))
            tooltip(
                    graphics,
                    List.of(
                            Component.translatable(
                                    "block.leafia.apr_core.gui.control_value",
                                    (int) Math.ceil(core.targetControl()))),
                    mouseX,
                    mouseY);
        if (checkClick(mouseX, mouseY, 65, 95, 36, 18))
            tooltip(
                    graphics,
                    List.of(
                            Component.translatable(
                                    "block.leafia.apr_core.gui.page",
                                    (core.page() + 1) + "/" + core.chamberCount())),
                    mouseX,
                    mouseY);
        if (checkClick(mouseX, mouseY, 153, 96, 52, 16))
            GUIElements.drawHoveringText(
                    graphics,
                    font,
                    List.of(
                            Component.translatable("block.leafia.apr_core.gui.ap"),
                            Component.translatable(
                                    "leafia.gui.fluid_amount",
                                    (int) Math.ceil(core.particles()),
                                    core.particleCapacity())),
                    mouseX,
                    mouseY,
                    width,
                    height,
                    6,
                    GUIElements.STANDARD_LINE_DIST,
                    GUIElements.STANDARD_COLOR_BACKGROUND,
                    GUIElements.STANDARD_COLOR_BACKGROUND,
                    0xFFEE35FF,
                    0xFF59F7FF);
        if (checkClick(mouseX, mouseY, 102, 25, 16, 52))
            tooltip(graphics, tankInfo(core.coolant), mouseX, mouseY);
        if (checkClick(mouseX, mouseY, 120, 25, 16, 52))
            tooltip(graphics, tankInfo(core.coldCoolant), mouseX, mouseY);
        if (core.chamberCount() == 0) return;
        if (checkClick(mouseX, mouseY, 26, 25, 16, 52))
            tooltip(graphics, tankInfo(core.chamberInput(core.page())), mouseX, mouseY);
        if (checkClick(mouseX, mouseY, 44, 25, 16, 52))
            tooltip(graphics, tankInfo(core.chamberOutput(core.page())), mouseX, mouseY);
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                -16,
                21,
                16,
                16,
                0,
                21,
                TooltipStyle.lines(
                        Component.translatable("block.leafia.apr_core.gui.tips.hullTemp")));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                -16,
                37,
                16,
                16,
                0,
                37,
                TooltipStyle.lines(
                        Component.translatable("block.leafia.apr_core.gui.tips.blanketTemp")));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                -16,
                53,
                16,
                16,
                0,
                53,
                TooltipStyle.lines(Component.translatable("block.leafia.apr_core.gui.tips.rps")));
        if (checkClick(mouseX, mouseY, 199, 124, 8, 8)) {
            boolean hot = false;
            for (int chamber = 0; chamber < core.chamberCount(); chamber++)
                hot |= core.blanketTemperature(chamber) > 100;
            var reason =
                    hot
                            ? Component.translatable("block.leafia.apr_core.gui.void.hot")
                                    .withStyle(ChatFormatting.RED)
                            : !core.getItem(0).isEmpty()
                                    ? Component.translatable("block.leafia.apr_core.gui.void.slot")
                                            .withStyle(ChatFormatting.RED)
                                    : Component.translatable(
                                                    "block.leafia.apr_core.gui.void.capsule",
                                                    (int) (core.particles() / 1000))
                                            .withStyle(ChatFormatting.GOLD);
            tooltip(
                    graphics,
                    List.of(Component.translatable("block.leafia.apr_core.gui.void"), reason),
                    mouseX,
                    mouseY);
        }
        if (checkClick(mouseX, mouseY, 9, 84, 50, 25)) {
            int hottest = 0;
            for (int chamber = 1; chamber < core.chamberCount(); chamber++)
                if (core.blanketTemperature(chamber) > core.blanketTemperature(hottest))
                    hottest = chamber;
            tooltip(
                    graphics,
                    List.of(
                            Component.translatable(
                                    "block.leafia.apr_core.gui.heat.blanket",
                                    temperature(core.graph(core.page(), 15))),
                            Component.translatable(
                                            "block.leafia.apr_core.gui.heat.blanket.hottest",
                                            "#" + (hottest + 1))
                                    .withStyle(ChatFormatting.GOLD)),
                    mouseX,
                    mouseY);
        }
        if (checkClick(mouseX, mouseY, 77, 25, 4, 52))
            tooltip(
                    graphics,
                    List.of(
                            Component.translatable(
                                    "block.leafia.apr_core.gui.heat.hull",
                                    temperature(core.hullTemperature()))),
                    mouseX,
                    mouseY);
        if (checkClick(mouseX, mouseY, 77, 80, 126, 2))
            tooltip(
                    graphics,
                    List.of(
                            Component.translatable(
                                    "block.leafia.apr_core.gui.damage",
                                    Component.translatable(
                                            "unit.percent",
                                            (int) Math.ceil(core.damage() * 100D / 600)))),
                    mouseX,
                    mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean consumed = super.mouseClicked(event, doubleClick);
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return consumed;
        var core = menu.blockEntity();
        int x = (int) event.x(), y = (int) event.y();
        if (checkClick(x, y, 138, 59, 37, 19)) {
            draggingControl = true;
            lastSent = Double.NaN;
            control(event.x());
            playClick();
            return true;
        }
        if (checkClick(x, y, 65, 95, 18, 18)) {
            if (core.page() > 0) {
                minecraft.gameMode.handleInventoryButtonClick(
                        menu.containerId, APRMainMenu.PREVIOUS);
                playClick();
            } else denied();
            return true;
        }
        if (checkClick(x, y, 83, 95, 18, 18)) {
            if (core.page() < core.chamberCount() - 1) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, APRMainMenu.NEXT);
                playClick();
            } else denied();
            return true;
        }
        if (checkClick(x, y, 199, 124, 8, 8)) {
            boolean hot = false;
            for (int chamber = 0; chamber < core.chamberCount(); chamber++)
                hot |= core.blanketTemperature(chamber) > 100;
            if (hot || !core.getItem(0).isEmpty()) denied();
            else playClick();
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, APRMainMenu.EXPORT);
            return true;
        }
        return consumed;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (draggingControl && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            control(event.x());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && draggingControl) {
            draggingControl = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        draggingControl = false;
        super.removed();
    }
}
