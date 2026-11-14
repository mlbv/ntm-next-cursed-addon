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

package com.leafia.mixin.hbm;

import com.hbm.blocks.fluid.FiniteCoriumBlock;
import com.hbm.blocks.fluid.FiniteFluidBlock;
import com.leafia.inventory.fluid.CoriumDisplayEffects;
import com.leafia.inventory.fluid.CoriumReactions;
import com.leafia.inventory.fluid.CursedImmersionFluid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FiniteCoriumBlock.class, remap = false)
public abstract class MixinBlockCoriumFinite extends FiniteFluidBlock
        implements CursedImmersionFluid {
    @Unique private final RandomSource leafia$reactionRandom = RandomSource.create();

    @Unique
    private static final Vec3 leafia$coriumFog = new Vec3(0x34 / 255F, 0x34 / 255F, 0x35 / 255F);

    @Override
    public Vec3 immersionFogColor() {
        return leafia$coriumFog;
    }

    @Override
    public float immersionFogDensity() {
        return 2F;
    }

    @Override
    public double immersionHeight(BlockState state, BlockGetter level, BlockPos pos) {
        return fluidPickShape(state, false).max(Axis.Y);
    }

    private MixinBlockCoriumFinite(Properties properties) {
        super(properties);
    }

    @Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
    private void leafia$coriumTick(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            RandomSource random,
            CallbackInfo callback) {
        for (int x = -1; x <= 1; x++)
            for (int z = -1; z <= 1; z++)
                if (!level.hasChunkAt(pos.offset(x, 0, z))) {
                    level.scheduleTick(pos, this, flowDelay());
                    callback.cancel();
                    return;
                }
        super.updateTick(state, level, pos, random);
        CoriumReactions.afterFlow(
                level, pos, (Block) (Object) this, false, random, leafia$reactionRandom);
        callback.cancel();
    }

    @Inject(method = "canDisplace", at = @At("HEAD"), cancellable = true)
    private void leafia$coriumDisplacement(
            Level level, BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
        if (leafia$reactionRandom.nextInt(3) == 0) {
            callback.setReturnValue(false);
            return;
        }
        var state = level.getBlockState(pos);
        if (isLiquid(state)) {
            callback.setReturnValue(true);
            return;
        }
        float scaled = (float) (Math.sqrt(state.getBlock().getExplosionResistance()) * 3.0);
        callback.setReturnValue(
                scaled < 1F || leafia$reactionRandom.nextInt(Math.max(1, (int) scaled)) == 0);
    }

    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void leafia$coriumCollision(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity,
            InsideBlockEffectApplier effects,
            boolean precise,
            CallbackInfo callback) {
        CoriumReactions.collide(state, level, entity);
        callback.cancel();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        CoriumDisplayEffects.animate(level, pos, random, false);
    }

    @Override
    protected void onPlace(
            BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        super.onPlace(state, level, pos, previous, moved);
        CoriumReactions.contact(level, pos, (Block) (Object) this);
    }

    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighbor,
            @Nullable Orientation orientation,
            boolean moved) {
        super.neighborChanged(state, level, pos, neighbor, orientation, moved);
        CoriumReactions.contact(level, pos, (Block) (Object) this);
    }
}
