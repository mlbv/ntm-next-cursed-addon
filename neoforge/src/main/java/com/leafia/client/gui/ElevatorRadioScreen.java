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
import com.leafia.blockentity.machine.elevator.ElevatorRadioData;
import com.leafia.inventory.container.ElevatorRadioMenu;
import com.leafia.packet.ElevatorRadioActionPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class ElevatorRadioScreen extends InfoContainerScreen<ElevatorRadioMenu> {
    private static final Identifier
            MAIN = Identifier.parse("leafia:textures/gui/elevators/radio_main.png"),
            CHANGE = Identifier.parse("leafia:textures/gui/elevators/radio_change.png");
    private ElevatorRadioData selection = ElevatorRadioData.SILENT;
    private boolean initialized, submitted;
    private int target = -1;

    public ElevatorRadioScreen(ElevatorRadioMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 256, 184);
    }

    @Override
    protected void containerTick() {
        if (!initialized && menu.ready()) {
            selection = menu.selection();
            initialized = true;
        }
    }

    private static String name(int track) {
        return switch (ElevatorRadioData.Track.values()[track]) {
            case LOCAL_FORECAST -> "Local Forecast";
            case ELEVATOR_JAM -> "Elevator Jam";
        };
    }

    private static String artist(int track) {
        return switch (ElevatorRadioData.Track.values()[track]) {
            case LOCAL_FORECAST -> "Kevin Macleod";
            case ELEVATOR_JAM -> "LSPLASH";
        };
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || !initialized)
            return super.mouseClicked(event, doubleClick);
        int x = (int) event.x(), y = (int) event.y();
        if (target < 0) {
            for (int direction = 0; direction < 3; direction++)
                if (checkClick(x, y, 208, 19 + 54 * direction, 39, 12)) {
                    target = direction;
                    playClick();
                    return true;
                }
        } else
            for (int index = 0; index < ElevatorRadioData.Track.values().length + 1; index++)
                if (checkClick(x, y, 8, 17 + 18 * index, 223, 18)) {
                    selection = selection.with(target, index - 1);
                    target = -1;
                    playClick();
                    return true;
                }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        if (target >= 0) {
            target = -1;
            return;
        }
        if (initialized && !submitted) {
            PacketWire.sendToServer(new ElevatorRadioActionPayload(menu.containerId, selection));
            submitted = true;
        }
        super.onClose();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        var texture = target < 0 ? MAIN : CHANGE;
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                texture,
                0,
                0,
                0,
                0,
                256,
                184,
                256,
                256,
                initialized ? -1 : 0xFFE5E5E5);
        graphics.text(font, title, 128 - font.width(title) / 2, 5, 0xFF404040, false);
        if (!initialized) {
            var text = Component.translatable("gui.leafia.evradio.loading");
            graphics.text(font, text, 128 - font.width(text) / 2, 85, -1, true);
            return;
        }
        if (target < 0) {
            for (int direction = 0; direction < 3; direction++) {
                int track = selection.forDirection(direction), y = 31 + 54 * direction;
                if (track >= 0) {
                    graphics.text(
                            font, Component.literal(name(track)), 10, y + 1, 0xFF404040, false);
                    graphics.text(
                            font,
                            Component.literal("( " + artist(track) + " )"),
                            10,
                            y + 13,
                            0xFF404040,
                            false);
                }
                if (checkClick(mouseX, mouseY, 208, 19 + 54 * direction, 39, 12))
                    graphics.blit(
                            RenderPipelines.GUI_TEXTURED,
                            MAIN,
                            208,
                            19 + 54 * direction,
                            0,
                            184,
                            39,
                            12,
                            256,
                            256);
            }
        } else {
            graphics.blit(RenderPipelines.GUI_TEXTURED, CHANGE, 236, 18, 12, 220, 12, 15, 256, 256);
            for (int index = 0; index < ElevatorRadioData.Track.values().length + 1; index++) {
                int y = 17 + 18 * index;
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        CHANGE,
                        8,
                        y,
                        0,
                        checkClick(mouseX, mouseY, 8, y, 223, 18) ? 202 : 184,
                        223,
                        18,
                        256,
                        256);
                var text =
                        index == 0
                                ? Component.translatable("gui.leafia.evradio.none")
                                : Component.literal(artist(index - 1) + " - " + name(index - 1));
                graphics.text(font, text, 13, y + 5, -1, true);
            }
        }
    }
}
