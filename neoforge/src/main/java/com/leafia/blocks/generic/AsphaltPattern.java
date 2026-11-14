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

package com.leafia.blocks.generic;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

public enum AsphaltPattern implements StringRepresentable {
    E("e"),
    W("w"),
    WE("we"),
    S("s"),
    SE("se"),
    SW("sw"),
    SWE("swe"),
    N("n"),
    NE("ne"),
    NW("nw"),
    NWE("nwe"),
    NS("ns"),
    NSE("nse"),
    NSW("nsw"),
    NSWE("nswe"),
    Z("z"),
    ZE("ze"),
    ZW("zw"),
    ZWE("zwe"),
    ZS("zs"),
    ZSE("zse"),
    ZSW("zsw"),
    ZSWE("zswe"),
    ZN("zn"),
    ZNE("zne"),
    ZNW("znw"),
    ZNWE("znwe"),
    ZNS("zns"),
    ZNSE("znse"),
    ZNSW("znsw"),
    X("x"),
    XE("xe"),
    XW("xw"),
    XWE("xwe"),
    XS("xs"),
    XSE("xse"),
    XSW("xsw"),
    XSWE("xswe"),
    XN("xn"),
    XNE("xne"),
    XNW("xnw"),
    XNWE("xnwe"),
    XNS("xns"),
    XNSE("xnse"),
    XNSW("xnsw"),
    XZ("xz"),
    XZE("xze"),
    XZW("xzw"),
    XZS("xzs"),
    XZSE("xzse"),
    XZSW("xzsw"),
    XZN("xzn"),
    XZNE("xzne"),
    XZNW("xznw"),
    XZNSWE("xznswe");
    private static final int X_BIT = 32, Z_BIT = 16, N_BIT = 8, S_BIT = 4, W_BIT = 2, E_BIT = 1;
    private static final AsphaltPattern[] BY_MASK = new AsphaltPattern[64];
    private final String name;
    private final int mask;

    static {
        for (AsphaltPattern pattern : values()) BY_MASK[pattern.mask] = pattern;
        alias("xzns", "xns");
        alias("xzwe", "zwe");
        alias("xnswe", "xznswe");
        alias("znswe", "xznswe");
        alias("xznse", "xnse");
        alias("xzswe", "zswe");
        alias("xznwe", "znwe");
        alias("xznsw", "xnsw");
    }

    AsphaltPattern(String name) {
        this.name = name;
        mask = mask(name);
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public int mask() {
        return mask;
    }

    public static AsphaltPattern fromMask(int mask) {
        if (mask <= 0 || mask >= BY_MASK.length)
            throw new IllegalArgumentException("Invalid asphalt pattern mask " + mask);
        return BY_MASK[mask];
    }

    public static int mask(String name) {
        int value = 0;
        for (int i = 0; i < 6; i++)
            if (name.indexOf("xznswe".charAt(i)) >= 0) value |= 1 << (5 - i);
        return value;
    }

    private static void alias(String from, String to) {
        BY_MASK[mask(from)] = BY_MASK[mask(to)];
    }

    public AsphaltPattern rotate(Rotation rotation) {
        int turns =
                switch (rotation) {
                    case NONE -> 0;
                    case CLOCKWISE_90 -> 1;
                    case CLOCKWISE_180 -> 2;
                    case COUNTERCLOCKWISE_90 -> 3;
                };
        int rotated = mask;
        for (int i = 0; i < turns; i++) {
            rotated =
                    ((rotated & X_BIT) != 0 ? Z_BIT : 0)
                            | ((rotated & Z_BIT) != 0 ? X_BIT : 0)
                            | ((rotated & N_BIT) != 0 ? E_BIT : 0)
                            | ((rotated & E_BIT) != 0 ? S_BIT : 0)
                            | ((rotated & S_BIT) != 0 ? W_BIT : 0)
                            | ((rotated & W_BIT) != 0 ? N_BIT : 0);
        }
        return fromMask(rotated);
    }

    public AsphaltPattern mirror(Mirror mirror) {
        int mirrored =
                switch (mirror) {
                    case NONE -> mask;
                    case LEFT_RIGHT ->
                            (mask & ~(N_BIT | S_BIT))
                                    | ((mask & N_BIT) != 0 ? S_BIT : 0)
                                    | ((mask & S_BIT) != 0 ? N_BIT : 0);
                    case FRONT_BACK ->
                            (mask & ~(W_BIT | E_BIT))
                                    | ((mask & W_BIT) != 0 ? E_BIT : 0)
                                    | ((mask & E_BIT) != 0 ? W_BIT : 0);
                };
        return fromMask(mirrored);
    }
}
