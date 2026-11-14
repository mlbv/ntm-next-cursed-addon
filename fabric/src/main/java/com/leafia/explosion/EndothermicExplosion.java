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

package com.leafia.explosion;

import com.leafia.entity.CursedEntities;
import com.leafia.entity.effect.EndothermicBlast;
import com.leafia.entity.effect.LeafiaTorexes;
import net.minecraft.server.level.ServerLevel;

public final class EndothermicExplosion {

    public interface Yield {
        void leafia$armYield(int radius);
    }

    private EndothermicExplosion() {}

    public static EndothermicBlast detonate(
            ServerLevel level, double x, double y, double z, double yield) {
        if (!Double.isFinite(yield) || yield < 0 || yield > Integer.MAX_VALUE / 2)
            throw new IllegalArgumentException("Invalid endothermic yield " + yield);
        var blast = new EndothermicBlast(CursedEntities.ENTITY_ENDOTHERMIC_BLAST.get(), level);
        ((com.leafia.explosion.EndothermicExplosion.Yield) (java.lang.Object) (blast))
                .leafia$armYield((int) yield);
        blast.setPos(x, y, z);
        LeafiaTorexes.endothermic(level, x, y, z, (float) yield);
        if (!level.addFreshEntity(blast))
            throw new IllegalStateException(
                    "Endothermic blast admission refused at " + blast.position());
        return blast;
    }

    public static void register() {}
}
