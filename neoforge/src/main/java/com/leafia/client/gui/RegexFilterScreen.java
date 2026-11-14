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
import com.leafia.blockentity.machine.RegexFilterBlockEntity;
import com.leafia.blockentity.machine.RegexFilterRule;
import com.leafia.blockentity.machine.RegexFilterSyntax.Refused;
import com.leafia.inventory.container.RegexFilterMenu;
import com.leafia.packet.RegexFilterActionPayload;
import com.leafia.sound.CursedSounds;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class RegexFilterScreen extends InfoContainerScreen<RegexFilterMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/regex_filter.png");
    private int selected = -1, scroll, observedRevision, requestRevision, requestResponse;
    private boolean pending, dragging, switching;
    private RegexFilterRule.Mode mode = RegexFilterRule.Mode.RESOURCE_ID;
    private final Inventory inventory;
    private final RegexFilterRule editedRule;
    private EditBox field;
    private RegexFilterBlockEntity.Refusal validation = RegexFilterBlockEntity.Refusal.NONE;

    public RegexFilterScreen(RegexFilterMenu menu, Inventory inventory, Component title) {
        this(menu, inventory, title, -2);
    }

    private RegexFilterScreen(
            RegexFilterMenu menu, Inventory inventory, Component title, int selected) {
        super(menu, inventory, title, 176, selected == -2 ? 185 : 41);
        this.inventory = inventory;
        editedRule = selected >= 0 ? menu.blockEntity().rules().get(selected) : null;
        this.selected = selected;
        menu.editing = selected != -2;
        mode =
                selected < 0
                        ? RegexFilterRule.Mode.RESOURCE_ID
                        : menu.blockEntity().rules().get(selected).mode();
        titleLabelY = 5;
        inventoryLabelY = 91;
        observedRevision = menu.blockEntity().revision();
    }

    @Override
    protected void init() {
        super.init();
        if (menu.editing) {
            field =
                    addWidget(
                            new EditBox(
                                    font,
                                    leftPos + 12,
                                    topPos + 22,
                                    109,
                                    10,
                                    Component.translatable("gui.leafia.regex_filter.expression")));
            field.setBordered(false);
            field.setMaxLength(50);
            field.setTextColor(0xFF5BBC00);
            field.setTextColorUneditable(0xFF499500);
            field.setResponder(this::validate);
            if (selected >= 0 && selected < menu.blockEntity().rules().size())
                field.setValue(menu.blockEntity().rules().get(selected).expression());
        }
    }

    private void edit(int index) {
        switching = true;
        var editor = new RegexFilterScreen(menu, inventory, title, index);
        editor.scroll = scroll;
        switchScreen(editor);
    }

    private void main() {
        switching = true;
        var main = new RegexFilterScreen(menu, inventory, title);
        main.scroll = Math.clamp(scroll, 0, maxScroll());
        switchScreen(main);
    }

    private void switchScreen(RegexFilterScreen screen) {
        minecraft.gui.setScreen(screen);
    }

    @Override
    public void removed() {
        if (!switching) super.removed();
    }

    private boolean shift() {
        return InputConstants.isKeyDown(minecraft.getWindow(), InputConstants.KEY_LSHIFT)
                || InputConstants.isKeyDown(minecraft.getWindow(), InputConstants.KEY_RSHIFT);
    }

    private int maxScroll() {
        return Math.max(0, menu.blockEntity().rules().size() - 2);
    }

    private void validate(String expression) {
        try {
            new RegexFilterRule(mode, expression, false);
            validation = RegexFilterBlockEntity.Refusal.NONE;
        } catch (Refused limit) {
            validation = RegexFilterBlockEntity.Refusal.WORK_LIMIT;
        } catch (IllegalArgumentException invalid) {
            validation = RegexFilterBlockEntity.Refusal.INVALID;
        }
    }

    private boolean valid() {
        return validation == RegexFilterBlockEntity.Refusal.NONE;
    }

    private void denied() {
        minecraft
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(CursedSounds.CLICK_INVALID.get(), 1));
    }

    private void submit(RegexFilterActionPayload.Action action, int index) {
        if (pending) return;
        requestResponse = menu.response();
        requestRevision = observedRevision;
        PacketWire.sendToServer(
                new RegexFilterActionPayload(
                        menu.containerId,
                        menu.blockEntity().getBlockPos(),
                        observedRevision,
                        action,
                        index,
                        mode,
                        field == null ? "" : field.getValue()));
        pending = true;
    }

    @Override
    protected void containerTick() {
        int revision = menu.blockEntity().revision();
        if (pending
                && menu.response() != requestResponse
                && (menu.responseRefusal() != RegexFilterBlockEntity.Refusal.NONE
                        || revision != requestRevision)) {
            pending = false;
            var result = menu.responseRefusal();
            if (result == RegexFilterBlockEntity.Refusal.NONE) {
                if (menu.editing) main();
            } else {
                denied();
                if (result == RegexFilterBlockEntity.Refusal.STALE && menu.editing) main();
            }
            observedRevision = revision;
        } else if (revision != observedRevision) {
            observedRevision = revision;
            if (menu.editing && !pending && editedRule != null) {
                int found = -1;
                for (int index = 0; index < menu.blockEntity().rules().size(); index++)
                    if (editedRule.sameIdentity(menu.blockEntity().rules().get(index))) {
                        found = index;
                        break;
                    }
                if (found < 0) main();
                else selected = found;
            }
            scroll = Math.clamp(scroll, 0, maxScroll());
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || pending)
            return super.mouseClicked(event, doubleClick);
        int x = (int) event.x(), y = (int) event.y();
        if (menu.editing) {
            if (checkClick(x, y, 132, 16, 18, 18)) {
                mode = RegexFilterRule.Mode.values()[(mode.ordinal() + 1) % 3];
                playClick();
                return true;
            }
            if (checkClick(x, y, 151, 16, 18, 18)) {
                if (selected >= 0 && shift()) {
                    playClick();
                    submit(RegexFilterActionPayload.Action.DELETE, selected);
                } else if (valid()) {
                    playClick();
                    submit(
                            selected < 0
                                    ? RegexFilterActionPayload.Action.ADD
                                    : RegexFilterActionPayload.Action.UPDATE,
                            selected);
                } else denied();
                return true;
            }
        } else {
            if (checkClick(x, y, 156, 17, 12, 52)) {
                dragging = true;
                drag(y);
                return true;
            }
            for (int row = 0; row < 3; row++) {
                int index = scroll + row, dy = 18 * row;
                if (index < menu.blockEntity().rules().size()) {
                    if (checkClick(x, y, 122, 19 + dy, 10, 12)) {
                        playClick();
                        submit(RegexFilterActionPayload.Action.TOGGLE, index);
                        return true;
                    }
                    if (checkClick(x, y, 133, 18 + dy, 14, 14)) {
                        playClick();
                        edit(index);
                        return true;
                    }
                } else if (index == menu.blockEntity().rules().size()
                        && checkClick(x, y, 86, 18 + dy, 14, 14)) {
                    playClick();
                    edit(-1);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void drag(double y) {
        scroll =
                Math.clamp(
                        (int) (Math.clamp((y - topPos - 17 - 7.5) / 37, 0, 1) * maxScroll() + .5),
                        0,
                        maxScroll());
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging) {
            drag(event.y());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        if (!menu.editing && maxScroll() > 0) {
            scroll = Math.clamp(scroll - (int) Math.signum(sy), 0, maxScroll());
            return true;
        }
        return super.mouseScrolled(x, y, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (menu.editing
                && field.isFocused()
                && (event.isEscape()
                        || event.key() == InputConstants.KEY_RETURN
                        || event.key() == InputConstants.KEY_NUMPADENTER)) {
            setFocused(null);
            return true;
        }
        if (menu.editing && event.isEscape()) {
            if (!pending) main();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        if (menu.editing) {
            if (!pending) main();
            return;
        }
        super.onClose();
    }

    private void image(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height,
            int color) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, u, v, width, height, 256, 256, color);
    }

    private void tooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, Component... text) {
        graphics.setComponentTooltipForNextFrame(font, List.of(text), mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        image(graphics, 0, 0, 0, menu.editing ? 203 : 0, 176, imageHeight, -1);
        graphics.text(font, title, 88 - font.width(title) / 2, 5, 0xFF404040, false);
        if (menu.editing) {
            if (field.isFocused()) image(graphics, 8, 18, 136, 185, 117, 14, -1);
            boolean delete = selected >= 0 && shift();
            image(
                    graphics,
                    132,
                    16,
                    200,
                    mode.ordinal() * 18,
                    18,
                    18,
                    checkClick(mouseX, mouseY, 132, 16, 18, 18) ? 0xFFE5E5E5 : -1);
            image(
                    graphics,
                    151,
                    16,
                    delete ? 194 : 176,
                    219,
                    18,
                    18,
                    checkClick(mouseX, mouseY, 151, 16, 18, 18) ? 0xFFE5E5E5 : -1);
            boolean valid = valid();
            field.setTextColor(valid ? 0xFF5BBC00 : 0xFFD84747);
            field.setTextColorUneditable(valid ? 0xFF499500 : 0xFFA33A3A);
            if (checkClick(mouseX, mouseY, 132, 16, 18, 18))
                tooltip(
                        graphics,
                        mouseX,
                        mouseY,
                        Component.translatable(
                                "gui.leafia.regex_filter.config.filter",
                                Component.translatable(
                                        "gui.leafia.regex_filter.filter."
                                                + (mode == RegexFilterRule.Mode.ORE_DICT
                                                        ? "ITEM_TAG"
                                                        : mode.name()))));
            if (checkClick(mouseX, mouseY, 151, 16, 18, 18))
                tooltip(
                        graphics,
                        mouseX,
                        mouseY,
                        Component.translatable(
                                "gui.leafia.regex_filter.config." + (delete ? "delete" : "save")),
                        Component.translatable("gui.leafia.regex_filter.config.shift"));
        } else {
            graphics.text(font, playerInventoryTitle, 8, 91, 0xFF404040, false);
            int max = maxScroll();
            image(
                    graphics,
                    156,
                    17 + (max > 0 ? (int) (37D * scroll / max) : 0),
                    max > 0 ? 176 : 188,
                    0,
                    12,
                    15,
                    -1);
            for (int row = 0; row < 3; row++) {
                int index = scroll + row, dy = 18 * row;
                if (index < menu.blockEntity().rules().size()) {
                    var rule = menu.blockEntity().rules().get(index);
                    image(graphics, 37, 16 + dy, 0, 185, 112, 18, -1);
                    String text = rule.expression();
                    if (font.width(text) > 88) {
                        StringBuilder truncated = new StringBuilder();
                        for (char value : text.toCharArray()) {
                            if (font.width(truncated.toString() + value) + font.width("...") <= 77)
                                truncated.append(value);
                            else {
                                truncated.append("...");
                                break;
                            }
                        }
                        text = truncated.toString();
                    }
                    graphics.text(font, Component.literal(text), 42, 21 + dy, 0xFFA6A6A6, true);
                    boolean hover = checkClick(mouseX, mouseY, 122, 19 + dy, 10, 12);
                    image(
                            graphics,
                            122,
                            19 + dy,
                            112,
                            185,
                            10,
                            12,
                            rule.blacklist()
                                    ? (hover ? 0xFF191919 : 0xFF000000)
                                    : (hover ? 0xFFE5E5E5 : -1));
                    image(
                            graphics,
                            133,
                            18 + dy,
                            225,
                            171,
                            14,
                            14,
                            checkClick(mouseX, mouseY, 133, 18 + dy, 14, 14) ? 0xFFE5E5E5 : -1);
                    if (hover)
                        tooltip(
                                graphics,
                                mouseX,
                                mouseY,
                                Component.translatable(
                                        "gui.leafia.regex_filter.main."
                                                + (rule.blacklist() ? "blacklist" : "whitelist")));
                    if (checkClick(mouseX, mouseY, 133, 18 + dy, 14, 14))
                        tooltip(
                                graphics,
                                mouseX,
                                mouseY,
                                Component.translatable("gui.leafia.regex_filter.main.edit"));
                } else if (index == menu.blockEntity().rules().size()) {
                    image(
                            graphics,
                            86,
                            18 + dy,
                            239,
                            171,
                            14,
                            14,
                            checkClick(mouseX, mouseY, 86, 18 + dy, 14, 14) ? 0xFFE5E5E5 : -1);
                    if (checkClick(mouseX, mouseY, 86, 18 + dy, 14, 14))
                        tooltip(
                                graphics,
                                mouseX,
                                mouseY,
                                Component.translatable("gui.leafia.regex_filter.main.add"));
                }
            }
        }
        var refusal =
                menu.editing && validation != RegexFilterBlockEntity.Refusal.NONE
                        ? validation
                        : menu.refusal();
        if (refusal != RegexFilterBlockEntity.Refusal.NONE) {
            var message =
                    Component.translatable("gui.leafia.regex_filter.refusal." + refusal.name());
            graphics.text(
                    font,
                    message,
                    88 - font.width(message) / 2,
                    imageHeight + 3,
                    0xFFD84747,
                    false);
        }
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        super.extractRenderState(graphics, mouseX, mouseY, partial);
        if (menu.editing) field.extractRenderState(graphics, mouseX, mouseY, partial);
    }
}
