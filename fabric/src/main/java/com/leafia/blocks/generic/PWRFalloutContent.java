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

package com.leafia.blocks.generic;

import com.leafia.blocks.CursedBlocks;
import net.minecraft.world.level.block.state.BlockState;

public final class PWRFalloutContent {

    private PWRFalloutContent() {}

    public static BlockState state(boolean mycelium, int grade) {
        return (mycelium ? CursedBlocks.WASTE_MYCELIUM : CursedBlocks.WASTE_EARTH)
                .get()
                .defaultBlockState()
                .setValue(CursedWasteBlock.CONTAMINATION, grade);
    }
}
