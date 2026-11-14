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

package com.leafia.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public record FluidBottleOverlaySource(Identifier mask, Map<Identifier, Identifier> sprites)
        implements SpriteSource {
    public static final MapCodec<FluidBottleOverlaySource> MAP_CODEC =
            RecordCodecBuilder.mapCodec(
                    instance ->
                            instance.group(
                                            Identifier.CODEC
                                                    .fieldOf("mask")
                                                    .forGetter(FluidBottleOverlaySource::mask),
                                            Codec.unboundedMap(Identifier.CODEC, Identifier.CODEC)
                                                    .fieldOf("sprites")
                                                    .forGetter(FluidBottleOverlaySource::sprites))
                                    .apply(instance, FluidBottleOverlaySource::new));

    @Override
    public void run(ResourceManager manager, Output output) {
        var mask = required(manager, this.mask);
        sprites.forEach(
                (sprite, sheet) -> {
                    var source = required(manager, sheet);
                    output.add(sprite, loader -> compose(sprite, mask, source));
                });
    }

    private static Resource required(ResourceManager manager, Identifier sprite) {
        return manager.getResource(TEXTURE_ID_CONVERTER.idToFile(sprite))
                .orElseThrow(
                        () ->
                                new IllegalStateException(
                                        "Fluid bottle source texture is absent: " + sprite));
    }

    private static SpriteContents compose(
            Identifier sprite, Resource maskResource, Resource sheetResource) {
        try (NativeImage mask = read(maskResource);
                NativeImage sheet = read(sheetResource)) {
            if (mask.getWidth() != sheet.getWidth() || mask.getHeight() != sheet.getHeight())
                throw new IllegalStateException(
                        "Fluid bottle overlay "
                                + sprite
                                + " sheet is "
                                + sheet.getWidth()
                                + "x"
                                + sheet.getHeight()
                                + ", mask "
                                + mask.getWidth()
                                + "x"
                                + mask.getHeight());
            var image = new NativeImage(mask.getWidth(), mask.getHeight(), false);
            for (int y = 0; y < image.getHeight(); y++)
                for (int x = 0; x < image.getWidth(); x++)
                    image.setPixel(x, y, multiply(mask.getPixel(x, y), sheet.getPixel(x, y)));
            return new SpriteContents(
                    sprite, new FrameSize(image.getWidth(), image.getHeight()), image);
        } catch (IOException failure) {
            throw new UncheckedIOException(
                    "Unable to compose fluid bottle overlay " + sprite, failure);
        }
    }

    private static NativeImage read(Resource resource) throws IOException {
        try (InputStream stream = resource.open()) {
            return NativeImage.read(stream);
        }
    }

    private static int multiply(int mask, int sheet) {
        float mR = (mask >>> 16 & 255) / 255F,
                mG = (mask >>> 8 & 255) / 255F,
                mB = (mask & 255) / 255F,
                mA = (mask >>> 24 & 255) / 255F;
        float tR = (sheet >>> 16 & 255) / 255F,
                tG = (sheet >>> 8 & 255) / 255F,
                tB = (sheet & 255) / 255F,
                tA = (sheet >>> 24 & 255) / 255F;
        return (int) (mR * 255 * tR) << 16
                | (int) (mG * 255 * tG) << 8
                | (int) (mB * 255 * tB)
                | (int) (mA * 255 * tA) << 24;
    }

    @Override
    public MapCodec<FluidBottleOverlaySource> codec() {
        return MAP_CODEC;
    }
}
