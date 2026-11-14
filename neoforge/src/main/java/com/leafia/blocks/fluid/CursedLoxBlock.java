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

package com.leafia.blocks.fluid;

import com.hbm.blocks.fluid.ClassicFluid;
import com.hbm.blocks.fluid.ClassicFluidBlock;
import com.leafia.inventory.fluid.CursedImmersionFluid;
import com.leafia.lib.CursedDamageTypes;
import com.leafia.potion.CursedEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class CursedLoxBlock extends ClassicFluidBlock implements CursedImmersionFluid {
    private static final Vec3 FOG = new Vec3(0.502, 0.859, 1);

    public CursedLoxBlock(ClassicFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public Vec3 immersionFogColor() {
        return FOG;
    }

    @Override
    protected void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity,
            InsideBlockEffectApplier effects,
            boolean isPrecise) {
        if (!level.isClientSide() && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(CursedEffects.frigid(), 200, 1));
            living.hurt(CursedDamageTypes.cryo(level), 1F);
        }
    }
}
