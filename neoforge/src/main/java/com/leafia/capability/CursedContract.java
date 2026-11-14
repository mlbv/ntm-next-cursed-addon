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

package com.leafia.capability;

import com.hbm.capability.ContractLink;
import com.hbm.platform.BlockLookupCache;
import com.hbm.platform.Caps;
import com.hbm.registration.RegistryHandle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jspecify.annotations.Nullable;

public final class CursedContract<T> implements ContractLink.Resolver<T> {
    private static final List<CursedContract<?>> ALL = new ArrayList<>();
    private final Identifier id;
    private final Class<T> type;
    private final @Nullable BiPredicate<T, @Nullable Direction> faces;
    private final BlockCapability<T, Direction> token;

    private CursedContract(
            Identifier id, Class<T> type, @Nullable BiPredicate<T, @Nullable Direction> faces) {
        this.id = id;
        this.type = type;
        this.faces = faces;
        token = BlockCapability.create(id, type, Direction.class);
    }

    public static <T> CursedContract<T> of(Identifier id, Class<T> type) {
        return of(id, type, null);
    }

    public static <T> CursedContract<T> of(
            Identifier id, Class<T> type, @Nullable BiPredicate<T, @Nullable Direction> faces) {
        if (ALL.stream().anyMatch(contract -> contract.id.equals(id)))
            throw new IllegalArgumentException("Duplicate position contract " + id);
        CursedContract<T> contract = new CursedContract<>(id, type, faces);
        ALL.add(contract);
        return contract;
    }

    public Class<T> type() {
        return type;
    }

    private @Nullable T exposed(@Nullable T carrier, @Nullable Direction side) {
        return carrier != null && (faces == null || faces.test(carrier, side)) ? carrier : null;
    }

    @Override
    public @Nullable T at(Level level, BlockPos pos) {
        return at(level, pos, level.getBlockState(pos), null);
    }

    public @Nullable T at(Level level, BlockPos pos, BlockState state) {
        return at(level, pos, state, null);
    }

    public @Nullable T at(Level level, BlockPos pos, BlockState state, @Nullable Direction side) {
        Block block = state.getBlock();
        if (type.isInstance(block)) return exposed(type.cast(block), side);
        return token.getCapability(level, pos, null, null, side);
    }

    public BlockLookupCache<T> cacheAt(ServerLevel level, BlockPos pos) {
        return cacheAt(level, pos, null);
    }

    public BlockLookupCache<T> cacheAt(ServerLevel level, BlockPos pos, @Nullable Direction side) {
        return Caps.createCache(token, level, pos, side);
    }

    private @Nullable T carriedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @Nullable BlockEntity be,
            @Nullable Direction side) {
        Block block = state.getBlock();
        if (type.isInstance(block)) return exposed(type.cast(block), side);
        if (be == null && state.hasBlockEntity()) be = level.getBlockEntity(pos);
        return type.isInstance(be) ? exposed(type.cast(be), side) : null;
    }

    public static void registerAll(List<RegistryHandle<? extends Block>> blocks) {
        for (var contract : ALL) contract.register(blocks);
    }

    private void register(List<RegistryHandle<? extends Block>> blocks) {
        for (RegistryHandle<? extends Block> handle : blocks) {
            Block block = handle.get();
            if (!type.isInstance(block) && !(block instanceof EntityBlock)) continue;
            Caps.pendingBlocks.add(
                    new Caps.BlockRegistration<>(
                            token,
                            (Supplier<? extends Block>) handle,
                            (level, pos, state, be, side) ->
                                    carriedBy(level, pos, state, be, side)));
        }
    }
}
