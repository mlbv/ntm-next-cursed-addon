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

import com.hbm.render.item.weapon.sedna.WeaponItemRenderer;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;

public final class AMRifleFrames {
    private AMRifleFrames() {}

    private static float radians(double degrees) {
        return (float) Math.toRadians(degrees);
    }

    private static Matrix4f forge(Matrix4f pose, boolean left) {
        float sign = left ? -1 : 1;
        return pose.translate(0, -.3F, 0)
                .scale(1.5F)
                .rotateY(radians(sign * 50))
                .rotateZ(radians(sign * 335))
                .translate(sign * -.9375F, -.0625F, 0);
    }

    private static Matrix4f third(boolean left) {
        float sign = left ? -1 : 1;
        return forge(
                new Matrix4f()
                        .translation(left ? .5625F : .4375F, .375F, 1.125F)
                        .rotateY(radians(180))
                        .rotateX(radians(90))
                        .translate(sign * .1875F, .625F, -.125F)
                        .scale(.375F)
                        .rotateZ(radians(sign * 60))
                        .rotateX(radians(-90))
                        .rotateZ(radians(sign * 20)),
                left);
    }

    private static Matrix4f thirdSetup(Matrix4f pose) {
        return pose.scale(.125F)
                .rotateZ(radians(15))
                .rotateY(radians(12.5))
                .rotateX(radians(15))
                .translate(3.5F, 0, 0)
                .scale(1.25F)
                .translate(0, 0, 4);
    }

    private static Matrix4f entitySetup(Matrix4f pose) {
        return pose.scale(.125F).rotateY(radians(-90));
    }

    public static Map<ItemDisplayContext, Matrix4f> local() {
        var poses = new EnumMap<ItemDisplayContext, Matrix4f>(ItemDisplayContext.class);
        poses.put(ItemDisplayContext.NONE, new Matrix4f());
        poses.put(
                ItemDisplayContext.GUI,
                new Matrix4f()
                        .translation(.5F, .375F, 0)
                        .rotateX(radians(30))
                        .rotateY(radians(225))
                        .scale(1 / 16F)
                        .scale(-1, -1, -1)
                        .rotateY(radians(-45))
                        .rotateX(radians(30))
                        .translate(-8, -10, 0)
                        .scale(1, 1, -1)
                        .translate(8, 8, 0)
                        .rotateZ(radians(225))
                        .rotateY(radians(90))
                        .scale(1.03125F)
                        .rotateX(radians(25))
                        .rotateY(radians(45))
                        .translate(.75F, 0, 0));
        poses.put(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, thirdSetup(third(false)));
        poses.put(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, thirdSetup(third(true)));
        poses.put(
                ItemDisplayContext.HEAD,
                thirdSetup(
                        forge(
                                new Matrix4f()
                                        .translation(.5F, .5F, .5F)
                                        .scale(1.6F, -1.6F, -1.6F)
                                        .rotateY(radians(180))
                                        .translate(0, .25F, 0),
                                false)));
        poses.put(
                ItemDisplayContext.GROUND,
                entitySetup(new Matrix4f().translation(.5F, .25F, .5F).scale(.5F)));
        poses.put(
                ItemDisplayContext.FIXED,
                entitySetup(new Matrix4f().translation(.5F, .34F, .53125F).rotateY(radians(180))));
        poses.put(
                ItemDisplayContext.ON_SHELF,
                new Matrix4f()
                        .translation(.5F, .5F, .5F)
                        .rotateY(radians(180))
                        .scale(2)
                        .translate(-.5F, -.5F, -.5F)
                        .mul(poses.get(ItemDisplayContext.FIXED)));
        poses.put(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, new Matrix4f());
        poses.put(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, new Matrix4f());
        return Map.copyOf(poses);
    }

    public static Matrix4f common(Matrix4f pose) {
        return pose.translate(0, .5F, -1.5F);
    }

    public static Matrix4f rest(Matrix4f pose, boolean left) {
        return common(
                WeaponItemRenderer.restFrame(pose, left)
                        .translate(0, 0, .875F)
                        .translate(-1.5F * .8F, -1.5F * .8F, 2.5F * .8F)
                        .scale(.3125F));
    }

    public static Matrix4f part(Matrix4f common, int index, float fan, float charge) {
        return switch (index) {
            case 0, 3, 5 -> common;
            case 1 -> common.rotateZ(radians(fan));
            case 2 -> common.translate(0, -.85F, -1.25F).rotateY(radians(90)).scale(.75F);
            case 4 -> common.translate(0, 0, charge);
            case 6 -> common.translate(0, -.5F, 1.5F);
            default -> throw new IllegalArgumentException("Unknown AM rifle part " + index);
        };
    }
}
