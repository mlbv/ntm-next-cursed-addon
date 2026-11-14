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

package com.leafia.blocks.machine.lftr;

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.client.ModifierKeys;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.trait.FluidTraitRegistry;
import com.hbm.util.TooltipStyle;
import com.leafia.blockentity.machine.lftr.MSRBlockEntity;
import com.leafia.blockentity.machine.lftr.MSRElementBlockEntity;
import com.leafia.blockentity.machine.lftr.MSRFuel;
import com.leafia.inventory.fluid.LftrFluidData;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MSRBlock extends Block implements TickingEntityBlock, LookOverlayProvider {
    public MSRBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos position, BlockState state) {
        return new MSRElementBlockEntity(position, state);
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos position, LookOverlay info) {
        info.title(getName(), 0xFF55FF, 0x3F153F);
        if (!(level.getBlockEntity(position) instanceof MSRBlockEntity entity)) return;
        info.row(Component.translatable("tile.msr.status"), 0xFFAA00);
        if (entity instanceof MSRElementBlockEntity element)
            info.row(
                    Component.translatable(
                            "tile.msr_element.restriction", (int) (element.restriction() * 100)));
        info.row(
                Component.translatable(
                        "tile.msr.fill",
                        entity.tank.contents().amount() + "/" + entity.tank.capacity() + "mB"));
        var stack = entity.tank.contents();
        if (!stack.isEmpty()) {
            double heat = MSRBlockEntity.baseTemperature(stack) + LftrFluidData.heat(stack.data());
            int temperature = (int) heat;
            if (temperature != 27)
                info.row(
                        Component.translatable("desc.leafia.msr.temperature", temperature),
                        temperature < -130
                                ? 0x00AAAA
                                : temperature < 0
                                        ? 0x55FFFF
                                        : temperature < 100
                                                ? 0xFFFF55
                                                : temperature < 300
                                                        ? 0xFFAA00
                                                        : temperature < 1000
                                                                ? 0xFF5555
                                                                : temperature < 3000
                                                                        ? 0xAA0000
                                                                        : temperature < 20000
                                                                                ? 0xAA00AA
                                                                                : 0xFF55FF);
            var property = NTMFluidProperties.get(stack.fluid());
            List<Component> traits = new ArrayList<>(), hidden = new ArrayList<>();
            for (var type : FluidTraitRegistry.kinds()) {
                var trait = property.getTrait(type);
                if (trait == null) continue;
                trait.describe(traits::add);
                if (ModifierKeys.detailsHeld()) trait.describeDetails(traits::add);
                trait.describeDetails(hidden::add);
            }
            for (var trait : traits) info.row(trait);
            var mixture = LftrFluidData.mixture(stack.data());
            if (!mixture.isEmpty()) info.row(Component.translatable("tile.msr.mixture"), 0xFF55FF);
            for (var entry : mixture.entrySet()) {
                info.row(
                        Component.translatable(
                                "desc.leafia.msr.component",
                                Component.translatable("tile.msr.fuel." + entry.getKey()),
                                String.format(Locale.ROOT, "%01.3f", entry.getValue())),
                        0xFF55FF);
                var fuel = MSRFuel.named(entry.getKey());
                if (fuel != null) {
                    info.row(
                            Component.translatable(
                                    "desc.leafia.msr.heat_function", fuel.functionString()),
                            0xFF55FF);
                    if (fuel.decayRate > 0)
                        info.row(
                                Component.translatable(
                                        "desc.leafia.msr.decay_function", fuel.decayRate),
                                0xAA00AA);
                }
            }
            if (!hidden.isEmpty() && !ModifierKeys.detailsHeld())
                info.row(TooltipStyle.holdDetails());
        }
    }
}
