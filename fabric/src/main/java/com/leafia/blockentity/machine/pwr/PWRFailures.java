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

import com.hbm.blocks.ModBlocks;
import com.hbm.data.MobData;
import com.hbm.explosion.BlockConversionTable;
import com.hbm.extprop.PlayerState;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Gaseous;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.machine.pwr.PWRColumnBlock;
import com.leafia.blocks.machine.pwr.PWRPassiveBlock;
import com.leafia.items.machine.LeafiaFuelItem;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

final class PWRFailures {
    record Capture(
            ServerLevel level,
            PWRStorage payload,
            List<BlockPos> members,
            List<PWRComponentBlockEntity> carriers,
            List<PWRFuelBlockEntity> fuel,
            Long2ObjectOpenHashMap<BlockState> corium,
            Vec3 center,
            int minX,
            int minY,
            int minZ,
            int maxX,
            int maxY,
            int maxZ,
            int toughness) {
        Vec3 blastCenter() {
            return center.add(.5, .5, .5);
        }

        double size() {
            return (maxX - minX + 1 + 6 + maxY - minY + 1 + 6 + maxZ - minZ + 1 + 6) / 3D;
        }
    }

    private PWRFailures() {}

    static BlockState corium(LeafiaFuelItem rod) {
        return rod.definition.balecorium
                ? CursedBlocks.BALECORIUM_FLUID.get().defaultBlockState()
                : ModBlocks.CORIUM.get().defaultBlockState();
    }

    static boolean explode(
            PWRComponentBlockEntity trigger, @Nullable LeafiaFuelItem nuke, int forceLevel) {
        return explode(trigger, nuke, forceLevel, null);
    }

    private static boolean explode(
            PWRComponentBlockEntity trigger,
            @Nullable LeafiaFuelItem nuke,
            int forceLevel,
            @Nullable LeafiaFuelItem gasSpill) {
        if (forceLevel < 0 || forceLevel > 3)
            throw new IllegalArgumentException("PWR failure level outside0..3");
        if (PWRFuelTransfer.transactionOpen()) return false;
        trigger.diagnoseNow();
        var payload = trigger.gathered();
        var topology = trigger.topology;
        if (payload == null
                || topology == null
                || !topology.complete()
                || topology.members().isEmpty()) return false;
        var level = (ServerLevel) trigger.getLevel();
        var members = new ArrayList<BlockPos>();
        for (long member : topology.members()) members.add(BlockPos.of(member));
        members.sort(Comparator.naturalOrder());
        var carriers = new ArrayList<PWRComponentBlockEntity>();
        var fuels = new ArrayList<PWRFuelBlockEntity>();
        var corium = new Long2ObjectOpenHashMap<BlockState>();
        int minX = Integer.MAX_VALUE,
                minY = Integer.MAX_VALUE,
                minZ = Integer.MAX_VALUE,
                maxX = Integer.MIN_VALUE,
                maxY = Integer.MIN_VALUE,
                maxZ = Integer.MIN_VALUE;
        Vec3 center = Vec3.ZERO;
        for (var member : members) {
            var state = ChunkUtil.blockStateIfLoaded(level, member);
            if (state == null) return false;
            minX = Math.min(minX, member.getX());
            minY = Math.min(minY, member.getY());
            minZ = Math.min(minZ, member.getZ());
            maxX = Math.max(maxX, member.getX());
            maxY = Math.max(maxY, member.getY());
            maxZ = Math.max(maxZ, member.getZ());
            center = center.add(Vec3.atLowerCornerOf(member).scale(1D / members.size()));
            var carrier = PWRComponentBlockEntity.loaded(level, member);
            if (carrier != null) carriers.add(carrier);
            if (carrier instanceof PWRFuelBlockEntity fuel) {
                if (fuel.failureInProgress()) return false;
                fuels.add(fuel);
                var item = fuel.localFuel();
                if (item.getItem() instanceof LeafiaFuelItem rod) {
                    int height = ((PWRColumnBlock) state.getBlock()).height(level, member);
                    if (height == 0) return false;
                    for (int cell = 0; cell < height; cell++)
                        corium.put(member.below(cell).asLong(), corium(rod));
                }
            }
        }
        long call = PWRFailureCalls.begin(payload);
        if (call == 0) return false;
        var captured =
                new Capture(
                        level,
                        payload,
                        List.copyOf(members),
                        List.copyOf(carriers),
                        List.copyOf(fuels),
                        corium,
                        center,
                        minX,
                        minY,
                        minZ,
                        maxX,
                        maxY,
                        maxZ,
                        topology.toughness());
        try {
            for (var fuel : fuels) fuel.beginFailureConsumption();
            for (var fuel : fuels) fuel.detachForFailure();
            if (gasSpill != null) {
                int height = ((PWRFuelBlockEntity) trigger).height();
                var melted = corium(gasSpill);
                for (int cell = 0; cell < height; cell++)
                    write(level, trigger.getBlockPos().below(cell), melted);
            }
            int selected =
                    forceLevel == 0
                            ? (captured.toughness >= 15000
                                    ? 3
                                    : captured.toughness >= 10000 ? 2 : 1)
                            : forceLevel;
            switch (selected) {
                case 1 -> level1(captured);
                case 2 -> level2(captured);
                case 3 -> PWRSevereFailure.run(captured);
                default -> throw new AssertionError();
            }
            if (nuke != null)
                LeafiaFuelNukes.detonate(level, BlockPos.containing(center), nuke.definition);
            waste(level, center);
            RadiationSystemNT.incrementRad(level, BlockPos.containing(center), 3000F, 4000F);
            if (MobData.ENABLE_ELEMENTALS.get())
                for (var player :
                        level.getEntitiesOfClass(
                                ServerPlayer.class,
                                new AABB(BlockPos.containing(center)).inflate(100)))
                    PlayerState.getOrCreate(player).radMark = true;
            return true;
        } finally {
            try {
                for (var fuel : fuels) fuel.finishFailureConsumption();
                for (var carrier : carriers)
                    for (var held : carrier.payloads())
                        if (held.failureId() == call) held.completeFailure(call);
                if (payload.failureId() == call) payload.completeFailure(call);
            } finally {
                PWRFailureCalls.finish(call);
            }
        }
    }

