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
import com.hbm.blocks.fluid.FiniteCoriumBlock;
import com.hbm.blocks.generic.SellafieldSlakedBlock;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Liquid;
import com.hbm.particle.helper.ExplosionCreator;
import com.hbm.sound.ModSounds;
import com.hbm.util.ChunkUtil;
import com.leafia.advancement.PWRAdvancements;
import com.leafia.blockentity.machine.pwr.PWRWreckGeometry.Erosion;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.fluid.CursedBalecoriumBlock;
import com.leafia.blocks.generic.CursedWasteContent;
import com.leafia.blocks.generic.PWRFalloutContent;
import com.leafia.blocks.machine.pwr.PWRControlBlock;
import com.leafia.blocks.machine.pwr.PWRFuelBlock;
import com.leafia.entity.effect.PWRDebrisEntity;
import com.leafia.explosion.PWRPressureExplosion;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

final class PWRSevereFailure {
    private PWRSevereFailure() {}

    private static @Nullable BlockState state(ServerLevel level, BlockPos position) {
        return !level.isInWorldBounds(position)
                ? Blocks.AIR.defaultBlockState()
                : ChunkUtil.blockStateIfLoaded(level, position);
    }

    private static @Nullable BlockState state(
            ServerLevel level, BlockPos position, Map<BlockPos, BlockState> originals) {
        var saved = originals.get(position);
        return saved != null ? saved : state(level, position);
    }

    private static boolean visible(
            ServerLevel level, BlockPos position, @Nullable BlockState state) {
        return state != null
                && state.isCollisionShapeFullBlock(level, position)
                && state.isSolid()
                && !state.canBeReplaced()
                && state.getRenderShape() == RenderShape.MODEL;
    }

    private static boolean component(BlockState state) {
        return state.getBlock() instanceof PWRPart;
    }

    private static double signedPow(double value, double power) {
        return Math.pow(Math.abs(value), power) * Math.signum(value);
    }

