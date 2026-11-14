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

package com.leafia.client;

import com.hbm.blockentity.machine.rbmk.ColumnSnapshot;
import com.hbm.blockentity.machine.rbmk.RBMKBaseBlockEntity;
import com.hbm.blocks.machine.rbmk.RBMKBlock;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.leafia.client.render.InstrumentCanvas;
import com.leafia.control.controls.RBMKDisplay;
import com.leafia.control.graph.GraphControl;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class InstrumentProcedural {
    private record Color(int rgb) {
        float getRed() {
            return (rgb >> 16 & 255) / 255F;
        }

        float getGreen() {
            return (rgb >> 8 & 255) / 255F;
        }

        float getBlue() {
            return (rgb & 255) / 255F;
        }
    }

    public static void graph(GraphControl control, InstrumentCanvas c) {
        float width = control.getWidth(),
                height = control.getHeight(),
                textOffset = control.getTextOffset();
        int verticalLineSpan = control.getVerticalLineSpan(),
                horizontalLineDivision = control.getHorizontalLineDivision(),
                decimalLength = control.getDecimalLength();
        float red = control.getRed(), green = control.getGreen(), blue = control.getBlue();
        var skin = control.getSkin();
        float borderThickness = .1F;
        c.fixed(true);

        InstrumentCanvas.Font font = c.font();
        c.pushMatrix();
        c.translate(control.posX() - width / 2, 0.001, control.posY() - height / 2);

        c.texture(InstrumentCanvas.id("textures/solid.png"));
        {
            c.color(0.25f, 0.25f, 0.25f);
            c.startDrawingQuads();
            c.addVertexWithUV(-borderThickness, 0, height + borderThickness, 0, 1);
            c.addVertexWithUV(width + borderThickness, 0, height + borderThickness, 1, 1);
            c.addVertexWithUV(width + borderThickness, 0, -borderThickness, 1, 0);
            c.addVertexWithUV(-borderThickness, 0, -borderThickness, 0, 0);
        }
        c.draw();
        c.translate(0, 0.001, 0);
        c.clip(1, 0, 0, 0);
        c.clip(-1, 0, 0, width);
        c.clip(0, 0, 1, 0);
        c.clip(0, 0, -1, height);
        c.fixed(true);
        double minValue = c.staticOnly() ? 0 : control.getMinValue();
        double maxValue = c.staticOnly() ? 0 : control.getMaxValue();
        {
            Color bgColor = new Color(skin.bgColor);
            c.color(bgColor.getRed(), bgColor.getGreen(), bgColor.getBlue());
            c.startDrawingQuads();
            c.addVertexWithUV(0, 0, height, 0, 1);
            c.addVertexWithUV(width, 0, height, 1, 1);
            c.addVertexWithUV(width, 0, 0, 1, 0);
            c.addVertexWithUV(0, 0, 0, 0, 0);
            c.draw();
        }
        {
            c.translate(0, 0.001, 0);
            Color gridColor = new Color(skin.gridColor);
            c.color(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue());
            double thickness = 0.01;
            c.startDrawingQuads();
            for (int i = 0; i < control.getSegments(); i += verticalLineSpan) {
                double x = (control.getSegments() > 1 ? i / (control.getSegments() - 1d) : 0);
                double sc = (width - textOffset) / width;
                c.addVertexWithUV(x * width * sc - thickness, 0, height, 0, 1);
                c.addVertexWithUV(x * width * sc + thickness, 0, height, 1, 1);
                c.addVertexWithUV(x * width * sc + thickness, 0, 0, 1, 0);
                c.addVertexWithUV(x * width * sc - thickness, 0, 0, 0, 0);
            }
            c.draw();
            if (horizontalLineDivision > 0) {
                for (int i = 0; i <= horizontalLineDivision; i++) {
                    c.startDrawingQuads();
                    double y = i / (double) horizontalLineDivision;
                    c.addVertexWithUV(0, 0, y * height + thickness, 0, 1);
                    c.addVertexWithUV(width - textOffset, 0, y * height + thickness, 1, 1);
                    c.addVertexWithUV(width - textOffset, 0, y * height - thickness, 1, 0);
                    c.addVertexWithUV(0, 0, y * height - thickness, 0, 0);
                    c.draw();
                    double value = maxValue + (minValue - maxValue) / horizontalLineDivision * i;
                    c.pushMatrix();
                    c.translate(width - textOffset, 0, y * height);
                    c.scale(0.02);
                    c.rotate(90, 1, 0, 0);
                    int ypos = -7 / 2;
                    if (i == 0) ypos = 0;
                    if (i == horizontalLineDivision) ypos = -7;
                    font.drawString(
                            String.format("%01." + decimalLength + "f", value),
                            1,
                            ypos,
                            skin.textColor);
                    c.color(gridColor.getRed(), gridColor.getGreen(), gridColor.getBlue());
                    c.popMatrix();
                    c.texture(InstrumentCanvas.id("textures/solid.png"));
                }
            }
        }
        if (!c.staticOnly()) {
            c.translate(0, 0.001, 0);
            c.fixed(false);
            c.color(red / 255, green / 255, blue / 255);
            if (skin.emissive) {
                c.fullBright(true);
                c.disableLighting();
            }
            double thickness = 0.05;
            c.startDrawingQuads();
            double sc = (width - textOffset) / width;
            double x0 = -1;
            double y0 = -1;
            double delta0 = 0;
            double value0 = 0;
            double spacing = (control.sampleCount() > 1 ? 1 / (control.sampleCount() - 1d) : 0);
            double upperPointX = 0;
            double upperPointY = 0;
            double lowerPointX = 0;
            double lowerPointY = 0;
            boolean hasPreviousSegment = false;
            for (int i = 0; i < control.sampleCount(); i++) {
                double x = spacing * i;
                double y = control.scaleValue(control.sample(i));
                if (!Double.isFinite(minValue)
                        || !Double.isFinite(maxValue)
                        || !Double.isFinite(control.sample(i))
                        || !Double.isFinite(y)) {
                    x0 = -1;
                    delta0 = 0;
                    value0 = 0;
                    hasPreviousSegment = false;
                    continue;
                }
                double x1 = x * width;
                double y1 = height * (1 - y);
                double delta1 = control.scaleValue(control.sample(i)) - value0;
                if (x0 < 0) delta1 = 0;
                if (x0 >= 0) {
                    double ang1 = Math.atan2(delta1, spacing);
                    double up = ang1 + Math.PI / 2;
                    double upX = Math.cos(up) * thickness;
                    double upY = -Math.sin(up) * thickness;
                    {
                        if (hasPreviousSegment && delta1 > delta0) {
                            c.addVertexWithUV(x0 * sc, 0, y0, 0, 1);
                            c.addVertexWithUV(lowerPointX, 0, lowerPointY, 1, 1);
                            c.addVertexWithUV(x0 * sc - upX, 0, y0 - upY, 1, 0);
                            c.addVertexWithUV(x0 * sc, 0, y0, 0, 0);
                        } else if (hasPreviousSegment && delta1 < delta0) {
                            c.addVertexWithUV(x0 * sc, 0, y0, 0, 1);
                            c.addVertexWithUV(x0 * sc + upX, 0, y0 + upY, 1, 1);
                            c.addVertexWithUV(upperPointX, 0, upperPointY, 1, 0);
                            c.addVertexWithUV(x0 * sc, 0, y0, 0, 0);
                        }
                    }
                    {
                        c.addVertexWithUV(x0 * sc - upX, 0, y0 - upY, 0, 1);

                        c.addVertexWithUV(x1 * sc - upX, 0, y1 - upY, 1, 1);
                        c.addVertexWithUV(x1 * sc + upX, 0, y1 + upY, 1, 0);
                        lowerPointX = x1 * sc - upX;
                        lowerPointY = y1 - upY;
                        upperPointX = x1 * sc + upX;
                        upperPointY = y1 + upY;

                        c.addVertexWithUV(x0 * sc + upX, 0, y0 + upY, 0, 0);
                    }
                    hasPreviousSegment = true;
                }
                delta0 = delta1;
                value0 = control.scaleValue(control.sample(i));
                x0 = x1;
                y0 = y1;
            }
            c.draw();
            c.fullBright(false);
            c.enableLighting();
        }

        c.color(1, 1, 1);
        c.popMatrix();

        c.clearClip();
    }

    public static void rbmk(RBMKDisplay control, InstrumentCanvas c) {
        c.fixed(true);
        c.pushMatrix();
        c.translate(control.posX(), .005, control.posY());
        c.texture(InstrumentCanvas.id("textures/_integrated/control_panel/instruments/rbmk.png"));
        double w = control.width() / 2D,
                h = control.height() / 2D,
                u = control.offsetU / 2D,
                v = control.offsetV / 2D;
        c.startDrawingQuads();
        c.addVertexWithUV(-w, 0, h, u, h + v);
        c.addVertexWithUV(w, 0, h, w + u, h + v);
        c.addVertexWithUV(w, 0, -h, w + u, v);
        c.addVertexWithUV(-w, 0, -h, u, v);
        c.draw();
        if (c.staticOnly()) {
            c.popMatrix();
            return;
        }
        c.fixed(false);
        c.translate(0, .005, 0);
        String error =
                control.taggedLinks.isEmpty()
                        ? "control.leafia.rbmk_not_linked"
                        : control.taggedLinks.size() > 1 ? "control.leafia.rbmk_single_link" : null;
        if (error != null) {
            c.rotate(90, 1, 0, 0);
            c.scale(.1);
            var font = c.font();
            String[] lines = Component.translatable(error).getString().split("\n");
            for (int i = 0; i < lines.length; i++)
                font.drawString(
                        lines[i],
                        -font.getStringWidth(lines[i]) / 2,
                        (int) (-(lines.length - 1) + i) * 11,
                        0xFFFFFF);
        } else {
            Level world = control.panel.parent.getControlWorld();
            BlockPos center = control.taggedLinks.values().iterator().next();
            Direction facing =
                    world.getBlockState(control.panel.parent.getControlPos())
                            .getValue(BlockStateProperties.HORIZONTAL_FACING)
                            .getOpposite();
            c.scale(8);
            c.rotate(90, 0, 1, 0);
            c.rotate(90, 0, 0, 1);
            c.disableTexture2D();
            float startX = -(control.width() - 1) / 2F, startY = -(control.height() - 1) / 2F;
            int sx = (int) Math.floor(startX), sy = (int) Math.floor(startY);
            for (int x = 0; x < control.width(); x++)
                for (int y = 0; y < control.height(); y++) {
                    BlockPos pos =
                            center.relative(facing, -sy - y)
                                    .relative(facing.getClockWise(), sx + x);
                    var chunk =
                            world.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
                    if (chunk == null) continue;
                    var state = chunk.getBlockState(pos);
                    if (!(state.getBlock() instanceof RBMKBlock)) continue;
                    BlockPos core = MultiblockSurface.coreOfAny(world, pos, state);
                    if (core != null
                            && chunk.getBlockEntities().get(core)
                                    instanceof RBMKBaseBlockEntity rbmk)
                        column(c, rbmk.getConsoleData(), (startY + y) * .125, (startX + x) * .125);
                }
            c.enableTexture2D();
        }
        c.popMatrix();
    }

    private static void column(InstrumentCanvas c, ColumnSnapshot column, double y, double z) {
        float r = 1, g = 1, b = 1;
        if (column instanceof ColumnSnapshot.Control control && control.dye >= 0) {
            switch (control.dye) {
                case 0 -> {
                    g = 0;
                    b = 0;
                }
                case 1 -> b = 0;
                case 2 -> {
                    r = 0;
                    g = .5F;
                    b = 0;
                }
                case 3 -> {
                    r = 0;
                    g = 0;
                }
                case 4 -> {
                    r = .5F;
                    g = 0;
                }
            }
        } else {
            double heat =
                    column.heatCeiling > 0 ? Math.min(column.heat / column.heatCeiling, 1) : 0;
            r = (float) (.65 + .35 * heat);
            g = .65F;
            b = .65F;
        }
        c.color(r, g, b);
        double w = .0625 * .75;
        c.startDrawingQuads();
        c.addVertexWithUV(0, y + w, z - w, 0, 0);
        c.addVertexWithUV(0, y + w, z + w, 0, 0);
        c.addVertexWithUV(0, y - w, z + w, 0, 0);
        c.addVertexWithUV(0, y - w, z - w, 0, 0);
        c.draw();
        switch (column.type()) {
            case FUEL, FUEL_SIM ->
                    dot(
                            c,
                            .01,
                            y,
                            z,
                            0,
                            .25F + (float) (((ColumnSnapshot.Fuel) column).enrichment * .75),
                            0);
            case CONTROL -> {
                float level = (float) ((ColumnSnapshot.Control) column).extraction;
                dot(c, .01, y, z, level, level, 0);
            }
            case CONTROL_AUTO -> {
                float level = (float) ((ColumnSnapshot.Control) column).extraction;
                dot(c, .01, y, z, level, 0, level);
            }
            default -> {}
        }
    }

    private static void dot(
            InstrumentCanvas c, double x, double y, double z, float r, float g, float b) {
        double w = .03125, e = .022097;
        c.color(r, g, b);
        c.startDrawingQuads();
        c.addVertexWithUV(x, y + w, z, 0, 0);
        c.addVertexWithUV(x, y + e, z + e, 0, 0);
        c.addVertexWithUV(x, y, z + w, 0, 0);
        c.addVertexWithUV(x, y - e, z + e, 0, 0);
        c.addVertexWithUV(x, y + e, z - e, 0, 0);
        c.addVertexWithUV(x, y + w, z, 0, 0);
        c.addVertexWithUV(x, y - e, z - e, 0, 0);
        c.addVertexWithUV(x, y, z - w, 0, 0);
        c.addVertexWithUV(x, y + w, z, 0, 0);
        c.addVertexWithUV(x, y - e, z + e, 0, 0);
        c.addVertexWithUV(x, y - w, z, 0, 0);
        c.addVertexWithUV(x, y - e, z - e, 0, 0);
        c.draw();
    }
}
