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
import com.hbm.util.TooltipStyle;
import com.leafia.blockentity.machine.CursedZirnox;
import com.leafia.client.SludgeUnits;
import com.leafia.inventory.container.CursedZirnoxMenu;
import com.leafia.packet.CursedZirnoxControlPayload;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class CursedZirnoxScreen extends InfoContainerScreen<CursedZirnoxMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/reactors/leafia_zirnox.png");
    private static final Identifier DETAILS =
            Identifier.parse("leafia:textures/gui/reactors/leafia_zirnox_02.png");
    private boolean dragging, valve;

    public CursedZirnoxScreen(CursedZirnoxMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 215, 243);
        titleLabelY = 4;
        inventoryLabelX = 26;
        inventoryLabelY = 149;
    }

    private CursedZirnox reactor() {
        return ((com.leafia.blockentity.machine.CursedZirnox) (menu.blockEntity()));
    }

    @Override
    protected int titleCenterX() {
        return 107;
    }

    @Override
    protected int titleColor() {
        return 15066597;
    }

    @Override
    public void extractBackground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        super.extractBackground(graphics, mouseX, mouseY, partial);
        var reactor = reactor();
        var owner = menu.blockEntity();
        blit(graphics, TEXTURE, 0, 0, 0, 0, imageWidth, 143, -1);
        blit(graphics, TEXTURE, 19, 143, 19, 143, 176, imageHeight - 143, -1);
        int pixels =
                (int)
                        Math.floor(
                                Math.min(
                                                (reactor.cursed$hullTemperature() - 20)
                                                        / (CursedZirnox.MELTING_POINT - 20),
                                                1)
                                        * 88);
        if (pixels > 0) blit(graphics, TEXTURE, 25, 115 - pixels, 246, 172 - pixels, 4, pixels, -1);
        int tint = hover(mouseX, mouseY, 181, 28, 8, 90) ? 0xffd9d9d9 : -1;
        pixels = (int) Math.floor((1 - reactor.cursed$rods() / 100F) * 88);
        if (pixels > 0) blit(graphics, TEXTURE, 181, 28, 238, 172 - pixels, 8, pixels, tint);
        pixels = (int) Math.floor((1 - reactor.cursed$rodsTarget() / 100F) * 88);
        if (pixels > 0)
            blit(
                    graphics,
                    TEXTURE,
                    181,
                    28,
                    238,
                    172 - pixels,
                    8,
                    pixels,
                    tint & 0xffffff | 0x40000000);
        if (reactor.cursed$rods() > 0) blit(graphics, TEXTURE, 175, 10, 233, 239, 23, 17, -1);
        int coolant =
                (int)
                        Math.floor(
                                owner.carbonDioxide.getFill()
                                                / (float) owner.carbonDioxide.getMaxFill()
                                                * 6F
                                        + .5F);
        blit(graphics, TEXTURE, 5, 65, 238, coolant * 12, 18, 12, -1);
        if (reactor.cursed$pressure() < CursedZirnox.MAX_PRESSURE)
            blit(
                    graphics,
                    TEXTURE,
                    5,
                    26,
                    220,
                    18
                            * (int)
                                    Math.floor(
                                            reactor.cursed$pressure()
                                                            / CursedZirnox.MAX_PRESSURE
                                                            * 12
                                                    + .5),
                    18,
                    18,
                    -1);
        else
            blit(
                    graphics,
                    TEXTURE,
                    5,
                    26,
                    202 + 18 * reactor.cursed$dialX(),
                    198 + 18 * reactor.cursed$dialY(),
                    18,
                    18,
                    -1);
        blit(
                graphics,
                DETAILS,
                11,
                123,
                0,
                38 + 26 * reactor.cursed$valveLevel(),
                26,
                26,
                hover(mouseX, mouseY, 11, 123, 26, 26) ? -1 : 0xffcccccc);
        blit(
                graphics,
                DETAILS,
                162,
                127,
                reactor.cursed$compression() % 2 * 14,
                reactor.cursed$compression() / 2 * 19,
                14,
                19,
                -1);
        int level = (int) Math.min(Math.floor(reactor.cursed$rods() / 20F), 4) - 1;
        if (level >= 0)
            blit(graphics, DETAILS, 55, 24, 28 + level % 2 * 104, level / 2 * 104, 104, 104, -1);
        drawInfoPanel(graphics, leftPos - 16, topPos + 36, 16, 16, 2);
        drawInfoPanel(graphics, leftPos - 16, topPos + 52, 16, 16, 3);
        if (owner.water.getFill() <= 0)
            drawInfoPanel(graphics, leftPos - 16, topPos + 68, 16, 16, 6);
        if (owner.carbonDioxide.getFill() < 4000)
            drawInfoPanel(graphics, leftPos - 16, topPos + 84, 16, 16, 7);
        drawFluidBar(graphics, leftPos + 193, topPos + 27, 16, 52, owner.water);
        drawFluidBar(graphics, leftPos + 179, topPos + 129, 10, 16, owner.steam);
    }

    private void blit(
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
                RenderPipelines.GUI_TEXTURED,
                texture,
                leftPos + x,
                topPos + y,
                u,
                v,
                width,
                height,
                256,
                256,
                color);
    }

    private boolean hover(int x, int y, int left, int top, int width, int height) {
        return x >= leftPos + left
                && x <= leftPos + left + width
                && y >= topPos + top
                && y <= topPos + top + height;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        var owner = menu.blockEntity();
        var reactor = reactor();
        drawFluidGaugeInfo(graphics, mouseX, mouseY, 193, 27, 16, 52, owner.water);
        drawFluidGaugeInfo(graphics, mouseX, mouseY, 179, 128, 10, 16, owner.steam);
        drawFluidGaugeInfo(graphics, mouseX, mouseY, 5, 65, 18, 12, owner.carbonDioxide);
        status(
                graphics,
                mouseX,
                mouseY,
                24,
                25,
                4,
                88,
                SludgeUnits.enabled()
                        ? "desc.leafia._repeated.reactors.temp.hull.bs"
                        : "desc.leafia._repeated.reactors.temp.hull",
                SludgeUnits.enabled()
                        ? SludgeUnits.celsiusToGrille(reactor.cursed$hullTemperature())
                        : reactor.cursed$hullTemperature(),
                1);
        status(
                graphics,
                mouseX,
                mouseY,
                181,
                28,
                12,
                90,
                "desc.leafia._repeated.reactors.controlrods",
                reactor.cursed$rods(),
                0);
        status(
                graphics,
                mouseX,
                mouseY,
                5,
                26,
                18,
                18,
                SludgeUnits.enabled()
                        ? "desc.leafia.zirnox.pressure.bs"
                        : "desc.leafia.zirnox.pressure",
                reactor.cursed$pressure() * (SludgeUnits.enabled() ? 1770.49585941 : 1),
                1);
        status(
                graphics,
                mouseX,
                mouseY,
                162,
                128,
                16,
                20,
                "desc.leafia._repeated.reactors.compression",
                Math.pow(10, reactor.cursed$compression()),
                0);
        drawCustomInfoStat(
                graphics, mouseX, mouseY, 11, 123, 26, 26, lineArray("desc.leafia.zirnox.vent"));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                -16,
                36,
                16,
                16,
                -8,
                52,
                lineArray("desc.leafia.zirnox.tips.coolant"));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                -16,
                52,
                16,
                16,
                -8,
                68,
                lineArray("desc.leafia.zirnox.tips.pressure"));
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                176,
                5,
                18,
                19,
                lineArray(
                        reactor.cursed$rods() != 0
                                ? "desc.leafia._repeated.reactors.on"
                                : "desc.leafia._repeated.reactors.off"));
        if (owner.water.getFill() <= 0)
            drawCustomInfoStat(
                    graphics,
                    mouseX,
                    mouseY,
                    -16,
                    68,
                    16,
                    16,
                    -8,
                    84,
                    TooltipStyle.lines(
                            Component.translatable(
                                    "desc.leafia._repeated.reactors.require.properly",
                                    Component.translatable("block.minecraft.water"))));
        if (owner.carbonDioxide.getFill() < 4000)
            drawCustomInfoStat(
                    graphics,
                    mouseX,
                    mouseY,
                    -16,
                    84,
                    16,
                    16,
                    -8,
                    100,
                    TooltipStyle.lines(
                            Component.translatable(
                                    "desc.leafia._repeated.reactors.require.properly",
                                    Component.translatable("desc.leafia._short.fluid.co2"))));
    }

    private void status(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int width,
            int height,
            String key,
            double value,
            int decimals) {
        double scale = Math.pow(10, decimals);
        String text =
                String.format(
                        Locale.ROOT,
                        "%01." + decimals + "f",
                        Math.floor(value * scale + .5) / scale);
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                x,
                y - 1,
                width,
                height,
                TooltipStyle.lines(Component.translatable(key, text)));
    }

    private void rods(double mouseY) {
        send(
                CursedZirnoxControlPayload.RODS,
                100 - Math.clamp(((int) mouseY - (topPos + 26)) * 100 / 88, 0, 100));
    }

    private void valve(boolean open) {
        send(CursedZirnoxControlPayload.VALVE, open ? 1 : 0);
        valve = open;
    }

    private void send(int action, int value) {
        PacketWire.sendToServer(new CursedZirnoxControlPayload(menu.containerId, action, value));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!dragging && !valve) {
            int x = (int) event.x(), y = (int) event.y();
            if (x >= leftPos + 180 && x < leftPos + 190 && y > topPos + 28 && y <= topPos + 116) {
                dragging = true;
                playClick();
                rods(y);
                return true;
            }
            if (x >= leftPos + 162 && x < leftPos + 176 && y > topPos + 127 && y <= topPos + 145) {
                send(
                        CursedZirnoxControlPayload.COMPRESSION,
                        (reactor().cursed$compression() + 1) % 4);
                playClick();
                return true;
            }
            if (hover(x, y, 11, 123, 26, 26)) {
                valve(true);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging) {
            rods(event.y());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        if (valve) valve(false);
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        dragging = false;
        if (valve && minecraft.player.containerMenu == menu) valve(false);
        super.removed();
    }
}
