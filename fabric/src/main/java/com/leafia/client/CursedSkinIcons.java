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

package com.leafia.client;

import com.leafia.potion.CursedSkinDamage;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;

public final class CursedSkinIcons {
    private static final Identifier[] ICONS = {
        Identifier.parse("leafia:mob_effect/skindamage_0"),
        Identifier.parse("leafia:mob_effect/skindamage_1"),
        Identifier.parse("leafia:mob_effect/skindamage_2")
    };

    private CursedSkinIcons() {}

    public static Identifier select(MobEffectInstance instance, Identifier original) {
        return instance.getEffect().value() == CursedSkinDamage.EFFECT.get()
                ? ICONS[Math.min(instance.getAmplifier(), 2)]
                : original;
    }
}
