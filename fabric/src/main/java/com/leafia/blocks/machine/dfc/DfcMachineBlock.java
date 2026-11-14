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

package com.leafia.blocks.machine.dfc;

import com.hbm.blocks.SectionGeometryProvider;
import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.machine.CoreComponentBlock;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.inventory.BlockMenus;
import com.leafia.blockentity.machine.dfc.CoreExchangerBlockEntity;
import com.leafia.blockentity.machine.dfc.CorePulserBlockEntity;
import com.leafia.blockentity.machine.dfc.CreativeEmitterBlockEntity;
import com.leafia.blockentity.machine.dfc.DfcInteractions;
import com.leafia.blockentity.machine.dfc.DfcLookInfo;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.machine.dfc.ReinforcedAbsorberBlockEntity;
import com.leafia.blocks.CursedBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public final class DfcMachineBlock extends Block
        implements TickingEntityBlock,
                CapabilityBlock,
                SectionGeometryProvider,
                LookOverlayProvider {
    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        DfcLookInfo.populate(level, position, info);
    }

    @Override
    public boolean contextualGeometry() {
        return DfcRuntimeData.enabled();
    }

    public enum Kind {
        REINFORCED,
        EXCHANGER,
        CREATIVE,
        PULSER
    }

    private final Kind kind;

    public DfcMachineBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(
                stateDefinition.any().setValue(CoreComponentBlock.FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CoreComponentBlock.FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(
                        CoreComponentBlock.FACING,
                        context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(
                CoreComponentBlock.FACING,
                rotation.rotate(state.getValue(CoreComponentBlock.FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(CoreComponentBlock.FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return switch (kind) {
            case REINFORCED -> new ReinforcedAbsorberBlockEntity(position, state);
            case EXCHANGER -> new CoreExchangerBlockEntity(position, state);
            case CREATIVE -> new CreativeEmitterBlockEntity(position, state);
            case PULSER -> new CorePulserBlockEntity(position, state);
        };
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos position,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        return DfcInteractions.use(level, position, player, stack);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos position, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive() || !DfcRuntimeData.enabled())
            return InteractionResult.PASS;
        if (!level.isClientSide() && level.getBlockEntity(position) instanceof MenuProvider gui)
            BlockMenus.open(player, gui);
        return InteractionResult.SUCCESS;
    }

    @Override
    public MachineCaps caps() {
        if (!DfcRuntimeData.enabled())
            return switch (kind) {
                case REINFORCED -> MachineCaps.of(CursedBlockEntities.DFC_REINFORCED);
                case CREATIVE -> MachineCaps.of(CursedBlockEntities.DFC_CEMITTER);
                case EXCHANGER -> MachineCaps.of(CursedBlockEntities.DFC_EXCHANGER);
                case PULSER -> MachineCaps.of(CursedBlockEntities.DFC_PULSER);
            };
        return switch (kind) {
            case REINFORCED ->
                    MachineCaps.of(CursedBlockEntities.DFC_REINFORCED)
                            .powerOut()
                            .fluidIn()
                            .fluidOut()
                            .fe();
            case CREATIVE ->
                    MachineCaps.of(CursedBlockEntities.DFC_CEMITTER)
                            .powerIn()
                            .fluidIn()
                            .fluidOut()
                            .fe();
            case EXCHANGER ->
                    MachineCaps.of(CursedBlockEntities.DFC_EXCHANGER).fluidIn().fluidOut().items();
            case PULSER -> MachineCaps.of(CursedBlockEntities.DFC_PULSER).powerIn().fe();
        };
    }
}
