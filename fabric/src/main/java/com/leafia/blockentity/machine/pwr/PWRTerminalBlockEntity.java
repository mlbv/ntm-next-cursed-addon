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

package com.leafia.blockentity.machine.pwr;

import com.hbm.packet.PacketWire;
import com.hbm.util.ChunkUtil;
import com.leafia.advancement.PWRAdvancements;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.pwr.PWRTerminalBlock;
import com.leafia.inventory.container.CursedMenus;
import com.leafia.inventory.container.PWRTerminalMenu;
import com.leafia.packet.PWRMenuViewPayload;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class PWRTerminalBlockEntity extends PWRFluidBlockEntity implements MenuProvider {
    public record Choice(PWRComponentBlockEntity owner, PWRStorage payload) {}

    public record Session(
            PWRMenuView view,
            Choice choice,
            List<PWRFuelBlockEntity> fuelOwners,
            long layoutVersion) {}

    private List<PWRMenuView.Cell> cells = List.of();
    private List<PWRMenuView.Fuel> fuels = List.of();
    private int[] controlCells = new int[0];
    private PWRControlBlockEntity[] projectedControls = new PWRControlBlockEntity[0];
    private PWRTerminalLayout layout = new PWRTerminalLayout(0, 0, 0, 0);
    private long layoutVersion;
    private int generation;
    private @Nullable Session opening;
    private @Nullable PWRMenuView receivedOpening;

    public PWRTerminalBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.LWR_TERMINAL.get(), position, state, Kind.LOOP);
    }

    @Override
    protected void diagnosed(PWRTopology.Result result) {
        var facing = getBlockState().getValue(PWRTerminalBlock.FACING);
        var nextCells = new ArrayList<PWRMenuView.Cell>();
        var nextFuels = new ArrayList<PWRMenuView.Fuel>();
        var controlIndices = new IntArrayList();
        var controls = new ArrayList<PWRControlBlockEntity>();
        int minX = Integer.MAX_VALUE,
                maxX = Integer.MIN_VALUE,
                minZ = Integer.MAX_VALUE,
                maxZ = Integer.MIN_VALUE;
        for (var projected : result.projection()) {
            var position = projected.position();
            var state = ChunkUtil.blockStateIfLoaded(level, position);
            if (state == null) continue;
            var local = PWRTerminalLayout.toLocal(facing, worldPosition, position);
            nextCells.add(new PWRMenuView.Cell(local.getX(), local.getZ(), Block.getId(state)));
            if (ChunkUtil.blockEntityIfLoaded(level, position)
                            instanceof PWRControlBlockEntity control
                    && control.active()) {
                controlIndices.add(nextCells.size() - 1);
                controls.add(control);
            }
            minX = Math.min(minX, local.getX());
            maxX = Math.max(maxX, local.getX());
            minZ = Math.min(minZ, local.getZ());
            maxZ = Math.max(maxZ, local.getZ());
            if (projected.fuel()
                    && ChunkUtil.blockEntityIfLoaded(level, position)
                            instanceof PWRFuelBlockEntity fuel
                    && fuel.active())
                nextFuels.add(new PWRMenuView.Fuel(position, local.getX(), local.getZ()));
        }
        if (nextCells.isEmpty()) {
            nextCells.add(new PWRMenuView.Cell(0, 0, Block.getId(getBlockState())));
            minX = maxX = minZ = maxZ = 0;
        }
        controlCells = controlIndices.toIntArray();
        projectedControls = controls.toArray(PWRControlBlockEntity[]::new);
        var nextLayout = new PWRTerminalLayout(minX, maxX, minZ, maxZ);
        if (!cells.equals(nextCells) || !fuels.equals(nextFuels) || !layout.equals(nextLayout)) {
            cells = List.copyOf(nextCells);
            fuels = List.copyOf(nextFuels);
            layout = nextLayout;
            layoutVersion++;
        }
    }

    private List<Choice> choices() {
        var gathered = gathered();
        var server = (ServerLevel) level;
        if (gathered != null) {
            var owner = loaded(server, ownerPosition);
            return List.of(new Choice(owner, gathered));
        }
        var owners = new ArrayList<PWRComponentBlockEntity>();
        if (topology != null)
            for (long position : topology.members()) {
                var part = loaded(server, BlockPos.of(position));
                if (part != null && !part.payloads().isEmpty()) owners.add(part);
            }
        if (!owners.contains(this) && !payloads().isEmpty()) owners.add(this);
        owners.sort(Comparator.comparing(PWRComponentBlockEntity::getBlockPos));
        var choices = new ArrayList<Choice>();
        for (var owner : owners)
            for (var payload : owner.payloads()) choices.add(new Choice(owner, payload));
        return List.copyOf(choices);
    }

    private Session capture(int page, int generation) {
        var choices = choices();
        var choice = choices.get(page);
        var owners = new ArrayList<PWRFuelBlockEntity>();
        for (var position : fuels) {
            var fuel = (PWRFuelBlockEntity) loaded((ServerLevel) level, position.position());
            if (!fuel.active())
                throw new IllegalStateException(
                        "PWR projected fuel changed during terminal opening");
            owners.add(fuel);
        }
        return new Session(
                view(choice, page, choices.size(), generation),
                choice,
                List.copyOf(owners),
                layoutVersion);
    }

    private PWRMenuView view(Choice choice, int page, int pages, int generation) {
        var payload = choice.payload;
        var tanks = new ArrayList<PWRMenuView.Tank>(8);
        for (var tank : payload.coolant.tanks)
            tanks.add(
                    new PWRMenuView.Tank(
                            BuiltInRegistries.FLUID.getKey(tank.getTankType()),
                            tank.getFill(),
                            tank.getMaxFill(),
                            tank.getPressure()));
        boolean formed = gathered() == payload;
        var groups = formed ? PWRControls.groups(this) : new ArrayList<PWRControls.Group>();
        if (!formed)
            for (var entry : new TreeMap<>(payload.demands()).entrySet())
                groups.add(new PWRControls.Group(entry.getKey(), 0, 0, entry.getValue(), true));
        var displayCells = new ArrayList<>(cells);
        for (int i = 0; i < controlCells.length; i++) {
            int index = controlCells[i];
            var cell = cells.get(index);
            displayCells.set(
                    index,
                    new PWRMenuView.Cell(
                            cell.x(),
                            cell.z(),
                            cell.state(),
                            projectedControls[i].pwrControlPosition()));
        }
        return new PWRMenuView(
                worldPosition,
                generation,
                getBlockState().getValue(PWRTerminalBlock.FACING),
                formed,
                page,
                pages,
                choice.owner.status(),
                layout,
                displayCells,
                fuels,
                groups,
                payload.master(),
                payload.coolant.compression(),
                payload.coolant.dormantContracts(),
                payload.failureSpent(),
                tanks);
    }

    public PWRMenuView refresh(Session session) {
        return view(
                session.choice,
                session.view.page(),
                session.view.pages(),
                session.view.generation());
    }

    public boolean matches(Session session) {
        if (layoutVersion != session.layoutVersion
                || !session.choice.owner.ownsStorage(session.choice.payload)
                || session.choice.owner.isRemoved()
                || loaded((ServerLevel) level, session.choice.owner.getBlockPos())
                        != session.choice.owner
                || session.view.formed() != (gathered() == session.choice.payload)
                || getBlockState().getValue(PWRTerminalBlock.FACING) != session.view.facing())
            return false;
        for (var fuel : session.fuelOwners)
            if (loaded((ServerLevel) level, fuel.getBlockPos()) != fuel || !fuel.active())
                return false;
        return true;
    }

    public boolean open(Player player, int page) {
        if (!(player instanceof ServerPlayer serverPlayer) || player.isSpectator()) return false;
        diagnoseNow();
        var choices = choices();
        if (page < 0 || page >= choices.size()) {
            player.sendOverlayMessage(statusText());
            return false;
        }
        if (choices.get(page).payload.failureInProgress()) return false;
        generation = Math.incrementExact(generation);
        opening = capture(page, generation);
        PacketWire.sendTo(new PWRMenuViewPayload(-1, opening.view), serverPlayer);
        CursedMenus.LWR_TERMINAL.open(player, this, generation);
        if (opening.view.formed()) PWRAdvancements.emit(serverPlayer, PWREventTrigger.Kind.OPEN);
        return true;
    }

    public void receiveOpening(PWRMenuView view) {
        if (!view.terminal().equals(worldPosition))
            throw new IllegalArgumentException("PWR opening position mismatch");
        receivedOpening = view;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return menu(id, inventory, generation);
    }

    public @Nullable PWRTerminalMenu menu(int id, Inventory inventory, int generation) {
        if (level.isClientSide()) {
            var view = receivedOpening;
            if (view == null || view.generation() != generation)
                throw new IllegalStateException(
                        "PWR variable-slot snapshot did not precede menu " + generation);
            return new PWRTerminalMenu(id, inventory, this, view, null);
        }
        var session = opening;
        if (session == null || session.view.generation() != generation || !matches(session))
            return null;
        return new PWRTerminalMenu(id, inventory, this, session.view, session);
    }
}
