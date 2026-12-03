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

package com.leafia.mixin;

import com.leafia.client.CursedClientLevel;
import com.leafia.client.DigammaClientEffects;
import com.leafia.client.FalloutFieldsClient;
import com.leafia.client.RBMKJumpEffects;
import com.leafia.client.SeismicPresentation;
import com.leafia.client.render.DfcClientEffects;
import com.leafia.client.render.NullApparitions;
import com.leafia.client.render.SellacityWeather;
import com.leafia.client.render.TomClientEffects;
import com.leafia.client.render.TurbineHighlights;
import com.leafia.client.sound.AMRifleAudio;
import com.leafia.particle.CursedParticles;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class MixinClientLevel implements CursedClientLevel {
    @Unique
    private final FalloutFieldsClient.LevelState leafia$fallout =
            new FalloutFieldsClient.LevelState();

    @Unique
    private final DigammaClientEffects.LevelState leafia$digamma =
            new DigammaClientEffects.LevelState();

    @Unique
    private final SeismicPresentation.LevelState leafia$seismic =
            new SeismicPresentation.LevelState();

    @Unique
    private final RBMKJumpEffects.LevelState leafia$rbmkJumps = new RBMKJumpEffects.LevelState();

    @Unique
    private final DfcClientEffects.LevelState leafia$dfc = new DfcClientEffects.LevelState();

    @Unique
    private final NullApparitions.LevelState leafia$apparitions = new NullApparitions.LevelState();

    @Unique
    private final TomClientEffects.LevelState leafia$tom = new TomClientEffects.LevelState();

    @Unique
    private final TurbineHighlights.LevelState leafia$turbineHighlights =
            new TurbineHighlights.LevelState();

    @Unique
    private final AMRifleAudio.LevelState leafia$amRifleFans = new AMRifleAudio.LevelState();

    @Override
    public FalloutFieldsClient.LevelState leafia$fallout() {
        return leafia$fallout;
    }

    @Override
    public DigammaClientEffects.LevelState leafia$digamma() {
        return leafia$digamma;
    }

    @Override
    public SeismicPresentation.LevelState leafia$seismic() {
        return leafia$seismic;
    }

    @Override
    public RBMKJumpEffects.LevelState leafia$rbmkJumps() {
        return leafia$rbmkJumps;
    }

    @Override
    public DfcClientEffects.LevelState leafia$dfc() {
        return leafia$dfc;
    }

    @Override
    public NullApparitions.LevelState leafia$apparitions() {
        return leafia$apparitions;
    }

    @Override
    public TomClientEffects.LevelState leafia$tom() {
        return leafia$tom;
    }

    @Override
    public TurbineHighlights.LevelState leafia$turbineHighlights() {
        return leafia$turbineHighlights;
    }

    @Override
    public AMRifleAudio.LevelState leafia$amRifleFans() {
        return leafia$amRifleFans;
    }

    @WrapOperation(
            method = "tickWeatherEffects",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private void leafia$acidSplash(
            ClientLevel level,
            ParticleOptions type,
            double x,
            double y,
            double z,
            double dx,
            double dy,
            double dz,
            Operation<Void> original,
            @Local(ordinal = 1) BlockPos down) {
        if (type != ParticleTypes.RAIN || !SellacityWeather.acidic(level, down.above())) {
            original.call(level, type, x, y, z, dx, dy, dz);
            return;
        }
        var random = level.getRandom();
        if (random.nextInt(10) == 0) {
            int count = random.nextInt(2) + 1;
            double top = y - down.getY();
            double cloudY = (double) ((float) down.getY() + .1F) + top;
            for (int i = 0; i < count; i++)
                level.addParticle(CursedParticles.ACID_CLOUD.get(), x, cloudY, z, 0, 0, 0);
        }
        if (random.nextInt(900) == 0)
            level.playLocalSound(
                    down,
                    SoundEvents.GENERIC_EXTINGUISH_FIRE,
                    SoundSource.AMBIENT,
                    .1F,
                    random.nextFloat() * .2F + .6F,
                    false);
    }

    @Inject(method = "sendBlockUpdated", at = @At("TAIL"))
    private void cursed$refreshGeometry(
            BlockPos position,
            BlockState oldState,
            BlockState newState,
            int flags,
            CallbackInfo callback) {
        RBMKJumpEffects.blockChanged((ClientLevel) (Object) this, position);
    }

    @Inject(method = "onChunkLoaded", at = @At("TAIL"))
    private void cursed$chunkArrived(ChunkPos position, CallbackInfo callback) {
        RBMKJumpEffects.chunkChanged((ClientLevel) (Object) this, position);
    }

    @Inject(method = "unload", at = @At("TAIL"))
    private void cursed$chunkRetired(LevelChunk chunk, CallbackInfo callback) {
        RBMKJumpEffects.chunkChanged((ClientLevel) (Object) this, chunk.getPos());
    }
}
