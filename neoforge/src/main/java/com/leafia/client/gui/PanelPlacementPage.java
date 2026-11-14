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

import com.leafia.client.render.InstrumentPreviews;
import com.leafia.control.Control;
import com.leafia.control.PanelEditTransaction;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLayout;
import com.leafia.control.controls.ControlInstruments;
import com.leafia.control.editor.InstrumentClipboard;
import com.leafia.control.editor.PanelPlacementSnap;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

final class PanelPlacementPage implements PanelPage {
    private static final Identifier FRONT =
            Identifier.parse("leafia:textures/gui/control_panel/gui_placement_front.png");
    private static final Identifier GRID =
            Identifier.parse("leafia:textures/gui/control_panel/placement_grid.png");
    private static @Nullable InstrumentClipboard clipboard;
    private final ControlPanelScreen screen;
    private @Nullable Control selected;
    private @Nullable Control moving;
    private @Nullable Control pendingCut;
    private @Nullable InstrumentClipboard movingCut;
    private int movingIndex = -1;
    private float originalX, originalY;
    private double scale = 0.1, originX = 138, originY = 148;
    private double mouseX, mouseY;
    private boolean pan;
    private boolean dragging;

    PanelPlacementPage(ControlPanelScreen screen) {
        this.screen = screen;
    }

    @Override
    public void init() {
        Control edited = screen.currentControl();
        if (edited != null) {
            if (screen.panel().controls.contains(edited)) selected = edited;
            else if (moving != edited) {
                moving = edited;
                movingIndex = -1;
                locate(mouseX, mouseY, false);
            }
            screen.currentControl(null);
        }
        screen.button(
                "gui.leafia.panel.resize",
                7,
                13,
                43,
                20,
                () -> screen.push(new PanelResizePage(screen)));
        screen.button(
                "gui.leafia.control.nodes.variables",
                54,
                13,
                58,
                20,
                () -> screen.push(new PanelVariablesPage(screen, selected)));
        screen.button("gui.leafia.panel.security", 117, 13, 58, 20, () -> {}).active = false;
        screen.button("gui.leafia.panel.connections", 180, 13, 70, 20, () -> {}).active = false;
        screen.button(
                "gui.leafia.panel.new",
                7,
                47,
                43,
                20,
                () -> screen.push(new PanelChoicePage(screen, this)));
        screen.button("gui.leafia.panel.edit", 7, 69, 43, 20, this::edit).active = selected != null;
        screen.button(
                                "gui.leafia.panel.delete",
                                7,
                                91,
                                43,
                                20,
                                () -> {
                                    screen.panel().removeControl(selected);
                                    selected = null;
                                    screen.rebuild();
                                })
                        .active =
                selected != null;
    }

    private void edit() {
        if (selected == null) return;
        Control control = selected;
        String category =
                ControlInstruments.ALL.stream()
                        .filter(definition -> definition.id().equals(control.registryName))
                        .findFirst()
                        .orElseThrow()
                        .category();
        screen.currentControl(control);
        screen.push(new PanelInstrumentPage(screen, this, category, control));
    }

    private float gx(double x) {
        return (float) ((x - screen.left() - originX) * scale);
    }

    private float gy(double y) {
        return (float) ((y - screen.top() - originY) * scale);
    }

    private int px(float x) {
        return (int) Math.round(screen.left() + originX + x / scale);
    }

    private int py(float y) {
        return (int) Math.round(screen.top() + originY + y / scale);
    }

    private boolean inside(double x, double y) {
        return x >= screen.left() + 56
                && x < screen.left() + 248
                && y >= screen.top() + 50
                && y < screen.top() + 242;
    }

    private float[] panelBox() {
        return PanelLayout.bounds(screen.panel()).toArray();
    }

    private boolean placeable() {
        return moving != null && PanelLayout.canPlace(screen.panel(), moving);
    }

    private void locate(double x, double y, boolean unsnapped) {
        if (moving == null) return;
        moving.setPosition(gx(x), gy(y));
        if (!unsnapped) {
            moving.setPosition(
                    Math.round(moving.posX() * 10) * .1F, Math.round(moving.posY() * 10) * .1F);
            PanelPlacementSnap.align(screen.panel(), moving);
        }
    }

    private void place() {
        if (!placeable()) return;
        var index =
                movingCut == null
                        ? movingIndex < 0 ? screen.panel().controls.size() : movingIndex
                        : movingCut.insertionIndex(screen.panel());
        screen.panel().addControl(index, moving);
        if (moving == pendingCut) pendingCut = null;
        selected = moving;
        moving = null;
        movingCut = null;
        movingIndex = -1;
        dragging = false;
        screen.rebuild();
    }

    private void cancel() {
        if (moving != null && movingIndex >= 0) {
            moving.setPosition(originalX, originalY);
            screen.panel().addControl(movingIndex, moving);
            selected = moving;
        }
        moving = null;
        movingCut = null;
        movingIndex = -1;
        dragging = false;
    }

    @Override
    public void close() {
        cancel();
    }

