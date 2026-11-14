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

import com.hbm.client.render.DynamicSpecialWrapper;
import com.hbm.client.render.MeshItemRenderer;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public record AMSItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<AMSItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(AMSItemModel::new, AMSItemModel::base);

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transform) {
        if (!base.getNamespace().equals("leafia"))
            throw new IllegalArgumentException("Unexpected AMS item model " + base);
        var kind =
                switch (base.getPath()) {
                    case "item/ams_base" -> Kind.BASE;
                    case "item/ams_emitter" -> Kind.EMITTER;
                    case "item/ams_limiter" -> Kind.STABILIZER;
                    default ->
                            throw new IllegalArgumentException("Unexpected AMS item model " + base);
                };
        var mesh = Identifier.parse("leafia:models/ams/" + kind.name + ".obj");
        var texture =
                Identifier.parse("leafia:textures/_integrated/machines/ams/" + kind.name + ".png");
        var unbaked =
                new MeshItemRenderer.Unbaked(
                        base,
                        mesh,
                        true,
                        false,
                        true,
                        Optional.empty(),
                        List.of(),
                        List.of(texture),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty());
        var renderer =
                (MeshItemRenderer)
                        ((DynamicSpecialWrapper<?>) unbaked.bake(context, transform)).renderer();
        return new DynamicSpecialWrapper<>(
                renderer,
                (stack, display, owner) -> null,
                false,
                DynamicSpecialWrapper.properties(context, base),
                LeafiaItemFrames.local(kind.size, kind.offset, new Matrix4f().scaling(.5F)),
                transform);
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }

    private enum Kind {
        BASE("ams_base", 5.7, -.03),
        EMITTER("ams_emitter", 9.7, -.2),
        STABILIZER("ams_limiter", 10, -.15);
        final String name;
        final double size, offset;

        Kind(String name, double size, double offset) {
            this.name = name;
            this.size = size;
            this.offset = offset;
        }
    }
}
