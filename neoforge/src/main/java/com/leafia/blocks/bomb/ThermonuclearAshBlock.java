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

package com.leafia.blocks.bomb;

import com.hbm.blocks.ModBlocks;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.items.ModItems;
import com.hbm.potion.HbmPotion;
import com.leafia.inventory.fluid.CoriumReactions;
import com.leafia.particle.CursedParticles;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class ThermonuclearAshBlock extends FallingBlock {
    public static final MapCodec<ThermonuclearAshBlock> CODEC =
            simpleCodec(ThermonuclearAshBlock::new);

    @Override
    protected MapCodec<? extends ThermonuclearAshBlock> codec() {
        return CODEC;
    }

    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
    private static final VoxelShape[] SHAPES =
            Block.boxes(8, height -> Block.column(16, 0, height * 2));

    public ThermonuclearAshBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LAYERS, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS);
    }

    @Override
    protected int getDelayAfterPlace() {
        return 1;
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(LAYERS)];
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(LAYERS) - 1];
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SHAPES[state.getValue(LAYERS)];
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return type == PathComputationType.LAND && state.getValue(LAYERS) < 5;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction direction) {
        return direction != Direction.UP
                        && neighbor.is(this)
                        && neighbor.getValue(LAYERS) >= state.getValue(LAYERS)
                || super.skipRendering(state, neighbor, direction);
    }

    private boolean supported(LevelReader level, BlockPos pos) {
        var below = level.getBlockState(pos.below());
        return below.is(this) && below.getValue(LAYERS) == 8
                || Block.isFaceFull(below.getCollisionShape(level, pos.below()), Direction.UP);
    }

    @Override
    public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
        return 0xFF000000;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        int count = powderCount(state.getValue(LAYERS), params.getLevel().getRandom());
        return count == 0
                ? List.of()
                : List.of(new ItemStack(ModItems.POWDER_BALEFIRE.get(), count));
    }

    public static int powderCount(int layers, RandomSource random) {
        return Math.max(0, Math.floorDiv(layers, 2) - random.nextInt(2));
    }

    public static @Nullable ItemEntity dropPowder(
            FallingBlockEntity entity, ServerLevel level, int layers) {
        if (!entity.dropItem || !level.getGameRules().get(GameRules.ENTITY_DROPS)) return null;
        int count = powderCount(layers, level.getRandom());
        return count == 0
                ? null
                : entity.spawnAtLocation(
                        level, new ItemStack(ModItems.POWDER_BALEFIRE.get(), count));
    }

    public void land(FallingBlockEntity entity, ServerLevel level) {
        var pos = entity.blockPosition();
        if (entity.cancelDrop) {
            entity.discard();
            entity.callOnBrokenAfterFall(this, pos);
            return;
        }
        var current = loaded(level, pos);
        var below = loaded(level, pos.below());
        if (current == null || below == null) return;
        int layers = entity.blockState.getValue(LAYERS);
        if (!supported(level, pos)) {
            dropPowder(entity, level, layers);
        } else if (current.is(this)) {
            int total = current.getValue(LAYERS) + layers;
            if (!place(entity, level, pos, current.setValue(LAYERS, Math.min(8, total)))) {
                dropPowder(entity, level, layers);
                entity.discard();
                return;
            }
            int overflow = total - 8;
            if (overflow > 0) {
                var above = pos.above();
                var upper = loaded(level, above);
                if (upper == null
                        || !upper.canBeReplaced(
                                new DirectionalPlaceContext(
                                        level,
                                        above,
                                        Direction.DOWN,
                                        ItemStack.EMPTY,
                                        Direction.UP))
                        || !place(
                                entity,
                                level,
                                above,
                                defaultBlockState().setValue(LAYERS, overflow)))
                    dropPowder(entity, level, overflow);
            }
        } else if (current.canBeReplaced(
                new DirectionalPlaceContext(
                        level, pos, Direction.DOWN, ItemStack.EMPTY, Direction.UP))) {
            if (!place(entity, level, pos, entity.blockState)) dropPowder(entity, level, layers);
        } else dropPowder(entity, level, layers);
        entity.discard();
    }

    private static boolean place(
            FallingBlockEntity entity, ServerLevel level, BlockPos pos, BlockState state) {
        if (level.getBlockState(pos) != state && !level.setBlockAndUpdate(pos, state)) return false;
        level.getChunkSource()
                .chunkMap
                .sendToTrackingPlayers(entity, new ClientboundBlockUpdatePacket(pos, state));
        return true;
    }

    private static @Nullable BlockState loaded(ServerLevel level, BlockPos pos) {
        return level.isOutsideBuildHeight(pos)
                ? level.getBlockState(pos)
                : CoriumReactions.loaded(level, pos);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        react(state, level, pos, random);
    }

    @Override
    protected void randomTick(
            BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        react(state, level, pos, random);
    }

    private void react(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(4000) == 0) {
            int layers = state.getValue(LAYERS);
            if (layers <= 2) {
                level.setBlock(pos, ModBlocks.BALEFIRE.get().defaultBlockState(), Block.UPDATE_ALL);
                return;
            }
            level.setBlock(pos, state.setValue(LAYERS, layers - 2), Block.UPDATE_ALL);
        } else if (random.nextInt(8) < state.getValue(LAYERS)) {
            var target =
                    pos.offset(random.nextInt(5) - 2, random.nextInt(5) - 2, random.nextInt(5) - 2);
            var there = loaded(level, target);
            if (there != null) {
                if (there.isAir() || there.is(this)) {
                    if (CoriumReactions.nearbyBurnable(level, target))
                        level.setBlock(
                                target,
                                ModBlocks.BALEFIRE.get().defaultBlockState(),
                                Block.UPDATE_ALL);
                } else CoriumReactions.transmute(level, target, there, random);
            }
        }
        RadiationSystemNT.incrementRad(level, pos, 80 * .01F, 80);
        var current = loaded(level, pos);
        var below = loaded(level, pos.below());
        if (current != null && current.is(this) && below != null && !supported(level, pos))
            FallingBlockEntity.fall(level, pos, current);
        level.scheduleTick(pos, this, 1 + random.nextInt(5));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        expose(level, entity);
        super.stepOn(level, pos, state, entity);
    }

    @Override
    protected void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity,
            InsideBlockEffectApplier applier,
            boolean precise) {
        applier.runAfter(InsideBlockEffectType.FIRE_IGNITE, target -> expose(level, target));
    }

    private static void expose(Level level, Entity entity) {
        entity.igniteForSeconds(6);
        if (!level.isClientSide() && entity instanceof LivingEntity living)
            living.addEffect(new MobEffectInstance(HbmPotion.radiation(), 25, 4));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextDouble() < .2D)
            level.playLocalSound(
                    pos.getX() + .5D,
                    pos.getY(),
                    pos.getZ() + .5D,
                    SoundEvents.FURNACE_FIRE_CRACKLE,
                    SoundSource.BLOCKS,
                    1,
                    1.5F,
                    false);
        for (var direction : Direction.VALUES) {
            if (direction == Direction.DOWN) continue;
            for (int repeat = 0; repeat < 2; repeat += random.nextInt(2) + 1) {
                if (!level.getBlockState(pos.relative(direction)).isAir()) continue;
                double offset = random.nextDouble();
                if (direction != Direction.UP && offset * 8 > state.getValue(LAYERS)) continue;
                double x = pos.getX() + .5F + direction.getStepX() + random.nextDouble() - .5D;
                double y = pos.getY() + offset;
                double z = pos.getZ() + .5F + direction.getStepZ() + random.nextDouble() - .5D;
                if (direction.getStepX() != 0)
                    x =
                            pos.getX()
                                    + .5F
                                    + direction.getStepX() * .5
                                    + random.nextDouble() * .125 * direction.getStepX();
                if (direction.getStepY() != 0)
                    y = pos.getY() + state.getValue(LAYERS) / 8D + random.nextDouble() * .125;
                if (direction.getStepZ() != 0)
                    z =
                            pos.getZ()
                                    + .5F
                                    + direction.getStepZ() * .5
                                    + random.nextDouble() * .125 * direction.getStepZ();
                level.addParticle(CursedParticles.BALEFIRE.get(), x, y, z, 0, 0, 0);
                if (random.nextInt(2) == 0)
                    level.addParticle(CursedParticles.BALEFIRE_LAVA.get(), x, y, z, 0, 0, 0);
                level.addParticle(ParticleTypes.SMOKE, x, y, z, 0, 0, 0);
                level.addParticle(ParticleTypes.SMOKE, x, y, z, 0, .1, 0);
            }
        }
    }
}
