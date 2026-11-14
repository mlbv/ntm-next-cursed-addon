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

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.processing.ArcWelderBlockEntity;
import com.hbm.lib.ModDamageTypes;
import com.hbm.util.TickPhase;
import com.leafia.blockentity.machine.WelderFire;
import com.leafia.blockentity.machine.WetWelder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ArcWelderBlockEntity.class, remap = false)
abstract class MixinBlockEntityMachineArcWelder extends MachineBlockEntity implements WetWelder {
    @Unique private boolean leafia$water, leafia$rain;

    protected MixinBlockEntityMachineArcWelder(
            BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state, slots);
    }

    @Inject(method = "tickServer", at = @At("TAIL"))
    private void leafia$wetHazard(CallbackInfo callback) {
        var server = (ServerLevel) level;
        if (TickPhase.every(this, 50)) leafia$rain = server.isRainingAt(worldPosition.above(2));
        if (((ArcWelderBlockEntity) (Object) this).progress <= 0 || !leafia$water && !leafia$rain)
            return;
        var damage = server.damageSources().source(ModDamageTypes.ELECTRICITY);
        for (var entity :
                server.getEntities(null, AABB.ofSize(Vec3.atCenterOf(worldPosition), 4, 4, 4)))
            entity.hurtServer(server, damage, 4);
        if (server.getRandom().nextInt(50) == 0) WelderFire.spread(server, worldPosition);
    }

    @Override
    public boolean leafia$waterNearby() {
        return leafia$water;
    }

    @Override
    public void leafia$waterNearby(boolean value) {
        leafia$water = value;
    }
}
