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

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import dev.engine_room.flywheel.lib.util.AnimatedSprites;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class PWRSpriteRepeats {
    private static final ConcurrentHashMap<TextureAtlasSprite, Request> REQUESTS =
            new ConcurrentHashMap<>();

    private PWRSpriteRepeats() {}

    public static Request request(TextureAtlasSprite sprite) {
        if (!sprite.isAnimated())
            throw new IllegalArgumentException(
                    "Repeat-frame view requires an animated sprite: " + sprite.contents().name());
        var request = REQUESTS.computeIfAbsent(sprite, Request::new);
        request.schedule();
        return request;
    }

    public static void forEachPipeline(Consumer<RenderPipeline> registrar) {
        PWRFrameCopy.forEachPipeline(registrar);
    }

    public static final class Request {
        private static final VarHandle SCHEDULED;

        static {
            try {
                SCHEDULED =
                        MethodHandles.lookup()
                                .findVarHandle(Request.class, "scheduled", boolean.class);
            } catch (ReflectiveOperationException failure) {
                throw new ExceptionInInitializerError(failure);
            }
        }

        private volatile boolean scheduled;
        private final TextureAtlasSprite sprite;
        private final Identifier id;
        private volatile boolean ready, stale;
        private @Nullable FrameTexture texture;
        private @Nullable PWRFrameCopy frameCopy;
        private SpriteContents.AnimationState animation;
        private boolean drawn;
        private long copies, bytes;

        private Request(TextureAtlasSprite sprite) {
            this.sprite = sprite;
            Identifier atlas = sprite.atlasLocation(), name = sprite.contents().name();
            id =
                    Identifier.parse(
                            "leafia:dynamic/pwr_wreck/"
                                    + atlas.getNamespace()
                                    + "/"
                                    + atlas.getPath()
                                    + "/"
                                    + name.getNamespace()
                                    + "/"
                                    + name.getPath());
        }

        private void schedule() {
            if (SCHEDULED.compareAndSet(this, false, true))
                Minecraft.getInstance().execute(this::initialise);
        }

        public Identifier id() {
            return id;
        }

        public boolean ready() {
            return ready;
        }

        public boolean stale() {
            return stale;
        }

        public long copies() {
            return copies;
        }

        public long copiedBytes() {
            return bytes;
        }

        public TextureAtlasSprite sprite() {
            return sprite;
        }

        public boolean ensureNative() {
            RenderSystem.assertOnRenderThread();
            initialise();
            if (ready)
                ((TextureAtlas)
                                Minecraft.getInstance()
                                        .getTextureManager()
                                        .getTexture(sprite.atlasLocation()))
                        .getSprite(sprite.contents().name());
            return ready;
        }

        private void initialise() {
            RenderSystem.assertOnRenderThread();
            if (ready || stale) return;
            var manager = Minecraft.getInstance().getTextureManager();
            var atlas = (TextureAtlas) manager.getTexture(sprite.atlasLocation());
            if (atlas.getSprite(sprite.contents().name()) != sprite) {
                stale = true;
                REQUESTS.remove(sprite, this);
                return;
            }
            int width = sprite.contents().width(), height = sprite.contents().height();
            int mips =
                    Math.min(
                            atlas.getTexture().getMipLevels(),
                            32 - Integer.numberOfLeadingZeros(Math.min(width, height)));
            texture = new FrameTexture(id, width, height, mips);
            frameCopy = new PWRFrameCopy(sprite, texture.getTexture());
            manager.register(id, texture);
            ((com.leafia.client.render.PWRRepeatAtlas) (atlas))
                    .leafia$watchRepeatFrame(sprite, this);
            AnimatedSprites.add(sprite);
            copy(atlas);
            ready = true;
        }

        public void bind(SpriteContents.AnimationState animation) {
            this.animation = animation;
        }

        public void captureDraw() {
            drawn = animation.needsToDraw();
        }

        public void afterUpload(TextureAtlas atlas) {
            if (drawn) copy(atlas);
        }

        private void copy(TextureAtlas atlas) {
            frameCopy.copy();
            bytes += frameCopy.bytesPerCopy();
            copies++;
        }

        public void release() {
            RenderSystem.assertOnRenderThread();
            ready = false;
            stale = true;
            frameCopy.close();
            Minecraft.getInstance().getTextureManager().release(id);
            frameCopy = null;
            texture = null;
            REQUESTS.remove(sprite, this);
        }
    }

    private static final class FrameTexture extends AbstractTexture {
        FrameTexture(Identifier id, int width, int height, int mips) {
            var device = RenderSystem.getDevice();
            texture =
                    device.createTexture(
                            id::toString,
                            GpuTexture.USAGE_COPY_DST
                                    | GpuTexture.USAGE_COPY_SRC
                                    | GpuTexture.USAGE_TEXTURE_BINDING
                                    | GpuTexture.USAGE_RENDER_ATTACHMENT,
                            GpuFormat.RGBA8_UNORM,
                            width,
                            height,
                            1,
                            mips);
            textureView = device.createTextureView(texture);
            sampler = RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST);
        }
    }
}
