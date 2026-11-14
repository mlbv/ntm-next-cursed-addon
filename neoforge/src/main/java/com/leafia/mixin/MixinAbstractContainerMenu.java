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

package com.leafia.mixin;

import com.leafia.items.weapon.AMRifleMenuCarrier;
import com.leafia.items.weapon.AMRifleState;
import com.leafia.items.weapon.AMRifleTicks;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class MixinAbstractContainerMenu implements AMRifleMenuCarrier {
    @Unique private ItemStack[] leafia$menuStacks;
    @Unique private AMRifleState[] leafia$menuFrames;

    @Override
    public boolean leafia$amMenuChanged(int slot, ItemStack stack, AMRifleState state) {
        int size = ((AbstractContainerMenu) (Object) this).slots.size() + 1;
        if (leafia$menuStacks == null || leafia$menuStacks.length != size) {
            leafia$menuStacks = new ItemStack[size];
            leafia$menuFrames = new AMRifleState[size];
        }
        int index = slot + 1;
        if (leafia$menuStacks[index] == stack && state.equals(leafia$menuFrames[index]))
            return false;
        leafia$menuStacks[index] = stack;
        leafia$menuFrames[index] = state;
        return true;
    }

    @Override
    public void leafia$amMenuClear(int slot) {
        if (leafia$menuStacks == null) return;
        if (leafia$menuStacks.length != ((AbstractContainerMenu) (Object) this).slots.size() + 1) {
            leafia$amMenuReset();
            return;
        }
        leafia$menuStacks[slot + 1] = null;
        leafia$menuFrames[slot + 1] = null;
    }

    @Override
    public void leafia$amMenuReset() {
        leafia$menuStacks = null;
        leafia$menuFrames = null;
    }

    @Inject(method = "setCarried", at = @At("HEAD"))
    private void leafia$replaceCursor(ItemStack incoming, CallbackInfo ci) {
        AMRifleTicks.transferView(((AbstractContainerMenu) (Object) this).getCarried(), incoming);
    }

    @Inject(method = "setItem", at = @At("HEAD"))
    private void leafia$replaceMenuSlot(
            int slot, int stateId, ItemStack incoming, CallbackInfo ci) {
        AMRifleTicks.transferView(
                ((AbstractContainerMenu) (Object) this).getSlot(slot).getItem(), incoming);
    }

    @Inject(method = "initializeContents", at = @At("HEAD"))
    private void leafia$replaceMenuContents(
            int stateId, List<ItemStack> incoming, ItemStack carried, CallbackInfo ci) {
        var menu = (AbstractContainerMenu) (Object) this;
        for (int index = 0; index < menu.slots.size(); index++)
            AMRifleTicks.transferView(menu.getSlot(index).getItem(), incoming.get(index));
        AMRifleTicks.transferView(menu.getCarried(), carried);
    }
}
