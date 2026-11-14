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

import com.leafia.client.InstrumentScaleLayouts;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4d;

final class InstrumentRecipe {
    enum Face {
        DEFAULT,
        CONTROL,
        UNICODE
    }

    private record Plane(double x, double y, double z, double w) {}

    record Clip(Matrix4d basis, List<Plane> planes) {
        Clip {
            basis = new Matrix4d(basis);
            planes = List.copyOf(planes);
        }
    }

    private sealed interface Command {
        Matrix4d pose();

        InstrumentCanvas.Surface material();

        int argb();

        boolean fixed();

        Clip clip();
    }

    private record Part(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int argb,
            boolean fixed,
            Clip clip,
            Identifier model,
            String member)
            implements Command {}

    private record Except(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int argb,
            boolean fixed,
            Clip clip,
            Identifier model,
            Set<String> excluded)
            implements Command {}

    private record Geometry(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int argb,
            boolean fixed,
            Clip clip,
            float[] vertices)
            implements Command {}

    private record Text(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int argb,
            boolean fixed,
            Clip clip,
            Face face,
            String value,
            float x,
            float y,
            int wrapWidth)
            implements Command {}

    private final Matrix4d basis;
    private final boolean staticOnly;
    private final InstrumentCanvas.Font font;
    private final boolean defaultUnicode;
    private final List<Command> commands = new ArrayList<>();

    InstrumentRecipe(InstrumentCanvas canvas) {
        basis = canvas.basis();
        staticOnly = canvas.staticOnly();
        font = canvas.font();
        defaultUnicode = font.getUnicodeFlag();
    }

    Matrix4d basis() {
        return new Matrix4d(basis);
    }

    boolean staticOnly() {
        return staticOnly;
    }

    int width(String value, Face face) {
        font.setUnicodeFlag(unicode(face));
        return font.getStringWidth(value);
    }

    private boolean unicode(Face face) {
        return switch (face) {
            case DEFAULT -> defaultUnicode;
            case CONTROL -> false;
            case UNICODE -> true;
        };
    }

    static Clip rectangle(
            Matrix4d basis, float left, float top, float right, float bottom, boolean xz) {
        return new Clip(
                basis,
                List.of(
                        new Plane(1, 0, 0, -left),
                        new Plane(-1, 0, 0, right),
                        new Plane(0, xz ? 0 : 1, xz ? 1 : 0, -top),
                        new Plane(0, xz ? 0 : -1, xz ? -1 : 0, bottom)));
    }

    static Clip above(Matrix4d basis) {
        return new Clip(basis, List.of(new Plane(0, 1, 0, 0)));
    }

    void part(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int argb,
            boolean fixed,
            Identifier model,
            String member) {
        part(pose, material, argb, fixed, null, model, member);
    }

    void part(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int argb,
            boolean fixed,
            Clip clip,
            Identifier model,
            String member) {
        commands.add(new Part(new Matrix4d(pose), material, argb, fixed, clip, model, member));
    }

    void parts(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int argb,
            boolean fixed,
            Identifier model,
            String... members) {
        for (var member : members) part(pose, material, argb, fixed, model, member);
    }

    void except(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int argb,
            Identifier model,
            String member) {
        commands.add(
                new Except(new Matrix4d(pose), material, argb, true, null, model, Set.of(member)));
    }

    void quad(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            int argb,
            boolean fixed,
            Clip clip,
            double... vertices) {
        if (vertices.length != 20)
            throw new IllegalArgumentException("An instrument quad needs four position/UV tuples");
        var interleaved = new float[32];
        for (int vertex = 0; vertex < 4; vertex++) {
            for (int component = 0; component < 5; component++)
                interleaved[vertex * 8 + component] = (float) vertices[vertex * 5 + component];
            interleaved[vertex * 8 + 7] = 1;
        }
        commands.add(new Geometry(new Matrix4d(pose), material, argb, fixed, clip, interleaved));
    }

    void fan(Matrix4d pose, InstrumentCanvas.Surface material, int argb, double... vertices) {
        for (int vertex = 1; vertex + 1 < vertices.length / 5; vertex++) {
            var quad = new double[20];
            int[] corners = {0, vertex, vertex + 1, vertex + 1};
            for (int corner = 0; corner < 4; corner++)
                System.arraycopy(vertices, corners[corner] * 5, quad, corner * 5, 5);
            quad(pose, material, argb, false, null, quad);
        }
    }

    void text(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            Clip clip,
            Face face,
            String value,
            float x,
            float y,
            int color) {
        commands.add(
                new Text(new Matrix4d(pose), material, color, false, clip, face, value, x, y, 0));
    }

    void wrapped(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            String value,
            int x,
            int y,
            int width,
            int color) {
        commands.add(
                new Text(
                        new Matrix4d(pose),
                        material,
                        color,
                        false,
                        null,
                        Face.DEFAULT,
                        value,
                        x,
                        y,
                        width));
    }

    void labels(
            Matrix4d pose,
            InstrumentCanvas.Surface material,
            List<InstrumentScaleLayouts.Label> labels,
            int color) {
        for (var label : labels)
            text(pose, material, null, Face.DEFAULT, label.value(), label.x(), label.y(), color);
    }

    void emit(InstrumentCanvas canvas) {
        for (var command : commands) {
            canvas.paint(command.pose(), command.material(), command.argb(), command.fixed());
            var clip = command.clip();
            if (clip != null)
                for (var plane : clip.planes())
                    canvas.clipAt(clip.basis(), plane.x(), plane.y(), plane.z(), plane.w());
            switch (command) {
                case Part part -> canvas.part(part.model(), part.member());
                case Except except -> canvas.except(except.model(), except.excluded());
                case Geometry geometry -> canvas.geometry(geometry.vertices());
                case Text text -> {
                    font.setUnicodeFlag(unicode(text.face()));
                    if (text.wrapWidth() == 0)
                        font.drawString(text.value(), text.x(), text.y(), text.argb(), false);
                    else
                        font.drawSplitString(
                                text.value(),
                                (int) text.x(),
                                (int) text.y(),
                                text.wrapWidth(),
                                text.argb());
                }
            }
        }
        font.setUnicodeFlag(defaultUnicode);
    }
}
