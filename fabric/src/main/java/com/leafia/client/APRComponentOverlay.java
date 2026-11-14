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

import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.ToolType;
import com.hbm.util.GameTime;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.machine.apr.APRComponentBlock;
import com.leafia.blocks.machine.apr.APRComponentContent;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public final class APRComponentOverlay {
    private APRComponentOverlay() {}

    public static void build(Level level, BlockPos pos, LookOverlay info) {
        if (ToolType.getType(Minecraft.getInstance().player.getMainHandItem()) != ToolType.TORCH)
            return;
        var state = level.getBlockState(pos);
        if (!state.is(CursedBlocks.APR_COMPONENT.get())
                || state.getValue(APRComponentBlock.TYPE) != APRComponentBlock.Type.HULL) return;
        info.title(APRComponentContent.stack(APRComponentBlock.Type.HULL).getHoverName());
        info.row(Component.translatable("desc.tooling.requires"), 0xFFAA00);
        for (var material : APRComponentBlock.assemblyCost()) {
            var display = material.extractForCyclingDisplay(GameTime.millis(level), 20);
            if (!display.isEmpty())
                info.row(
                        Component.translatable(
                                "desc.tooling.material",
                                display.getHoverName(),
                                display.getCount()));
        }
    }
}
