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

import com.leafia.blockentity.machine.dfc.DfcCore;
import com.leafia.blockentity.machine.dfc.DfcTarget;
import com.leafia.client.SludgeUnits;
import com.leafia.inventory.container.DfcPulserMenu;
import com.leafia.sound.CursedSounds;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DfcPulserScreen extends DfcScreen<DfcPulserMenu> {
    private String code = "", authentication = "";
    private boolean blocked, unlocked;
    private int requestSerial;
    private float partial;

    public DfcPulserScreen(DfcPulserMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166, "leafia:textures/gui/dfc/gui_pulser.png");
    }

    private DfcCore core() {
        var linked = ((DfcTarget) menu.blockEntity()).dfc$lastCore();
        return linked == null ? null : (DfcCore) ((java.lang.Object) (linked));
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (blocked && menu.authenticationSerial != requestSerial) {
            blocked = false;
            if (menu.authentication == 1) {
                authentication = code;
                unlocked = true;
                playClick();
            } else {
                code = "";
                denied();
            }
        }
    }

    private void denied() {
        minecraft
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mx, int my, float partial) {
        this.partial = partial;
        super.extractBackground(graphics, mx, my, partial);
        if (!unlocked)
            for (int i = 0; i < 12; i++) {
                int x = 10 + 10 * (i % 3), y = 18 + 10 * (i / 3);
                if (checkClick(mx, my, x, y, 9, 9))
                    graphics.blit(
                            RenderPipelines.GUI_TEXTURED,
                            texture,
                            leftPos + x,
                            topPos + y,
                            x,
                            y,
                            9,
                            9,
                            256,
                            256,
                            0xFFE5E5E5);
            }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mx, int my) {
        var machine = menu.blockEntity();
        DfcCore core = core();
        if (machine.isOn) blit(graphics, 7, 61, 192, 0, 18, 18);
        if (core != null) {
            if (core.dfc$detonation()) blit(graphics, 33, 63, 210, 0, 14, 14);
            int count = core.dfc$pulserCount();
            boolean dim = false;
            for (int i = 3; i >= 0; i--) {
                int threshold = new int[] {1, 2, 5, 8}[i];
                if (count >= threshold) {
                    graphics.blit(
                            RenderPipelines.GUI_TEXTURED,
                            texture,
                            86 + 17 * i,
                            59,
                            192 + 16 * i,
                            18,
                            16,
                            16,
                            256,
                            256,
                            dim ? 0xFF7F7F7F : 0xFFFFFFFF);
                    dim = true;
                }
            }
            int charge = scaled(core.dfc$detonationTicks(), 600, 35);
            blit(graphics, 83, 52 - charge, 176, 87 - charge, 4, charge);
        }
        int power = scaled(machine.power, machine.getMaxPower(), 52);
        blit(graphics, 57, 73 - power, 176, 52 - power, 16, power);
        Component status =
                core == null
                        ? Component.translatable("tile.dfc_pulser.gui.status.connect")
                        : unlocked
                                ? Component.empty()
                                : Component.translatable(
                                        machine.codeSet
                                                ? "tile.dfc_pulser.gui.status.code"
                                                : "tile.dfc_pulser.gui.status.new",
                                        code);
        graphics.text(font, status, 98 - font.width(status) / 2, 41, 0xFFFFFFFF, true);
        if (unlocked) {
            drawElectricityInfo(
                    graphics, mx, my, 57, 20, 16, 52, machine.power, machine.getMaxPower());
            info(
                    graphics,
                    mx,
                    my,
                    7,
                    61,
                    18,
                    18,
                    machine.isOn
                            ? "tile.dfc_pulser.gui.switch1.on"
                            : "tile.dfc_pulser.gui.switch1.off");
            info(graphics, mx, my, 33, 63, 14, 14, "tile.dfc_pulser.gui.switch2");
            double seconds =
                    core == null
                            ? 30
                            : 30
                                    - (core.dfc$detonationTicks()
                                                    + (core.dfc$detonation() ? partial : 0))
                                            / 20D;
            Component time =
                    Component.translatable(
                            SludgeUnits.enabled()
                                    ? "gui.leafia.dfc.time_sludge"
                                    : "gui.leafia.dfc.time_seconds",
                            String.format(
                                    Locale.ROOT,
                                    "%02.2f",
                                    SludgeUnits.enabled()
                                            ? SludgeUnits.secondsToStevejobs(seconds)
                                            : seconds));
            drawCustomInfoStat(graphics, mx, my, 83, 17, 4, 35, List.of(time));
            if (core != null && core.dfc$pulserCount() > 0) {
                int count = core.dfc$pulserCount();
                Component radius;
                if (count == 1)
                    radius = Component.translatable("tile.dfc_pulser.gui.radius.minimal");
                else {
                    int metres =
                            130 * (count - 1)
                                    + (count >= 5 ? 30 * (count - 8) : 0)
                                    + (count >= 8 ? 100 * (count - 8) : 0);
                    radius =
                            Component.translatable(
                                    SludgeUnits.enabled()
                                            ? "gui.leafia.dfc.radius_banana"
                                            : "gui.leafia.dfc.radius_metres",
                                    SludgeUnits.enabled()
                                            ? SludgeUnits.metresToBananas(metres)
                                            : metres);
                }
                info(graphics, mx, my, 86, 59, 67, 16, "tile.dfc_pulser.gui.radius", radius);
            }
        }
        super.extractLabels(graphics, mx, my);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT)
            return super.mouseClicked(event, twice);
        int x = (int) event.x(), y = (int) event.y();
        int action =
                checkClick(x, y, 7, 61, 18, 18) ? 1 : checkClick(x, y, 33, 63, 14, 14) ? 2 : -1;
        if (action != -1) {
            if (unlocked) {
                send(0, 0, 0, authentication);
                send(action, menu.blockEntity().isOn ? 0 : 1);
                playClick();
            } else denied();
            return true;
        }
        for (int i = 0; i < 12; i++)
            if (checkClick(x, y, 10 + 10 * (i % 3), 18 + 10 * (i / 3), 9, 9)) {
                if (blocked || unlocked) {
                    denied();
                    return true;
                }
                if (i == 10) {
                    if (code.isEmpty()) denied();
                    else {
                        blocked = true;
                        requestSerial = menu.authenticationSerial;
                        send(30, 0, 0, code);
                    }
                } else {
                    if (i == 11) code = "";
                    else if (code.length() < 128) code += i == 9 ? 0 : i + 1;
                    else {
                        denied();
                        return true;
                    }
                    minecraft
                            .getSoundManager()
                            .play(SimpleSoundInstance.forUI(CursedSounds.KEYPAD.get(), 1));
                }
                return true;
            }
        return super.mouseClicked(event, twice);
    }
}