    static void run(PWRFailures.Capture captured) {
        var level = captured.level();
        var center = captured.center();
        double size = captured.size();
        var random = level.getRandom();
        var warm = captured.payload().coolant.tanks[1].getTankType();
        var earned =
                warm == NTMFluids.ULTRAHOTSTEAM
                        ? PWREventTrigger.Kind.BWR_BLOWOUT
                        : NTMFluidProperties.hasTrait(warm, FT_Liquid.class)
                                ? PWREventTrigger.Kind.PWR_BLOWOUT
                                : null;
        if (earned != null)
            for (var player :
                    level.getEntitiesOfClass(
                            ServerPlayer.class, new AABB(BlockPos.containing(center)).inflate(100)))
                PWRAdvancements.emit(player, earned);
        var members = new LinkedHashSet<BlockPos>(captured.members());
        Set<BlockPos> frontier = members;
        for (int ring = 0; ring < 4; ring++) {
            var next = new LinkedHashSet<BlockPos>();
            for (var member : frontier)
                for (var facing : Direction.VALUES) next.add(member.relative(facing));
            members.addAll(next);
            frontier = next;
        }
        var placeWrecks = new LinkedHashSet<BlockPos>();
        var vaporized = new LinkedHashSet<BlockPos>();
        var remains = new LinkedHashSet<BlockPos>();
        var allDebris = new LinkedHashSet<BlockPos>();
        Vec3 pressure = Vec3.ZERO;
        for (var member : members) {
            var at = state(level, member);
            if (at == null) continue;
            var ray = Vec3.atCenterOf(member).subtract(center);
            if (!at.isSolid()) {
                pressure = pressure.add(ray.scale(2D / members.size()));
                continue;
            }
            if (at.is(BlockTags.FIRE)
                    || at.getBlock() instanceof FiniteCoriumBlock
                    || at.getBlock() instanceof CursedBalecoriumBlock) continue;
            if (at.getBlock() instanceof PWRFuelBlock) {
                var melted = captured.corium().get(member.asLong());
                PWRFailures.write(
                        level, member, melted == null ? Blocks.AIR.defaultBlockState() : melted);
                continue;
            }
            int counter = 0, threshold = 7 + random.nextInt(3);
            boolean destroyed = false;
            for (double step = 0; step <= 2; step += .2) {
                var hit = BlockPos.containing(center.add(ray.scale(Math.pow(step, 1.5) + 1)));
                var hitState = state(level, hit);
                if (!level.isInWorldBounds(hit)
                        || hitState != null && hitState.isAir()
                        || members.contains(hit)) {
                    if (++counter >= threshold) {
                        vaporized.add(member);
                        destroyed = true;
                        pressure = pressure.add(ray.scale(1D / members.size()));
                        break;
                    }
                }
            }
            if (!destroyed) {
                if (visible(level, member, at) || component(at)) remains.add(member);
                pressure = pressure.subtract(ray.scale(1D / members.size()));
            }
        }
        int debrisPerBlock = size > 70 ? 1 : size > 50 ? 2 : size > 40 ? 3 : size > 30 ? 4 : 5;
        var originals = new LinkedHashMap<BlockPos, BlockState>();
        var antiPlace = new LinkedHashSet<BlockPos>();
        var entities = new ArrayList<PWRDebrisEntity>();
        for (var position : vaporized) {
            if (placeWrecks.contains(position)) continue;
            var at = state(level, position);
            if (at == null) continue;
            boolean converted = false;
            for (var facing : Direction.VALUES)
                if (remains.contains(position.relative(facing))) {
                    if (visible(level, position, at) || component(at)) {
                        placeWrecks.add(position);
                        allDebris.add(position);
                        originals.put(position, at);
                        converted = true;
                    }
                    break;
                }
            if (!converted) {
                if (at.getFluidState().isEmpty()
                        && visible(level, position, at)
                        && at.getDestroySpeed(level, position) >= 1) {
                    for (int i = 0; i < debrisPerBlock; i++) {
                        var ray = Vec3.atCenterOf(position).subtract(center);
                        var debris =
                                new PWRDebrisEntity(
                                        level,
                                        position.getX() + .5,
                                        position.getY() + .5,
                                        position.getZ() + .5,
                                        at);
                        debris.setDeltaMovement(
                                signedPow(ray.x, 1) / size * (1 + random.nextDouble() * 4)
                                        + signedPow(pressure.x, .8) / 2,
                                signedPow(ray.y, 1) / size * (1 + random.nextDouble() * 4)
                                        + signedPow(pressure.y, .8) / 2,
                                signedPow(ray.z, 1) / size * (1 + random.nextDouble() * 4)
                                        + signedPow(pressure.z, .8) / 2);
                        entities.add(debris);
                    }
                }
                PWRFailures.write(
                        level, position, ModBlocks.GAS_RADON_DENSE.get().defaultBlockState());
            }
        }
        for (var position : remains) {
            var at = state(level, position);
            if (at != null) {
                originals.put(position, at);
                PWRFailures.write(level, position, Blocks.BEDROCK.defaultBlockState());
            }
        }
        boolean completed = false;
        try {
            PWRPressureExplosion.create(
                            level, captured.blastCenter(), 24 * (captured.toughness() / 15000F))
                    .explode();
            PWRFailureEffects.send(captured);
            for (var position : remains) {
                boolean buried = true;
                for (var facing : Direction.VALUES) {
                    var neighbor = position.relative(facing);
                    var at = state(level, neighbor, originals);
                    if (vaporized.contains(neighbor)
                            || at != null && !visible(level, neighbor, at)) {
                        buried = false;
                        break;
                    }
                }
                if (!buried) allDebris.add(position);
            }
            for (var member : allDebris) {
                var at = state(level, member, originals);
                if (at == null) continue;
                var ray = Vec3.atCenterOf(member).subtract(center);
                if (at.getBlock() instanceof PWRControlBlock) {
                    at = ModBlocks.BLOCK_ELECTRICAL_SCRAP.get().defaultBlockState();
                    PWRFailures.write(level, member, at);
                    antiPlace.add(member);
                }
                double heatBase =
                        Math.clamp(
                                Math.pow(Math.clamp(1 - ray.length() / (size / 2), 0, 1), .45) * 8,
                                0,
                                7);
                int heat = (int) heatBase;
                int choice = random.nextInt(3);
                if (choice == 1) heat = (int) Math.round(heatBase);
                else if (choice == 2) heat = (int) Math.ceil(heatBase);
                boolean noErosion = true;
                if (placeWrecks.contains(member)) {
                    noErosion = false;
                    Direction outward = Direction.UP;
                    double x = Math.abs(ray.x), y = Math.abs(ray.y), z = Math.abs(ray.z);
                    if (x > y && x > z) outward = ray.x > 0 ? Direction.WEST : Direction.EAST;
                    else if (y > x && y > z) outward = ray.y > 0 ? Direction.DOWN : Direction.UP;
                    else if (z > x && z > y)
                        outward = ray.z > 0 ? Direction.NORTH : Direction.SOUTH;
                    Direction most = null;
                    int spaces = -1, reliableSurround = 0;
                    boolean surrounded = false;
                    for (int i = 0; i < 7; i++) {
                        var facing = i > 0 ? Direction.VALUES[i - 1] : outward;
                        if (i > 0 && facing == outward) continue;
                        var behind = member.relative(facing, -1);
                        var front = member.relative(facing);
                        var backState = state(level, behind, originals);
                        var frontState = state(level, front, originals);
                        if (backState == null
                                || !backState.isSolidRender()
                                || placeWrecks.contains(behind)
                                || frontState == null
                                || frontState.is(BlockTags.BLOCKS_MOTION)
                                || placeWrecks.contains(front)) continue;
                        Direction[] sides =
                                switch (facing.getAxis()) {
                                    case X ->
                                            new Direction[] {
                                                Direction.UP,
                                                Direction.DOWN,
                                                Direction.NORTH,
                                                Direction.SOUTH
                                            };
                                    case Y ->
                                            new Direction[] {
                                                Direction.NORTH,
                                                Direction.EAST,
                                                Direction.SOUTH,
                                                Direction.WEST
                                            };
                                    case Z ->
                                            new Direction[] {
                                                Direction.UP,
                                                Direction.DOWN,
                                                Direction.EAST,
                                                Direction.WEST
                                            };
                                };
                        int mySpaces = 0, surround = 0, reliable = 0;
                        for (var side : sides) {
                            var adjacent = member.relative(side);
                            var neighbor = state(level, adjacent, originals);
                            if (placeWrecks.contains(adjacent)) surround++;
                            else if (neighbor != null && neighbor.isSolidRender()) {
                                surround++;
                                reliable++;
                            }
                            var opening = front.relative(side);
                            var openingState = state(level, opening, originals);
                            if (openingState == null
                                    || visible(level, opening, openingState)
                                    || placeWrecks.contains(opening)) continue;
                            mySpaces++;
                        }
                        if (mySpaces > spaces) {
                            spaces = mySpaces;
                            most = facing;
                            surrounded = surround >= 4;
                            reliableSurround = reliable;
                        }
                    }
                    if (most != null) {
                        var erosion =
                                reliableSurround >= 2
                                        ? Erosion.SLIGHT
                                        : !surrounded ? Erosion.RUBBLE : Erosion.NORMAL;
                        if (at.is(PWRBlockTags.METAL_WRECK_SOURCES)) {
                            var wreck =
                                    at.getSoundType() == SoundType.STONE
                                            ? CursedBlocks.LWRWRECK_STONE.get()
                                            : CursedBlocks.LWRWRECK_METAL.get();
                            wreck.create(level, member, most, at, erosion, heat);
                            antiPlace.add(member);
                        } else noErosion = true;
                    }
                }
                if (noErosion && heat > 0) {
                    terrain(level, member, at, Math.min(heat, 6), heat);
                    antiPlace.add(member);
                }
            }
            for (var entry : originals.entrySet())
                if (!antiPlace.contains(entry.getKey()))
                    PWRFailures.write(level, entry.getKey(), entry.getValue());
            for (var debris : entities) level.addFreshEntity(debris);
            var at = captured.blastCenter();
            ExplosionCreator.composeEffectRBMKMush(level, at.x, at.y, at.z, (float) size);
            level.playSound(
                    null,
                    at.x,
                    at.y,
                    at.z,
                    ModSounds.RBMK_EXPLOSION.get(),
                    SoundSource.BLOCKS,
                    50F,
                    1F);
            completed = true;
        } finally {
            if (!completed)
                for (var entry : originals.entrySet()) {
                    var at = state(level, entry.getKey());
                    if (at != null && at.is(Blocks.BEDROCK) && !antiPlace.contains(entry.getKey()))
                        PWRFailures.write(level, entry.getKey(), entry.getValue());
                }
        }
    }

