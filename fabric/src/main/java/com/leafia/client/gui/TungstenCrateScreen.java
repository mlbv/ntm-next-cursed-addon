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
import com.leafia.inventory.container.TungstenCrateMenu;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class TungstenCrateScreen extends AbstractContainerScreen<TungstenCrateMenu> {
    public static final Identifier HOT =
            Identifier.parse("leafia:textures/gui/storage/gui_crate_tungsten_hot.png");
    private static final DecimalFormat NUMBER =
            new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final String[] SUFFIX = {"k", "M", "G", "T", "P", "E"};
    private long previous = Long.MIN_VALUE;
    private Component flux;

    public TungstenCrateScreen(TungstenCrateMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 168);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        boolean hot = menu.blockEntity().getBlockState().getValue(BlockStateProperties.LIT);
        int color = hot ? 0xFFFFCA53 : 0xFFA0A0A0;
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                hot ? HOT : CrateType.TUNGSTEN.texture,
                0,
                0,
                0,
                0,
                imageWidth,
                imageHeight,
                256,
                256);
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, 6, color, false);
        graphics.text(font, playerInventoryTitle, 8, imageHeight - 94, color, false);
        long energy =
                ((com.leafia.blockentity.machine.storage.CrateHeat) (menu.blockEntity())).lastSPK();
        if (energy != previous) {
            previous = energy;
            flux = Component.translatable("gui.leafia.crate.energy", shorten(energy));
        }
        graphics.text(
                font, flux, imageWidth - 8 - font.width(flux), imageHeight - 94, color, false);
    }

    private static String shorten(long energy) {
        for (int exponent = 18; exponent >= 3; exponent -= 3)
            if (energy >= Math.pow(10, exponent)) {
                double value = BigDecimal.valueOf(energy).movePointLeft(exponent).doubleValue();
                float rounded = (float) (Math.round(value * 100) / 100F);
                return NUMBER.format(rounded) + SUFFIX[exponent / 3 - 1];
            }
        return Long.toString(energy);
    }
}
