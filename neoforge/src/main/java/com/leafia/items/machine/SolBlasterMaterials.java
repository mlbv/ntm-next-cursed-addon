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

package com.leafia.items.machine;

import com.hbm.inventory.material.Material;
import com.hbm.inventory.material.MaterialShape;
import com.hbm.inventory.material.MaterialTags;
import com.hbm.inventory.material.SmeltingBehavior;
import com.hbm.items.special.Autogen;
import com.leafia.items.CursedMaterials;

public final class SolBlasterMaterials {
    public static final MaterialTags FISSIUM = CursedMaterials.FISSIUM;
    public static final MaterialTags FISSITE = CursedMaterials.FISSITE;
    public static final Material MYSTICITE =
            Material.define(
                            21125,
                            CursedMaterials.MYSTICITE,
                            SmeltingBehavior.NOT_SMELTABLE,
                            0xfdfdfd,
                            0xbbbbbb,
                            0xfdfdfd)
                    .owner("leafia")
                    .autoShapes(MaterialShape.LIGHT_RECEIVER)
                    .register();
    public static final Material FISSITE_ALLOY =
            Material.define(
                            21126,
                            FISSITE,
                            SmeltingBehavior.SMELTABLE,
                            0xd9d4dc,
                            0x615468,
                            0xb5abbb)
                    .owner("leafia")
                    .autoShapes(MaterialShape.LIGHT_RECEIVER)
                    .register();
    public static final Material FISSIUM_METAL =
            Material.define(
                            21127,
                            FISSIUM,
                            SmeltingBehavior.SMELTABLE,
                            0xfbfbfc,
                            0x777a90,
                            0xd4d4dc)
                    .owner("leafia")
                    .register();
    public static final Material MANA =
            Material.define(
                            21128,
                            MaterialTags.of("mana"),
                            SmeltingBehavior.SMELTABLE,
                            0xf58cff,
                            0xa039a9,
                            0xf58cff)
                    .owner("leafia")
                    .register();

    private SolBlasterMaterials() {}

    public static void register() {
        Autogen.register("leafia");
    }
}