    private static void terrain(
            ServerLevel level, BlockPos position, BlockState source, int grade, int heat) {
        BlockState changed;
        if (source.is(Blocks.GRASS_BLOCK)) changed = PWRFalloutContent.state(false, grade);
        else if (source.is(Blocks.GRAVEL))
            changed = CursedWasteContent.state(CursedBlocks.WASTE_GRAVEL, grade);
        else if (source.is(Blocks.DIRT)
                || source.is(Blocks.COARSE_DIRT)
                || source.is(Blocks.PODZOL)
                || source.is(Blocks.FARMLAND))
            changed = CursedWasteContent.state(CursedBlocks.WASTE_DIRT, grade);
        else if (source.is(Blocks.SNOW))
            changed = CursedWasteContent.state(CursedBlocks.WASTE_SNOW, grade);
        else if (source.is(Blocks.SNOW_BLOCK))
            changed = CursedWasteContent.state(CursedBlocks.WASTE_SNOW_BLOCK, grade);
        else if (source.is(Blocks.MYCELIUM)) changed = PWRFalloutContent.state(true, grade);
        else if (source.is(Blocks.SANDSTONE)
                || source.is(Blocks.CHISELED_SANDSTONE)
                || source.is(Blocks.CUT_SANDSTONE))
            changed = CursedWasteContent.state(CursedBlocks.WASTE_SANDSTONE, grade);
        else if (source.is(Blocks.TERRACOTTA) || source.is(BlockTags.TERRACOTTA))
            changed = CursedWasteContent.state(CursedBlocks.WASTE_TERRACOTTA, grade);
        else if (source.is(Blocks.SAND) || source.is(Blocks.RED_SAND))
            changed =
                    CursedWasteContent.state(
                            source.is(Blocks.RED_SAND)
                                    ? CursedBlocks.WASTE_SAND_RED
                                    : CursedBlocks.WASTE_SAND,
                            grade);
        else {
            int old = -1;
            if (source.is(Blocks.COBBLESTONE)
                    || source.is(Blocks.STONE)
                    || source.is(Blocks.GRANITE)
                    || source.is(Blocks.POLISHED_GRANITE)
                    || source.is(Blocks.DIORITE)
                    || source.is(Blocks.POLISHED_DIORITE)
                    || source.is(Blocks.ANDESITE)
                    || source.is(Blocks.POLISHED_ANDESITE)) old = 0;
            else if (source.is(ModBlocks.SELLAFIELD_SLAKED.get()))
                old = source.getValue(SellafieldSlakedBlock.SHADE);
            if (old >= 0 && heat >= old)
                changed =
                        ModBlocks.SELLAFIELD_SLAKED
                                .get()
                                .defaultBlockState()
                                .setValue(SellafieldSlakedBlock.SHADE, grade);
            else {
                CursedBlocks.LWRWRECK_STONE
                        .get()
                        .create(level, position, Direction.UP, source, Erosion.NONE, heat);
                return;
            }
        }
        PWRFailures.write(level, position, changed);
    }
}
