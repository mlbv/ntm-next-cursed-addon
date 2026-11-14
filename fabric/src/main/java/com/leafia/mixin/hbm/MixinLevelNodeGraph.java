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

import com.hbm.uninos.graph.LevelNodeGraph;
import com.leafia.blockentity.network.AmatRoundAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LevelNodeGraph.class)
public abstract class MixinLevelNodeGraph implements AmatRoundAccess {
    @Unique private long leafia$chargedRound;
    @Unique private boolean leafia$chargedRoundActive;

    @Override
    public long leafia$chargedRound() {
        return leafia$chargedRound;
    }

    @Override
    public void leafia$chargedRound(long round) {
        leafia$chargedRound = round;
    }

    @Override
    public boolean leafia$chargedRoundActive() {
        return leafia$chargedRoundActive;
    }

    @Override
    public void leafia$chargedRoundActive(boolean active) {
        leafia$chargedRoundActive = active;
    }
}
