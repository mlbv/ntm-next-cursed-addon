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

import java.util.ArrayList;
import java.util.List;

public final class LeafiaFuelBrush {
    enum Face {
        NORMAL,
        BEHIND,
        LEFT,
        TOP,
        RIGHT,
        BOTTOM
    }

    class Brush {
        final double PIX = 0.0625;
        BufferBuilder buf;
        TextureAtlasSprite texture;
        int pL = 0;
        int pD = 0;
        int pR = 0;
        int pU = 0;
        int bL = 0;
        int bD = 0;
        int bR = 0;
        int bU = 0;
        boolean drawingRod = true;

        Brush(BufferBuilder buf, TextureAtlasSprite texture) {
            this.buf = buf;
            this.texture = texture;
        }

        void set(int x, int y, int w, int h) {
            if (!drawingRod) y--;
            pL = x;
            pU = y;
            pR = x + w;
            pD = y + h;
            if (drawingRod) {
                if (pU > 10) pU--;
                else pU++;
                if (pD > 10) pD--;
                else pD++;
            }
        }

        void setBrush(int x, int y, int w, int h) {
            bL = x;
            bU = y;
            bR = x + w;
            bD = y + h;
        }

        void updateBrush() {
            bL = pL;
            bU = pU;
            bR = pR;
            bD = pD;
            if (!drawingRod) {
                bU++;
                bD++;
            }
        }

        double pix(int p) {
            return p * PIX;
        }

        void addVertex(int vx, int vy, float tx, float ty, float z) {
            buf.pos(vx * PIX, (16 - vy) * PIX, (z / 2 - 0.5) * PIX).tex(tx, ty).endVertex();
        }

        void paint(Face face) {
            float texL = 0;
            float texR = 0;
            float texD = 0;
            float texU = 0;
            switch (face) {
                case NORMAL:
                    texL = texture.getInterpolatedU(bL);
                    texR = texture.getInterpolatedU(bR);
                    texU = texture.getInterpolatedV(bU);
                    texD = texture.getInterpolatedV(bD);

                    addVertex(pL, pD, texL, texD, 1);
                    addVertex(pR, pD, texR, texD, 1);
                    addVertex(pR, pU, texR, texU, 1);
                    addVertex(pL, pU, texL, texU, 1);
                    break;
                case BEHIND:
                    texL = texture.getInterpolatedU(bL);
                    texR = texture.getInterpolatedU(bR);
                    texU = texture.getInterpolatedV(bU);
                    texD = texture.getInterpolatedV(bD);

                    addVertex(pR, pD, texR, texD, -1);
                    addVertex(pL, pD, texL, texD, -1);
                    addVertex(pL, pU, texL, texU, -1);
                    addVertex(pR, pU, texR, texU, -1);
                    break;
                case TOP:
                    texL = texture.getInterpolatedU(bL);
                    texR = texture.getInterpolatedU(bR);
                    texU = texture.getInterpolatedV(bU);
                    texD = texture.getInterpolatedV(bU + 1);

                    addVertex(pL, pU, texL, texD, 1);
                    addVertex(pR, pU, texR, texD, 1);
                    addVertex(pR, pU, texR, texU, -1);
                    addVertex(pL, pU, texL, texU, -1);
                    break;
                case BOTTOM:
                    texL = texture.getInterpolatedU(bL);
                    texR = texture.getInterpolatedU(bR);
                    texU = texture.getInterpolatedV(bD - 1);
                    texD = texture.getInterpolatedV(bD);

                    addVertex(pL, pD, texL, texD, -1);
                    addVertex(pR, pD, texR, texD, -1);
                    addVertex(pR, pD, texR, texU, 1);
                    addVertex(pL, pD, texL, texU, 1);
                    break;
                case LEFT:
                    texL = texture.getInterpolatedU(bL);
                    texR = texture.getInterpolatedU(bL + 1);
                    texU = texture.getInterpolatedV(bU);
                    texD = texture.getInterpolatedV(bD);

                    addVertex(pL, pD, texL, texD, -1);
                    addVertex(pL, pD, texR, texD, 1);
                    addVertex(pL, pU, texR, texU, 1);
                    addVertex(pL, pU, texL, texU, -1);
                    break;
                case RIGHT:
                    texL = texture.getInterpolatedU(bR - 1);
                    texR = texture.getInterpolatedU(bR);
                    texU = texture.getInterpolatedV(bU);
                    texD = texture.getInterpolatedV(bD);

                    addVertex(pR, pD, texL, texD, 1);
                    addVertex(pR, pD, texR, texD, -1);
                    addVertex(pR, pU, texR, texU, -1);
                    addVertex(pR, pU, texL, texU, 1);
                    break;
            }
        }
    }

