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

import com.hbm.packet.PacketWire;
import com.leafia.control.Control;
import com.leafia.control.ControlPanel;
import com.leafia.control.ControlProblem;
import com.leafia.control.EditError;
import com.leafia.control.EditOutcome.Failure;
import com.leafia.control.EditOutcome;
import com.leafia.control.EditPath;
import com.leafia.control.EditorSession;
import com.leafia.control.EndpointRefusalException;
import com.leafia.control.PanelEditTransaction;
import com.leafia.control.PanelEndpoint;
import com.leafia.control.PanelFormatException;
import com.leafia.control.RuntimeProblem;
import com.leafia.control.RuntimeVariableSnapshot;
import com.leafia.control.VariableEdit;
import com.leafia.control.VariableScope;
import com.leafia.control.nodes.NodeIC10;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFormatException;
import com.leafia.inventory.container.ControlPanelMenu;
import com.leafia.packet.ControlPanelEditPayload;
import com.leafia.packet.PanelEndpointRequest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.Nullable;

public final class ControlPanelScreen extends AbstractContainerScreen<ControlPanelMenu> {
    public static final Identifier BASE =
            Identifier.parse("leafia:textures/gui/control_panel/gui_base.png");
    private final ArrayDeque<PanelPage> pages = new ArrayDeque<>();
    private @Nullable Control currentControl;
    private boolean saving;
    private boolean closing;
    private final Set<UUID> resetPrograms = new HashSet<>();

    private record VariableTarget(VariableScope scope, String name) {}

    private final Map<VariableTarget, VariableEdit> variableIntents = new LinkedHashMap<>();

