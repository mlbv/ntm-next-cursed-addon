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
import com.hbm.items.ModItems;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import com.leafia.control.ControlProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class CursedControlHud {
    private CursedControlHud() {}

    public static void extract(GuiGraphicsExtractor graphics) {
        var client = Minecraft.getInstance();
        if (client.level == null
                || client.player == null
                || !client.player.getMainHandItem().is(ModItems.DETONATOR_MULTI.get())
                || !(client.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return;
        var position = hit.getBlockPos();
        var state = ChunkUtil.blockStateIfLoaded(client.level, position);
        if (state == null) return;
        var core = MultiblockSurface.coreOfAny(client.level, position, state);
        var entity = ChunkUtil.blockEntityIfLoaded(client.level, core == null ? position : core);
        if (!(entity instanceof ControlProvider controllable)
                || !controllable.controlEndpointActive()
                || entity instanceof ControlPanelBlockEntity) return;
        var text = Component.translatable("gui.leafia.ccp_compatible");
        graphics.pose().pushMatrix();
        graphics.pose()
                .translate(
                        graphics.guiWidth() / 2F - client.font.width(text) / 2F,
                        graphics.guiHeight() / 6F * 2);
        graphics.text(client.font, text, 0, 0, 0xFF55FF55, true);
        graphics.pose().popMatrix();
    }
}