    static void spill(
            PWRFuelBlockEntity trigger, LeafiaFuelItem rod, @Nullable PWRStorage gathered) {
        var level = (ServerLevel) trigger.getLevel();
        if (gathered != null
                && NTMFluidProperties.hasTrait(
                        gathered.coolant.tanks[1].getTankType(), FT_Gaseous.class)) {
            explode(trigger, null, 0, rod);
            return;
        }
        BlockPos position = trigger.getBlockPos().below(trigger.height());
        int tries = trigger.height();
        var melted = corium(rod);
        while (tries >= 0) {
            tries--;
            var state = ChunkUtil.blockStateIfLoaded(level, position);
            if (state == null) return;
            if (state.is(ModBlocks.BLOCK_CORIUM.get())
                    || state.is(ModBlocks.BLOCK_CORIUM_COBBLE.get())) {
                position = position.above();
                continue;
            }
            if (state.is(melted.getBlock())) {
                var below = ChunkUtil.blockStateIfLoaded(level, position.below());
                if (below != null && below.isSolid())
                    write(level, position.below(), Blocks.AIR.defaultBlockState());
                break;
            }
            level.levelEvent(2001, position, Block.getId(state));
            write(level, position, melted);
        }
    }

    private static void level1(Capture captured) {
        var level = captured.level;
        for (var member : captured.members) {
            var state = ChunkUtil.blockStateIfLoaded(level, member);
            if (state != null
                    && state.getBlock() instanceof PWRPassiveBlock part
                    && (part.kind == PWRPassiveBlock.Kind.CHANNEL
                            || part.kind == PWRPassiveBlock.Kind.CONDUCTOR)) {
                write(level, member, ModBlocks.GAS_RADON_DENSE.get().defaultBlockState());
                for (var facing : Direction.VALUES) {
                    var next = member.relative(facing);
                    var neighbor = ChunkUtil.blockStateIfLoaded(level, next);
                    if (neighbor != null
                            && neighbor.getBlock() instanceof PWRPart
                            && level.getRandom().nextInt(5) == 0)
                        write(level, next, ModBlocks.GAS_RADON.get().defaultBlockState());
                }
            }
        }
        var at = captured.blastCenter();
        level.explode(null, at.x, at.y, at.z, 8F, false, Level.ExplosionInteraction.BLOCK);
    }

    private static void level2(Capture captured) {
        for (var member : captured.members) {
            var state = ChunkUtil.blockStateIfLoaded(captured.level, member);
            if (state != null && state.getBlock() instanceof PWRPart)
                write(captured.level, member, ModBlocks.GAS_RADON_DENSE.get().defaultBlockState());
        }
        var at = captured.blastCenter();
        captured.level.explode(null, at.x, at.y, at.z, 24F, true, Level.ExplosionInteraction.BLOCK);
    }

    static void write(ServerLevel level, BlockPos position, BlockState state) {
        if (level.isInWorldBounds(position)
                && ChunkUtil.blockStateIfLoaded(level, position) != null)
            level.setBlock(position, state, Block.UPDATE_ALL);
    }

    private static void waste(ServerLevel level, Vec3 center) {
        var origin = new BlockPos((int) center.x, (int) center.y, (int) center.z);
        var random = level.getRandom();
        int radius = 35, r2 = radius * radius / 2, bound = r2 / 5;
        for (int x = -radius; x < radius; x++)
            for (int y = -radius; y < radius; y++)
                for (int z = -radius; z < radius; z++) {
                    if (x * x + y * y + z * z >= r2 + random.nextInt(bound)) continue;
                    var pos = origin.offset(x, y, z);
                    var state = ChunkUtil.blockStateIfLoaded(level, pos);
                    if (state != null && !state.isAir())
                        BlockConversionTable.FALLOUT.apply(level, pos, random);
                }
    }
}
