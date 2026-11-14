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

import com.hbm.blockentity.machine.storage.CrateType;
import com.leafia.inventory.container.RackCrateMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class RackCrateScreen extends AbstractContainerScreen<RackCrateMenu> {
    private final CrateType type;

    public RackCrateScreen(RackCrateMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, menu.getCrateType().guiWidth, menu.getCrateType().guiHeight);
        type = menu.getCrateType();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                type.texture,
                0,
                0,
                0,
                0,
                imageWidth,
                imageHeight,
                256,
                256);
        int titleColor = type == CrateType.TUNGSTEN ? 0xFFA0A0A0 : 0xFF000000 | type.titleColor;
        int inventoryColor =
                type == CrateType.TUNGSTEN ? titleColor : 0xFF000000 | type.inventoryLabelColor;
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, 6, titleColor, false);
        graphics.text(
                font,
                playerInventoryTitle,
                type.inventoryLabelX,
                imageHeight - 94,
                inventoryColor,
                false);
        if (type == CrateType.TUNGSTEN) {
            Component flux = Component.translatable("gui.leafia.crate.energy", "0");
            graphics.text(
                    font,
                    flux,
                    imageWidth - 8 - font.width(flux),
                    imageHeight - 94,
                    titleColor,
                    false);
        }
    }
}
