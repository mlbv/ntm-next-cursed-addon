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

package com.leafia.items.weapon;

import net.minecraft.resources.Identifier;

public enum CursedShieldKind {
    STEEL("steel", 750, "steel", "steel_shield", "steel_shield_blank"),
    TITANIUM("titanium", 1000, "titanium", "titanium_shield", "titanium_shield_blank"),
    ELEC("elec", 450, "polymer", "elec_shield", "elec_shield_blank"),
    PU238("pu238", 300, "plutonium_238", "pu238", "pu238"),
    FISSITE("fissite", 2500, "fissite", "fissite", "fissite"),
    MYSTICITE("mysticite", 0, "mysticite", "mysticite", "mysticite");
    private final String id, repairMaterial, texture, blankTexture;
    private final int durability;

    CursedShieldKind(
            String id, int durability, String repairMaterial, String texture, String blankTexture) {
        this.id = id;
        this.durability = durability;
        this.repairMaterial = repairMaterial;
        this.texture = texture;
        this.blankTexture = blankTexture;
    }

    public String id() {
        return id;
    }

    public int durability() {
        return durability;
    }

    public String repairMaterial() {
        return repairMaterial;
    }

    public Identifier texture(boolean decorated) {
        return Identifier.parse(
                "leafia:textures/_integrated/items/shields/"
                        + (decorated ? blankTexture : texture)
                        + ".png");
    }

    public boolean dash() {
        return this == FISSITE || this == MYSTICITE;
    }

    public boolean absorbsBullets() {
        return this == ELEC || this == MYSTICITE;
    }
}
