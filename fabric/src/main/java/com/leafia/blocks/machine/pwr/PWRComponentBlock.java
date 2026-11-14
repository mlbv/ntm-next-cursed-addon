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

import com.hbm.api.fluidmk2.FluidCaps;
import com.hbm.api.fluidmk2.FluidHandler;
import com.hbm.blocks.TickingEntityBlock;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.capability.NtmCapabilities;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.interfaces.injected.BlockEntityLifecycle;
import com.hbm.platform.Caps;
import com.hbm.registration.RegistryHandle;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.machine.pwr.PWRComponentBlockEntity;
import com.leafia.blockentity.machine.pwr.PWRPart;
import com.leafia.capability.OwnedFluidPort;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

public abstract class PWRComponentBlock extends Block
        implements TickingEntityBlock,
                PWRPart,
                BlockEntityLifecycle,
                CapabilityBlock,
                LookOverlayProvider {
    protected PWRComponentBlock(Properties properties) {
        super(properties);
    }

    protected boolean receivesFluids() {
        return false;
    }

    protected OwnedFluidPort fluidPort(PWRComponentBlockEntity part) {
        return part.port();
    }

    @Override
    public MachineCaps caps() {
        var caps = MachineCaps.blockKeyed().fluidOut().selfProvided();
        return receivesFluids() ? caps.fluidIn() : caps;
    }

    @Override
    public void declareExtraCaps(RegistryHandle<? extends Block> self) {
        Caps.pendingBlocks.add(
                new Caps.BlockRegistration<>(
                        FluidCaps.PROVIDER,
                        (Supplier<? extends Block>) self,
                        (level, position, state, entity, face) ->
                                entity instanceof PWRComponentBlockEntity part
                                        ? fluidPort(part)
                                                .as(
                                                        FluidHandler.class,
                                                        NtmCapabilities.CapRole.FLUID_OUT)
                                        : null));
        if (receivesFluids())
            Caps.pendingBlocks.add(
                    new Caps.BlockRegistration<>(
                            FluidCaps.RECEIVER,
                            (Supplier<? extends Block>) self,
                            (level, position, state, entity, face) ->
                                    entity instanceof PWRComponentBlockEntity part
                                            ? fluidPort(part)
                                                    .as(
                                                            FluidHandler.class,
                                                            NtmCapabilities.CapRole.FLUID_IN)
                                            : null));
    }

    @Override
    public void hbm$blockEntityLoaded(ServerLevel level, BlockEntity entity) {
        ((PWRComponentBlockEntity) entity).loaded();
    }

    @Override
    public void hbm$blockEntityRemoved(ServerLevel level, BlockEntity entity) {
        ((PWRComponentBlockEntity) entity).removed();
    }

    private void changed(Level level, BlockPos position) {
        if (!(level instanceof ServerLevel server)) return;
        var index =
                ((com.leafia.blockentity.machine.pwr.PWRLevelAccess) (server))
                        .leafia$pwrGeometryIfPresent();
        if (index != null) index.changed(position);
        if (ChunkUtil.blockEntityIfLoaded(level, position)
                instanceof PWRComponentBlockEntity part) {
            part.geometryChanged();
            part.diagnoseNow();
        }
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos position, BlockState previous, boolean moved) {
        super.onPlace(state, level, position, previous, moved);
        if (!previous.is(this)) changed(level, position);
    }

    @Override
    protected void affectNeighborsAfterRemoval(
            BlockState state, ServerLevel level, BlockPos position, boolean moved) {
        super.affectNeighborsAfterRemoval(state, level, position, moved);
        changed(level, position);
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos position,
            Block block,
            @Nullable Orientation orientation,
            boolean moved) {
        super.neighborChanged(state, level, position, block, orientation, moved);
        changed(level, position);
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        info.title(getName(), 0x55FF55, 0x153F15);
        if (!(ChunkUtil.blockEntityIfLoaded(level, position)
                instanceof PWRComponentBlockEntity part)) return;
        info.row(part.statusText());
        if (part.rescueAvailable())
            info.row(Component.translatable("leafia.pwr.recovery.drain"), 0xFFAA00);
    }
}
