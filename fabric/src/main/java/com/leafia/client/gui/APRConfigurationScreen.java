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
import com.leafia.inventory.container.APRConfigurationMenu;
import com.leafia.packet.APRConfigurationPayload;
import com.leafia.sound.CursedSounds;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class APRConfigurationScreen extends InfoContainerScreen<APRConfigurationMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/_integrated/machines/reactors/apr/gui_assembly.png");

    public enum Error {
        TOO_SMALL,
        TOO_LARGE,
        MALFORMED,
        INTERSECTION
    }

    private final List<String> values = new ArrayList<>();
    private final List<EditBox> fields = new ArrayList<>();
    private Error[] errors = new Error[0];
    private Button highlight;
    private boolean initialized, pending, draggingScroll, submitted;
    private int scroll;

    public APRConfigurationScreen(APRConfigurationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 195, 135);
    }

    @Override
    protected void init() {
        super.init();
        highlight =
                addWidget(
                        Button.builder(
                                        Component.translatable(
                                                minecraft.player.isCreative()
                                                        ? "desc.leafia.apr_mb.autobuild"
                                                        : "desc.leafia.apr_mb.highlight"),
                                        button -> submit(true))
                                .bounds(leftPos + 47, topPos + 110, 100, 20)
                                .build());
        if (initialized) rebuild();
        else initialize();
    }

    private void initialize() {
        if (initialized || !menu.ready()) return;
        for (int index = 0; index < menu.count(); index++)
            values.add(Integer.toString(menu.radius(index)));
        initialized = true;
        rebuild();
    }

    private void rebuild() {
        for (var field : fields) removeWidget(field);
        fields.clear();
        errors = new Error[values.size()];
        scroll = Math.clamp(scroll, 0, Math.max(0, values.size() + 1 - 4));
        for (int index = 0; index < values.size(); index++) {
            int selected = index;
            var field =
                    new EditBox(
                            font,
                            leftPos + 115,
                            topPos + 17,
                            30,
                            10,
                            Component.translatable("desc.leafia.apr_mb.radius"));
            field.setMaxLength(2);
            field.setBordered(false);
            field.setValue(values.get(index));
            field.setResponder(
                    value -> {
                        values.set(selected, value);
                        validate();
                    });
            fields.add(addWidget(field));
        }
        position();
        validate();
    }

    private void position() {
        for (int index = 0; index < fields.size(); index++) {
            var field = fields.get(index);
            field.setX(leftPos + 115);
            field.setY(topPos + 17 + (index - scroll) * 25);
            field.visible = index >= scroll && index < scroll + 4;
            field.setEditable(!pending);
            if (!field.visible && field.isFocused()) {
                field.setFocused(false);
                setFocused(null);
            }
        }
    }

    private void validate() {
        errors = new Error[values.size()];
        int[] parsed = new int[values.size()];
        for (int index = 0; index < values.size(); index++)
            try {
                int value = Integer.parseInt(values.get(index));
                parsed[index] = value;
                if (value < 6) errors[index] = Error.TOO_SMALL;
                else if (value > 32) errors[index] = Error.TOO_LARGE;
            } catch (NumberFormatException invalid) {
                errors[index] = Error.MALFORMED;
            }
        for (int first = 0; first < values.size(); first++)
            for (int second = first + 1; second < values.size(); second++)
                if (errors[first] != Error.MALFORMED
                        && errors[second] != Error.MALFORMED
                        && parsed[first] >= 6
                        && parsed[first] <= 32
                        && parsed[second] >= 6
                        && parsed[second] <= 32
                        && Math.abs(parsed[first] - parsed[second]) <= 3) {
                    errors[first] = Error.INTERSECTION;
                    errors[second] = Error.INTERSECTION;
                }
        highlight.active = initialized && !pending && valid();
        for (int index = 0; index < fields.size(); index++) {
            fields.get(index).setTextColor(errors[index] == null ? 0xFF5BBC00 : 0xFFFF0000);
            fields.get(index)
                    .setTextColorUneditable(errors[index] == null ? 0xFF499500 : 0xFF950000);
        }
    }

    public boolean valid() {
        for (var error : errors) if (error != null) return false;
        return values.size() <= 7;
    }

    private void submit(boolean show) {
        if (!initialized || !valid() || pending) return;
        int[] radii = new int[values.size()];
        for (int index = 0; index < radii.length; index++)
            radii[index] = Integer.parseInt(values.get(index));
        PacketWire.sendToServer(new APRConfigurationPayload(menu.containerId, radii, show));
        if (show) {
            pending = true;
            position();
            validate();
        } else submitted = true;
    }

    public static void result(int id, boolean accepted) {
        var mc = Minecraft.getInstance();
        if (mc.gui.screen() instanceof APRConfigurationScreen screen
                && screen.menu.containerId == id) {
            screen.pending = false;
            if (accepted) {
                screen.submitted = true;
                screen.onClose();
            } else {
                mc.getSoundManager()
                        .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
                screen.position();
                screen.validate();
            }
        }
    }

    @Override
    protected void containerTick() {
        initialize();
        if (menu.blockEntity().assembled()) {
            submitted = true;
            onClose();
        }
    }

    @Override
    public void onClose() {
        if (!submitted) submit(false);
        super.onClose();
    }

    @Override
    public void removed() {
        draggingScroll = false;
        super.removed();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 195, 135, 256, 256);
        int max = Math.max(0, values.size() + 1 - 4),
                bar = max == 0 ? 0 : (int) (scroll / (double) max * 83);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                175,
                9 + bar,
                max > 0 ? 232 : 244,
                0,
                12,
                15,
                256,
                256);
        for (int index = scroll; index < Math.min(values.size() + 1, scroll + 4); index++) {
            int y = (index - scroll) * 25;
            if (index < values.size()) {
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED, TEXTURE, 9, 9 + y, 0, 135, 160, 23, 256, 256);
                graphics.text(
                        font,
                        Component.translatable("desc.leafia.apr_mb.radius"),
                        15,
                        17 + y,
                        0xFF404040,
                        false);
                if (errors[index] != null)
                    graphics.blit(
                            RenderPipelines.GUI_TEXTURED,
                            TEXTURE,
                            113,
                            13 + y,
                            195,
                            15,
                            32,
                            15,
                            256,
                            256);
                else if (fields.get(index).isFocused())
                    graphics.blit(
                            RenderPipelines.GUI_TEXTURED,
                            TEXTURE,
                            113,
                            13 + y,
                            195,
                            0,
                            32,
                            15,
                            256,
                            256);
                if (checkClick(mouseX, mouseY, 148, 11 + y, 19, 19))
                    graphics.blit(
                            RenderPipelines.GUI_TEXTURED,
                            TEXTURE,
                            148,
                            11 + y,
                            139,
                            137,
                            19,
                            19,
                            256,
                            256,
                            0xFFE5E5E5);
            } else
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        TEXTURE,
                        80,
                        11 + y,
                        160,
                        135,
                        19,
                        19,
                        256,
                        256,
                        checkClick(mouseX, mouseY, 80, 11 + y, 19, 19) ? 0xFFE5E5E5 : -1);
        }
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        super.extractRenderState(graphics, mouseX, mouseY, partial);
        for (var field : fields)
            if (field.visible) field.extractRenderState(graphics, mouseX, mouseY, partial);
        highlight.extractRenderState(graphics, mouseX, mouseY, partial);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        for (int index = scroll; index < Math.min(values.size() + 1, scroll + 4); index++) {
            int y = (index - scroll) * 25;
            if (index < values.size()) {
                if (errors[index] != null && fields.get(index).isMouseOver(mouseX, mouseY))
                    graphics.setTooltipForNextFrame(
                            font,
                            Component.translatable(
                                    "desc.leafia.apr_mb.error."
                                            + errors[index].name().toLowerCase(Locale.ROOT)),
                            mouseX,
                            mouseY);
                if (checkClick(mouseX, mouseY, 148, 11 + y, 19, 19))
                    graphics.setTooltipForNextFrame(
                            font,
                            Component.translatable("desc.leafia.apr_mb.delete"),
                            mouseX,
                            mouseY);
            } else if (checkClick(mouseX, mouseY, 80, 11 + y, 19, 19))
                graphics.setTooltipForNextFrame(
                        font, Component.translatable("desc.leafia.apr_mb.add"), mouseX, mouseY);
        }
    }

    private void dragScroll(double mouseY) {
        int maximum = Math.max(0, values.size() + 1 - 4);
        scroll =
                Math.clamp(
                        (int) (Math.clamp((mouseY - topPos - 9 - 7.5) / 83, 0, 1) * maximum + .5),
                        0,
                        maximum);
        position();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean consumed = super.mouseClicked(event, doubleClick);
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || pending) return consumed;
        for (int index = scroll; index < Math.min(values.size() + 1, scroll + 4); index++) {
            int y = (index - scroll) * 25;
            if (index < values.size()
                    && checkClick((int) event.x(), (int) event.y(), 148, 11 + y, 19, 19)) {
                values.remove(index);
                rebuild();
                playClick();
                return true;
            }
            if (index == values.size()
                    && values.size() < 7
                    && checkClick((int) event.x(), (int) event.y(), 80, 11 + y, 19, 19)) {
                values.add("6");
                rebuild();
                playClick();
                return true;
            }
        }
        if (checkClick((int) event.x(), (int) event.y(), 175, 9, 12, 98)) {
            draggingScroll = true;
            dragScroll(event.y());
            return true;
        }
        return consumed;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (draggingScroll && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            dragScroll(event.y());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && draggingScroll) {
            draggingScroll = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (!pending && checkClick((int) x, (int) y, 9, 9, 178, 98)) {
            scroll =
                    Math.clamp(
                            scroll - (int) Math.signum(vertical),
                            0,
                            Math.max(0, values.size() + 1 - 4));
            position();
            return true;
        }
        return super.mouseScrolled(x, y, horizontal, vertical);
    }
}
