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

package com.leafia.blocks.machine.pwr;

import com.hbm.blocks.SectionGeometryProvider;
import com.leafia.blockentity.machine.pwr.PWRDebrisKind;
import com.leafia.blockentity.machine.pwr.PWRWreckBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRWreckGeometry.Erosion;
import com.leafia.blockentity.machine.pwr.PWRWreckGeometry.Variant;
import com.leafia.blockentity.machine.pwr.PWRWreckGeometry;
import com.leafia.items.machine.PWRDebrisItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public abstract class PWRWreckBlock extends Block implements EntityBlock, SectionGeometryProvider {
    @Override
    public boolean contextualGeometry() {
        return true;
    }

    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    private static final IntegerProperty
            STONE_VARIANT = IntegerProperty.create("variant", 0, PWRWreckGeometry.STONE.length - 1),
            METAL_VARIANT = IntegerProperty.create("variant", 0, PWRWreckGeometry.METAL.length - 1);
    private static final VoxelShape[][] STONE_SHAPES = shapes(PWRWreckGeometry.STONE),
            METAL_SHAPES = shapes(PWRWreckGeometry.METAL);

    @FunctionalInterface
    public interface HeatParticles {
        void emit(Level level, BlockPos position, int heat, RandomSource random);
    }

    public static HeatParticles CLIENT_PARTICLES =
            (level, position, heat, random) -> {
                throw new IllegalStateException("PWR wreck client particles not installed");
            };

    protected PWRWreckBlock(Properties properties) {
        super(properties);
        registerDefaultState(
                stateDefinition
                        .any()
                        .setValue(FACING, Direction.DOWN)
                        .setValue(variantProperty(), first(Erosion.NORMAL)));
    }

    public abstract boolean metal();

    private IntegerProperty variantProperty() {
        return metal() ? METAL_VARIANT : STONE_VARIANT;
    }

    public Variant[] variants() {
        return metal() ? PWRWreckGeometry.METAL : PWRWreckGeometry.STONE;
    }

    public Variant variant(BlockState state) {
        return variants()[state.getValue(variantProperty())];
    }

    public int variantIndex(BlockState state) {
        return state.getValue(variantProperty());
    }

    public BlockState withVariant(BlockState state, int index) {
        return state.setValue(variantProperty(), index);
    }

    private int first(Erosion erosion) {
        var values = variants();
        for (int i = 0; i < values.length; i++) if (values[i].erosion() == erosion) return i;
        throw new IllegalArgumentException("PWR wreck erosion " + erosion);
    }

    private int randomVariant(Erosion erosion, RandomSource random) {
        int first = first(erosion), count = 0;
        var values = variants();
        for (int i = first; i < values.length && values[i].erosion() == erosion; i++) count++;
        return first + random.nextInt(count);
    }

    private static VoxelShape[][] shapes(Variant[] variants) {
        var result = new VoxelShape[variants.length][6];
        for (int index = 0; index < variants.length; index++)
            for (Direction facing : Direction.VALUES) {
                VoxelShape shape = Shapes.empty();
                for (var bound : PWRWreckGeometry.bounds(variants[index], facing))
                    shape = Shapes.or(shape, Shapes.create(bound));
                result[index][facing.ordinal()] = shape.optimize();
            }
        return result;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, variantProperty());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new PWRWreckBlockEntity(position, state);
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return (metal() ? METAL_SHAPES : STONE_SHAPES)
                [variantIndex(state)][state.getValue(FACING).ordinal()];
    }

    @Override
    protected VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos position, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return withVariant(
                defaultBlockState()
                        .setValue(FACING, context.getNearestLookingDirection().getOpposite()),
                randomVariant(Erosion.NORMAL, context.getLevel().getRandom()));
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos position,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack stack) {
        super.setPlacedBy(level, position, state, placer, stack);
        if (level.isClientSide()) return;
        var original =
                BuiltInRegistries.BLOCK
                        .getOptional(
                                Identifier.parse(
                                        metal() ? "hbm:block_thorium" : "hbm:brick_concrete"))
                        .orElseThrow()
                        .defaultBlockState();
        ((PWRWreckBlockEntity) level.getBlockEntity(position))
                .initialise(original, level.getRandom().nextInt(8));
    }

    public void create(
            ServerLevel level,
            BlockPos position,
            Direction facing,
            BlockState original,
            Erosion erosion,
            int scorch) {
        if (scorch < 0 || scorch > 7)
            throw new IllegalArgumentException("PWR wreck scorch outside 0..7: " + scorch);
        level.setBlock(
                position,
                withVariant(
                        defaultBlockState().setValue(FACING, facing),
                        randomVariant(erosion, level.getRandom())),
                Block.UPDATE_ALL);
        ((PWRWreckBlockEntity) level.getBlockEntity(position)).initialise(original, scorch);
    }

    @Override
    public void stepOn(Level level, BlockPos position, BlockState state, Entity entity) {
        if (level.getBlockEntity(position) instanceof PWRWreckBlockEntity wreck
                && wreck.display().scorch() > 4) entity.igniteForSeconds(4);
        super.stepOn(level, position, state, entity);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos position, RandomSource random) {
        if (level.getBlockEntity(position) instanceof PWRWreckBlockEntity wreck) {
            int heat = wreck.display().scorch();
            if (heat >= 4 && random.nextInt(45 + 40 * (7 - heat)) == 0)
                CLIENT_PARTICLES.emit(level, position, heat, random);
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (!(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY)
                        instanceof PWRWreckBlockEntity wreck)
                || wreck.display().original() == null) return List.of();
        var tool = params.getOptionalParameter(LootContextParams.TOOL);
        var enchantments = params.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        int fortune =
                tool == null
                        ? 0
                        : EnchantmentHelper.getItemEnchantmentLevel(
                                enchantments.getOrThrow(Enchantments.FORTUNE), tool);
        var random = params.getLevel().getRandom();
        int count = 5 + fortune - random.nextInt(3);
        Float radius = params.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS);
        var fragment =
                PWRDebrisItems.fragment(
                        metal() ? PWRDebrisKind.SHRAPNEL : PWRDebrisKind.CONCRETE,
                        wreck.display().original());
        var result = new ArrayList<ItemStack>(count);
        for (int i = 0; i < count; i++)
            if (radius == null || random.nextFloat() <= 1F / radius) result.add(fragment.copy());
        return result;
    }

    public static final class Stone extends PWRWreckBlock {
        public Stone(Properties properties) {
            super(properties);
        }

        @Override
        public boolean metal() {
            return false;
        }
    }

    public static final class Metal extends PWRWreckBlock {
        public Metal(Properties properties) {
            super(properties);
        }

        @Override
        public boolean metal() {
            return true;
        }
    }
}
