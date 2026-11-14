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

package com.leafia.blockentity.machine;

import com.hbm.api.energymk2.EnergyCaps;
import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.energymk2.PowerNetwork;
import com.hbm.blockentity.GraphResident;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.threading.TargetPoint;
import com.hbm.inventory.material.Materials;
import com.hbm.items.ModItems;
import com.hbm.packet.PacketWire;
import com.hbm.packet.layout.MarkerLayout;
import com.hbm.platform.BlockLookupCache;
import com.hbm.platform.Caps;
import com.hbm.platform.Platform;
import com.hbm.uninos.graph.PhysicalGraph;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.blocks.machine.SlopBlock;
import com.leafia.entity.effect.Annihilation;
import com.leafia.inventory.container.SlopMenu;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class SlopBlockEntity extends MachineBlockEntity
        implements GraphResident, EnergyHandler, MenuProvider {
    private static final int[] FUEL_SLOT = {0}, COOLANT_SLOT = {1};
    public int damage, partialConsumption, dynaMaxPartialConsumption, fuel;
    public boolean on;
    public long power;
    public int cool;
    private int sources;
    private boolean formed, readable, retired, editing;
    @Nullable Direction indexedFacing;
    private @Nullable BlockLookupCache<EnergyHandler> front, down;
    private @Nullable Direction outputFacing;
    private final ArrayList<EnergyHandler> flush = new ArrayList<>(2);

    public SlopBlockEntity(BlockPos position, BlockState state) {
        super(CursedBlockEntities.SLOP_REACTOR.get(), position, state, 2);
    }

    public Direction facing() {
        return getBlockState().getValue(SlopBlock.FACING);
    }

    public boolean formed() {
        return formed && readable && !retired;
    }

    @Override
    public void onGraphLoad(ServerLevel server) {
        retired = false;
        SlopAssembly.attach(this);
    }

    @Override
    public void onGraphDetach(ServerLevel server) {
        retired = true;
        readable = false;
        SlopAssembly.detach(this);
    }

    void unreadable() {
        if (readable) {
            readable = false;
            Caps.invalidateCaps(level, worldPosition);
            PhysicalGraph.refreshAround((ServerLevel) level, worldPosition);
        }
    }

    void refreshStructure() {
        if (editing || retired) return;
        boolean before = formed();
        var scan = SlopShape.scan(level, worldPosition, facing());
        formed = scan.formed();
        readable = scan.readable();
        sources = scan.sources();
        fuel = Integer.bitCount(sources);
        dynaMaxPartialConsumption = SlopFuel.budget(sources);
        if (!formed && on) {
            on = false;
            markChanged();
        }
        if (before != formed()) {
            Caps.invalidateCaps(level, worldPosition);
            PhysicalGraph.refreshAround((ServerLevel) level, worldPosition);
        }
        if (outputFacing != facing()) {
            outputFacing = facing();
            front = null;
        }
    }

    public boolean checkFormed(boolean highlight) {
        refreshStructure();
        if (highlight && !formed()) {
            var markers = new LinkedHashMap<BlockPos, Component>();
            SlopShape.visit(
                    worldPosition,
                    facing(),
                    (position, role) -> {
                        var state = ChunkUtil.blockStateIfLoaded(level, position);
                        if (state != null && !SlopShape.accepts(role, state))
                            markers.put(
                                    position,
                                    Component.translatable("gui.leafia.slop.invalid_block"));
                    });
            if (!markers.isEmpty()) {
                var center = Vec3.atCenterOf(worldPosition);
                PacketWire.sendToAllAround(
                        MarkerLayout.encode(0xff0000, 5000, 30, markers),
                        new TargetPoint((ServerLevel) level, center.x, center.y, center.z, 30));
            }
        }
        return formed();
    }

    public boolean toggle(Player player) {
        if (player.isSpectator() || !stillValid(player) || damage > SlopFuel.MAX_DAMAGE)
            return false;
        on = !on;
        markChanged();
        return true;
    }

    private void fill() {
        int height = SlopFuel.fillHeight(sources);
        if (height == 0) return;
        int demand = SlopFuel.demand(sources, height);
        var stack = getItem(0);
        if (!stack.is(ModItems.ingotOf(Materials.URANIUM)) || stack.getCount() < demand) return;
        var server = (ServerLevel) level;
        for (int cell = 0; cell < 9; cell++) {
            var position = SlopShape.fuelCell(worldPosition, facing(), height, cell);
            var state = ChunkUtil.blockStateIfLoaded(server, position);
            if (!SlopShape.accepts(SlopShape.Role.INTERIOR, state)
                    || !server.getWorldBorder().isWithinBounds(position)) return;
        }
        stack.shrink(demand);
        markChanged();
        editing = true;
        try {
            for (int cell = 0; cell < 9; cell++)
                if ((SlopFuel.layer(sources, height) & 1 << cell) == 0)
                    server.setBlock(
                            SlopShape.fuelCell(worldPosition, facing(), height, cell),
                            ModBlocks.TOXIC_BLOCK.get().defaultBlockState(),
                            Block.UPDATE_ALL);
        } finally {
            editing = false;
            refreshStructure();
        }
    }

    private void consume(int height) {
        editing = true;
        try {
            for (int cell = 0; cell < 9; cell++)
                level.setBlock(
                        SlopShape.fuelCell(worldPosition, facing(), height, cell),
                        Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_ALL);
        } finally {
            editing = false;
            refreshStructure();
        }
    }

    private void melt() {
        var server = (ServerLevel) level;
        var admitted = Annihilation.startCube(server, SlopShape.center(worldPosition, facing()), 8);
        retired = true;
        clearContent();
        SlopAssembly.detach(this);
        server.removeBlock(worldPosition, false);
        admitted.advance();
    }

    @Override
    public void tickServer() {
        if (retired) return;
        if (damage > SlopFuel.MAX_DAMAGE) {
            melt();
            return;
        }
        if (!formed()) return;
        int oldDamage = damage, oldPartial = partialConsumption, oldCool = cool;
        long oldPower = power;
        int workSources = sources, budget = SlopFuel.budget(workSources);
        if (on) {
            if (workSources != 0) {
                power = Math.min(power + SlopFuel.GENERATION, SlopFuel.MAX_POWER);
                partialConsumption++;
                if (partialConsumption > budget) {
                    partialConsumption = 0;
                    consume(SlopFuel.consumptionHeight(workSources));
                }
            }
            if (cool <= 0) {
                var stack = getItem(1);
                if (stack.is(Items.SNOWBALL)) {
                    stack.shrink(1);
                    cool = SlopFuel.MAX_COOLING;
                }
            } else cool--;
            if (cool <= 0) {
                damage++;
                if (damage > SlopFuel.MAX_DAMAGE) {
                    markChanged();
                    melt();
                    return;
                }
            } else damage = 0;
        }
        fill();
        providePower();
        if (oldDamage != damage
                || oldPartial != partialConsumption
                || oldCool != cool
                || oldPower != power) markChanged();
    }

    private void providePower() {
        if (power <= 0) return;
        var server = (ServerLevel) level;
        if (front == null)
            front =
                    Caps.createCache(
                            EnergyCaps.RECEIVER,
                            server,
                            worldPosition.relative(facing()),
                            facing().getOpposite());
        if (down == null)
            down =
                    Caps.createCache(
                            EnergyCaps.RECEIVER, server, worldPosition.below(), Direction.UP);
        var first = front.find();
        if (first != null && first != this && first.canReceiveDirectly()) flush.add(first);
        var second = down.find();
        if (second != null && second != first && second != this && second.canReceiveDirectly())
            flush.add(second);
        try {
            PowerNetwork.provideDirect(this, flush);
        } finally {
            flush.clear();
        }
    }

    @Override
    public long getPower() {
        return formed() && damage <= SlopFuel.MAX_DAMAGE ? power : 0;
    }

    @Override
    public long getMaxPower() {
        return SlopFuel.MAX_POWER;
    }

    @Override
    public long getReceiveRate() {
        return 0;
    }

    @Override
    public void setPower(long value) {
        value = Math.clamp(value, 0, SlopFuel.MAX_POWER);
        if (power != value) {
            power = value;
            markChanged();
        }
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? FUEL_SLOT : COOLANT_SLOT;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < 2 && Platform.canFitInsideContainerItems(stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return formed()
                && ChunkUtil.blockEntityIfLoaded(level, worldPosition) == this
                && player.position().distanceToSqr(Vec3.atCenterOf(worldPosition)) <= 128;
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new SlopMenu(id, inventory, this);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("damage", damage);
        out.putInt("partial", partialConsumption);
        out.putLong("power", power);
        out.putBoolean("on", on);
        out.putInt("cool", cool);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        damage = in.getIntOr("damage", 0);
        partialConsumption = in.getIntOr("partial", 0);
        power = in.getLongOr("power", 0);
        on = in.getBooleanOr("on", false);
        cool = in.getIntOr("cool", 0);
        if (damage < 0
                || damage > SlopFuel.MAX_DAMAGE + 1
                || partialConsumption < 0
                || partialConsumption > SlopFuel.MAX_PARTIAL
                || power < 0
                || power > SlopFuel.MAX_POWER
                || cool < 0
                || cool > SlopFuel.MAX_COOLING)
            throw new IllegalArgumentException("Invalid saved Slop reactor");
    }

    static {
        com.hbm.inventory.container.SyncedData.fields(
                SlopBlockEntity.class,
                "damage",
                "dynaMaxPartialConsumption",
                "fuel",
                "on",
                "partialConsumption",
                "power");
    }
}
