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

package com.leafia.items;

import com.hbm.inventory.material.Material;
import com.hbm.inventory.material.MaterialTags;
import com.hbm.inventory.material.Materials;
import com.leafia.Cursed;
import java.util.List;

import static com.hbm.inventory.material.MaterialShape.*;
import static com.hbm.inventory.material.SmeltingBehavior.SMELTABLE;

public final class CursedMaterials {
    public static final MaterialTags XANAXIUM = MaterialTags.of("xanaxium");
    public static final MaterialTags CORIUM = MaterialTags.of("corium");
    public static final MaterialTags NC279 = MaterialTags.of("nc279");
    public static final MaterialTags ZETALITE = MaterialTags.of("zetalite");
    public static final MaterialTags CHERNOBYLITE = MaterialTags.of("chernobylite");
    public static final MaterialTags TAINTIUM = MaterialTags.of("taintium");
    public static final MaterialTags TNALLOY = MaterialTags.of("tnalloy");
    public static final MaterialTags CHYDALIUM = MaterialTags.of("chydalium");
    public static final MaterialTags MYSTICITE = MaterialTags.of("mysticite");
    public static final MaterialTags FISSITE = MaterialTags.of("fissite");
    public static final MaterialTags FISSIUM = MaterialTags.of("fissium");

    public static final Material MAT_XANAXIUM =
            cursed(
                    Material.define(21121, XANAXIUM, SMELTABLE, 0xcff3ab, 0x8375a7, 0x97b7ac)
                            .autoShapes(CAST_PLATE, WELDED_PLATE)
                            .memberShapes(INGOT, DUST)
                            .namedId(INGOT, "ingot_xanaxium", "resources/ingots/xanaxium")
                            .namedId(DUST, "powder_xanaxium", "resources/powders/xanaxium"));
    public static final Material MAT_CORIUM =
            cursed(
                    Material.define(21122, CORIUM, SMELTABLE, 0x272f35, 0x161616, 0x1d2123)
                            .after(MAT_XANAXIUM));
    public static final Material MAT_TAINTIUM =
            cursed(
                    Material.define(21123, TAINTIUM, SMELTABLE, 0x616dba, 0x463d49, 0x586294)
                            .autoShapes(CAST_PLATE, WELDED_PLATE)
                            .memberShapes(INGOT, DUST)
                            .namedId(INGOT, "ingot_taintium", "resources/ingots/taintium")
                            .namedId(DUST, "powder_taintium", "resources/powders/taintium"));
    public static final Material MAT_NC279 =
            cursed(
                    Material.define(21124, NC279, SMELTABLE, 0xbfbfc7, 0x514967, 0x72758d)
                            .after(MAT_TAINTIUM)
                            .memberShapes(INGOT, DUST, BILLET)
                            .namedId(INGOT, "ingot_nc279", "resources/ingots/nc279")
                            .namedId(DUST, "powder_nc279", "resources/powders/nc279")
                            .namedId(BILLET, "billet_nc279", "resources/billets/nc279"));
    public static final Material MAT_TNALLOY =
            cursed(
                    Material.define(21129, TNALLOY, SMELTABLE, 0xbfc3d1, 0x5d4b83, 0xa6aec0)
                            .autoShapes(CAST_PLATE, WELDED_PLATE)
                            .memberShapes(INGOT)
                            .namedId(INGOT, "ingot_tnalloy", "resources/ingots/tnalloy"));

    public static final List<Material> ALL =
            List.of(MAT_XANAXIUM, MAT_CORIUM, MAT_TAINTIUM, MAT_NC279, MAT_TNALLOY);

    private CursedMaterials() {}

    public static void registerAdditions() {
        Materials.BSCCO.addAutoShapes(FINE_WIRE);
    }

    private static Material cursed(Material.Declaration declaration) {
        return declaration.owner(Cursed.MOD_ID).register();
    }
}
