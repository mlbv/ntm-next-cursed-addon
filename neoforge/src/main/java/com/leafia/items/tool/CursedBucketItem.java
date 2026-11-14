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

package com.leafia.items.tool;

import com.leafia.blocks.fluid.CursedFiniteFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public final class CursedBucketItem extends BucketItem {
    private final String fluidName;

    public CursedBucketItem(Fluid fluid, String fluidName, Properties properties) {
        super(fluid, properties);
        this.fluidName = fluidName;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                "item.leafia.filled_bucket", Component.translatable(fluidName));
    }

    @Override
    public boolean emptyContents(
            @Nullable LivingEntity user, Level level, BlockPos pos, @Nullable BlockHitResult hit) {
        Fluid fluid = getContent();
        FlowingFluid flowing = (FlowingFluid) fluid;
        BlockState previous = level.getBlockState(pos);
        if (fluid instanceof CursedFiniteFluid && previous.getFluidState().getType() == fluid)
            return false;
        boolean replaceable = previous.canBeReplaced(fluid);
        boolean sneaking = user != null && user.isShiftKeyDown();
        boolean accepts =
                replaceable
                        || previous.getBlock() instanceof LiquidBlockContainer container
                                && container.canPlaceLiquid(user, level, pos, previous, fluid);
        if (!(previous.isAir() || accepts && (!sneaking || hit == null))) {
            return hit != null
                    && emptyContents(
                            user, level, hit.getBlockPos().relative(hit.getDirection()), null);
        }
        if (!level.isClientSide() && replaceable && !previous.liquid())
            level.destroyBlock(pos, true);
        if (!level.setBlock(pos, flowing.defaultFluidState().createLegacyBlock(), 11)
                && !previous.getFluidState().isSource()) return false;
        playEmptySound(user, level, pos);
        return true;
    }

    public static void registerDispenser(CursedBucketItem item) {
        DispenserBlock.registerBehavior(
                item,
                new DefaultDispenseItemBehavior() {
                    private final DefaultDispenseItemBehavior fallback =
                            new DefaultDispenseItemBehavior();

                    @Override
                    protected ItemStack execute(BlockSource source, ItemStack stack) {
                        BlockPos target =
                                source.pos()
                                        .relative(source.state().getValue(DispenserBlock.FACING));
                        if (!item.emptyContents(null, source.level(), target, null))
                            return fallback.dispense(source, stack);
                        item.checkExtraContent(null, source.level(), stack, target);
                        return consumeWithRemainder(source, stack, new ItemStack(Items.BUCKET));
                    }
                });
    }
}
