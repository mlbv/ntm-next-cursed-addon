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

package com.leafia.items.special;

import com.leafia.blocks.generic.CatwalkRailingBlock;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

public final class CatwalkRailingItem extends BlockItem {
    public CatwalkRailingItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var state = level.getBlockState(pos);
        var face = context.getClickedFace();
        float hitX = (float) (context.getClickLocation().x - pos.getX()),
                hitZ = (float) (context.getClickLocation().z - pos.getZ());
        if (!(state.getBlock() instanceof CatwalkRailingBlock railing)
                || hitX <= 0
                || hitX >= 1
                || hitZ <= 0
                || hitZ >= 1
                || !face.getAxis().isHorizontal()) return super.useOn(context);
        var stack = context.getItemInHand();
        var player = context.getPlayer();
        if (stack.isEmpty() || player != null && !player.mayUseItemAt(pos, face, stack))
            return InteractionResult.FAIL;
        if (face.getAxis() == Direction.Axis.X) {
            hitX = 1 - hitX;
            if (Math.abs(hitZ - .5F) > .15F) hitX = .5F;
        } else {
            hitZ = 1 - hitZ;
            if (Math.abs(hitX - .5F) > .15F) hitZ = .5F;
        }
        if (!railing.tryAddRailing(level, pos, hitX, hitZ)) return InteractionResult.FAIL;
        stack.consume(1, player);
        var sound = state.getSoundType();
        level.playSound(
                player,
                pos,
                sound.getPlaceSound(),
                SoundSource.BLOCKS,
                (sound.getVolume() + 1) / 2,
                sound.getPitch() * .8F);
        return InteractionResult.SUCCESS;
    }
}
