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

import com.leafia.client.render.PWRRepeatAtlas;
import com.leafia.client.render.PWRSpriteRepeats;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
public abstract class MixinTextureAtlas implements PWRRepeatAtlas {
    @Shadow private List<TextureAtlasSprite> sprites;
    @Shadow private List<SpriteContents.AnimationState> animatedTexturesStates;
    @Unique private @Nullable List<PWRSpriteRepeats.Request> leafia$repeatFrames;

    @Override
    public void leafia$watchRepeatFrame(
            TextureAtlasSprite sprite, PWRSpriteRepeats.Request request) {
        int animation = 0;
        SpriteContents.AnimationState selected = null;
        for (var candidate : sprites)
            if (candidate.isAnimated()) {
                if (candidate == sprite) selected = animatedTexturesStates.get(animation);
                animation++;
            }
        if (animation != animatedTexturesStates.size() || selected == null)
            throw new IllegalStateException(
                    "PWR repeat sprite has no corresponding actual atlas animation state: "
                            + sprite.contents().name());
        request.bind(selected);
        if (leafia$repeatFrames == null) leafia$repeatFrames = new ArrayList<>();
        leafia$repeatFrames.add(request);
    }

    @Inject(method = "uploadAnimationFrames", at = @At("HEAD"))
    private void leafia$beforeFrameUpload(CallbackInfo callback) {
        if (leafia$repeatFrames != null)
            for (var request : leafia$repeatFrames) request.captureDraw();
    }

    @Inject(method = "uploadAnimationFrames", at = @At("RETURN"))
    private void leafia$afterFrameUpload(CallbackInfo callback) {
        if (leafia$repeatFrames != null)
            for (var request : leafia$repeatFrames)
                request.afterUpload((TextureAtlas) (Object) this);
    }

    @Inject(method = "clearTextureData", at = @At("HEAD"))
    private void leafia$releaseRepeatFrames(CallbackInfo callback) {
        if (leafia$repeatFrames != null) {
            for (var request : leafia$repeatFrames) request.release();
            leafia$repeatFrames = null;
        }
    }
}
