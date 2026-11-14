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

package com.leafia.items.special;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public enum AdvisorWarningKind implements StringRepresentable {
    COAL("coal", 0, 10000),
    ASBESTOS("asbestos", 1, 10000),
    RADON("radon", 7, 10000),
    PYRO("pyro", 2, 10000),
    SKIN_DAMAGE_2("skindmg2", 3, 10000),
    SKIN_DAMAGE_3("skindmg3", 3, 10000),
    TOXIC_1("toxic1", 5, 10000),
    TOXIC_2("toxic2", 6, 10000),
    LAVA("lava", 4, 4000);
    public static final Codec<AdvisorWarningKind> CODEC =
            StringRepresentable.fromEnum(AdvisorWarningKind::values);
    private final String id;
    public final int hudId, durationMillis;

    AdvisorWarningKind(String id, int hudId, int durationMillis) {
        this.id = id;
        this.hudId = hudId;
        this.durationMillis = durationMillis;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public int mask() {
        return 1 << ordinal();
    }

    public Component title() {
        return Component.translatable("item.advisor.message." + id + ".name");
    }

    public Component message() {
        return Component.translatable("item.advisor.message." + id + ".message");
    }

    public static AdvisorWarningKind hazard(int id) {
        return switch (id) {
            case 0 -> PYRO;
            case 1 -> SKIN_DAMAGE_2;
            case 2 -> SKIN_DAMAGE_3;
            case 3 -> TOXIC_1;
            case 4 -> TOXIC_2;
            default -> throw new IllegalArgumentException("Unknown Advisor hazard " + id);
        };
    }
}
