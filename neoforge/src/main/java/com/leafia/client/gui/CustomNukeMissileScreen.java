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
import com.hbm.client.gui.NukeCustomScreen;
import com.hbm.explosion.ExplosionNukeCustom;
import com.hbm.explosion.assembly.ChargeYield;
import com.hbm.util.RegistryUtil;
import com.hbm.util.TooltipStyle;
import com.leafia.inventory.container.CustomNukeMissileMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class CustomNukeMissileScreen extends InfoContainerScreen<CustomNukeMissileMenu> {
    private static final Identifier TEXTURE =
            RegistryUtil.id("textures/gui/weapon/gun_bomb_schematic.png");
    private static final int PIP_Y = 89, PIP_SIZE = 18;
    private static final int[] PIP_X = {16, 34, 52, 70, 88, 106, 142};
    private static final int[] PIP_V = {0, 18, 36, 54, 72, 90, 108};

    public CustomNukeMissileScreen(
            CustomNukeMissileMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 222);
    }

    private static List<Component> lines(String key) {
        List<Component> out = new ArrayList<>();
        for (Component s : TooltipStyle.lines(Component.translatable(key))) out.add(s);
        return out;
    }

    private static int litStage(ChargeYield bomb) {
        if (bomb.antiMass() > 0) return 6;
        if (bomb.schrabidium() > 0) return 5;
        if (bomb.antimatter() > 0) return 3;
        if (bomb.thermonuclear() > 0) return 2;
        if (bomb.nuclear() > 0) return 1;
        if (bomb.conventional() > 0) return 0;
        return -1;
    }

    @Override
    public void extractBackground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        ChargeYield bomb = menu.warhead();
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                TEXTURE,
                leftPos,
                topPos,
                0.0F,
                0.0F,
                imageWidth,
                imageHeight,
                256,
                256);
        int lit = litStage(bomb);
        if (lit >= 0) {
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    leftPos + PIP_X[lit],
                    topPos + PIP_Y,
                    176.0F,
                    PIP_V[lit],
                    PIP_SIZE,
                    PIP_SIZE,
                    256,
                    256);
        }
        if (bomb.fallout() > 0
                && bomb.nuclear() > 0
                && bomb.antimatter() == 0
                && bomb.schrabidium() == 0
                && bomb.antiMass() == 0) {
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    leftPos + PIP_X[4],
                    topPos + PIP_Y,
                    176.0F,
                    PIP_V[4],
                    PIP_SIZE,
                    PIP_SIZE,
                    256,
                    256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        ChargeYield bomb = menu.warhead();
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, 6, -12566464, false);
        graphics.text(font, playerInventoryTitle, 8, imageHeight - 96 + 2, -12566464, false);
        stage(
                graphics,
                mouseX,
                mouseY,
                0,
                "desc.gui.nukeCustom.tnt",
                bomb.conventional(),
                Math.min(bomb.conventional(), ExplosionNukeCustom.MAX_TNT));
        stage(
                graphics,
                mouseX,
                mouseY,
                1,
                "desc.gui.nukeCustom.nuke",
                bomb.nuclear(),
                bomb.adjustedNuclear());
        stage(
                graphics,
                mouseX,
                mouseY,
                2,
                "desc.gui.nukeCustom.hydro",
                bomb.thermonuclear(),
                bomb.adjustedThermonuclear());
        stage(
                graphics,
                mouseX,
                mouseY,
                3,
                "desc.gui.nukeCustom.amat",
                bomb.antimatter(),
                bomb.adjustedAntimatter());
        stage(
                graphics,
                mouseX,
                mouseY,
                4,
                "desc.gui.nukeCustom.dirty",
                bomb.fallout(),
                Math.min(bomb.fallout(), ExplosionNukeCustom.MAX_DIRTY));
        stage(
                graphics,
                mouseX,
                mouseY,
                5,
                "desc.gui.nukeCustom.schrab",
                bomb.schrabidium(),
                bomb.adjustedSchrabidium());
        drawCustomInfoStat(
                graphics,
                mouseX,
                mouseY,
                PIP_X[6],
                PIP_Y,
                PIP_SIZE,
                PIP_SIZE,
                lines("desc.gui.nukeCustom.euph"));
        super.extractLabels(graphics, mouseX, mouseY);
    }

    private void stage(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            int pip,
            String key,
            float level,
            float adjusted) {
        List<Component> text = new ArrayList<>();
        text.add(NukeCustomScreen.stageHead(key, level, adjusted));
        text.addAll(lines(key));
        drawCustomInfoStat(graphics, mouseX, mouseY, PIP_X[pip], PIP_Y, PIP_SIZE, PIP_SIZE, text);
    }
}
