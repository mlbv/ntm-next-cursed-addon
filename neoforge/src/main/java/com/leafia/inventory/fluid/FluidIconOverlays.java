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

package com.leafia.inventory.fluid;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class FluidIconOverlays {
    public static final Identifier ORANGE = Identifier.parse("leafia:fluid_icon_isotope_orange");
    public static final Identifier LIME = Identifier.parse("leafia:fluid_icon_isotope_lime");

    private FluidIconOverlays() {}

    public static @Nullable Identifier model(Fluid fluid) {
        return fluid == CursedFluids.uf6U233()
                ? ORANGE
                : fluid == CursedFluids.uf6U235() ? LIME : null;
    }
}
