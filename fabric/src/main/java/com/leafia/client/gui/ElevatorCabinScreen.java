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
import com.leafia.blockentity.machine.elevator.ElevatorButton;
import com.leafia.entity.logic.ElevatorCabinEntity;
import com.leafia.inventory.container.ElevatorCabinMenu;
import com.leafia.packet.ElevatorCabinActionPayload;
import com.leafia.sound.CursedSounds;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

public final class ElevatorCabinScreen extends InfoContainerScreen<ElevatorCabinMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/elevators/cab_002.png");
    private final EditBox[] fields = new EditBox[3];
    private final int[] fieldTicks = new int[3];
    private int selection = -1,
            addTicks,
            removeTicks,
            addSelection = -1,
            addSelectionTicks,
            dragX,
            dragY;
    private boolean addMenu, dragging, pending;
    private long revision = Long.MIN_VALUE;

    public ElevatorCabinScreen(ElevatorCabinMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 173);
    }

    @Override
    protected void init() {
        String[] values = new String[3];
        for (int index = 0; index < 3; index++)
            values[index] = fields[index] == null ? "" : fields[index].getValue();
        super.init();
        for (int index = 0; index < 3; index++) {
            var field =
                    new EditBox(
                            font,
                            leftPos + 120,
                            topPos + 11 + 19 * index,
                            29,
                            9,
                            Component.translatable(fieldKey(index)));
            field.setBordered(false);
            field.setTextColor(0xFF5BBC00);
            field.setTextColorUneditable(0xFF499500);
            field.setMaxLength(32767);
            field.setValue(values[index]);
            fields[index] = addWidget(field);
        }
        editable();
    }

    private static String fieldKey(int index) {
        return switch (index) {
            case 0 -> "gui.leafia.evcab.floor";
            case 1 -> "gui.leafia.evcab.floordisplay";
            case 2 -> "gui.leafia.evcab.label";
            default -> throw new IllegalArgumentException();
        };
    }

    private List<ElevatorButton> buttons() {
        var cabin = menu.cabin();
        return cabin == null ? List.of() : cabin.buttons();
    }

    private void editable() {
        for (var field : fields)
            if (field != null) {
                field.visible = !addMenu;
                field.setEditable(!pending && !addMenu);
                if (addMenu) field.setFocused(false);
            }
    }

    @Override
    protected void containerTick() {
        var cabin = menu.cabin();
        if (cabin != null && cabin.configurationRevision() != revision) {
            revision = cabin.configurationRevision();
            pending = false;
            dragging = false;
            select(-1);
            editable();
        }
        if (addTicks > 0) addTicks--;
        if (removeTicks > 0) removeTicks--;
        for (int index = 0; index < 3; index++) if (fieldTicks[index] > 0) fieldTicks[index]--;
        if (addSelection >= 0 && ++addSelectionTicks >= 10) {
            addMenu = false;
            addSelection = -1;
            addSelectionTicks = 0;
            editable();
        }
    }

    private void select(int index) {
        selection = index;
        var list = buttons();
        if (index >= 0
                && index < list.size()
                && list.get(index).kind() == ElevatorButton.Kind.FLOOR) {
            var button = list.get(index);
            fields[0].setValue(Integer.toString(button.floor()));
            fields[1].setValue(menu.cabin().display(button.floor()));
            fields[2].setValue(button.label());
        } else for (var field : fields) if (field != null) field.setValue("");
    }

    private boolean send(ElevatorCabinActionPayload.Action action) {
        ElevatorCabinEntity cabin = menu.cabin();
        if (cabin == null || pending || revision != cabin.configurationRevision()) return false;
        PacketWire.sendToServer(
                new ElevatorCabinActionPayload(
                        menu.containerId, cabin.getUUID(), revision, action));
        pending = true;
        editable();
        return true;
    }

    private void denied() {
        minecraft
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
    }

    private static int buttonX(int x) {
        return 89 + x * 3;
    }

    private static int buttonY(int y) {
        return 77 - y * 3;
    }

    private boolean buttonHit(int mouseX, int mouseY, ElevatorButton button) {
        return checkClick(mouseX, mouseY, buttonX(button.x()), buttonY(button.y()), 6, 3);
    }

    private void drag(double x, double y) {
        dragX = Math.clamp((int) (x - leftPos - 92) / 3, Byte.MIN_VALUE, Byte.MAX_VALUE);
        dragY =
                Math.clamp(
                        Math.round((78.5f - (float) (y - topPos)) / 3),
                        Byte.MIN_VALUE,
                        Byte.MAX_VALUE);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT)
            return addMenu || super.mouseClicked(event, doubleClick);
        int x = (int) event.x(), y = (int) event.y();
        if (addMenu) {
            if (addSelection < 0 && !pending)
                for (int index = 0; index < ElevatorButton.Kind.values().length; index++)
                    if (checkClick(x, y, 48, 49 + 15 * index, 80, 13)) {
                        if (send(
                                new ElevatorCabinActionPayload.Add(
                                        ElevatorButton.Kind.values()[index]))) {
                            addSelection = index;
                            playClick();
                        }
                        return true;
                    }
            if (addSelection < 0) {
                addMenu = false;
                editable();
            }
            return true;
        }
        if (pending) return super.mouseClicked(event, doubleClick);
        if (checkClick(x, y, 114, 62, 27, 13) && addTicks == 0) {
            addTicks = 20;
            addMenu = true;
            editable();
            setFocused(null);
            playClick();
            return true;
        }
        if (checkClick(x, y, 143, 62, 27, 13)) {
            if (selection >= 0 && send(new ElevatorCabinActionPayload.Remove(selection))) {
                removeTicks = 20;
                playClick();
            } else denied();
            return true;
        }
        var list = buttons();
        for (int index = 0; index < list.size(); index++)
            if (buttonHit(x, y, list.get(index))) {
                if (selection == index) {
                    dragging = true;
                    dragX = list.get(index).x();
                    dragY = list.get(index).y();
                } else {
                    select(index);
                    minecraft
                            .getSoundManager()
                            .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.5F));
                }
                return true;
            }
        for (int index = 0; index < 3; index++)
            if (checkClick(x, y, 152, 5 + 19 * index, 18, 18)) {
                if (selection < 0
                        || selection >= list.size()
                        || list.get(selection).kind() != ElevatorButton.Kind.FLOOR) {
                    denied();
                    return true;
                }
                ElevatorCabinActionPayload.Action action;
                try {
                    action =
                            switch (index) {
                                case 0 ->
                                        new ElevatorCabinActionPayload.Floor(
                                                selection, Integer.parseInt(fields[0].getValue()));
                                case 1 ->
                                        new ElevatorCabinActionPayload.Display(
                                                selection, fields[1].getValue());
                                case 2 ->
                                        new ElevatorCabinActionPayload.Label(
                                                selection, fields[2].getValue());
                                default -> throw new AssertionError();
                            };
                } catch (NumberFormatException invalid) {
                    denied();
                    return true;
                }
                if (send(action)) {
                    fieldTicks[index] = 20;
                    playClick();
                }
                return true;
            }
        for (var field : fields)
            if (field.isMouseOver(event.x(), event.y()))
                return super.mouseClicked(event, doubleClick);
        select(-1);
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            drag(event.x(), event.y());
            return true;
        }
        return addMenu || super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            drag(event.x(), event.y());
            dragging = false;
            send(new ElevatorCabinActionPayload.Move(selection, dragX, dragY));
            return true;
        }
        return addMenu || super.mouseReleased(event);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 176, 173, 256, 256);
        for (int index = 0; index < 3; index++) {
            if (fields[index].isFocused())
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        TEXTURE,
                        116,
                        7 + 19 * index,
                        188,
                        39,
                        32,
                        14,
                        256,
                        256);
            if (fieldTicks[index] > 0)
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        TEXTURE,
                        152,
                        5 + 19 * index,
                        230,
                        26,
                        18,
                        18,
                        256,
                        256);
        }
        if (addTicks > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED, TEXTURE, 114, 62, 176, 26, 27, 13, 256, 256);
        if (removeTicks > 0)
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED, TEXTURE, 143, 62, 203, 26, 27, 13, 256, 256);
        var list = buttons();
        for (int index = 0; index < list.size(); index++) {
            var button = list.get(index);
            int x = dragging && index == selection ? dragX : button.x(),
                    y = dragging && index == selection ? dragY : button.y();
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    buttonX(x),
                    buttonY(y),
                    176 + (index == selection ? 6 : 0),
                    39,
                    6,
                    3,
                    256,
                    256);
        }
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        super.extractRenderState(graphics, mouseX, mouseY, partial);
        if (!addMenu) {
            for (var field : fields) field.extractRenderState(graphics, mouseX, mouseY, partial);
            return;
        }
        graphics.nextStratum();
        graphics.pose().pushMatrix();
        graphics.pose().translate(leftPos, topPos);
        graphics.fill(0, 0, 176, 173, 0x90000000);
        for (int index = 0; index < ElevatorButton.Kind.values().length; index++) {
            int y = 49 + 15 * index;
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    48,
                    y,
                    176,
                    index == addSelection ? 13 : 0,
                    80,
                    13,
                    256,
                    256);
            var text =
                    Component.translatable(
                            "gui.leafia.evcab.kind."
                                    + ElevatorButton.Kind.values()[index]
                                            .name()
                                            .toLowerCase(Locale.ROOT));
            graphics.text(font, text, 88 - font.width(text) / 2, y + 3, 0xFF404040, false);
        }
        graphics.pose().popMatrix();
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (addMenu || dragging) return;
        super.extractTooltip(graphics, mouseX, mouseY);
        for (int index = 0; index < 3; index++)
            if (checkClick(mouseX, mouseY, 152, 5 + 19 * index, 18, 18))
                graphics.setTooltipForNextFrame(
                        font, Component.translatable(fieldKey(index)), mouseX, mouseY);
        if (checkClick(mouseX, mouseY, 114, 62, 27, 13))
            graphics.setTooltipForNextFrame(
                    font, Component.translatable("gui.leafia.evcab.add"), mouseX, mouseY);
        if (checkClick(mouseX, mouseY, 143, 62, 27, 13))
            graphics.setTooltipForNextFrame(
                    font, Component.translatable("gui.leafia.evcab.rm"), mouseX, mouseY);
        for (var button : buttons())
            if (buttonHit(mouseX, mouseY, button))
                graphics.setTooltipForNextFrame(
                        font,
                        button.kind() == ElevatorButton.Kind.FLOOR
                                ? Component.literal(button.label())
                                : Component.translatable(
                                        "gui.leafia.evcab.kind."
                                                + button.kind().name().toLowerCase(Locale.ROOT)),
                        mouseX,
                        mouseY);
    }

    @Override
    public void removed() {
        dragging = false;
        super.removed();
    }
}
