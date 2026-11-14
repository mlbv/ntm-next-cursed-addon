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

package com.leafia.entity.effect;

import com.hbm.entity.logic.ExplosionChunkloadingEntity;
import com.leafia.entity.effect.Annihilation.Cube;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class AnnihilationCubeEntity extends ExplosionChunkloadingEntity {
    private int radius = -1;
    private @Nullable Cube cube;

    public AnnihilationCubeEntity(EntityType<? extends AnnihilationCubeEntity> type, Level level) {
        super(type, level);
    }

    void arm(int value) {
        if (radius >= 0 || value < 0)
            throw new IllegalArgumentException("Invalid annihilation cube admission");
        radius = value;
    }

    public int radius() {
        return radius;
    }

    public void advance() {
        if (!(level() instanceof ServerLevel server) || isRemoved()) return;
        if (radius < 0) throw new IllegalStateException("Unarmed annihilation cube");
        if (cube == null) cube = new Annihilation.Cube(server, blockPosition(), radius);
        if (!cube.ready()) return;
        var admitted = cube;
        cube = null;
        try {
            admitted.erase();
        } finally {
            admitted.close();
            discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        advance();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (cube != null) {
            cube.close();
            cube = null;
        }
        super.remove(reason);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        radius = in.getIntOr("radius", -1);
        if (radius < 0) throw new IllegalArgumentException("Invalid saved annihilation radius");
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("radius", radius);
    }
}
