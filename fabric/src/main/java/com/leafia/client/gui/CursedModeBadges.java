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

package com.leafia.client.gui;

import com.hbm.config.ModeStatus;
import com.leafia.client.SeismicClientState;
import com.leafia.handler.cataclysm.CataclysmClientState;
import com.leafia.world.CursedWorldClientConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class CursedModeBadges {
    public static final Identifier TEXTURE = Identifier.parse("leafia:textures/badges.png");

    private CursedModeBadges() {}

    public static void extract(GuiGraphicsExtractor graphics) {
        int nativeFlags = ModeStatus.clientBadges;
        int x = 2 + Integer.bitCount(nativeFlags & 15) * 26;
        boolean schizo = CursedWorldClientConfig.schizoMode();
        boolean structural = SeismicClientState.automatic();
        boolean mode128 = (nativeFlags & ModeStatus.MODE_328) != 0 && schizo && structural;
        boolean cataclysm = CataclysmClientState.enabled();
        if (schizo) {
            draw(graphics, x, 0, 0);
            x += 26;
        }
        if (structural) {
            draw(graphics, x, 24, 0);
            x += 26;
        }
        if (mode128) {
            draw(graphics, x, 0, 8);
            x += 26;
        }
        if (cataclysm) {
            draw(graphics, x, 48, 0);
            x += 26;
        }
        if (mode128 && cataclysm) draw(graphics, x, 24, 8);
    }

    private static void draw(GuiGraphicsExtractor graphics, int x, int u, int v) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, 2, u, v, 24, 8, 256, 256);
    }
}
