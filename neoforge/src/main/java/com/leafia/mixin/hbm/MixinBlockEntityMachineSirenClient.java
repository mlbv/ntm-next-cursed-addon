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

import com.hbm.blockentity.machine.SirenBlockEntity;
import com.hbm.items.machine.CassetteItem.SoundType;
import com.hbm.items.machine.CassetteItem.TrackType;
import com.hbm.sound.ModSounds;
import com.leafia.client.sound.SirenAudio;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SirenBlockEntity.class, remap = false)
public abstract class MixinBlockEntityMachineSirenClient {
    @Shadow private int playingCassette;

    @Shadow
    private void endPlayback() {
        throw new AssertionError();
    }

    @Inject(method = "beginPlayback", at = @At("HEAD"), cancellable = true)
    private void leafia$sourceAudio(TrackType track, CallbackInfo callback) {
        callback.cancel();
        endPlayback();
        var handle = ModSounds.SIREN_TRACK[track.ordinal()];
        if (handle == null) return;
        var owner = (SirenBlockEntity) (Object) this;
        owner.sound = new SirenAudio(owner, track);
        playingCassette = track.ordinal();
        owner.sound.start();
    }

    @Inject(method = "updatePlayback", at = @At("HEAD"), cancellable = true)
    private void leafia$fallingEdge(CallbackInfo callback) {
        var owner = (SirenBlockEntity) (Object) this;
        if (owner.selectedTrack().getType() != SoundType.LOOP && !owner.playingLevel) {
            endPlayback();
            callback.cancel();
        }
    }
}
