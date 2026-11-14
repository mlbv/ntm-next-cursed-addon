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

package com.leafia.blocks.machine.turbine;

import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.interfaces.ToolInteractionHandler;
import com.hbm.interfaces.ToolType;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.leafia.blockentity.machine.turbine.TurbineFluidPortBlockEntity;
import com.leafia.blockentity.machine.turbine.TurbinePart;
import com.leafia.blockentity.machine.turbine.TurbineSteam;
import com.leafia.blocks.CursedBlockEntities;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class TurbineFluidPortBlock extends TurbineComponentBlock
        implements CapabilityBlock, ToolInteractionHandler {
    public enum Position {
        TOP,
        SIDE,
        INLINE
    }

    private final Position position;

    public TurbineFluidPortBlock(int size, Position position, Properties properties) {
        super(TurbinePart.port(size, position == Position.INLINE), properties);
        this.position = position;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TurbineFluidPortBlockEntity(pos, state);
    }

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(CursedBlockEntities.MODULAR_TURBINE_FLUID_PORT).fluidIn().fluidOut();
    }

    private record Contact(BlockPos position, Direction outward) {}

    private Contact[] contacts(BlockPos core, Direction forward) {
        return switch (position) {
            case TOP -> new Contact[] {new Contact(core.above(part().size()), Direction.UP)};
            case SIDE -> {
                Direction side = forward.getClockWise();
                int distance = part().size() / 2 + 1;
                yield new Contact[] {
                    new Contact(core.relative(side, distance), side),
                    new Contact(core.relative(side, -distance), side.getOpposite())
                };
            }
            case INLINE -> {
                BlockPos shaft = core.above(part().shaftHeight());
                yield new Contact[] {
                    new Contact(shaft.relative(forward), forward),
                    new Contact(shaft.relative(forward, -1), forward.getOpposite())
                };
            }
        };
    }

    public void forEachContact(
            BlockPos core, Direction forward, BiConsumer<BlockPos, Direction> consumer) {
        for (Contact contact : contacts(core, forward))
            consumer.accept(contact.position(), contact.outward());
    }

    @Override
    protected InteractionResult useItemOnAtCore(
            ItemStack held,
            BlockState state,
            Level level,
            BlockPos core,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (held.getItem() instanceof FluidIdentifierItem) {
            var type =
                    held.getOrDefault(
                                    ModDataComponents.FLUID_IDENTIFIER.get(),
                                    FluidIdentifierData.EMPTY)
                            .primary();
            var port = (TurbineFluidPortBlockEntity) level.getBlockEntity(core);
            if (type != null && TurbineSteam.index(type) >= 0 && port.identifier() != type) {
                if (!level.isClientSide()) port.identifier(type);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean onToolUse(
            Level level, Player player, BlockPos core, Direction side, Vec3 hit, ToolType tool) {
        if (tool != ToolType.SCREWDRIVER || !player.isShiftKeyDown()) return false;
        var port = (TurbineFluidPortBlockEntity) level.getBlockEntity(core);
        if (port.identifier() == null) return false;
        if (!level.isClientSide()) port.identifier(null);
        return true;
    }
}