    public ControlPanelScreen(ControlPanelMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 256, 256);
    }

    public ControlPanel panel() {
        return menu.editor;
    }

    public EditorSession editorSession() {
        return EditorSession.of(menu);
    }

    public boolean ownsPendingMove(UUID sourceSession) {
        return !closing
                && !saving
                && !menu.applied()
                && minecraft.player.containerMenu == menu
                && sourceSession.equals(menu.sessionId())
                && EditorSession.of(menu).matches(menu);
    }

    public int left() {
        return leftPos;
    }

    public int top() {
        return topPos;
    }

    public Font fontRenderer() {
        return font;
    }

    public @Nullable Control currentControl() {
        return currentControl;
    }

    public void currentControl(@Nullable Control control) {
        currentControl = control;
    }

    public boolean saving() {
        return saving;
    }

    public List<RuntimeProblem> runtimeProblems(Control control) {
        for (Control live : menu.blockEntity().panel().controls) {
            if (live.id().equals(control.id())) return live.runtimeProblems();
        }
        return List.of();
    }

    public long omittedRuntimeProblems(Control control) {
        for (Control live : menu.blockEntity().panel().controls)
            if (live.id().equals(control.id())) return live.omittedRuntimeProblems();
        return 0;
    }

    public void openVariables(Control control) {
        push(new PanelVariablesPage(this, control));
    }

    public void finishControlEdit() {
        if (pages.stream().anyMatch(page -> !page.canClose())) return;
        while (pages.size() > 1) pages.pop().close();
        rebuild();
    }

    public List<PanelEndpoint> endpoints(Control control) {
        List<PanelEndpoint> result = new ArrayList<>();
        for (var position : control.taggedLinks.values()) {
            PanelEndpoint endpoint = menu.endpoint(position);
            if (endpoint != null && endpoint.available()) result.add(endpoint);
        }
        return List.copyOf(result);
    }

    public long endpointsRevision() {
        return menu.endpointsRevision();
    }

    public void requestEndpoints(Collection<BlockPos> positions) {
        PacketWire.sendToServer(
                new PanelEndpointRequest(EditorSession.of(menu), List.copyOf(positions)));
    }

    private static VariableScope variableScope(@Nullable Control control) {
        return control == null
                ? VariableScope.Global.INSTANCE
                : new VariableScope.ControlScope(control.id());
    }

    private void editVariable(VariableEdit edit) {
        var before = RuntimeVariableSnapshot.capture(panel());
        var globals = new LinkedHashMap<>(before.globals());
        var controls = new LinkedHashMap<>(before.controls());
        Map<String, DataValue> target;
        switch (edit.scope()) {
            case VariableScope.Global _ -> target = globals;
            case VariableScope.ControlScope local -> {
                var current = controls.get(local.id());
                if (current == null)
                    throw new PanelFormatException(
                            EditError.INVALID_DOCUMENT,
                            EditPath.of(EditPath.Field.CONTROLS).entry(local.id().toString()),
                            "Missing editor control");
                target = new LinkedHashMap<>(current);
                controls.put(local.id(), target);
            }
        }
        switch (edit) {
            case VariableEdit.SetValue set -> target.put(set.name(), set.value());
            case VariableEdit.Remove remove -> target.remove(remove.name());
        }
        panel().installEditorVariables(new RuntimeVariableSnapshot(globals, controls));
        variableIntents.put(new VariableTarget(edit.scope(), edit.name()), edit);
    }

    public void setEditorVariable(@Nullable Control control, String name, DataValue value) {
        editVariable(new VariableEdit.SetValue(variableScope(control), name, value));
    }

    public void removeEditorVariable(@Nullable Control control, String name) {
        editVariable(new VariableEdit.Remove(variableScope(control), name));
    }

    public List<VariableEdit> variableEdits() {
        var controls = new HashSet<UUID>();
        for (var control : panel().controls) controls.add(control.id());
        return variableIntents.values().stream()
                .filter(
                        edit ->
                                switch (edit.scope()) {
                                    case VariableScope.Global _ -> true;
                                    case VariableScope.ControlScope local ->
                                            controls.contains(local.id());
                                })
                .toList();
    }

    public void showEditFailure(EditOutcome.Failure failure) {
        menu.acknowledge(failure);
    }

    public void requestProgramReset(NodeIC10 node) {
        node.program.reset();
        resetPrograms.add(node.id());
    }

    public <T extends GuiEventListener & Renderable & NarratableEntry> T widget(T widget) {
        return addRenderableWidget(widget);
    }

    public Button button(String key, int x, int y, int width, int height, Runnable click) {
        return button(Component.translatable(key), x, y, width, height, click);
    }

    public Button button(Component label, int x, int y, int width, int height, Runnable click) {
        return widget(
                Button.builder(label, button -> click.run())
                        .bounds(leftPos + x, topPos + y, width, height)
                        .build());
    }

    public EditBox textBox(String key, int x, int y, int width, int height, String value) {
        EditBox box =
                widget(
                        new EditBox(
                                font,
                                leftPos + x,
                                topPos + y,
                                width,
                                height,
                                Component.translatable(key)));
        box.setMaxLength(32767);
        box.setValue(value);
        return box;
    }

    @Override
    protected void init() {
        super.init();
        if (menu.initialized() && menu.editor != null) {
            if (pages.isEmpty()) pages.push(new PanelPlacementPage(this));
            rebuild();
        }
    }

    public void push(PanelPage page) {
        if (!pages.isEmpty() && !pages.peek().canClose()) return;
        if (!pages.isEmpty()) pages.peek().close();
        pages.push(page);
        rebuild();
    }

    public void pop() {
        if (pages.size() <= 1) return;
        if (!pages.peek().canClose()) return;
        pages.pop().close();
        rebuild();
    }

    public void rebuild() {
        clearWidgets();
        menu.linkerOpen = false;
        if (!pages.isEmpty()) pages.peek().init();
    }

    public void base(GuiGraphicsExtractor graphics, Identifier texture) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED, texture, leftPos, topPos, 0, 0, 256, 256, 256, 256);
    }

    @Override
    public void extractBackground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        if (!pages.isEmpty()) pages.peek().background(graphics, mouseX, mouseY, partialTick);
        else base(graphics, BASE);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {}

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        if (!pages.isEmpty()) pages.peek().foreground(graphics, mouseX, mouseY, partialTick);
        else if (menu.variableViewResult() instanceof Failure failure) {
            graphics.text(
                    font,
                    Component.translatable(
                            failure.error().translationKey(), failure.path().displayValue()),
                    leftPos + 8,
                    topPos + 8,
                    0xFFAA0000,
                    false);
        } else
            graphics.text(
                    font,
                    Component.translatable("gui.leafia.control_panel.loading"),
                    leftPos + 8,
                    topPos + 8,
                    0xFF777777,
                    false);
        if (saving)
            graphics.text(
                    font,
                    Component.translatable("gui.leafia.control_panel.saving"),
                    leftPos + 8,
                    topPos + 242,
                    0xFF777777,
                    false);
        else if (menu.editResult() instanceof Failure failure) {
            graphics.text(
                    font,
                    Component.translatable(
                            failure.error().translationKey(), failure.path().displayValue()),
                    leftPos + 8,
                    topPos + 242,
                    0xFFAA0000,
                    false);
        }
    }

    @Override
    protected void containerTick() {
        if (pages.isEmpty() && menu.initialized() && menu.editor != null) {
            pages.push(new PanelPlacementPage(this));
            rebuild();
        }
        if (saving && menu.editResult() != null) {
            if (menu.editResult().successful()) {
                closing = true;
                super.onClose();
                return;
            }
            saving = false;
            button(
                    "gui.leafia.control_panel.discard",
                    7,
                    235,
                    120,
                    20,
                    () -> {
                        closing = true;
                        super.onClose();
                    });
        }
        if (!pages.isEmpty()) pages.peek().tick();
    }

    @Override
    public void onClose() {
        if (closing || !menu.initialized() || menu.editor == null) {
            super.onClose();
            return;
        }
        if (saving) return;
        if (pages.stream().anyMatch(page -> !page.canClose())) return;
        for (PanelPage page : pages) page.close();
        menu.clearEditResult();
        saving = true;
        try {
            var edited = PanelEditTransaction.captureDefinition(panel(), Set.copyOf(resetPrograms));
            var request =
                    new ControlPanelEditPayload(
                            menu.blockEntity().getBlockPos(),
                            menu.containerId,
                            menu.sessionId(),
                            menu.revision(),
                            edited,
                            variableEdits());
            var failure = request.validationFailure();
            if (failure != null) {
                menu.acknowledge(failure);
                saving = false;
                return;
            }
            PacketWire.sendToServer(request);
        } catch (PanelFormatException invalid) {
            menu.acknowledge(invalid.outcome());
            saving = false;
        } catch (DataValueFormatException invalid) {
            menu.acknowledge(
                    new EditOutcome.Failure(
                            EditError.INVALID_VALUE, EditPath.of(EditPath.Field.VARIABLES)));
            saving = false;
        } catch (EndpointRefusalException refusal) {
            if (refusal.code() != ControlProblem.VM_STATE_BUDGET) throw refusal;
            menu.acknowledge(
                    new EditOutcome.Failure(
                            EditError.LIMIT_EXCEEDED, EditPath.of(EditPath.Field.VARIABLES)));
            saving = false;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (saving) return true;
        if (getChildAt(event.x(), event.y()).isPresent())
            return super.mouseClicked(event, doubleClick);
        return !pages.isEmpty() && pages.peek().mouseClicked(event, doubleClick)
                || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (saving) return true;
        return !pages.isEmpty() && pages.peek().mouseReleased(event) || super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (saving) return true;
        return !pages.isEmpty() && pages.peek().mouseDragged(event, dx, dy)
                || super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (saving) return true;
        return !pages.isEmpty() && pages.peek().mouseScrolled(x, y, dx, dy)
                || super.mouseScrolled(x, y, dx, dy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (saving) return true;
        if (!pages.isEmpty() && pages.peek().keyPressed(event)) return true;
        if (getFocused() instanceof EditBox box && box.canConsumeInput() && !event.isEscape())
            return box.keyPressed(event);
        if (minecraft.options.keyInventory.matches(event)) return true;
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (saving) return true;
        return !pages.isEmpty() && pages.peek().charTyped(event) || super.charTyped(event);
    }
}
