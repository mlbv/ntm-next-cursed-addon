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

import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.trait.ReactorModeratorTrait;
import com.hbm.util.ChunkUtil;
import com.leafia.blocks.CursedBlocks;
import com.leafia.items.machine.LeafiaFuelItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

final class PWRNeutronView implements PWRNeutronMap.View {
    private final ServerLevel level;
    private final LeafiaFuelItem receiver;
    private final double coolantMultiplier;

    PWRNeutronView(ServerLevel level, LeafiaFuelItem receiver, @Nullable PWRCoolant coolant) {
        this.level = level;
        this.receiver = receiver;
        ReactorModeratorTrait moderator =
                coolant == null
                        ? null
                        : NTMFluidProperties.get(coolant.coolant())
                                .getTrait(ReactorModeratorTrait.class);
        coolantMultiplier = moderator == null ? 1 : moderator.multiplier();
    }

    @Override
    public boolean valid(BlockPos position) {
        return level.isInWorldBounds(position);
    }

    private @Nullable LevelChunk chunk(BlockPos position) {
        LevelChunk chunk = ChunkUtil.chunkIfLoaded(level, position);
        var index =
                ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (level))
                        .leafia$pwrGeometryIfPresent();
        return chunk != null
                        && chunk.getFullStatus().isOrAfter(FullChunkStatus.FULL)
                        && (index == null || index.readable(chunk.getPos()))
                ? chunk
                : null;
    }

    @Override
    public int flags(BlockPos position) {
        LevelChunk chunk = chunk(position);
        if (chunk == null) return 0;
        BlockState state = chunk.getBlockState(position);
        var block = state.getBlock();
        int flags = PWRNeutronMap.LOADED;
        if (block instanceof PWRNeutronBlock part) flags |= part.pwrNeutronFlags(state);
        if (block == CursedBlocks.LWR_REFLECTOR.get()) flags |= PWRNeutronMap.REFLECTOR;
        if (state.is(Blocks.WATER) || graphite(BuiltInRegistries.BLOCK.getKey(block).getPath()))
            flags |= PWRNeutronMap.MODERATOR;
        if (RadiationSystemNT.isRadResistant(state)) flags |= PWRNeutronMap.RESISTANT;
        return flags;
    }

    private static boolean graphite(String path) {
        int from = 0;
        while ((from = path.indexOf("graphite", from)) >= 0) {
            int end = from + 8;
            if ((from == 0 || path.charAt(from - 1) < 'a' || path.charAt(from - 1) > 'z')
                    && (end == path.length() || path.charAt(end) < 'a' || path.charAt(end) > 'z'))
                return true;
            from = end;
        }
        return false;
    }

    private @Nullable BlockEntity entity(BlockPos position) {
        LevelChunk chunk = chunk(position);
        return chunk == null ? null : chunk.getBlockEntity(position);
    }

    @Override
    public double controlPosition(BlockPos position) {
        BlockEntity entity = entity(position);
        if (entity instanceof PWRControlHost control && !entity.isRemoved())
            return control.pwrControlPosition();
        int state = flags(position);
        return (state & PWRNeutronMap.LOADED) == 0 || (state & PWRNeutronMap.RESISTANT) != 0
                ? 0
                : 1;
    }

    @Override
    public double flux(BlockPos position, boolean moderated) {
        if ((flags(position) & (PWRNeutronMap.FUEL | PWRNeutronMap.TOP))
                != (PWRNeutronMap.FUEL | PWRNeutronMap.TOP)) return 0;
        BlockEntity entity = entity(position);
        if (!(entity instanceof PWRFuelHost fuel) || entity.isRemoved()) return 0;
        ItemStack stack = fuel.pwrFuel();
        return (moderated ? receiver.flux(stack, true) : receiver.flux(stack)) * coolantMultiplier;
    }
}
