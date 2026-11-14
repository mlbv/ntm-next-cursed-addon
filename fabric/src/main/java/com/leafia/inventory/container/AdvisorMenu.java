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

import com.hbm.packet.PacketWire;
import com.leafia.extprop.AdvisorPlayerState;
import com.leafia.items.CursedItems;
import com.leafia.items.special.Advisor;
import com.leafia.items.special.AdvisorHistoryEntry;
import com.leafia.packet.AdvisorViewPayload;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class AdvisorMenu extends AbstractContainerMenu {
    private final @Nullable ItemStack bound;
    private long sent = -1, revision = -1;
    private List<AdvisorHistoryEntry> history = List.of();

    public AdvisorMenu(int id, Inventory inventory) {
        super(CursedMenus.ADVISOR.get(), id);
        bound = null;
    }

    public AdvisorMenu(int id, Inventory inventory, boolean server) {
        super(CursedMenus.ADVISOR.get(), id);
        bound = inventory.player.getMainHandItem();
    }

    public long revision() {
        return revision;
    }

    public List<AdvisorHistoryEntry> history() {
        return history;
    }

    public void receive(long revision, List<AdvisorHistoryEntry> history) {
        this.revision = revision;
        this.history = List.copyOf(history);
    }

    public void sendView(ServerPlayer player) {
        var state = (AdvisorPlayerState) ((java.lang.Object) (player));
        if (sent == state.advisor$revision()) return;
        sent = state.advisor$revision();
        PacketWire.sendTo(
                new AdvisorViewPayload(containerId, sent, state.advisor$history()), player);
    }

    public void dismiss(ServerPlayer player, long revision, long id) {
        if (!stillValid(player) || player.isSpectator()) return;
        ((com.leafia.extprop.AdvisorPlayerState) (player)).advisor$dismiss(revision, id);
        sent = -1;
        sendView(player);
    }

    @Override
    public boolean stillValid(Player player) {
        return bound == null
                || player.getMainHandItem() == bound && bound.is(CursedItems.ADVISOR.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player instanceof ServerPlayer server) Advisor.cover(server, false);
    }
}
