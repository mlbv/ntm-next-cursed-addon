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
import com.leafia.client.SludgeUnits;
import com.leafia.inventory.container.DfcCoreMenu;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class DfcCoreScreen extends DfcScreen<DfcCoreMenu> {
    public DfcCoreScreen(DfcCoreMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 204, "leafia:textures/gui/dfc/gui_core.png");
        inventoryLabelY = 110;
    }

    @Override
    protected boolean drawTitle() {
        return false;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mx, int my) {
        var machine = menu.blockEntity();
        DfcCore core = ((com.leafia.blockentity.machine.dfc.DfcCore) (machine));
        if (core.dfc$temperature() < core.dfc$meltingPoint())
            blit(
                    graphics,
                    7,
                    98,
                    0,
                    204,
                    scaled(core.dfc$temperature(), core.dfc$meltingPoint(), 70),
                    4);
        else
            blit(
                    graphics,
                    7,
                    98,
                    0,
                    224 + 4 * ((int) Math.floorMod(machine.getLevel().getGameTime(), 8) / 4),
                    70,
                    4);
        blit(graphics, 7, 102, 0, 208, scaled(Math.sqrt(core.dfc$stabilization() * 10), 10, 70), 4);
        blit(graphics, 84, 98, 0, 216, scaled(core.dfc$containedEnergy(), 100_000, 70), 4);
        blit(graphics, 84, 102, 0, 220, scaled(core.dfc$expellingEnergy(), 100_000, 70), 4);
        graphics.pose().pushMatrix();
        graphics.pose()
                .translate(165, 102)
                .scale(.4F, .4F)
                .rotate(
                        (float)
                                (Math.min(
                                                (core.dfc$potentialGain() - 1) / 9,
                                                core.dfc$dialMaximum())
                                        * Math.PI
                                        * 2));
        graphics.pose().translate(-2.5F, -9.5F);
        blit(graphics, 0, 0, 176, 0, 5, 12);
        graphics.pose().popMatrix();
        if (core.dfc$hasCatalysts()) blit(graphics, 70, 29, 220, 0, 36, 36);
        drawFluidBar(graphics, 8, 8, 16, 80, machine.tanks[0]);
        drawFluidBar(graphics, 152, 8, 16, 80, machine.tanks[1]);
        drawFluidGaugeInfo(graphics, mx, my, 8, 7, 16, 80, machine.tanks[0]);
        drawFluidGaugeInfo(graphics, mx, my, 152, 7, 16, 80, machine.tanks[1]);
        if (core.dfc$temperature() >= 250_000_000D)
            info(graphics, mx, my, 7, 98, 70, 4, "gui.leafia.dfc.temperature_error");
        else if (SludgeUnits.enabled())
            info(
                    graphics,
                    mx,
                    my,
                    7,
                    98,
                    70,
                    4,
                    "gui.leafia.dfc.temperature_sludge",
                    String.format(
                            Locale.ROOT,
                            "%.1f",
                            SludgeUnits.celsiusToGrille(core.dfc$temperature())),
                    (int) SludgeUnits.celsiusToGrille(core.dfc$meltingPoint()));
        else
            info(
                    graphics,
                    mx,
                    my,
                    7,
                    98,
                    70,
                    4,
                    "gui.leafia.dfc.temperature",
                    String.format(Locale.ROOT, "%.1f", core.dfc$temperature()),
                    core.dfc$meltingPoint());
        info(
                graphics,
                mx,
                my,
                7,
                102,
                70,
                4,
                "gui.leafia.dfc.stabilization",
                Math.round(core.dfc$stabilization() * 100));
        if (core.dfc$containedEnergy() >= 250_000_000D)
            info(graphics, mx, my, 84, 98, 70, 4, "gui.leafia.dfc.contained_error");
        else
            info(
                    graphics,
                    mx,
                    my,
                    84,
                    98,
                    70,
                    4,
                    "gui.leafia.dfc.contained",
                    String.format(Locale.ROOT, "%.3f", core.dfc$containedEnergy()));
        info(
                graphics,
                mx,
                my,
                84,
                102,
                70,
                4,
                SludgeUnits.enabled()
                        ? "gui.leafia.dfc.expelling_sludge"
                        : "gui.leafia.dfc.expelling",
                String.format(
                        Locale.ROOT,
                        "%.3f",
                        SludgeUnits.enabled()
                                ? SludgeUnits.perSecondToPerStevejob(core.dfc$expellingEnergy())
                                : core.dfc$expellingEnergy()));
        info(
                graphics,
                mx,
                my,
                161,
                98,
                8,
                8,
                "gui.leafia.dfc.potential",
                Math.round(core.dfc$potentialGain() * 100));
        graphics.text(font, title, imageWidth - 8 - font.width(title), 110, 0xFF404040, false);
        super.extractLabels(graphics, mx, my);
    }
}
