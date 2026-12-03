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

package com.leafia.inventory.container;

import com.hbm.capability.ForeignBridges;
import com.hbm.inventory.container.BlockEntityMenu;
import com.hbm.packet.PacketWire;
import com.hbm.platform.Platform;
import com.leafia.blockentity.machine.pwr.PWRControls;
import com.leafia.blockentity.machine.pwr.PWRFuelTransfer;
import com.leafia.blockentity.machine.pwr.PWRMenuView;
import com.leafia.blockentity.machine.pwr.PWRTerminalBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRTerminalLayout;
import com.leafia.packet.PWRMenuActionPayload;
import com.leafia.packet.PWRMenuViewPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class PWRTerminalMenu extends BlockEntityMenu<PWRTerminalBlockEntity> {
    public static final int PLAYER_SLOTS = 36, RESOURCE_START = 36, FUEL_START = 39;
    private final Inventory inventory;
    private final Container resources;
    private final PWRTerminalBlockEntity.@Nullable Session session;
    private PWRMenuView view;

    public PWRTerminalMenu(
            int id,
            Inventory inventory,
            PWRTerminalBlockEntity terminal,
            PWRMenuView view,
            PWRTerminalBlockEntity.@Nullable Session session) {
        super(CursedMenus.LWR_TERMINAL.get(), id, terminal);
        this.inventory = inventory;
        this.session = session;
        this.view = view;
        resources = session == null ? new SimpleContainer(3) : session.choice().payload();
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 9; column++)
                addSlot(
                        new PlayerSlot(
                                inventory, column + row * 9 + 9, 53 + column * 18, 36 + row * 18));
        for (int column = 0; column < 9; column++)
            addSlot(new PlayerSlot(inventory, column, 53 + column * 18, 94));
        addSlot(new ResourceSlot(resources, 0, 5, 43));
        addSlot(new ResourceSlot(resources, 1, -22, 79));
        addSlot(new ResourceSlot(resources, 2, -22, 97));
        for (int i = 0; i < view.fuels().size(); i++)
            addSlot(
                    new RemoteSlot(
                            session == null ? new SimpleContainer(1) : session.fuelOwners().get(i),
                            0,
                            0,
                            0,
                            view.fuels().get(i),
                            0,
                            0));
        if (session != null) {
            ForeignBridges.of(session.choice().owner()).bind(this);
            for (var fuel : session.fuelOwners()) ForeignBridges.of(fuel).bind(this);
        }
    }

    public PWRMenuView view() {
        return view;
    }

    public void receiveView(PWRMenuView replacement) {
        if (replacement.generation() != view.generation()
                || !replacement.terminal().equals(view.terminal())
                || !replacement.fuels().equals(view.fuels())
                || !replacement.layout().equals(view.layout()))
            throw new IllegalArgumentException("PWR menu update attempted to replace bound slots");
        view = replacement;
    }

    public void reposition(PWRTerminalLayout.View projection) {
        if (!inventory.player.level().isClientSide())
            throw new IllegalStateException("PWR slot views can only resize on the client");
        for (int i = 0; i < slots.size(); i++) {
            var old = slots.get(i);
            Slot replacement;
            if (i < FUEL_START) {
                int x, y;
                if (i < 27) {
                    x = 53 + (i % 9) * 18;
                    y = 36 + (i / 9) * 18;
                } else if (i < 36) {
                    x = 53 + (i - 27) * 18;
                    y = 94;
                } else {
                    x = i == 36 ? 5 : -22;
                    y = i == 36 ? 43 : i == 37 ? 79 : 97;
                }
                y += projection.containerOffset();
                replacement =
                        i < 36
                                ? new PlayerSlot(old.container, old.getContainerSlot(), x, y)
                                : new ResourceSlot(old.container, old.getContainerSlot(), x, y);
            } else {
                var fuel = view.fuels().get(i - FUEL_START);
                int rawX = projection.rawSlotX(fuel.x()) + 1,
                        rawY = projection.rawSlotY(fuel.z()) + 1;
                replacement =
                        new RemoteSlot(
                                old.container,
                                old.getContainerSlot(),
                                (int) (rawX * projection.scale()) - projection.left(),
                                (int) (rawY * projection.scale()) - projection.top(),
                                fuel,
                                rawX,
                                rawY);
            }
            replacement.index = old.index;
            slots.set(i, replacement);
        }
    }

    @Override
    protected boolean usableBy(Player player) {
        var terminal = blockEntity();
        return player.level() == terminal.getLevel()
                && player.isWithinBlockInteractionRange(terminal.getBlockPos(), 4)
                && (session == null || terminal.matches(session));
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (session == null) return;
        ForeignBridges.of(session.choice().owner()).unbind(this);
        for (var fuel : session.fuelOwners()) ForeignBridges.of(fuel).unbind(this);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMove(
                player,
                index,
                false,
                stack ->
                        index < PLAYER_SLOTS
                                ? moveItemStackToFiltered(stack, FUEL_START, slots.size(), false)
                                : moveItemStackToFiltered(stack, 0, PLAYER_SLOTS, true));
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (session == null || !stillValid(inventory.player)) return;
        var replacement = blockEntity().refresh(session);
        if (!replacement.equals(view)) {
            view = replacement;
            PacketWire.sendTo(
                    new PWRMenuViewPayload(containerId, view), (ServerPlayer) inventory.player);
        }
    }

    public boolean action(
            PWRMenuActionPayload.Action action,
            int index,
            double number,
            String name,
            Player player) {
        if (session == null
                || !stillValid(player)
                || PWRFuelTransfer.transactionOpen()
                || session.choice().payload().failureInProgress()) return false;
        var payload = session.choice().payload();
        return switch (action) {
            case MASTER -> {
                if (view.formed()) yield PWRControls.master(blockEntity(), number);
                payload.master(number);
                yield true;
            }
            case DEMAND -> {
                if (view.formed()) yield PWRControls.demand(blockEntity(), name, number);
                if (!payload.demands().containsKey(name)) yield false;
                payload.demand(name, number);
                yield true;
            }
            case COMPRESSION -> payload.coolant.setCompression(index);
            case DRAIN -> payload.drainToResource(index);
            case REMOVE_DEMAND -> {
                if (view.formed()) yield false;
                yield payload.forgetDemand(name);
            }
            case PAGE -> blockEntity().open(player, index);
        };
    }

    private static final class PlayerSlot extends Slot {
        PlayerSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean isHighlightable() {
            return false;
        }
    }

    private static class ResourceSlot extends Slot {
        ResourceSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean isHighlightable() {
            return false;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return Platform.canFitInsideContainerItems(stack)
                    && container.canPlaceItem(getContainerSlot(), stack);
        }
    }

    public static final class RemoteSlot extends ResourceSlot {
        public final PWRMenuView.Fuel fuel;
        public final int rawX, rawY;

        RemoteSlot(
                Container container,
                int index,
                int x,
                int y,
                PWRMenuView.Fuel fuel,
                int rawX,
                int rawY) {
            super(container, index, x, y);
            this.fuel = fuel;
            this.rawX = rawX;
            this.rawY = rawY;
        }

        @Override
        public boolean isHighlightable() {
            return false;
        }
    }
}
