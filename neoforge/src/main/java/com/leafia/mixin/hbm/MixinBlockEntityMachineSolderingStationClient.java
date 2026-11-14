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
import com.hbm.blockentity.processing.SolderingBenchBlockEntity;
import com.hbm.sound.SoundHandle;
import com.leafia.blockentity.machine.FabricationMachine;
import com.leafia.client.FabricationEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = SolderingBenchBlockEntity.class, remap = false)
abstract class MixinBlockEntityMachineSolderingStationClient extends MachineBlockEntity
        implements FabricationMachine {
    @Unique private boolean leafia$tail;
    @Unique private @Nullable SoundHandle leafia$audio;

    protected MixinBlockEntityMachineSolderingStationClient(
            BlockEntityType<?> type, BlockPos pos, BlockState state, int slots) {
        super(type, pos, state, slots);
    }

    @Override
    public void tickClient() {
        FabricationEffects.tick(this, false);
    }

    @Override
    public void setRemoved() {
        if (leafia$audio != null) {
            leafia$audio.stop();
            leafia$audio = null;
        }
        super.setRemoved();
    }

    @Override
    public @Nullable SoundHandle leafia$fabricationAudio() {
        return leafia$audio;
    }

    @Override
    public void leafia$fabricationAudio(@Nullable SoundHandle value) {
        leafia$audio = value;
    }

    @Override
    public boolean leafia$fabricationTail() {
        return leafia$tail;
    }

    @Override
    public void leafia$fabricationTail(boolean value) {
        leafia$tail = value;
    }
}
