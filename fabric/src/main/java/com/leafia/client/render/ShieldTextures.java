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

import com.leafia.items.weapon.CursedShieldKind;
import com.mojang.blaze3d.platform.NativeImage;
import dev.engine_room.flywheel.api.model.Model;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.ref.Cleaner;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

public final class ShieldTextures {
    private record Key(CursedShieldKind kind, DyeColor base, BannerPatternLayers patterns) {}

    private static final Map<Key, WeakReference<Skin>> SKINS = new HashMap<>();
    private static final Cleaner CLEANER = Cleaner.create();
    private static long serial;

    private ShieldTextures() {}

    public static final class Skin {
        public final Identifier texture;
        private final Model[] models;
        private final Cleaner.Cleanable cleanup;

        private Skin(Identifier texture, boolean generated, CursedShieldKind kind) {
            this.texture = texture;
            models = ShieldMeshes.models(texture, kind);
            cleanup = generated ? CLEANER.register(this, new Release(texture)) : null;
        }

        public Model[] models() {
            return models;
        }
    }

    private record Release(Identifier texture) implements Runnable {
        @Override
        public void run() {
            Minecraft client = Minecraft.getInstance();
            client.execute(() -> client.getTextureManager().release(texture));
        }
    }

    public static Skin of(ItemStack stack, CursedShieldKind kind) {
        var key =
                new Key(
                        kind,
                        stack.get(DataComponents.BASE_COLOR),
                        stack.getOrDefault(
                                DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY));
        var ref = SKINS.get(key);
        var skin = ref == null ? null : ref.get();
        if (skin != null) return skin;
        if (SKINS.size() > 256) SKINS.values().removeIf(value -> value.get() == null);
        boolean decorated = key.base() != null || !key.patterns().layers().isEmpty();
        Identifier base = kind.texture(decorated);
        if (!decorated) skin = new Skin(base, false, kind);
        else skin = new Skin(compose(base, key), true, kind);
        SKINS.put(key, new WeakReference<>(skin));
        return skin;
    }

    private static BufferedImage image(Identifier id) throws IOException {
        try (var input =
                Minecraft.getInstance().getResourceManager().getResource(id).orElseThrow().open()) {
            return ImageIO.read(input);
        }
    }

    private static Identifier compose(Identifier base, Key key) {
        try {
            BufferedImage source = image(base),
                    result =
                            new BufferedImage(
                                    source.getWidth(),
                                    source.getHeight(),
                                    BufferedImage.TYPE_4BYTE_ABGR);
            var graphics = result.createGraphics();
            try {
                graphics.drawImage(source, 0, 0, null);
                layer(
                        graphics,
                        source,
                        Identifier.parse("minecraft:textures/entity/shield/base.png"),
                        key.base() == null ? DyeColor.WHITE : key.base());
                int count = 0;
                for (var pattern : key.patterns().layers()) {
                    if (count++ == 16) break;
                    var asset = pattern.pattern().value().assetId();
                    layer(
                            graphics,
                            source,
                            asset.withPath(path -> "textures/entity/shield/" + path + ".png"),
                            pattern.color());
                }
            } finally {
                graphics.dispose();
            }
            NativeImage output = new NativeImage(source.getWidth(), source.getHeight(), false);
            for (int y = 0; y < source.getHeight(); y++)
                for (int x = 0; x < source.getWidth(); x++)
                    output.setPixel(x, y, result.getRGB(x, y));
            Identifier id =
                    Identifier.fromNamespaceAndPath("leafia", "generated/shield/" + serial++);
            Minecraft.getInstance()
                    .getTextureManager()
                    .register(id, new DynamicTexture(id::toString, output));
            return id;
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }

    private static void layer(
            Graphics2D graphics, BufferedImage source, Identifier maskId, DyeColor color)
            throws IOException {
        try (var input =
                        Minecraft.getInstance()
                                .getResourceManager()
                                .getResource(maskId)
                                .orElseThrow()
                                .open();
                var mask = NativeImage.read(input)) {
            if (mask.getWidth() != source.getWidth() || mask.getHeight() != source.getHeight())
                throw new IllegalStateException("Shield mask size differs: " + maskId);
            int dye = color.getTextureDiffuseColor();
            var tinted =
                    new BufferedImage(
                            mask.getWidth(), mask.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < mask.getHeight(); y++)
                for (int x = 0; x < mask.getWidth(); x++) {
                    int pixel = mask.getPixel(x, y);
                    if ((pixel & 0xff000000) == 0) continue;
                    int alpha = (pixel & 0xff0000) << 8;
                    int value = source.getRGB(x, y);
                    int red = (int) ((value >> 16 & 255) * (dye >> 16 & 255) / 255F),
                            green = (int) ((value >> 8 & 255) * (dye >> 8 & 255) / 255F),
                            blue = (int) ((value & 255) * (dye & 255) / 255F);
                    tinted.setRGB(x, y, alpha | red << 16 | green << 8 | blue);
                }
            graphics.drawImage(tinted, 0, 0, null);
        }
    }

    public static void reload() {
        for (var reference : SKINS.values()) {
            var skin = reference.get();
            if (skin != null && skin.cleanup != null) skin.cleanup.clean();
        }
        SKINS.clear();
    }
}
