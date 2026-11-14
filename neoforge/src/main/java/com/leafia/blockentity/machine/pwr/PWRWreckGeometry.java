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

package com.leafia.blockentity.machine.pwr;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class PWRWreckGeometry {
    public enum Erosion {
        NONE,
        SLIGHT,
        NORMAL,
        RUBBLE
    }

    public record Variant(Erosion erosion, String mesh, Bound[] bounds) {}

    private static Variant variant(Erosion erosion, String mesh, Bound... bounds) {
        return new Variant(
                erosion, mesh, bounds == null ? new Bound[] {new Bound(0, 0, 2, 2, 0, 2)} : bounds);
    }

    public static final Variant[] STONE = {
        variant(Erosion.NONE, "intact", (Bound[]) null),
        variant(Erosion.SLIGHT, "stone_slight_0", new Bound(0, 0, 2, 2, 0, 1.9)),
        variant(Erosion.SLIGHT, "stone_slight_1", new Bound(0, 0, 2, 2, 0, 1.9)),
        variant(Erosion.SLIGHT, "stone_slight_2", new Bound(0, 0, 2, 2, 0, 1.9)),
        variant(Erosion.NORMAL, "wreck_stone", new Bound(0, 0, 2, 2, 0, 1.75)),
        variant(Erosion.NORMAL, "wreck_stone_3", new Bound(0, 0, 2, 2, 0, 1.6)),
        variant(
                Erosion.RUBBLE,
                "stone_rubble_0_flip",
                Bound.blend(-5, -5, -1, -1, 0, 0.75),
                Bound.blend(-5, -1, -1, 3, 0, 0.5),
                Bound.blend(-1, -5, 3, -3, 0, 0.5),
                Bound.blend(2, -3, 5, 1, 0, 0.75),
                Bound.blend(-2, 0, 2, 3, 0, 0.75),
                Bound.blend(1, 3, 5, 5, 0, 0.5)),
        variant(Erosion.RUBBLE, "stone_rubble_1", Bound.blend(-5, -4, 5, 5, 0, 0.5)),
        variant(
                Erosion.RUBBLE,
                "stone_rubble_2",
                Bound.blend(-5, 1, 4, 5, 0, 0.75),
                Bound.blend(-5, -5, 5, 1, 0, 0.5),
                Bound.blend(-2, -4, 4, 1, 0, 2)),
        variant(
                Erosion.RUBBLE,
                "stone_rubble_3",
                new Bound(0.7, 0.41, 0.6, 0.8, 0, 0.15),
                Bound.blend(0, -1, 4, 3.5, 0, 0.75),
                Bound.blend(-3, 1, 4, 3.5, 0, 0.75))
    };
    public static final Variant[] METAL = {
        variant(Erosion.NONE, "intact", (Bound[]) null),
        variant(Erosion.SLIGHT, "metal_slight_0", new Bound(0, 0, 2, 2, 0, 1.9)),
        variant(Erosion.SLIGHT, "metal_slight_1", Bound.blend(-5, -5, 5, 5, 0, 9.5)),
        variant(Erosion.NORMAL, "metal_wreck_0", Bound.blend(-5, -5, 5, 5, 0, 8)),
        variant(
                Erosion.RUBBLE,
                "metal_rubble_0",
                Bound.blend(-5, 1, 4, 5, 0, 0.75),
                Bound.blend(-5, -5, 5, 1, 0, 0.5),
                Bound.blend(-2, -4, 4, 1, 0, 2))
    };

    private PWRWreckGeometry() {}

    public static AABB[] bounds(Variant variant, Direction facing) {
        AABB[] result = new AABB[variant.bounds.length];
        for (int index = 0; index < result.length; index++) {
            Bound bound = variant.bounds[index].reflect();
            if (facing.getStepY() != 0) {
                if (facing == Direction.DOWN) bound = bound.rotateX(-180);
            } else bound = bound.rotateY(180 + horizontalAngle(facing)).rotateX(90);
            result[index] = bound.compile();
        }
        return result;
    }

    private static double horizontalAngle(Direction facing) {
        return switch (facing) {
            case SOUTH -> 0;
            case WEST -> 90;
            case NORTH -> 180;
            case EAST -> 270;
            default -> throw new IllegalArgumentException("Horizontal PWR wreck facing " + facing);
        };
    }

    public static final class Bound {

        double front0;
        double front1;
        double up0;
        double up1;
        double right0;
        double right1;
        Vec3 lookVector = new Vec3(0, 0, 1);
        Vec3 upVector = new Vec3(0, 1, 0);
        Vec3 rightVector = new Vec3(1, 0, 0);

        private Bound() {}
        ;

        public Bound(double x, double f, double width, double thickness, double y, double height) {

            front0 = (f - thickness / 2) / 2;
            right0 = (x - width / 2) / 2;
            up0 = (y - 1) / 2;
            front1 = (f + thickness / 2) / 2;
            right1 = (x + width / 2) / 2;
            up1 = (y - 1 + height) / 2;
        }

        public static Bound blend(
                double x0, double f0, double x1, double f1, double y, double height) {

            return new Bound(
                    (x0 + x1) / 10,
                    -(f0 + f1) / 10,
                    Math.abs(x1 - x0) / 5,
                    Math.abs(f1 - f0) / 5,
                    y / 5,
                    height / 5);
        }

        public Bound reflect() {
            Bound bound = new Bound();
            bound.front0 = this.front0;
            bound.front1 = this.front1;
            bound.up0 = this.up0;
            bound.up1 = this.up1;
            bound.right0 = this.right0;
            bound.right1 = this.right1;
            bound.lookVector = this.lookVector;
            bound.upVector = this.upVector;
            bound.rightVector = this.rightVector;
            return bound;
        }

        public Bound rotateY(double angle) {
            Bound bound = reflect();
            double cos = Math.cos(angle / 180 * Math.PI);
            double sin = Math.sin(angle / 180 * Math.PI);
            bound.rightVector = rightVector.scale(cos).add(lookVector.scale(sin));
            bound.lookVector = lookVector.scale(cos).subtract(rightVector.scale(sin));
            return bound;
        }

        public Bound rotateZ(double angle) {
            Bound bound = reflect();
            double cos = Math.cos(angle / 180 * Math.PI);
            double sin = Math.sin(angle / 180 * Math.PI);
            bound.rightVector = rightVector.scale(cos).add(upVector.scale(sin));
            bound.upVector = upVector.scale(cos).subtract(rightVector.scale(sin));
            return bound;
        }

        public Bound rotateX(double angle) {
            Bound bound = reflect();
            double cos = Math.cos(angle / 180 * Math.PI);
            double sin = Math.sin(angle / 180 * Math.PI);
            bound.lookVector = lookVector.scale(cos).add(upVector.scale(sin));
            bound.upVector = upVector.scale(cos).subtract(lookVector.scale(sin));
            return bound;
        }

        public AABB compile() {
            Vec3 vec0 =
                    new Vec3(0.5, 0.5, 0.5)
                            .add(rightVector.scale(right0))
                            .add(upVector.scale(up0))
                            .add(lookVector.scale(-front1));
            Vec3 vec1 =
                    new Vec3(0.5, 0.5, 0.5)
                            .add(rightVector.scale(right1))
                            .add(upVector.scale(up1))
                            .add(lookVector.scale(-front0));
            return new AABB(
                    Math.min(vec0.x, vec1.x),
                    Math.min(vec0.y, vec1.y),
                    Math.min(vec0.z, vec1.z),
                    Math.max(vec0.x, vec1.x),
                    Math.max(vec0.y, vec1.y),
                    Math.max(vec0.z, vec1.z));
        }
    }
}