    public static float[] create(String appearance, String purity) {
        List<double[]> vertices =
                new LeafiaFuelBrush().draw(ItemType.valueOf(appearance), Purity.valueOf(purity));
        float[] result = new float[vertices.size() * 8];
        for (int i = 0; i < vertices.size(); i++) {
            double[] vertex = vertices.get(i);
            int at = i * 8;
            for (int j = 0; j < 5; j++) result[at + j] = (float) vertex[j];
            result[at + 2] += .53125F;
            result[at + 7] = 1;
        }
        return result;
    }

    enum ItemType {
        VOID,
        BILLET,
        BONEMEAL,
        DEPLETED
    }

    enum Purity {
        RAW,
        ISOTOPE,
        FUEL,
        SOURCE,
        BREEDER,
        UNSTABLE
    }

    record Rod(Purity purity) {}

    static class TextureAtlasSprite {
        float getInterpolatedU(double u) {
            return (float) (u / 16);
        }

        float getInterpolatedV(double v) {
            return (float) (v / 16);
        }
    }

    static class BufferBuilder {
        final List<double[]> vertices = new ArrayList<>();
        double x, y, z;
        float u, v;

        BufferBuilder pos(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
            return this;
        }

        BufferBuilder tex(float u, float v) {
            this.u = u;
            this.v = v;
            return this;
        }

        void endVertex() {
            vertices.add(new double[] {x, y, z, u, v});
        }
    }

