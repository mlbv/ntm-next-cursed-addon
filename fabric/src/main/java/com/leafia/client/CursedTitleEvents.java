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

import com.leafia.client.gui.CursedEasterEggScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.util.RandomSource;

public final class CursedTitleEvents {
    private static final RandomSource RANDOM = RandomSource.create();
    private static boolean visited, actuallySeen;

    private CursedTitleEvents() {}

    public static boolean actuallySeen() {
        return actuallySeen;
    }

    public static void visit() {
        if (visited) return;
        visited = true;
        if (RANDOM.nextInt(512) == 0) {
            actuallySeen = true;
            Minecraft.getInstance().gui.setScreen(new CursedEasterEggScreen());
        }
    }
}