    @Override
    public void background(GuiGraphicsExtractor graphics, int x, int y, float partialTick) {
        mouseX = x;
        mouseY = y;
        screen.base(graphics, ControlPanelScreen.BASE);
        graphics.enableScissor(
                screen.left() + 56, screen.top() + 50, screen.left() + 248, screen.top() + 242);
        float[] box = panelBox();
        graphics.blit(
                GRID,
                px(box[0] - .03125F),
                py(box[1] - .03125F),
                px(box[2] + .03125F),
                py(box[3] + .03125F),
                0,
                (box[2] - box[0]) / 4 + .015625F,
                0,
                (box[3] - box[1]) / 4 + .015625F);
        for (Control control : screen.panel().controls)
            preview(graphics, control, control == selected);
        if (moving != null) {
            preview(graphics, moving, true);
            if (!placeable()) {
                float[] bounds = moving.getBox();
                graphics.outline(
                        px(bounds[0]),
                        py(bounds[1]),
                        px(bounds[2]) - px(bounds[0]),
                        py(bounds[3]) - py(bounds[1]),
                        0xFFFF0000);
            }
        }
        graphics.disableScissor();
        screen.base(graphics, FRONT);
    }

    private void preview(GuiGraphicsExtractor graphics, Control control, boolean selected) {
        float[] bounds = InstrumentPreviews.box(control);
        InstrumentPreviews.draw(
                control,
                graphics,
                px(bounds[0]),
                py(bounds[1]),
                px(bounds[2]) - px(bounds[0]),
                py(bounds[3]) - py(bounds[1]),
                selected);
        if (!screen.runtimeProblems(control).isEmpty()) {
            graphics.outline(
                    px(bounds[0]),
                    py(bounds[1]),
                    px(bounds[2]) - px(bounds[0]),
                    py(bounds[3]) - py(bounds[1]),
                    0xFFFF7700);
        }
    }

    @Override
    public void foreground(GuiGraphicsExtractor graphics, int x, int y, float partialTick) {
        if (selected != null && !screen.runtimeProblems(selected).isEmpty()) {
            graphics.text(
                    screen.fontRenderer(),
                    Component.translatable(
                            "gui.leafia.panel.runtime_problems",
                            screen.runtimeProblems(selected).size()),
                    screen.left() + 58,
                    screen.top() + 218,
                    0xFFFF7700,
                    false);
        }
        if (selected != null)
            graphics.text(
                    screen.fontRenderer(),
                    Component.translatable(
                            "gui.leafia.panel.control_id",
                            screen.panel().controls.indexOf(selected)),
                    screen.left() + 58,
                    screen.top() + 230,
                    0xFF333333,
                    false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!inside(event.x(), event.y())) return false;
        if (event.button() == InputConstants.MOUSE_BUTTON_MIDDLE) {
            pan = true;
            return true;
        }
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        if (moving != null) {
            locate(event.x(), event.y(), event.hasControlDown());
            place();
            return true;
        }
        selected = null;
        float x = gx(event.x()), y = gy(event.y());
        for (Control control : screen.panel().controls) {
            float[] box = InstrumentPreviews.box(control);
            if (x >= box[0] && x <= box[2] && y >= box[1] && y <= box[3]) {
                selected = control;
                break;
            }
        }
        if (doubleClick && selected != null) edit();
        else {
            dragging = selected != null;
            screen.rebuild();
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (pan) {
            originX += dx;
            originY += dy;
            return true;
        }
        if (dragging && moving == null && selected != null) {
            moving = selected;
            movingIndex = screen.panel().controls.indexOf(moving);
            originalX = moving.posX();
            originalY = moving.posY();
            screen.panel().removeControl(moving);
            selected = null;
        }
        if (moving != null) {
            locate(event.x(), event.y(), event.hasControlDown());
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_MIDDLE) {
            boolean wasPan = pan;
            pan = false;
            return wasPan;
        }
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && dragging) {
            place();
            dragging = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (!inside(x, y)) return false;
        double worldX = gx(x), worldY = gy(y);
        scale = Math.clamp(scale * (1 - dy * .09), .025, .15);
        originX = x - screen.left() - worldX / scale;
        originY = y - screen.top() - worldY / scale;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape() && moving != null) {
            cancel();
            screen.rebuild();
            return true;
        }
        if (event.isCopy() || event.isCut()) {
            if (selected != null) {
                try {
                    clipboard =
                            InstrumentClipboard.capture(
                                    screen.panel(),
                                    selected,
                                    screen.editorSession(),
                                    event.isCut()
                                            ? InstrumentClipboard.Operation.CUT
                                            : InstrumentClipboard.Operation.COPY);
                } catch (PanelFormatException invalid) {
                    clipboard = null;
                    pendingCut = null;
                    screen.showEditFailure(invalid.outcome());
                    return true;
                }
                pendingCut = event.isCut() ? selected : null;
                if (event.isCut()) {
                    screen.panel().removeControl(selected);
                    selected = null;
                    screen.rebuild();
                }
            }
            return true;
        }
        if (event.isPaste() && clipboard != null
                || event.hasShiftDown()
                        && event.key() == InputConstants.KEY_D
                        && selected != null) {
            cancel();
            try {
                if (event.isPaste()) {
                    var source = clipboard;
                    var paste =
                            source.paste(
                                    screen.panel(),
                                    screen.editorSession(),
                                    screen.ownsPendingMove(source.origin().id()),
                                    pendingCut);
                    moving = paste.control();
                    movingCut = paste.kind() == InstrumentClipboard.PasteKind.MOVE ? source : null;
                } else moving = PanelEditTransaction.copyInstrument(screen.panel(), selected);
            } catch (PanelFormatException invalid) {
                screen.showEditFailure(invalid.outcome());
                return true;
            }
            movingIndex = -1;
            locate(mouseX, mouseY, event.hasControlDown());
            selected = null;
            return true;
        }
        if (event.hasShiftDown() && event.key() == InputConstants.KEY_A && moving == null) {
            screen.push(new PanelChoicePage(screen, this));
            return true;
        }
        return false;
    }
}
