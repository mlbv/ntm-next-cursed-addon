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

package com.leafia.mixin.hbm;

import com.hbm.client.render.flywheel.HazardDiamondVisual;
import com.hbm.client.render.flywheel.MeshPart;
import com.hbm.inventory.fluid.HazardSymbol;
import com.leafia.client.render.CursedHazardDiamond;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.UvTransformedInstance;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.visual.AbstractVisual;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HazardDiamondVisual.class)
public abstract class MixinHazardDiamondVisual extends AbstractVisual {
    @Shadow @Final private static MeshPart PART;
    @Shadow @Final private static Material MATERIAL;
    @Shadow @Final private UvTransformedInstance[][] labels;
    @Shadow @Final private Matrix4f[] lastPoses;
    @Shadow @Final private int[] lastHealth, lastFlame, lastReact;
    @Shadow @Final private HazardSymbol[] lastSymbols;
    @Shadow @Final private boolean[] visible;
    @Unique private static MeshPart leafia$numberPart;
    @Unique private UvTransformedInstance[][] leafia$digits;

    protected MixinHazardDiamondVisual(
            VisualizationContext context, Level level, float partialTick) {
        super(context, level, partialTick);
    }

    @Shadow
    private void write(
            int label,
            UvTransformedInstance instance,
            Matrix4fc base,
            float x,
            float y,
            float z,
            float halfY,
            float halfZ,
            float left,
            float right,
            float top,
            float bottom) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void leafia$numberModel(CallbackInfo callback) {
        leafia$numberPart =
                PART.withMaterial(
                        SimpleMaterial.builderOf(MATERIAL)
                                .texture(CursedHazardDiamond.NUMBERS)
                                .build());
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void leafia$digitStorage(
            VisualizationContext context,
            Level level,
            BlockPos anchor,
            int count,
            CallbackInfo callback) {
        leafia$digits = new UvTransformedInstance[count * 3][];
    }

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void leafia$multiDigit(
            int index,
            Matrix4fc base,
            int health,
            int flame,
            int react,
            HazardSymbol symbol,
            CallbackInfo callback) {
        callback.cancel();
        if (visible[index]
                && lastHealth[index] == health
                && lastFlame[index] == flame
                && lastReact[index] == react
                && lastSymbols[index] == symbol
                && lastPoses[index].equals(base)) return;
        visible[index] = true;
        lastHealth[index] = health;
        lastFlame[index] = flame;
        lastReact[index] = react;
        lastSymbols[index] = symbol;
        lastPoses[index].set(base);
        var row = labels[index];
        float pixel = 1F / 256F, scale = CursedHazardDiamond.SCALE;
        write(0, row[0], base, 0, 0, 0, .5F, .5F, 5 * pixel, 144 * pixel, 45 * pixel, 184 * pixel);
        row[1].setVisible(false);
        row[2].setVisible(false);
        row[3].setVisible(false);
        leafia$number(index * 3, base, health, 0, 33 * scale);
        leafia$number(index * 3 + 1, base, flame, 33 * scale, 0);
        leafia$number(index * 3 + 2, base, react, 0, -33 * scale);
        if (symbol == HazardSymbol.NONE) row[4].setVisible(false);
        else {
            float size = 59F / 2F * scale;
            write(
                    4,
                    row[4],
                    base,
                    .002F,
                    -33 * scale,
                    0,
                    size,
                    size,
                    symbol.cellX * pixel,
                    (symbol.cellX + 59) * pixel,
                    symbol.cellY * pixel,
                    (symbol.cellY + 59) * pixel);
        }
    }

    @Unique
    private void leafia$number(int row, Matrix4fc base, int value, float y, float z) {
        int length = value < 0 ? 0 : CursedHazardDiamond.length(value);
        var digits = leafia$digits[row];
        if (digits == null || digits.length != length) {
            var resized =
                    digits == null
                            ? new UvTransformedInstance[length]
                            : Arrays.copyOf(digits, length);
            if (digits != null)
                for (int index = length; index < digits.length; index++) digits[index].delete();
            int old = digits == null ? 0 : Math.min(digits.length, length);
            for (int index = old; index < length; index++)
                resized[index] =
                        instancerProvider()
                                .instancer(InstanceTypes.UV_TRANSFORMED, leafia$numberPart.model())
                                .createInstance();
            leafia$digits[row] = digits = resized;
        }
        for (int index = 0; index < length; index++) {
            var digit = digits[index];
            int x = CursedHazardDiamond.digit(value, index) * 5;
            write(
                    1,
                    digit,
                    base,
                    .002F,
                    y,
                    z + CursedHazardDiamond.offset(length, index),
                    CursedHazardDiamond.HEIGHT,
                    CursedHazardDiamond.WIDTH,
                    x * CursedHazardDiamond.PIXEL,
                    (x + 4) * CursedHazardDiamond.PIXEL,
                    0,
                    5 * CursedHazardDiamond.PIXEL);
            digit.colorArgb(0xff000000).setChanged();
        }
    }

    @Inject(method = "hide(I)V", at = @At("TAIL"))
    private void leafia$hideDigits(int index, CallbackInfo callback) {
        for (int category = 0; category < 3; category++) {
            var digits = leafia$digits[index * 3 + category];
            if (digits != null) for (var digit : digits) digit.setVisible(false);
        }
    }

    @Inject(method = "_delete", at = @At("HEAD"))
    private void leafia$deleteDigits(CallbackInfo callback) {
        for (var digits : leafia$digits)
            if (digits != null) for (var digit : digits) digit.delete();
    }
}
