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

import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.turbine.TurbineComponentBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbinePart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;

public final class TurbineCursor {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/_integrated/machines/modular_turbines/cursor.png");

    private TurbineCursor() {}

    public static boolean extract(GuiGraphicsExtractor graphics) {
        var client = Minecraft.getInstance();
        if (client.level == null
                || client.player == null
                || !(client.hitResult instanceof BlockHitResult hit)) return false;
        var state = ChunkUtil.blockStateIfLoaded(client.level, hit.getBlockPos());
        if (state == null) return false;
        var owner = MultiblockSurface.coreOfAny(client.level, hit.getBlockPos(), state);
        if (owner == null) return false;
        if (!(ChunkUtil.blockEntityIfLoaded(client.level, owner)
                        instanceof TurbineComponentBlockEntity component)
                || component.part().role() != TurbinePart.Role.BLADES) return false;
        boolean inverse = client.player.getXRot() < 0;
        float angle =
                (component.direction().toYRot() - client.player.getYRot()) * (inverse ? -1 : 1)
                        + (inverse ? 180 : 0);
        graphics.pose().pushMatrix();
        graphics.pose()
                .translate(graphics.guiWidth() / 2F, graphics.guiHeight() / 2F)
                .rotate((float) Math.toRadians(angle));
        graphics.blit(RenderPipelines.CROSSHAIR, TEXTURE, -6, -6, 0, 0, 12, 12, 256, 256);
        graphics.pose().popMatrix();
        return true;
    }
}
