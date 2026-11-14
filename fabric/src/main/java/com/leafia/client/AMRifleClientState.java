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

import com.leafia.items.weapon.AMRifleContent;
import com.leafia.items.weapon.AMRifleItem;
import com.leafia.items.weapon.AMRifleLock;
import com.leafia.items.weapon.AMRifleState;
import com.leafia.items.weapon.AMRifleTicks;
import com.leafia.items.weapon.AMRifleView;
import com.leafia.packet.AMRifleMenuStatePayload;
import com.leafia.packet.AMRifleStatePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class AMRifleClientState {
    private AMRifleClientState() {}

    public static void receive(AMRifleStatePayload message) {
        var client = Minecraft.getInstance();
        if (client.level == null) return;
        var entity = client.level.getEntity(message.entityId);
        if (!(entity instanceof LivingEntity living)) return;
        ItemStack stack;
        if (entity == client.player && message.inventorySlot >= 0) {
            if (message.inventorySlot >= client.player.getInventory().getContainerSize())
                throw new IllegalArgumentException(
                        "Invalid AM rifle inventory slot " + message.inventorySlot);
            stack = client.player.getInventory().getItem(message.inventorySlot);
        } else if (message.equipmentSlot >= 0) {
            stack = living.getItemBySlot(EquipmentSlot.values()[message.equipmentSlot]);
        } else return;
        if (!(stack.getItem() instanceof AMRifleItem)) return;
        var identity = AMRifleContent.persisted(stack);
        if (!identity.hasSoundId() || identity.soundId() != message.state.soundId()) return;
        AMRifleTicks.carrier(stack)
                .leafia$amView(
                        new AMRifleView(message.state, message.lock, client.level.getGameTime()));
    }

    public static AMRifleState state(ItemStack stack) {
        var view = AMRifleTicks.carrier(stack).leafia$amView();
        if (view == null) return AMRifleContent.persisted(stack).frozen();
        var level = Minecraft.getInstance().level;
        return level != null && level.getGameTime() == view.tick()
                ? view.state()
                : view.state().frozen();
    }

    public static void receiveMenu(AMRifleMenuStatePayload message) {
        var client = Minecraft.getInstance();
        if (client.player == null) return;
        var menu = client.player.containerMenu;
        if (menu.containerId != message.menuId) return;
        var stack =
                message.slotIndex < 0
                        ? menu.getCarried()
                        : menu.getSlot(message.slotIndex).getItem();
        if (!(stack.getItem() instanceof AMRifleItem)) return;
        var identity = AMRifleContent.persisted(stack);
        if (!identity.hasSoundId() || identity.soundId() != message.state.soundId()) return;
        AMRifleTicks.carrier(stack)
                .leafia$amView(
                        new AMRifleView(
                                message.state, AMRifleLock.NONE, client.level.getGameTime()));
    }

    public static AMRifleLock lock(ItemStack stack) {
        var view = AMRifleTicks.carrier(stack).leafia$amView();
        return view == null ? AMRifleLock.NONE : view.lock();
    }
}
