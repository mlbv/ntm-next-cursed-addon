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

import com.leafia.blockentity.machine.dfc.DfcCore;
import com.leafia.inventory.container.DfcInjectorMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DfcInjectorScreen extends DfcScreen<DfcInjectorMenu> {
    public DfcInjectorScreen(DfcInjectorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166, "leafia:textures/gui/dfc/gui_injector.png");
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mx, int my) {
        var machine = menu.blockEntity();
        var linked = ((com.leafia.blockentity.machine.dfc.DfcTarget) (machine)).dfc$lastCore();
        if (linked != null) {
            DfcCore core = ((com.leafia.blockentity.machine.dfc.DfcCore) (linked));
            if (core.dfc$temperature() >= 1500) blit(graphics, 53, 15, 176, 87, 70, 70);
            else if (core.dfc$temperature() >= 100) blit(graphics, 53, 15, 176, 29, 70, 57);
            else if (linked.tanks[0].getFill() > 0 && linked.tanks[1].getFill() > 0)
                blit(graphics, 72, 36, 176, 0, 32, 28);
        }
        drawFluidBar(graphics, 35, 17, 16, 52, machine.tanks[0]);
        drawFluidBar(graphics, 125, 17, 16, 52, machine.tanks[1]);
        drawFluidGaugeInfo(graphics, mx, my, 35, 16, 16, 52, machine.tanks[0]);
        drawFluidGaugeInfo(graphics, mx, my, 125, 16, 16, 52, machine.tanks[1]);
        super.extractLabels(graphics, mx, my);
    }
}
