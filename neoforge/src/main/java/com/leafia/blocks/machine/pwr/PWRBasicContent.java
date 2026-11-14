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

package com.leafia.blocks.machine.pwr;

import com.hbm.items.CreativeContents;
import com.hbm.sound.ModSounds;
import com.leafia.blocks.CursedBlocks;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;

public final class PWRBasicContent {

    private PWRBasicContent() {}

    public static void register() {
        for (var handle :
                List.of(
                        CursedBlocks.LWR_CASING,
                        CursedBlocks.LWR_CHANNEL,
                        CursedBlocks.REACTOR_CONDUCTOR,
                        CursedBlocks.LWR_EXCHANGER))
            CreativeContents.insertAfter(
                    CreativeContents.Tab.MACHINES,
                    Identifier.parse("hbm:pwr_casing"),
                    () -> new ItemStack(handle.get()));
    }

    public static final class TubeSound extends SoundType {
        public TubeSound() {
            super(
                    .5F,
                    1F,
                    METAL.getBreakSound(),
                    METAL.getStepSound(),
                    METAL.getPlaceSound(),
                    METAL.getHitSound(),
                    METAL.getFallSound());
        }

        @Override
        public SoundEvent getPlaceSound() {
            return ModSounds.PIPE_PLACED.get();
        }

        @Override
        public SoundEvent getBreakSound() {
            return ModSounds.PLATEMETAL_STEP.get();
        }

        @Override
        public SoundEvent getStepSound() {
            return ModSounds.PLATEMETAL_STEP.get();
        }

        @Override
        public SoundEvent getHitSound() {
            return ModSounds.PLATEMETAL_STEP.get();
        }

        @Override
        public SoundEvent getFallSound() {
            return ModSounds.PLATEMETAL_STEP.get();
        }
    }
}
