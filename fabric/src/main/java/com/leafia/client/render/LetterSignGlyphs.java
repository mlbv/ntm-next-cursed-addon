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

import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class LetterSignGlyphs {
    private static final FontDescription.Resource FONT =
            new FontDescription.Resource(Identifier.parse("leafia:letter_sign"));
    private static volatile Metrics[] metrics = new Metrics[36];

    private LetterSignGlyphs() {}

    public static Component text(String letter) {
        return Component.literal(letter).withStyle(style -> style.withFont(FONT));
    }

    private static int index(String letter) {
        char glyph = letter.charAt(0);
        return glyph >= 'A' ? 10 + glyph - 'A' : glyph - '0';
    }

    public static int width(String letter) {
        return metrics[index(letter)].width();
    }

    public static void reload() {
        var font = Minecraft.getInstance().font;
        var next = new Metrics[36];
        for (char value : "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray()) {
            String letter = Character.toString(value);
            var glyph = text(letter);
            var corners = new ArrayList<Vector3fc>();
            font.prepareText(glyph.getVisualOrderText(), 0, 0, -1, false, false, 0)
                    .visit(
                            new Font.GlyphVisitor() {
                                @Override
                                public void acceptRenderable(TextRenderable rendered) {
                                    corners.add(new Vector3f(rendered.left(), rendered.top(), 0));
                                    corners.add(new Vector3f(rendered.right(), rendered.top(), 0));
                                    corners.add(
                                            new Vector3f(rendered.right(), rendered.bottom(), 0));
                                    corners.add(
                                            new Vector3f(rendered.left(), rendered.bottom(), 0));
                                }
                            });
            next[index(letter)] = new Metrics(font.width(glyph), corners.toArray(Vector3fc[]::new));
        }
        metrics = next;
    }

    public static void extents(Component text, Matrix4fc pose, Consumer<Vector3fc> output) {
        for (var corner : metrics[index(text.getString())].corners())
            output.accept(pose.transformPosition(new Vector3f(corner)));
    }

    public static AABB bounds(Component text, Matrix4fc first, Matrix4fc second) {
        double[] values = {
            Double.POSITIVE_INFINITY,
            Double.POSITIVE_INFINITY,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY,
            Double.NEGATIVE_INFINITY,
            Double.NEGATIVE_INFINITY
        };
        Consumer<Vector3fc> add =
                point -> {
                    values[0] = Math.min(values[0], point.x());
                    values[1] = Math.min(values[1], point.y());
                    values[2] = Math.min(values[2], point.z());
                    values[3] = Math.max(values[3], point.x());
                    values[4] = Math.max(values[4], point.y());
                    values[5] = Math.max(values[5], point.z());
                };
        extents(text, first, add);
        extents(text, second, add);
        return new AABB(values[0], values[1], values[2], values[3], values[4], values[5]);
    }

    private record Metrics(int width, Vector3fc[] corners) {}
}
