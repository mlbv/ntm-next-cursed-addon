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

package com.leafia.neoforge.fluid;

import com.hbm.blocks.fluid.ClassicFluid;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;

public final class CursedFluidType extends FluidType {
    private final ClassicFluid.Physics physics;

    public CursedFluidType(
            ClassicFluid.Physics physics,
            int density,
            int viscosity,
            int temperature,
            String descriptionId) {
        super(properties(physics, density, viscosity, temperature, descriptionId));
        this.physics = physics;
    }

    public ClassicFluid.Physics physics() {
        return physics;
    }

    private static Properties properties(
            ClassicFluid.Physics physics,
            int density,
            int viscosity,
            int temperature,
            String descriptionId) {
        Properties properties =
                Properties.create()
                        .density(density)
                        .viscosity(viscosity)
                        .temperature(temperature)
                        .descriptionId(descriptionId)
                        .canConvertToSource(false);
        switch (physics) {
            case WATER ->
                    properties
                            .fallDistanceModifier(0F)
                            .canExtinguish(true)
                            .supportsBoating(true)
                            .canHydrate(true)
                            .isWaterLike(true)
                            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY);
            case LAVA ->
                    properties
                            .canSwim(false)
                            .canDrown(false)
                            .pathType(PathType.LAVA)
                            .adjacentPathType(null)
                            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA);
            case NONE ->
                    properties.canSwim(false).canDrown(false).pathType(null).adjacentPathType(null);
        }
        return properties;
    }

    @Override
    public double motionScale(Entity entity) {
        return switch (physics) {
            case WATER -> NeoForgeMod.WATER_TYPE.value().motionScale(entity);
            case LAVA -> NeoForgeMod.LAVA_TYPE.value().motionScale(entity);
            case NONE -> 0;
        };
    }

    @Override
    public void setItemMovement(ItemEntity entity) {
        switch (physics) {
            case WATER -> NeoForgeMod.WATER_TYPE.value().setItemMovement(entity);
            case LAVA -> NeoForgeMod.LAVA_TYPE.value().setItemMovement(entity);
            case NONE -> {}
        }
    }
}
