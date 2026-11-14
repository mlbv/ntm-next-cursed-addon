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

import com.hbm.client.render.flywheel.WorldText;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.InstancerProvider;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.util.OverlayTexture;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class ElevatorInstances {
    private record Draw(Model model, TransformedInstance instance, Matrix4f pose, boolean unlit) {}

    private final InstancerProvider instancers;
    private final ArrayList<Draw> draws = new ArrayList<>();
    private final ArrayList<WorldText> labels = new ArrayList<>();
    private final Matrix4f world = new Matrix4f();
    private int lastLight = Integer.MIN_VALUE;
    private boolean hidden;

    public ElevatorInstances(InstancerProvider instancers) {
        this.instancers = instancers;
    }

    public void write(ElevatorFrame frame, Matrix4fc parent, int light) {
        int count = 0;
        for (var draw : frame.draws()) {
            var model = ElevatorMeshes.model(draw.key());
            Draw value;
            if (count < draws.size() && draws.get(count).model() != model) {
                draws.get(count).instance().delete();
                draws.set(count, create(model, draw.key().unlit()));
            } else if (count == draws.size()) draws.add(create(model, draw.key().unlit()));
            value = draws.get(count++);
            world.set(parent).mul(draw.pose());
            if (hidden || !value.pose().equals(world) || light != lastLight) {
                value.pose().set(world);
                value.instance().setVisible(true);
                value.instance().setTransform(world);
                value.instance().colorArgb(draw.color());
                value.instance().light(value.unlit() ? LightCoordsUtil.FULL_BRIGHT : light);
                value.instance().overlay(OverlayTexture.NO_OVERLAY);
                value.instance().setChanged();
            }
        }
        while (draws.size() > count) draws.removeLast().instance().delete();
        syncLabels(frame);
        count = 0;
        for (var label : frame.labels()) {
            var text = labels.get(count++);
            text.setVisible(true);
            var origin = new Matrix4f(parent).mul(label.pose());
            text.write((width, out) -> ElevatorPoses.labelWidth(out.set(origin), width));
        }
        hidden = false;
        lastLight = light;
    }

    private void syncLabels(ElevatorFrame frame) {
        int count = 0;
        for (var label : frame.labels()) {
            if (count == labels.size())
                labels.add(new WorldText(instancers, WorldText.Style.NORMAL, false));
            labels.get(count++).set(label.text(), 0, 3, -1);
        }
        while (labels.size() > count) labels.removeLast().delete();
    }

    public AABB bounds(ElevatorFrame frame, Matrix4fc parent) {
        syncLabels(frame);
        var bounds = frame.bounds().move(parent.m30(), parent.m31(), parent.m32());
        int index = 0;
        for (var label : frame.labels()) {
            var text = labels.get(index++);
            var origin = new Matrix4f(parent).mul(label.pose());
            var textPose = new Matrix4f();
            text.write(
                    (width, out) -> {
                        ElevatorPoses.labelWidth(out.set(origin), width);
                        textPose.set(out);
                    });
            var glyphs = text.bounds(textPose);
            if (glyphs != null) bounds = bounds.minmax(glyphs);
        }
        return bounds;
    }

    private Draw create(Model model, boolean unlit) {
        return new Draw(
                model,
                instancers.instancer(InstanceTypes.TRANSFORMED, model).createInstance(),
                new Matrix4f().zero(),
                unlit);
    }

    public void collect(Consumer<Instance> output) {
        for (var draw : draws) if (!draw.unlit()) output.accept(draw.instance());
    }

    public void hide() {
        hidden = true;
        for (var draw : draws) draw.instance().setVisible(false);
        for (var label : labels) label.setVisible(false);
    }

    public void delete() {
        for (var draw : draws) draw.instance().delete();
        for (var label : labels) label.delete();
        draws.clear();
        labels.clear();
    }
}
