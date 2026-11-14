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

package com.leafia.client.render;

import com.leafia.world.SellafieldAppearance;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.MapCodec;
import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public record SellafieldSpriteSource() implements SpriteSource {
    public static final MapCodec<SellafieldSpriteSource> MAP_CODEC =
            MapCodec.unit(SellafieldSpriteSource::new);

    @Override
    public void run(ResourceManager manager, Output output) {
        for (int variant = 0; variant < 4; variant++) {
            Identifier source = SellafieldAppearance.source(variant);
            Resource resource =
                    manager.getResource(TEXTURE_ID_CONVERTER.idToFile(source))
                            .orElseThrow(
                                    () ->
                                            new IllegalStateException(
                                                    "Sellafield source texture is absent: "
                                                            + source));
            for (int level = 0; level < 6; level++) {
                int selected = level;
                Identifier sprite = SellafieldAppearance.sprite(level, variant);
                output.add(sprite, loader -> mutate(sprite, resource, selected));
            }
        }
    }

    private static SpriteContents mutate(Identifier sprite, Resource resource, int level) {
        try (var stream = resource.open();
                var image = NativeImage.read(stream)) {
            var result = new NativeImage(image.getWidth(), image.getHeight(), false);
            for (int y = 0; y < image.getHeight(); y++)
                for (int x = 0; x < image.getWidth(); x++)
                    result.setPixel(x, y, SellafieldAppearance.remap(image.getPixel(x, y), level));
            return new SpriteContents(
                    sprite, new FrameSize(result.getWidth(), result.getHeight()), result);
        } catch (IOException failure) {
            throw new UncheckedIOException("Unable to derive Sellafield sprite " + sprite, failure);
        }
    }

    @Override
    public MapCodec<SellafieldSpriteSource> codec() {
        return MAP_CODEC;
    }
}
