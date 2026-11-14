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

import com.leafia.entity.CursedEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;

public final class LeafiaTorexes {

    private LeafiaTorexes() {}

    public static LeafiaTorexEntity normal(
            ServerLevel level, double x, double y, double z, float scale) {
        return normal(level, x, y, z, scale, true);
    }

    public static LeafiaTorexEntity normal(
            ServerLevel level, double x, double y, double z, float scale, boolean sound) {
        return spawn(
                level, x, y, z, (float) Math.min(Math.pow(scale / 10, 0.9) * 10, scale), 0, sound);
    }

    public static LeafiaTorexEntity balefire(
            ServerLevel level, double x, double y, double z, float scale) {
        return balefire(level, x, y, z, scale, true);
    }

    public static LeafiaTorexEntity balefire(
            ServerLevel level, double x, double y, double z, float scale, boolean sound) {
        return spawn(level, x, y, z, scale, 1, sound);
    }

    public static LeafiaTorexEntity digamma(
            ServerLevel level, double x, double y, double z, float scale) {
        return digamma(level, x, y, z, scale, true);
    }

    public static LeafiaTorexEntity digamma(
            ServerLevel level, double x, double y, double z, float scale, boolean sound) {
        return spawn(level, x, y, z, scale, 2, sound);
    }

    public static LeafiaTorexEntity endothermic(
            ServerLevel level, double x, double y, double z, float scale) {
        return endothermic(level, x, y, z, scale, true);
    }

    public static LeafiaTorexEntity endothermic(
            ServerLevel level, double x, double y, double z, float scale, boolean sound) {
        return spawn(level, x, y, z, scale, 3, sound);
    }

    private static LeafiaTorexEntity spawn(
            ServerLevel level, double x, double y, double z, float scale, int type, boolean sound) {
        if (!level.getServer().isSameThread())
            throw new IllegalStateException("Torex producer outside server thread");
        LeafiaTorexEntity entity =
                new LeafiaTorexEntity(CursedEntities.ENTITY_CURSED_TOREX.get(), level)
                        .setScale(Mth.clamp(scale * .01F, .25F, 5F))
                        .setTorexType(type);
        entity.setPos(x, y, z);
        entity.soundEnabled(sound);
        if (!level.addFreshEntity(entity))
            throw new IllegalStateException("LCE Torex admission refused at " + entity.position());
        return entity;
    }

    public static void register() {}
}
