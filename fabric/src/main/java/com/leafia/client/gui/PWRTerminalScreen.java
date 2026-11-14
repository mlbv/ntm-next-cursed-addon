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
import com.hbm.client.model.PaddedSpriteContents;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.packet.PacketWire;
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.pwr.PWRControls;
import com.leafia.blockentity.machine.pwr.PWRMenuView;
import com.leafia.blockentity.machine.pwr.PWRTerminalLayout;
import com.leafia.blocks.machine.pwr.PWRControlBlock;
import com.leafia.blocks.machine.pwr.PWRFuelBlock;
import com.leafia.client.PWRTerminalBoard;
import com.leafia.client.SludgeUnits;
import com.leafia.client.render.PWRGuiPipelines;
import com.leafia.client.render.PWRWreckSkins;
import com.leafia.inventory.container.PWRTerminalMenu;
import com.leafia.packet.PWRMenuActionPayload;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorType;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import org.jspecify.annotations.Nullable;

public final class PWRTerminalScreen extends InfoContainerScreen<PWRTerminalMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/gui/reactors/leafia_pwr.png");
    private PWRTerminalLayout.View projection;
    private int[] edges = new int[0];
    private FluidTankNTM[] tanks = new FluidTankNTM[0];
    private PWRMenuView lastView;
    private Integer grabbed;
    private int firstGroup, recoveryX, recoveryY;
    private boolean recoveryExpanded = true;
    private double lastSent = Double.NaN;
    private float viewportScale = 1;
    private int viewportWidth, viewportHeight;

    public double viewportScale() {
        return viewportScale;
    }

    public PWRTerminalScreen(PWRTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 215, 100);
    }

    @Override
    protected void repositionElements() {
        viewportWidth = width;
        viewportHeight = height;
        super.repositionElements();
    }

    @Override
    protected void init() {
        if (viewportWidth == 0) {
            viewportWidth = width;
            viewportHeight = height;
        }
        viewportScale = (float) Math.min(1, Math.min(viewportWidth / 320D, viewportHeight / 160D));
        width = Math.max(320, (int) (viewportWidth / viewportScale));
        height = Math.max(160, (int) (viewportHeight / viewportScale));
        int[] selected = new int[quickCraftSlots.size()];
        int at = 0;
        for (var slot : quickCraftSlots) selected[at++] = slot.index;
        int hover = hoveredSlot == null ? -1 : hoveredSlot.index;
        int clicked = lastClickSlot == null ? -1 : lastClickSlot.index;
        var previousGrab = grabbed;
        String grabbedName =
                grabbed == null || grabbed < 0 ? null : menu.view().groups().get(grabbed).name();
        double sent = lastSent;
        projection = menu.view().layout().view(width, height);
        super.init();
        leftPos = projection.left();
        topPos = projection.top();
        menu.reposition(projection);
        quickCraftSlots.clear();
        for (int index : selected) quickCraftSlots.add(menu.slots.get(index));
        hoveredSlot = hover < 0 ? null : menu.slots.get(hover);
        lastClickSlot = clicked < 0 ? null : menu.slots.get(clicked);
        edges =
                PWRTerminalBoard.blits(
                        menu.view().cells(),
                        menu.view().layout().minX(),
                        menu.view().layout().minZ());
        lastView = null;
        refreshView();
        if (previousGrab != null) {
            if (previousGrab < 0) grabbed = -1;
            else
                for (int index = 0; index < menu.view().groups().size(); index++)
                    if (menu.view().groups().get(index).name().equals(grabbedName)) {
                        grabbed = index;
                        break;
                    }
            lastSent = grabbed == null ? Double.NaN : sent;
        }
    }

    private MouseButtonEvent logical(MouseButtonEvent event) {
        return viewportScale == 1
                ? event
                : new MouseButtonEvent(
                        event.x() / viewportScale, event.y() / viewportScale, event.buttonInfo());
    }

    @Override
    public void mouseMoved(double x, double y) {
        super.mouseMoved(x / viewportScale, y / viewportScale);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return super.mouseScrolled(x / viewportScale, y / viewportScale, scrollX, scrollY);
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (viewportScale == 1) {
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
            return;
        }
        var canvas = new CanvasGraphics(graphics, mouseX, mouseY);
        int x = (int) (mouseX / viewportScale), y = (int) (mouseY / viewportScale);
        super.extractRenderState(canvas, x, y, partialTick);
        canvas.extractDeferredElements(x, y, partialTick);
    }

    private final class CanvasGraphics extends GuiGraphicsExtractor {
        private final GuiGraphicsExtractor original;

        CanvasGraphics(GuiGraphicsExtractor original, int mouseX, int mouseY) {
            super(minecraft, original.guiRenderState, mouseX, mouseY);
            this.original = original;
            pose().set(original.pose()).scale(viewportScale, viewportScale);
            scissorStack.push(new ScreenRectangle(0, 0, original.guiWidth(), original.guiHeight()));
            var clip = original.scissorStack.peek();
            if (clip != null) scissorStack.push(clip);
        }

        @Override
        public int guiWidth() {
            return width;
        }

        @Override
        public int guiHeight() {
            return height;
        }

        @Override
        public boolean containsPointInScissor(int x, int y) {
            return super.containsPointInScissor(
                    (int) (x * viewportScale), (int) (y * viewportScale));
        }

        @Override
        public void requestCursor(CursorType cursor) {
            original.requestCursor(cursor);
        }

        private List<FormattedCharSequence> wrap(Font font, List<Component> lines) {
            var result = new ArrayList<FormattedCharSequence>();
            for (var line : lines) result.addAll(font.split(line, Math.min(200, width - 24)));
            return result;
        }

        @Override
        public void setComponentTooltipForNextFrame(
                Font font, List<Component> lines, int x, int y, @Nullable Identifier style) {
            super.setTooltipForNextFrame(font, wrap(font, lines), x, y, style);
        }

        @Override
        public void setTooltipForNextFrame(
                Font font,
                List<Component> lines,
                Optional<TooltipComponent> image,
                int x,
                int y,
                @Nullable Identifier style) {
            super.setTooltipForNextFrame(
                    font,
                    wrap(font, lines),
                    image,
                    DefaultTooltipPositioner.INSTANCE,
                    x,
                    y,
                    false,
                    style);
        }
    }

    private void send(PWRMenuActionPayload.Action action, int index, double value, String name) {
        PacketWire.sendToServer(
                new PWRMenuActionPayload(menu.containerId, action, index, value, name));
    }

    private int groupCapacity() {
        return Math.max(1, 1 + (width - leftPos - 244 - 22) / 19);
    }

    private int groupEnd() {
        return Math.min(menu.view().groups().size(), firstGroup + groupCapacity());
    }

    private int localGroup(int index) {
        return index < 0 ? -1 : index - firstGroup;
    }

    private void pageGroups(int step) {
        firstGroup =
                Math.clamp(
                        firstGroup + step * groupCapacity(),
                        0,
                        Math.max(0, menu.view().groups().size() - groupCapacity()));
        grabbed = null;
        lastSent = Double.NaN;
        lastView = null;
        refreshView();
    }

    private Component recoveryInfo() {
        var view = menu.view();
        var info =
                Component.translatable(
                                "leafia.pwr.status."
                                        + view.status().name().toLowerCase(Locale.ROOT))
                        .append("\n")
                        .append(Component.translatable("leafia.pwr.recovery.instructions"));
        if (view.residues() > 0)
            info.append("\n")
                    .append(
                            Component.translatable(
                                    "leafia.pwr.recovery.residues", view.residues()));
        if (view.spent())
            info.append("\n").append(Component.translatable("leafia.pwr.failure.spent"));
        return info;
    }

    private void refreshView() {
        var view = menu.view();
        if (view == lastView) return;
        boolean rebuild =
                lastView == null
                        || view.formed() != lastView.formed()
                        || view.page() != lastView.page()
                        || view.pages() != lastView.pages()
                        || !view.groups().stream()
                                .map(PWRControls.Group::name)
                                .toList()
                                .equals(
                                        lastView.groups().stream()
                                                .map(PWRControls.Group::name)
                                                .toList());
        tanks = view.tanks().stream().map(PWRMenuView.Tank::preview).toArray(FluidTankNTM[]::new);
        lastView = view;
        if (rebuild) {
            grabbed = null;
            firstGroup =
                    Math.clamp(firstGroup, 0, Math.max(0, view.groups().size() - groupCapacity()));
            clearWidgets();
            if (view.groups().size() > groupCapacity()) {
                int x = leftPos + 225, y = topPos + projection.containerOffset() - 41;
                addRenderableWidget(
                        Button.builder(
                                        Component.translatable("leafia.pwr.control.previous"),
                                        button -> pageGroups(-1))
                                .bounds(x, y, 20, 18)
                                .build());
                addRenderableWidget(
                        Button.builder(
                                        Component.translatable("leafia.pwr.control.next"),
                                        button -> pageGroups(1))
                                .bounds(x + 22, y, 20, 18)
                                .build());
                var page =
                        Component.translatable(
                                "leafia.pwr.control.page",
                                firstGroup + 1,
                                groupEnd(),
                                view.groups().size());
                for (var widget : children())
                    if (widget instanceof Button button) button.setTooltip(Tooltip.create(page));
            }
            if (!view.formed()) {
                var toggle =
                        addRenderableWidget(
                                Button.builder(
                                                Component.literal(recoveryExpanded ? "−" : "+"),
                                                button -> {
                                                    recoveryExpanded = !recoveryExpanded;
                                                    lastView = null;
                                                    refreshView();
                                                })
                                        .bounds(4, 4, 20, 18)
                                        .build());
                toggle.setTooltip(
                        Tooltip.create(
                                Component.translatable("leafia.pwr.recovery.toggle")
                                        .append("\n")
                                        .append(recoveryInfo())));
                recoveryX = Math.max(4, leftPos - 125);
                recoveryY =
                        Math.clamp(
                                topPos + projection.containerOffset() - 8,
                                26,
                                Math.max(26, height - 84));
                if (recoveryExpanded) {
                    if (view.pages() > 1) {
                        addRenderableWidget(
                                Button.builder(
                                                Component.translatable(
                                                        "leafia.pwr.recovery.previous"),
                                                button ->
                                                        send(
                                                                PWRMenuActionPayload.Action.PAGE,
                                                                Math.floorMod(
                                                                        menu.view().page() - 1,
                                                                        menu.view().pages()),
                                                                0,
                                                                ""))
                                        .bounds(recoveryX, recoveryY - 22, 43, 20)
                                        .build());
                        addRenderableWidget(
                                Button.builder(
                                                Component.translatable("leafia.pwr.recovery.next"),
                                                button ->
                                                        send(
                                                                PWRMenuActionPayload.Action.PAGE,
                                                                (menu.view().page() + 1)
                                                                        % menu.view().pages(),
                                                                0,
                                                                ""))
                                        .bounds(recoveryX + 45, recoveryY - 22, 43, 20)
                                        .build());
                    }
                    for (int tank = 0; tank < 8; tank++) {
                        int index = tank;
                        var drain =
                                addRenderableWidget(
                                        Button.builder(
                                                        Component.translatable(
                                                                "leafia.pwr.recovery.drain_tank",
                                                                tank + 1),
                                                        button ->
                                                                send(
                                                                        PWRMenuActionPayload.Action
                                                                                .DRAIN,
                                                                        index,
                                                                        0,
                                                                        ""))
                                                .bounds(
                                                        recoveryX + (tank % 2) * 45,
                                                        recoveryY + (tank / 2) * 20,
                                                        43,
                                                        18)
                                                .build());
                        drain.setTooltip(Tooltip.create(recoveryInfo()));
                    }
                }
                for (int group = firstGroup; group < groupEnd(); group++) {
                    String name = view.groups().get(group).name();
                    var remove =
                            addRenderableWidget(
                                    Button.builder(
                                                    Component.translatable(
                                                            "leafia.pwr.recovery.remove_demand"),
                                                    button ->
                                                            send(
                                                                    PWRMenuActionPayload.Action
                                                                            .REMOVE_DEMAND,
                                                                    0,
                                                                    0,
                                                                    name))
                                            .bounds(
                                                    leftPos + 244 + 19 * (group - firstGroup),
                                                    topPos + projection.containerOffset() - 19,
                                                    18,
                                                    18)
                                            .build());
                    remove.setTooltip(
                            Tooltip.create(
                                    Component.translatable(
                                            "leafia.pwr.recovery.remove_named", name)));
                }
            }
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refreshView();
    }

    public List<Rect2i> recipeViewerAreas() {
        var areas = new ArrayList<Rect2i>(3);
        int offset = projection.containerOffset();
        areas.add(
                gui(
                        projection.sliderX(-1),
                        projection.sliderY() - 48,
                        projection.sliderX(groupCapacity()),
                        projection.sliderY() + 112));
        areas.add(gui(leftPos - 22, topPos + offset - 4, leftPos, topPos + offset + 77));
        if (!menu.view().formed() && recoveryExpanded)
            areas.add(gui(recoveryX, recoveryY - 22, recoveryX + 88, recoveryY + 80));
        return areas;
    }

    private Rect2i gui(int x0, int y0, int x1, int y1) {
        int left = (int) Math.floor(x0 * viewportScale), top = (int) Math.floor(y0 * viewportScale);
        return new Rect2i(
                left,
                top,
                (int) Math.ceil(x1 * viewportScale) - left,
                (int) Math.ceil(y1 * viewportScale) - top);
    }

    private static boolean inside(double x, double y, int left, int top, int width, int height) {
        return x >= left && x <= left + width && y >= top && y <= top + height;
    }

    private Integer slider(double x, double y) {
        for (int index = -1; index < groupEnd(); index++) {
            if (index >= 0 && index < firstGroup) continue;
            if (inside(
                    x,
                    y,
                    projection.sliderX(localGroup(index)) + 6,
                    projection.sliderY() + 17,
                    12,
                    92)) return index;
        }
        return null;
    }

    private void command(double mouseY) {
        if (grabbed == null) return;
        double value = projection.sliderPosition(mouseY);
        if (value == lastSent) return;
        lastSent = value;
        send(
                grabbed < 0
                        ? PWRMenuActionPayload.Action.MASTER
                        : PWRMenuActionPayload.Action.DEMAND,
                0,
                value,
                grabbed < 0 ? "" : menu.view().groups().get(grabbed).name());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        event = logical(event);
        var selected = slider(event.x(), event.y());
        if (selected != null) {
            grabbed = selected;
            lastSent = Double.NaN;
            command(event.y());
            playClick();
            return true;
        }
        if (tanks.length > 3
                && tanks[3].getMaxFill() > 0
                && inside(
                        event.x(),
                        event.y(),
                        leftPos - 22,
                        topPos + projection.containerOffset() - 4,
                        14,
                        18)) {
            send(
                    PWRMenuActionPayload.Action.COMPRESSION,
                    Math.floorMod(
                            menu.view().compression()
                                    + (event.button() == InputConstants.MOUSE_BUTTON_LEFT ? 1 : -1),
                            3),
                    0,
                    "");
            playClick();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        event = logical(event);
        if (grabbed != null) {
            command(event.y());
            return true;
        }
        return super.mouseDragged(event, dx / viewportScale, dy / viewportScale);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        event = logical(event);
        if (grabbed != null) {
            grabbed = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        grabbed = null;
        super.removed();
    }

    @Override
    protected boolean isHovering(int x, int y, int w, int h, double mouseX, double mouseY) {
        if (w == 16 && h == 16)
            for (var slot : menu.slots)
                if (slot instanceof PWRTerminalMenu.RemoteSlot && slot.x == x && slot.y == y)
                    return super.isHovering(
                            x,
                            y,
                            (int) (16 * projection.scale()),
                            (int) (16 * projection.scale()),
                            mouseX,
                            mouseY);
        return super.isHovering(x, y, w, h, mouseX, mouseY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
        for (var slot : menu.slots)
            if (isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY)) return false;
        return mouseX < leftPos
                || mouseX >= leftPos + imageWidth
                || mouseY < topPos
                || mouseY >= topPos + projection.imageHeight();
    }

    @Override
    protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
        if (slot instanceof PWRTerminalMenu.RemoteSlot remote) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(-leftPos, -topPos);
            graphics.pose().scale((float) projection.scale(), (float) projection.scale());
            graphics.pose().translate(remote.rawX - slot.x, remote.rawY - slot.y);
            super.extractSlot(graphics, slot, mouseX, mouseY);
            if (hoveredSlot == slot)
                graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0x80FFFFFF);
            graphics.pose().popMatrix();
        } else {
            super.extractSlot(graphics, slot, mouseX, mouseY);
            if (hoveredSlot == slot)
                graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0x80FFFFFF);
        }
    }

    private static void blit(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height,
            PWRGuiPipelines.Tint tint) {
        if (width > 0 && height > 0)
            graphics.blit(tint.pipeline, TEXTURE, x, y, u, v, width, height, 256, 256);
    }

    private void label(GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y + 106);
        graphics.pose().rotate((float) -Math.PI / 2);
        graphics.pose().scale(7 / 13F, 7 / 13F);
        graphics.text(font, text.copy().withStyle(ChatFormatting.BOLD), 0, 3, color, false);
        graphics.pose().popMatrix();
    }

    private void lamps(GuiGraphicsExtractor graphics, boolean afterSlots) {
        var view = menu.view();
        for (int index = -1; index < groupEnd(); index++) {
            if (index >= 0 && index < firstGroup) continue;
            double position = index < 0 ? view.master() : view.groups().get(index).position();
            if (position <= 0) continue;
            int x = 244 + 19 * localGroup(index), y = projection.containerOffset() + 7;
            if (afterSlots) {
                blit(graphics, x + 9, y, 192, 190, 6, 8, PWRGuiPipelines.Tint.GLOW_CORE);
                blit(
                        graphics,
                        x + 9 - 16,
                        y - 15,
                        153,
                        190,
                        38,
                        38,
                        PWRGuiPipelines.Tint.GLOW_HALO);
            } else
                blit(
                        graphics,
                        x + 9 - 16,
                        y - 15,
                        153,
                        190,
                        38,
                        38,
                        PWRGuiPipelines.Tint.GLOW_FULL);
        }
    }

    @Override
    public void extractContents(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        refreshView();
        super.extractContents(graphics, mouseX, mouseY, partialTick);
        graphics.pose().pushMatrix();
        graphics.pose().translate(leftPos, topPos);
        lamps(graphics, true);
        graphics.pose().popMatrix();
        if (viewportScale < 1)
            graphics.text(
                    font,
                    Component.translatable(
                            "leafia.pwr.viewport.percent", Math.round(viewportScale * 100)),
                    4,
                    26,
                    0xFFFFFFFF,
                    false);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int offset = projection.containerOffset();
        var view = menu.view();
        blit(graphics, 0, offset, 0, 0, 244, 118, PWRGuiPipelines.Tint.FULL);
        int x = 225, y = offset + 7, pixels = (int) Math.floor((1 - view.master()) * 88);
        blit(graphics, x + 8, y + 18, 42, 235 - pixels, 8, pixels, PWRGuiPipelines.Tint.FULL);
        label(graphics, Component.translatable("leafia.pwr.master_control"), x, y, 0xFFFFFFFF);
        if (view.master() > 0) blit(graphics, x + 9, y, 192, 190, 6, 8, PWRGuiPipelines.Tint.FULL);
        for (int index = firstGroup; index < groupEnd(); index++) {
            var group = view.groups().get(index);
            x = 244 + 19 * (index - firstGroup);
            boolean last = index == groupEnd() - 1;
            blit(
                    graphics,
                    x,
                    y,
                    last ? 19 : 0,
                    120,
                    last ? 22 : 19,
                    111,
                    PWRGuiPipelines.Tint.FULL);
            label(graphics, Component.literal(group.name()), x, y, 0xFF404040);
            boolean hover = inside(mouseX, mouseY, leftPos + x + 6, topPos + y + 17, 12, 92);
            var tint =
                    group.equal()
                            ? (hover ? PWRGuiPipelines.Tint.HOVER : PWRGuiPipelines.Tint.FULL)
                            : (hover
                                    ? PWRGuiPipelines.Tint.HOVER_UNEQUAL
                                    : PWRGuiPipelines.Tint.UNEQUAL);
            pixels = (int) Math.floor((1 - group.position()) * 88);
            blit(graphics, x + 8, y + 18, 42, 235 - pixels, 8, pixels, tint);
            pixels = (int) Math.floor((1 - group.demand()) * 88);
            blit(
                    graphics,
                    x + 8,
                    y + 18,
                    42,
                    235 - pixels,
                    8,
                    pixels,
                    hover ? PWRGuiPipelines.Tint.HOVER_DEMAND : PWRGuiPipelines.Tint.DEMAND);
            if (group.position() > 0)
                blit(graphics, x + 9, y, 192, 190, 6, 8, PWRGuiPipelines.Tint.FULL);
        }
        lamps(graphics, false);
        board(graphics);
        if (tanks.length == 8) {
            drawFluidBar(graphics, 5, offset + 61, 16, 52, tanks[0]);
            drawFluidBar(graphics, 23, offset + 61, 16, 52, tanks[1]);
            drawFluidBar(graphics, 23, offset + 32, 16, 26, tanks[2]);
            if (tanks[2].getFill() > 0 && Math.floorMod(GameTime.ticks(), 8) >= 3)
                blit(graphics, 18, offset, 42, 120, 26, 26, PWRGuiPipelines.Tint.FULL);
            if (tanks[3].getMaxFill() > 0) {
                blit(graphics, -27, offset - 9, 69, 120, 38, 127, PWRGuiPipelines.Tint.FULL);
                blit(
                        graphics,
                        -22,
                        offset - 4,
                        14 * view.compression(),
                        238,
                        14,
                        18,
                        PWRGuiPipelines.Tint.FULL);
                drawFluidBar(graphics, -22, offset + 25, 16, 52, tanks[3]);
                drawFluidBar(graphics, -5, offset - 3, 10, 16, tanks[4]);
            }
        }
        graphics.text(font, playerInventoryTitle, 53, offset + 24, 0xFF404040, false);
        if (view.spent())
            graphics.text(
                    font,
                    Component.translatable("leafia.pwr.failure.spent"),
                    0,
                    offset + 157,
                    0xFFFF5555,
                    false);
        if (!view.formed()) {
            var status =
                    Component.translatable(
                            "leafia.pwr.status." + view.status().name().toLowerCase(Locale.ROOT));
            graphics.text(font, status, 0, offset + 121, 0xFFFFAA00, false);
            graphics.text(
                    font,
                    Component.translatable(
                            "leafia.pwr.recovery.page", view.page() + 1, view.pages()),
                    -125,
                    offset - 43,
                    0xFFFFFFFF,
                    false);
            graphics.text(
                    font,
                    Component.translatable("leafia.pwr.recovery.instructions"),
                    0,
                    offset + 133,
                    0xFFFFFFFF,
                    false);
            if (view.residues() > 0)
                graphics.text(
                        font,
                        Component.translatable("leafia.pwr.recovery.residues", view.residues()),
                        0,
                        offset + 145,
                        0xFFFFFFFF,
                        false);
        }
    }

    private void board(GuiGraphicsExtractor graphics) {
        var view = menu.view();
        graphics.pose().pushMatrix();
        graphics.pose().translate(-leftPos, -topPos);
        graphics.pose().scale((float) projection.scale(), (float) projection.scale());
        int originX = projection.rawSlotX(view.layout().minX()),
                originY = projection.rawSlotY(view.layout().minZ());
        for (int at = 0; at < edges.length; at += PWRTerminalBoard.STRIDE)
            blit(
                    graphics,
                    originX + edges[at],
                    originY + edges[at + 1],
                    edges[at + 2],
                    edges[at + 3],
                    edges[at + 4],
                    edges[at + 5],
                    PWRGuiPipelines.Tint.FULL);
        for (var cell : view.cells()) {
            int x = projection.rawSlotX(cell.x()), y = projection.rawSlotY(cell.z());
            var state = Block.stateById(cell.state());
            if (state.getBlock() instanceof PWRFuelBlock)
                blit(graphics, x, y, 191, 120, 18, 18, PWRGuiPipelines.Tint.FULL);
            else if (state.getBlock() instanceof PWRControlBlock) {
                blit(graphics, x, y, 172, 120, 18, 18, PWRGuiPipelines.Tint.FULL);
                int level = (int) Math.min(Math.floor(cell.control() * 5), 4);
                blit(graphics, x + 5, y + 5, 153 + level * 8, 181, 8, 8, PWRGuiPipelines.Tint.FULL);
            } else if (state.getRenderShape() == RenderShape.INVISIBLE)
                blit(graphics, x, y, 172, 120, 18, 18, PWRGuiPipelines.Tint.FULL);
            else {
                blit(graphics, x, y, 210, 120, 18, 18, PWRGuiPipelines.Tint.FULL);
                var sprite = PWRWreckSkins.get(state).material(Direction.UP).sprite();
                float
                        us =
                                sprite.contents() instanceof PaddedSpriteContents padded
                                        ? padded.uScale()
                                        : 1,
                        vs =
                                sprite.contents() instanceof PaddedSpriteContents padded
                                        ? padded.vScale()
                                        : 1;
                graphics.blit(
                        sprite.atlasLocation(),
                        x + 3,
                        y + 3,
                        x + 15,
                        y + 15,
                        sprite.getU(3 / 16F * us),
                        sprite.getU(13 / 16F * us),
                        sprite.getV(3 / 16F * vs),
                        sprite.getV(13 / 16F * vs));
            }
        }
        graphics.pose().popMatrix();
    }

    private List<Component> tankInfo(FluidTankNTM tank) {
        var lines = new ArrayList<Component>();
        lines.add(NTMFluidProperties.getDisplayName(tank.getTankType()));
        lines.add(
                SludgeUnits.enabled()
                        ? Component.translatable(
                                "gui.leafia.units.house",
                                SludgeUnits.millibucketsToHouses(tank.getFill()),
                                SludgeUnits.millibucketsToHouses(tank.getMaxFill()))
                        : Component.translatable(
                                "leafia.gui.fluid_amount", tank.getFill(), tank.getMaxFill()));
        if (tank.getPressure() != 0)
            lines.add(
                    Component.translatable("desc.gui.infoContainer.pressure", tank.getPressure())
                            .withStyle(ChatFormatting.RED));
        return lines;
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        var selected = slider(mouseX, mouseY);
        if (viewportScale < 1 && inside(mouseX, mouseY, 4, 24, 30, 12))
            graphics.setComponentTooltipForNextFrame(
                    font,
                    List.of(
                            Component.translatable(
                                    "leafia.pwr.viewport.scaled", Math.round(viewportScale * 100))),
                    mouseX,
                    mouseY);
        if (selected != null) {
            double position =
                    selected < 0
                            ? menu.view().master()
                            : menu.view().groups().get(selected).position();
            graphics.setComponentTooltipForNextFrame(
                    font,
                    List.of(
                            Component.translatable(
                                    "desc.leafia._repeated.reactors.controlrods",
                                    String.format(Locale.ROOT, "%.0f", position * 100))),
                    mouseX,
                    mouseY);
        }
        int offset = projection.containerOffset();
        int[][] gauges = {
            {5, 61, 16, 52}, {23, 61, 16, 52}, {23, 32, 16, 26}, {-22, 25, 16, 52}, {-5, -3, 10, 16}
        };
        for (int index = 0; index < gauges.length && index < tanks.length; index++) {
            var bounds = gauges[index];
            if (index < 3 || tanks[3].getMaxFill() > 0)
                ((com.leafia.client.FuzzyTankWidgets) (java.lang.Object) (this))
                        .fuzzy$tank(
                                bounds[0],
                                offset + bounds[1],
                                bounds[2],
                                bounds[3],
                                tanks[index].getFluid());
            if (inside(
                    mouseX,
                    mouseY,
                    leftPos + bounds[0],
                    topPos + offset + bounds[1],
                    bounds[2],
                    bounds[3]))
                graphics.setComponentTooltipForNextFrame(
                        font, tankInfo(tanks[index]), mouseX, mouseY);
        }
        if (tanks.length > 3
                && tanks[3].getMaxFill() > 0
                && inside(mouseX, mouseY, leftPos - 22, topPos + offset - 4, 14, 18))
            graphics.setComponentTooltipForNextFrame(
                    font,
                    List.of(
                            Component.translatable(
                                    "desc.leafia._repeated.reactors.compression",
                                    (int) Math.pow(10, menu.view().compression()))),
                    mouseX,
                    mouseY);
        if (!menu.view().formed() && recoveryExpanded)
            for (int index = 0; index < tanks.length; index++) {
                ((com.leafia.client.FuzzyTankWidgets) (java.lang.Object) (this))
                        .fuzzy$tank(
                                recoveryX - leftPos + (index % 2) * 45,
                                recoveryY - topPos + (index / 2) * 20,
                                43,
                                18,
                                tanks[index].getFluid());
                if (inside(
                        mouseX,
                        mouseY,
                        recoveryX + (index % 2) * 45,
                        recoveryY + (index / 2) * 20,
                        43,
                        18)) {
                    var info = new ArrayList<>(tankInfo(tanks[index]));
                    info.add(recoveryInfo());
                    graphics.setComponentTooltipForNextFrame(font, info, mouseX, mouseY);
                }
            }
    }
}
