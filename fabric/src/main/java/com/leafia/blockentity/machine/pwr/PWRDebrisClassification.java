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

import com.leafia.blocks.machine.pwr.PWRControlBlock;
import com.leafia.blocks.machine.pwr.PWRPassiveBlock;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import static com.leafia.blockentity.machine.pwr.PWRDebrisKind.*;

public final class PWRDebrisClassification {
    private PWRDebrisClassification() {}

    public static PWRDebrisKind choose(BlockState state, RandomSource random) {
        var block = state.getBlock();
        if (block instanceof PWRControlBlock)
            return random.nextInt(3) == 0 ? CONTROL_FRAME : CONTROL_ROD;
        if (block instanceof PWRPassiveBlock part && part.kind != PWRPassiveBlock.Kind.EXCHANGER)
            return random.nextInt(3) == 0 ? CHANNEL_3X : CHANNEL_1X;
        if (state.is(PWRBlockTags.GRAPHITE_DEBRIS_SOURCES)) return GRAPHITE;
        if (state.is(PWRBlockTags.METAL_WRECK_SOURCES))
            return random.nextInt(3) == 0
                    ? BLANK
                    : state.getSoundType() == SoundType.STONE ? CONCRETE : SHRAPNEL;
        return CONCRETE;
    }
}
