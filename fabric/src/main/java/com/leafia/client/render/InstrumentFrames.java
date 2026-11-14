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

package com.leafia.client.render;

import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import com.leafia.control.Control;
import com.leafia.control.ControlPanel;
import com.leafia.control.PanelGeometry;
import com.leafia.control.controls.RBMKDisplay;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4d;

public final class InstrumentFrames {
    private static final Map<ControlPanelBlockEntity, Scene> CACHE = new WeakHashMap<>();

    private InstrumentFrames() {}

    public static InstrumentCanvas.Frame current(ControlPanelBlockEntity entity) {
        var panel = entity.panel();
        var state = entity.getBlockState();
        var scene = CACHE.get(entity);
        if (scene == null || scene.panel.get() != panel || scene.state != state) {
            scene = new Scene(panel, state);
            CACHE.put(entity, scene);
        }
        return scene.update(panel, entity.clientRevision(), GameTime.ticks());
    }

    public static void clear() {
        CACHE.clear();
    }

    public static InstrumentCanvas.Frame capture(
            ControlPanel panel, BlockState state, boolean staticOnly) {
        var output = new InstrumentCanvas.Accumulator();
        var transform = PanelGeometry.instruments(panel, state);
        for (var control : panel.controls) {
            var canvas =
                    new InstrumentCanvas(position(transform, control), staticOnly, false, output);
            InstrumentDraws.draw(control, canvas);
        }
        return output.finish();
    }

    private static Matrix4d position(Matrix4d transform, Control control) {
        var size = control.getSize();
        return new Matrix4d(transform).translate((size[0] - 1) / 2, 0, (size[1] - 1) / 2);
    }

    private static final class Slot {
        final boolean remote;
        long revision = Long.MIN_VALUE;
        int firstOrder;
        InstrumentCanvas.Frame frame;

        Slot(Control control) {
            remote = control instanceof RBMKDisplay;
        }
    }

    private static final class Scene {
        final WeakReference<ControlPanel> panel;
        final BlockState state;
        final Matrix4d transform;
        final AABB fixedBounds;
        final Slot[] slots;
        final boolean remote;
        long clientRevision = Long.MIN_VALUE;
        long tick = Long.MIN_VALUE;
        InstrumentCanvas.Frame frame;

        Scene(ControlPanel panel, BlockState state) {
            this.panel = new WeakReference<>(panel);
            this.state = state;
            transform = PanelGeometry.instruments(panel, state);
            fixedBounds = capture(panel, state, true).bounds();
            slots = new Slot[panel.controls.size()];
            boolean hasRemote = false;
            for (var index = 0; index < slots.length; index++) {
                slots[index] = new Slot(panel.controls.get(index));
                hasRemote |= slots[index].remote;
            }
            remote = hasRemote;
        }

        InstrumentCanvas.Frame update(ControlPanel panel, long revision, long now) {
            if (frame != null && revision == clientRevision && (!remote || now == tick))
                return frame;
            int order = 0;
            boolean changed = frame == null;
            for (var index = 0; index < slots.length; index++) {
                var slot = slots[index];
                var control = panel.controls.get(index);
                long version = control.instrumentRevision();
                if (slot.frame == null || slot.revision != version || slot.remote && tick != now) {
                    var output = new InstrumentCanvas.Accumulator();
                    var canvas =
                            new InstrumentCanvas(position(transform, control), false, true, output);
                    canvas.startOrder(order);
                    InstrumentDraws.draw(control, canvas);
                    slot.frame = output.finish();
                    slot.revision = version;
                    slot.firstOrder = order;
                    changed = true;
                } else if (slot.firstOrder != order) {
                    slot.frame = rebase(slot.frame, order - slot.firstOrder);
                    slot.firstOrder = order;
                    changed = true;
                }
                order += slot.frame.meshes().size() + slot.frame.texts().size();
            }
            if (changed) frame = combine(slots, fixedBounds);
            clientRevision = revision;
            tick = now;
            return frame;
        }
    }

    private static InstrumentCanvas.Frame rebase(InstrumentCanvas.Frame frame, int offset) {
        var meshes = new ArrayList<InstrumentCanvas.Mesh>(frame.meshes().size());
        for (var mesh : frame.meshes())
            meshes.add(
                    new InstrumentCanvas.Mesh(
                            mesh.vertices(),
                            mesh.pose(),
                            mesh.surface(),
                            mesh.color(),
                            mesh.fixed(),
                            mesh.source(),
                            mesh.order() + offset));
        var texts = new ArrayList<InstrumentCanvas.Text>(frame.texts().size());
        for (var text : frame.texts())
            texts.add(
                    new InstrumentCanvas.Text(
                            text.text(),
                            text.pose(),
                            text.x(),
                            text.y(),
                            text.color(),
                            text.additive(),
                            text.fullBright(),
                            text.order() + offset));
        return new InstrumentCanvas.Frame(List.copyOf(meshes), List.copyOf(texts), frame.bounds());
    }

    private static InstrumentCanvas.Frame combine(Slot[] slots, AABB fixedBounds) {
        var meshes = new ArrayList<InstrumentCanvas.Mesh>();
        var texts = new ArrayList<InstrumentCanvas.Text>();
        double minX = fixedBounds.minX, minY = fixedBounds.minY, minZ = fixedBounds.minZ;
        double maxX = fixedBounds.maxX, maxY = fixedBounds.maxY, maxZ = fixedBounds.maxZ;
        for (var slot : slots) {
            meshes.addAll(slot.frame.meshes());
            texts.addAll(slot.frame.texts());
            var bounds = slot.frame.bounds();
            minX = Math.min(minX, bounds.minX);
            minY = Math.min(minY, bounds.minY);
            minZ = Math.min(minZ, bounds.minZ);
            maxX = Math.max(maxX, bounds.maxX);
            maxY = Math.max(maxY, bounds.maxY);
            maxZ = Math.max(maxZ, bounds.maxZ);
        }
        return new InstrumentCanvas.Frame(
                List.copyOf(meshes),
                List.copyOf(texts),
                new AABB(minX, minY, minZ, maxX, maxY, maxZ));
    }
}
