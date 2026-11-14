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

package com.leafia.mixin.hbm;

import com.hbm.client.gui.InfoContainerScreen;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.packet.PacketWire;
import com.hbm.util.NumberFormatter;
import com.leafia.client.FuzzyTankWidgets;
import com.leafia.client.SludgeUnits;
import com.leafia.items.machine.FuzzyIdentifierItem;
import com.leafia.packet.FuzzyTankLearnPayload;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = InfoContainerScreen.class, remap = false)
public abstract class MixinScreenInfoContainer
        extends AbstractContainerScreen<AbstractContainerMenu> implements FuzzyTankWidgets {
    @Shadow
    protected abstract boolean checkClick(int x, int y, int left, int top, int width, int height);

    @Inject(method = "drawElectricityInfo", at = @At("HEAD"), cancellable = true)
    private void leafia$electricityUnits(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int width,
            int height,
            long power,
            long maximum,
            CallbackInfo callback) {
        if (!SludgeUnits.enabled()) return;
        callback.cancel();
        if (checkClick(mouseX, mouseY, x, y, width, height))
            graphics.setTooltipForNextFrame(
                    Minecraft.getInstance().font,
                    Component.translatable(
                            "gui.leafia.units.corn",
                            NumberFormatter.formatCompact((long) SludgeUnits.heToCorn(power)),
                            NumberFormatter.formatCompact((long) SludgeUnits.heToCorn(maximum))),
                    mouseX,
                    mouseY);
    }

    @Redirect(
            method = "drawFluidGaugeInfo",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Ljava/util/List;add(Ljava/lang/Object;)Z",
                            ordinal = 1),
            require = 1)
    private boolean leafia$fluidUnits(
            List<Component> lines,
            Object original,
            GuiGraphicsExtractor graphics,
            int mx,
            int my,
            int x,
            int y,
            int width,
            int height,
            FluidTankNTM tank) {
        return lines.add(
                SludgeUnits.enabled()
                        ? Component.translatable(
                                "gui.leafia.units.house",
                                SludgeUnits.millibucketsToHouses(tank.getFill()),
                                SludgeUnits.millibucketsToHouses(tank.getMaxFill()))
                        : (Component) original);
    }

    @Unique private Fluid[] leafia$fluids = new Fluid[4];
    @Unique private int[] leafia$rectangles = new int[16];
    @Unique private int leafia$tanks;
    @Unique private boolean leafia$consumeRelease;

    protected MixinScreenInfoContainer(
            AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float partial) {
        leafia$tanks = 0;
        super.extractRenderState(graphics, x, y, partial);
    }

    @Override
    public void fuzzy$tank(int x, int y, int width, int height, @Nullable Fluid selected) {
        if (leafia$tanks == leafia$fluids.length) {
            leafia$fluids = Arrays.copyOf(leafia$fluids, leafia$tanks * 2);
            leafia$rectangles = Arrays.copyOf(leafia$rectangles, leafia$tanks * 8);
        }
        int at = leafia$tanks * 4;
        leafia$rectangles[at] = x;
        leafia$rectangles[at + 1] = y;
        leafia$rectangles[at + 2] = width;
        leafia$rectangles[at + 3] = height;
        leafia$fluids[leafia$tanks++] = selected == null ? Fluids.EMPTY : selected;
    }

    @Inject(method = "drawFluidGaugeInfo", at = @At("HEAD"))
    private void leafia$tank(
            GuiGraphicsExtractor graphics,
            int mx,
            int my,
            int x,
            int y,
            int width,
            int height,
            FluidTankNTM tank,
            CallbackInfo callback) {
        fuzzy$tank(x, y, width, height, tank.getFluid());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT
                && menu.getCarried().getItem() instanceof FuzzyIdentifierItem) {
            for (int index = leafia$tanks - 1; index >= 0; index--) {
                int at = index * 4;
                if (!checkClick(
                        (int) event.x(),
                        (int) event.y(),
                        leafia$rectangles[at],
                        leafia$rectangles[at + 1],
                        leafia$rectangles[at + 2],
                        leafia$rectangles[at + 3])) continue;
                ((com.leafia.client.FuzzyTankPressHistory) (this)).fuzzy$handledPress();
                leafia$consumeRelease = true;
                PacketWire.sendToServer(
                        new FuzzyTankLearnPayload(
                                menu.containerId,
                                BuiltInRegistries.FLUID.getKey(leafia$fluids[index])));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && leafia$consumeRelease) {
            leafia$consumeRelease = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        leafia$tanks = 0;
        leafia$consumeRelease = false;
        super.removed();
    }
}
