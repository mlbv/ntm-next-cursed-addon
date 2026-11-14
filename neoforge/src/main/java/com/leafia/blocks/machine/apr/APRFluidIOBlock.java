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

package com.leafia.blocks.machine.apr;

import com.hbm.api.fluidmk2.FluidCaps;
import com.hbm.api.fluidmk2.FluidFace;
import com.hbm.api.fluidmk2.FluidHandler;
import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.capability.NtmCapabilities.CapRole;
import com.hbm.platform.Caps;
import com.hbm.registration.RegistryHandle;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.apr.APRFluidIOBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class APRFluidIOBlock extends Block implements TickingEntityBlock, CapabilityBlock {
    public APRFluidIOBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new APRFluidIOBlockEntity(CursedBlockEntities.APR_PORT.get(), position, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.APR_PORT).fluidIn().fluidOut().selfProvided();
    }

    @Override
    public void declareExtraCaps(RegistryHandle<? extends Block> self) {
        Caps.pending.add(
                new Caps.Registration<>(
                        FluidCaps.RECEIVER,
                        (Supplier<? extends BlockEntityType<? extends APRFluidIOBlockEntity>>)
                                CursedBlockEntities.APR_PORT,
                        (port, face) -> fluidPort(port, face, CapRole.FLUID_IN)));
        Caps.pending.add(
                new Caps.Registration<>(
                        FluidCaps.PROVIDER,
                        (Supplier<? extends BlockEntityType<? extends APRFluidIOBlockEntity>>)
                                CursedBlockEntities.APR_PORT,
                        (port, face) -> fluidPort(port, face, CapRole.FLUID_OUT)));
    }

    private static @Nullable FluidHandler fluidPort(
            APRFluidIOBlockEntity port, @Nullable FluidFace face, CapRole role) {
        if (port.isRemoved() || !MachineCaps.accepts(port, face, role)) return null;
        var level = port.getLevel();
        var position = port.getBlockPos();
        if (level instanceof ServerLevel server) {
            var chunk = MultiblockCoreBlock.readableChunk(server, position.getX(), position.getZ());
            if (chunk == null || chunk.getBlockEntity(position) != port) return null;
        } else if (ChunkUtil.blockEntityIfLoaded(level, position) != port) return null;
        return port.ownedFluidAccess(position, face == null ? null : face.side())
                .as(FluidHandler.class, role);
    }
}
