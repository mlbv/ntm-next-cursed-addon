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

import com.hbm.client.gui.InfoContainerScreen;
import com.hbm.items.ModItems;
import com.leafia.blockentity.machine.SolBlasterBlockEntity;
import com.leafia.inventory.container.SolBlasterMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class SolBlasterScreen extends InfoContainerScreen<SolBlasterMenu> {
    private static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/_integrated/machines/crafting/solblaster/gui.png");

    public SolBlasterScreen(SolBlasterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 227);
        titleLabelY = 47;
        inventoryLabelY = 133;
    }

    @Override
    protected int titleCenterX() {
        return 124;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0, 0, 176, 227, 256, 256);
        boolean armed = menu.getSlot(0).getItem().is(ModItems.SOLINIUM_CORE.get());
        for (int i = 0; i < 4; i++) {
            if (SolBlasterBlockEntity.lens(menu.getSlot(i + 1).getItem())) {
                int x = i % 2 * 23, y = i / 2 * 23;
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        TEXTURE,
                        8 + x,
                        8 + y,
                        176 + x,
                        y,
                        23,
                        23,
                        256,
                        256);
            } else armed = false;
        }
        if (armed)
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 53, 86, 176, 46, 16, 16, 256, 256);
        super.extractLabels(graphics, mouseX, mouseY);
    }
}
