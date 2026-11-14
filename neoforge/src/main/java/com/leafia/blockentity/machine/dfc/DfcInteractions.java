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

package com.leafia.blockentity.machine.dfc;

import com.hbm.api.item.TargetDesignator;
import com.hbm.blockentity.machine.dfc.DfcEmitterBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcReceiverBlockEntity;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.leafia.inventory.fluid.CursedFluids;
import com.leafia.items.CursedDataComponents;
import com.leafia.sound.CursedSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class DfcInteractions {
    private DfcInteractions() {}

    public static InteractionResult use(
            Level level, BlockPos position, Player player, ItemStack stack) {
        if (!DfcRuntimeData.enabled() || player.isSecondaryUseActive())
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        var machine = level.getBlockEntity(position);
        if (stack.getItem() instanceof TargetDesignator designator
                && designator.isReady(stack)
                && machine instanceof DfcTarget target) {
            BlockPos at =
                    new BlockPos(
                            designator.getTargetX(stack),
                            stack.getOrDefault(CursedDataComponents.TARGET_Y.get(), 0),
                            designator.getTargetZ(stack));
            if (!level.isClientSide()) {
                if (!at.equals(position)) target.dfc$target(at);
                level.playSound(
                        null,
                        position,
                        at.equals(position)
                                ? CursedSounds.BUTTON_DENY.get()
                                : CursedSounds.BUTTON_ACCEPT.get(),
                        SoundSource.BLOCKS,
                        1,
                        1);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.getItem() instanceof FluidIdentifierItem) {
            var type =
                    NTMFluidProperties.kindOf(
                            stack.getOrDefault(
                                            ModDataComponents.FLUID_IDENTIFIER.get(),
                                            FluidIdentifierData.EMPTY)
                                    .primary());
            if (type != NTMFluids.CRYOGEL && type != NTMFluids.PERFLUOROMETHYL_COLD)
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            FluidTankNTM input, output;
            if (machine instanceof DfcEmitterBlockEntity emitter) {
                input = emitter.tank;
                output = ((com.leafia.blockentity.machine.dfc.DfcEmitter) (emitter)).dfc$exhaust();
            } else if (machine instanceof DfcReceiverBlockEntity receiver) {
                input = receiver.tank;
                output =
                        ((com.leafia.blockentity.machine.dfc.DfcAbsorber) (receiver)).dfc$exhaust();
            } else return InteractionResult.TRY_WITH_EMPTY_HAND;
            if (input.getTankType() == type) return InteractionResult.TRY_WITH_EMPTY_HAND;
            if (!level.isClientSide()) {
                input.setFill(0);
                output.setFill(0);
                input.setTankType(type);
                output.setTankType(
                        type == NTMFluids.CRYOGEL
                                ? CursedFluids.pyrogel()
                                : NTMFluids.PERFLUOROMETHYL_HOT);
                machine.setChanged();
                player.sendSystemMessage(
                        Component.translatable(
                                        "desc.leafia.dfc.coolant_changed",
                                        NTMFluidProperties.getDisplayName(type))
                                .withStyle(ChatFormatting.YELLOW));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
}
