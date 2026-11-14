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

import com.hbm.client.model.SectionGeometry;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.engine_room.flywheel.lib.util.RendererReloadCache;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class PWRWreckSkins {
    public record Skin(Material.Baked particle, Material.Baked[] faces) {
        public Material.Baked material(@Nullable Direction face) {
            return face == null ? particle : faces[face.ordinal()];
        }

        public Identifier file(@Nullable Direction face) {
            return PWRWreckSkins.file(material(face).sprite());
        }

        public Identifier texture(@Nullable Direction face, boolean repeating) {
            var sprite = material(face).sprite();
            return sprite.isAnimated()
                    ? (repeating ? PWRSpriteRepeats.request(sprite).id() : sprite.atlasLocation())
                    : file(face);
        }

        public VertexConsumer wrap(
                @Nullable Direction face, boolean repeating, VertexConsumer buffer) {
            var sprite = material(face).sprite();
            return atlas(sprite, repeating) ? sprite.wrap(buffer) : buffer;
        }
    }

    private static final RendererReloadCache<BlockState, Skin> CACHE =
            new RendererReloadCache<>(PWRWreckSkins::resolve);

    private PWRWreckSkins() {}

    public static Skin get(BlockState original) {
        return CACHE.get(original);
    }

    public static boolean atlas(TextureAtlasSprite sprite, boolean repeating) {
        return sprite.isAnimated() && !repeating;
    }

    public static Identifier file(TextureAtlasSprite sprite) {
        Identifier name = sprite.contents().name();
        return Identifier.fromNamespaceAndPath(
                name.getNamespace(), "textures/" + name.getPath() + ".png");
    }

    private static Skin resolve(BlockState original) {
        var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(original);
        var parts = new ArrayList<BlockStateModelPart>();
        model.collectParts(RandomSource.create(0), parts);
        var particle = new Material.Baked(model.particleMaterial().sprite(), false);
        var faces = new Material.Baked[6];
        for (Direction face : Direction.VALUES) faces[face.ordinal()] = face(parts, face, particle);
        return new Skin(particle, faces);
    }

    private static Material.Baked face(
            List<BlockStateModelPart> parts, Direction face, Material.Baked particle) {
        var finder = SectionGeometry.blockSprites();
        TextureAtlasSprite[] culled = {null}, facing = {null};
        var emitter =
                Renderer.get()
                        .quadEmitter(
                                quad -> {
                                    if (culled[0] == null && quad.cullFace() == face)
                                        culled[0] = finder.find(quad);
                                    else if (facing[0] == null
                                            && quad.cullFace() == null
                                            && quad.nominalFace() == face)
                                        facing[0] = finder.find(quad);
                                });
        for (var part : parts) part.emitQuads(emitter, ignored -> false);
        var sprite = culled[0] != null ? culled[0] : facing[0];
        return sprite == null ? particle : new Material.Baked(sprite, false);
    }
}
