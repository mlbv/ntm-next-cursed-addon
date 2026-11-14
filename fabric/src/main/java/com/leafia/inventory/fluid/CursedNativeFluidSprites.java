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

import java.util.List;
import net.minecraft.resources.Identifier;

public final class CursedNativeFluidSprites {
    public static final Identifier GAS = Identifier.parse("leafia:block/forgefluid/gas_default");
    public static final Identifier LIQUID =
            Identifier.parse("leafia:block/forgefluid/fluid_default_still");
    public static final Identifier VISCOUS =
            Identifier.parse("leafia:block/forgefluid/fluid_viscous_default_still");
    public static final List<Identifier> ALL = List.of(GAS, LIQUID, VISCOUS);

    private CursedNativeFluidSprites() {}
}
