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

import java.util.List;

public final class CursedMixedMaterials {
    public static final List<Material> ALL =
            List.of(
                    new Material(
                            "brick_concrete_mossy",
                            "brickm",
                            "tile.brick_concrete_mossy.name",
                            "Mossy Concrete Bricks"),
                    new Material(
                            "ducrete_brick", "ducrete", "tile.ducrete_brick.name", "Ducrete Brick"),
                    new Material("concrete", "raw", "tile.concrete.name", "Concrete Tile"),
                    new Material(
                            "concrete_light_blue",
                            "light_blue",
                            "tile.concrete_colored.light_blue.name",
                            "Light Blue Concrete"),
                    new Material(
                            "brick_concrete_cracked",
                            "brickc",
                            "tile.brick_concrete_cracked.name",
                            "Cracked Concrete Bricks"),
                    new Material(
                            "concrete_green",
                            "green",
                            "tile.concrete_colored.green.name",
                            "Green Concrete"),
                    new Material(
                            "concrete_black",
                            "black",
                            "tile.concrete_colored.black.name",
                            "Black Concrete"),
                    new Material(
                            "brick_concrete",
                            "brick",
                            "tile.brick_concrete.name",
                            "Concrete Bricks"),
                    new Material(
                            "concrete_white",
                            "white",
                            "tile.concrete_colored.white.name",
                            "White Concrete"),
                    new Material(
                            "concrete_lime",
                            "lime",
                            "tile.concrete_colored.lime.name",
                            "Lime Concrete"),
                    new Material(
                            "brick_concrete_broken",
                            "brickb",
                            "tile.brick_concrete_broken.name",
                            "Broken Concrete Bricks"),
                    new Material(
                            "concrete_silver",
                            "silver",
                            "tile.concrete_colored.silver.name",
                            "Light Gray Concrete"),
                    new Material(
                            "concrete_orange",
                            "orange",
                            "tile.concrete_colored.orange.name",
                            "Orange Concrete"),
                    new Material(
                            "concrete_yellow",
                            "yellow",
                            "tile.concrete_colored.yellow.name",
                            "Yellow Concrete"),
                    new Material(
                            "concrete_purple",
                            "purple",
                            "tile.concrete_colored.purple.name",
                            "Purple Concrete"),
                    new Material(
                            "concrete_magenta",
                            "magenta",
                            "tile.concrete_colored.magenta.name",
                            "Magenta Concrete"),
                    new Material(
                            "concrete_blue",
                            "blue",
                            "tile.concrete_colored.blue.name",
                            "Blue Concrete"),
                    new Material(
                            "concrete_gray",
                            "gray",
                            "tile.concrete_colored.gray.name",
                            "Gray Concrete"),
                    new Material(
                            "concrete_pink",
                            "pink",
                            "tile.concrete_colored.pink.name",
                            "Pink Concrete"),
                    new Material(
                            "concrete_red",
                            "red",
                            "tile.concrete_colored.red.name",
                            "Red Concrete"),
                    new Material(
                            "concrete_cyan",
                            "cyan",
                            "tile.concrete_colored.cyan.name",
                            "Cyan Concrete"),
                    new Material(
                            "concrete_brown",
                            "brown",
                            "tile.concrete_colored.brown.name",
                            "Brown Concrete"));

    private CursedMixedMaterials() {}

    public record Material(String texture, String alias, String legacyKey, String englishName) {}
}
