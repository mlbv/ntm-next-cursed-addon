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

package com.leafia.items.weapon;

import com.hbm.packet.PacketWire;
import com.leafia.items.CursedDataComponents;
import com.leafia.packet.AMRifleMenuStatePayload;
import com.leafia.packet.AMRifleStatePayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class AMRifleTicks {
    private AMRifleTicks() {}

    public static AMRifleTickState carrier(ItemStack stack) {
        return ((com.leafia.items.weapon.AMRifleTickState) (java.lang.Object) (stack));
    }

    public static AMRifleState state(ItemStack stack) {
        var carrier = carrier(stack);
        return carrier.leafia$amInitialized()
                ? carrier.leafia$amState()
                : AMRifleContent.persisted(stack);
    }

    public static void state(ItemStack stack, AMRifleState state) {
        carrier(stack).leafia$amState(state);
    }

    public static AMRifleLock lock(ItemStack stack) {
        return carrier(stack).leafia$amLock();
    }

    public static void lock(ItemStack stack, AMRifleLock lock) {
        carrier(stack).leafia$amLock(lock);
    }

    public static void enter(ItemStack stack, ServerLevel level) {
        var carrier = carrier(stack);
        if (carrier.leafia$amInitialized()) return;
        var state = AMRifleContent.persisted(stack);
        if (!state.hasSoundId()) state = state.sound(level.getRandom().nextLong());
        carrier.leafia$amState(state);
        stack.set(CursedDataComponents.STATE.get(), state.baseline());
    }

    public static ItemStack forSave(ItemStack stored, ItemStack source) {
        if (!(source.getItem() instanceof AMRifleItem)) return stored;
        var carrier = carrier(source);
        var view = carrier.leafia$amView();
        if (!carrier.leafia$amInitialized() && view == null) return stored;
        var state = carrier.leafia$amInitialized() ? carrier.leafia$amState() : view.state();
        if (stored == source) stored = source.copy();
        stored.set(CursedDataComponents.STATE.get(), state.frozen());
        carrier(stored).leafia$amReset();
        return stored;
    }

    public static void transferView(ItemStack previous, ItemStack replacement) {
        var view = carrier(previous).leafia$amView();
        if (view == null
                || !(replacement.getItem() instanceof AMRifleItem)
                || carrier(replacement).leafia$amView() != null) return;
        var identity = AMRifleContent.persisted(replacement);
        if (!identity.equals(identity.baseline())) return;
        if (identity.hasSoundId() && identity.soundId() == view.state().soundId())
            carrier(replacement).leafia$amView(view);
    }

    public static void publish(
            ItemStack stack, LivingEntity entity, @Nullable EquipmentSlot equipment) {
        var carrier = carrier(stack);
        var state = carrier.leafia$amState();
        int slot = -1, equip = equipment == null ? -1 : equipment.ordinal();
        long binding;
        if (entity instanceof ServerPlayer player) {
            if (equipment == EquipmentSlot.MAINHAND) slot = player.getInventory().getSelectedSlot();
            else if (equipment == null) {
                for (int i = 0; i < player.getInventory().getContainerSize(); i++)
                    if (player.getInventory().getItem(i) == stack) {
                        slot = i;
                        break;
                    }
            }
            if (slot < 0 && equipment == null)
                throw new IllegalStateException("AM rifle tick has no physical player slot");
            binding = ((long) entity.getId() << 32) | ((long) (slot + 1) << 8) | (equip + 1);
        } else {
            binding = ((long) entity.getId() << 32) | (equip + 1);
        }
        boolean rebound = binding != carrier.leafia$amBinding();
        if (!rebound && !carrier.leafia$amDirty() && state.phase() == 0 && state.fan() == 0) return;
        if (entity instanceof ServerPlayer player) {
            if (rebound) {
                player.containerMenu.broadcastChanges();
            }
            PacketWire.sendTo(
                    new AMRifleStatePayload(
                            entity.getId(), slot, equip, state, carrier.leafia$amLock()),
                    player);
        }
        if (equipment != null && entity.getItemBySlot(equipment) == stack)
            PacketWire.sendToAllTracking(
                    new AMRifleStatePayload(
                            entity.getId(), -1, equip, state, carrier.leafia$amLock()),
                    entity);
        carrier.leafia$amBinding(binding);
        if (!rebound || equipment == null) carrier.leafia$amClean();
    }

    public static void menu(ServerPlayer player, AbstractContainerMenu menu) {
        var snapshots = (AMRifleMenuCarrier) (Object) menu;
        boolean flushed = false;
        for (int index = -1; index < menu.slots.size(); index++) {
            if (index >= 0 && menu.getSlot(index).container == player.getInventory()) continue;
            var stack = index < 0 ? menu.getCarried() : menu.getSlot(index).getItem();
            if (!(stack.getItem() instanceof AMRifleItem)) {
                snapshots.leafia$amMenuClear(index);
                continue;
            }
            var carrier = carrier(stack);
            if (!carrier.leafia$amInitialized()) {
                snapshots.leafia$amMenuClear(index);
                continue;
            }
            var state = carrier.leafia$amState().frozen();
            if (!snapshots.leafia$amMenuChanged(index, stack, state)) continue;
            if (!flushed) {
                menu.broadcastChanges();
                flushed = true;
            }
            PacketWire.sendTo(new AMRifleMenuStatePayload(menu.containerId, index, state), player);
            carrier.leafia$amBinding(0);
        }
    }

    public static void startTracking(Entity tracked, ServerPlayer viewer) {
        if (!(tracked instanceof LivingEntity living)) return;
        for (var equipment : EquipmentSlot.values()) {
            var stack = living.getItemBySlot(equipment);
            if (!(stack.getItem() instanceof AMRifleItem)) continue;
            var state = state(stack);
            if (state.hasSoundId())
                PacketWire.sendTo(
                        new AMRifleStatePayload(
                                tracked.getId(), -1, equipment.ordinal(), state, lock(stack)),
                        viewer);
        }
    }
}