    private List<double[]> draw(ItemType type, Purity purity) {
        Rod rod = new Rod(purity);
        TextureAtlasSprite submodelTex = new TextureAtlasSprite();
        BufferBuilder buf = new BufferBuilder();
        Brush brush = new Brush(buf, submodelTex);
        if (true) {

            switch (type) {
                case BILLET:
                    brush.setBrush(7, 3, 2, 1);
                    break;
                case BONEMEAL:
                    brush.setBrush(9, 7, 1, 1);
                    break;
                case DEPLETED:
                    brush.setBrush(7, 1, 2, 1);
                    break;
            }
            brush.set(7, 0, 2, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.paint(Face.TOP);
            brush.paint(Face.LEFT);
            brush.paint(Face.RIGHT);
            switch (type) {
                case BILLET:
                    brush.setBrush(4, 4, 1, 1);
                    break;
                case DEPLETED:
                    brush.setBrush(5, 2, 1, 1);
                    break;
            }
            brush.set(6, 1, 1, 3);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.paint(Face.TOP);
            brush.pD -= 1;
            brush.paint(Face.LEFT);
            switch (type) {
                case BILLET:
                    brush.setBrush(11, 4, 1, 1);
                    break;
            }
            brush.set(9, 1, 1, 3);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.paint(Face.TOP);
            brush.pD -= 1;
            brush.paint(Face.RIGHT);
            switch (type) {
                case BILLET:
                    brush.setBrush(2, 7, 1, 1);
                    break;
            }
            brush.set(6, 7, 1, 5);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.pD -= 1;
            brush.paint(Face.LEFT);
            switch (type) {
                case BILLET:
                    brush.setBrush(13, 7, 1, 1);
                    break;
            }
            brush.set(9, 8, 1, 4);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.pD -= 1;
            brush.paint(Face.RIGHT);
            switch (type) {
                case BILLET:
                    brush.setBrush(3, 10, 1, 1);
                    break;
                case BONEMEAL:
                    brush.setBrush(10, 7, 1, 1);
                    break;
                case DEPLETED:
                    brush.setBrush(5, 13, 1, 1);
                    break;
            }
            brush.set(6, 6, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.paint(Face.LEFT);
            switch (type) {
                case BILLET:
                    brush.setBrush(12, 10, 1, 1);
                    break;
            }
            brush.set(9, 6, 1, 2);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.paint(Face.RIGHT);
            switch (type) {
                case BILLET:
                    brush.setBrush(7, 12, 2, 1);
                    break;
            }
            brush.set(7, 15, 2, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.paint(Face.BOTTOM);
            brush.paint(Face.LEFT);
            brush.paint(Face.RIGHT);
            switch (type) {
                case BILLET:
                    brush.setBrush(4, 11, 1, 1);
                    break;
            }
            brush.set(6, 14, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.paint(Face.BOTTOM);
            brush.paint(Face.LEFT);
            switch (type) {
                case BILLET:
                    brush.setBrush(11, 11, 1, 1);
                    break;
            }
            brush.set(9, 14, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.paint(Face.BOTTOM);
            brush.paint(Face.RIGHT);

            switch (type) {
                case BILLET:
                    brush.setBrush(3, 8, 1, 1);
                    break;
                case BONEMEAL:
                    brush.setBrush(7, 6, 1, 1);
                    break;
                case DEPLETED:
                    brush.setBrush(7, 3, 1, 1);
                    break;
            }
            brush.set(7, 1, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            switch (type) {
                case BILLET:
                    brush.setBrush(4, 9, 1, 1);
                    break;
            }
            brush.set(7, 3, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            switch (type) {
                case BILLET:
                    brush.setBrush(6, 10, 1, 1);
                    break;
            }
            brush.set(7, 7, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            switch (type) {
                case BILLET:
                    brush.setBrush(7, 10, 1, 1);
                    break;
            }
            brush.set(7, 11, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);

            switch (type) {
                case BILLET:
                    brush.setBrush(4, 7, 1, 1);
                    break;
                case BONEMEAL:
                    brush.setBrush(7, 7, 1, 1);
                    break;
                case DEPLETED:
                    brush.setBrush(6, 3, 1, 1);
                    break;
            }
            brush.set(8, 1, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.set(7, 2, 2, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            switch (type) {
                case BILLET:
                    brush.setBrush(4, 8, 1, 1);
                    break;
            }
            brush.set(7, 6, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            switch (type) {
                case BILLET:
                    brush.setBrush(8, 6, 1, 1);
                    break;
            }
            brush.set(8, 7, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.set(7, 8, 1, 3);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            brush.set(7, 14, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);

            switch (type) {
                case BILLET:
                    brush.setBrush(9, 6, 1, 1);
                    break;
            }
            brush.set(8, 11, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);

            switch (type) {
                case BILLET:
                    brush.setBrush(5, 10, 1, 1);
                    break;
                case BONEMEAL:
                    brush.setBrush(8, 7, 1, 1);
                    break;
                case DEPLETED:
                    brush.setBrush(5, 3, 1, 1);
                    break;
            }
            brush.set(8, 3, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            switch (type) {
                case BILLET:
                    brush.setBrush(6, 11, 1, 1);
                    break;
            }
            brush.set(8, 6, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            switch (type) {
                case BILLET:
                    brush.setBrush(11, 5, 1, 1);
                    break;
            }
            brush.set(8, 8, 1, 3);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
            switch (type) {
                case BILLET:
                    brush.setBrush(6, 7, 1, 1);
                    break;
            }
            brush.set(8, 14, 1, 1);
            brush.paint(Face.NORMAL);
            brush.paint(Face.BEHIND);
        }
        brush.drawingRod = false;
        switch (rod.purity) {
            case RAW:
                {
                    break;
                }
            case ISOTOPE:
                {
                    brush.set(1, 12, 3, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.TOP);
                    brush.paint(Face.RIGHT);
                    brush.paint(Face.LEFT);
                    brush.pR -= 2;
                    brush.updateBrush();
                    brush.paint(Face.BOTTOM);
                    brush.pR += 2;
                    brush.pL += 2;
                    brush.updateBrush();
                    brush.paint(Face.BOTTOM);

                    brush.set(1, 15, 3, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.BOTTOM);
                    brush.paint(Face.RIGHT);
                    brush.paint(Face.LEFT);
                    brush.pR -= 2;
                    brush.updateBrush();
                    brush.paint(Face.TOP);
                    brush.pR += 2;
                    brush.pL += 2;
                    brush.updateBrush();
                    brush.paint(Face.TOP);

                    brush.set(2, 13, 1, 2);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.LEFT);
                    brush.paint(Face.RIGHT);
                    break;
                }
            case FUEL:
                {
                    brush.set(1, 12, 3, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.TOP);
                    brush.paint(Face.RIGHT);
                    brush.pL += 1;
                    brush.updateBrush();
                    brush.paint(Face.BOTTOM);

                    brush.set(1, 12, 1, 4);
                    brush.updateBrush();
                    brush.paint(Face.LEFT);
                    brush.paint(Face.BOTTOM);
                    brush.pU += 1;
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.pD -= 2;
                    brush.updateBrush();
                    brush.paint(Face.RIGHT);
                    brush.pU += 2;
                    brush.pD += 2;
                    brush.updateBrush();
                    brush.paint(Face.RIGHT);

                    brush.set(2, 14, 1, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.RIGHT);
                    brush.paint(Face.TOP);
                    brush.paint(Face.BOTTOM);
                    break;
                }
            case SOURCE:
                {
                    brush.set(1, 12, 3, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.TOP);
                    brush.paint(Face.RIGHT);
                    brush.pL += 2;
                    brush.updateBrush();
                    brush.paint(Face.BOTTOM);
                    brush.set(1, 12, 1, 2);
                    brush.updateBrush();
                    brush.paint(Face.LEFT);
                    brush.paint(Face.BOTTOM);
                    brush.set(1, 13, 2, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.RIGHT);

                    brush.set(1, 15, 3, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.BOTTOM);
                    brush.paint(Face.RIGHT);
                    brush.pR -= 2;
                    brush.updateBrush();
                    brush.paint(Face.TOP);
                    brush.set(3, 14, 1, 2);
                    brush.updateBrush();
                    brush.paint(Face.RIGHT);
                    brush.paint(Face.TOP);
                    brush.set(2, 14, 2, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.LEFT);
                    break;
                }
            case BREEDER:
                {
                    brush.set(1, 12, 2, 2);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.TOP);
                    brush.paint(Face.RIGHT);
                    brush.pL += 1;
                    brush.updateBrush();
                    brush.paint(Face.BOTTOM);

                    brush.set(1, 12, 1, 4);
                    brush.updateBrush();
                    brush.paint(Face.LEFT);
                    brush.pU += 2;
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.pD -= 1;
                    brush.updateBrush();
                    brush.paint(Face.RIGHT);

                    brush.set(1, 15, 3, 1);
                    brush.updateBrush();
                    brush.paint(Face.BOTTOM);
                    brush.pL += 1;
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.pR -= 1;
                    brush.updateBrush();
                    brush.paint(Face.TOP);

                    brush.set(3, 14, 1, 2);
                    brush.updateBrush();
                    brush.paint(Face.TOP);
                    brush.paint(Face.RIGHT);
                    brush.pD -= 1;
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.LEFT);
                    break;
                }
            case UNSTABLE:
                {
                    brush.set(2, 13, 2, 2);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.TOP);
                    brush.paint(Face.RIGHT);
                    brush.paint(Face.BOTTOM);
                    brush.paint(Face.LEFT);
                    brush.set(1, 12, 1, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.TOP);
                    brush.paint(Face.RIGHT);
                    brush.paint(Face.BOTTOM);
                    brush.paint(Face.LEFT);
                    brush.set(4, 12, 1, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.TOP);
                    brush.paint(Face.RIGHT);
                    brush.paint(Face.BOTTOM);
                    brush.paint(Face.LEFT);
                    brush.set(1, 15, 1, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.TOP);
                    brush.paint(Face.RIGHT);
                    brush.paint(Face.BOTTOM);
                    brush.paint(Face.LEFT);
                    brush.set(4, 15, 1, 1);
                    brush.updateBrush();
                    brush.paint(Face.NORMAL);
                    brush.paint(Face.BEHIND);
                    brush.paint(Face.TOP);
                    brush.paint(Face.RIGHT);
                    brush.paint(Face.BOTTOM);
                    brush.paint(Face.LEFT);
                    break;
                }
        }

        return buf.vertices;
    }
}
