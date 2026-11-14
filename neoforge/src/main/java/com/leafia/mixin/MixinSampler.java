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

package com.leafia.mixin;

import com.leafia.world.gen.sellacity.SellacityClimateSampler;
import com.leafia.world.gen.sellacity.SellacityMask;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Climate.Sampler.class)
public abstract class MixinSampler implements SellacityClimateSampler {
    @Unique private long leafia$seed;
    @Unique private boolean leafia$seeded;
    @Unique private volatile SellacityMask leafia$mask;
    @Unique private Climate.Sampler leafia$origin;

    @Override
    public void leafia$sellacitySeed(long seed) {
        leafia$seed = seed;
        leafia$seeded = true;
    }

    @Override
    public void leafia$sellacityInherit(Climate.Sampler origin) {
        leafia$origin = origin;
    }

    @Override
    public SellacityMask leafia$sellacityMask() {
        var current = leafia$mask;
        if (current != null) return current;
        if (leafia$origin != null)
            return leafia$mask =
                    ((com.leafia.world.gen.sellacity.SellacityClimateSampler)
                                    (java.lang.Object) (leafia$origin))
                            .leafia$sellacityMask();
        if (!leafia$seeded)
            throw new IllegalStateException("Sellacity climate sampler has no world seed");
        synchronized (this) {
            if (leafia$mask == null) leafia$mask = new SellacityMask(leafia$seed);
            return leafia$mask;
        }
    }
}
