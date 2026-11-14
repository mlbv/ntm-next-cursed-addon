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

import com.hbm.client.render.DetonatorLaserItemRenderer;
import com.hbm.client.render.DynamicSpecialWrapper;
import com.hbm.client.render.HandPass;
import com.hbm.items.ModItems;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4fc;

public final class LaserItemModel {
    private LaserItemModel() {}

    public static ItemModel bake(
            ItemModel.BakingContext context, Identifier base, Matrix4fc transform) {
        var authored = DynamicSpecialWrapper.properties(context, base);
        var properties =
                new ModelRenderProperties(
                        authored.usesBlockLight(),
                        authored.particleMaterial(),
                        ItemTransforms.NO_TRANSFORMS);
        return new DynamicSpecialWrapper<>(
                new DetonatorLaserItemRenderer(),
                (stack, display, owner) -> {
                    if (!HandPass.local(display, owner) || !aiming((Player) owner))
                        return ItemDisplayContext.NONE;
                    var player = (Player) owner;
                    boolean off = player.getMainHandItem().isEmpty();
                    boolean left = (player.getMainArm() == HumanoidArm.LEFT) != off;
                    return left == (display == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                            ? display
                            : ItemDisplayContext.NONE;
                },
                (argument, display, fallback) ->
                        argument.firstPerson() ? LaserItemFrames.ads() : fallback,
                true,
                properties,
                LaserItemFrames.local(),
                transform);
    }

    public static boolean aiming(Player player) {
        if (!player.isShiftKeyDown()
                || player.getMainHandItem().isEmpty() == player.getOffhandItem().isEmpty())
            return false;
        return (player.getMainHandItem().isEmpty()
                        ? player.getOffhandItem()
                        : player.getMainHandItem())
                .is(ModItems.LASER_DETONATOR.get());
    }
}
