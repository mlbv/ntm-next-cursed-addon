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
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4fc;

public record DfcItemModel(Identifier base) implements ItemModel.Unbaked {
    public static final MapCodec<DfcItemModel> MAP_CODEC =
            Identifier.CODEC.fieldOf("base").xmap(DfcItemModel::new, DfcItemModel::base);

    private DfcModelParts.Kind kind() {
        return switch (base.getPath()) {
            case "item/dfc_emitter_base" -> DfcModelParts.Kind.EMITTER;
            case "item/dfc_receiver_base" -> DfcModelParts.Kind.RECEIVER;
            case "item/dfc_injector_base" -> DfcModelParts.Kind.INJECTOR;
            case "item/dfc_stabilizer_base" -> DfcModelParts.Kind.STABILIZER;
            case "item/dfc_reinforced_base" -> DfcModelParts.Kind.REINFORCED;
            case "item/dfc_exchanger_base" -> DfcModelParts.Kind.EXCHANGER;
            case "item/dfc_cemitter_base" -> DfcModelParts.Kind.CREATIVE;
            case "item/dfc_pulser_base" -> DfcModelParts.Kind.PULSER;
            default -> throw new IllegalArgumentException("Unknown DFC item source body: " + base);
        };
    }

    private Identifier baseline() {
        return Identifier.fromNamespaceAndPath(
                base.getNamespace(), base.getPath().substring(0, base.getPath().length() - 5));
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        resolver.markDependency(base);
        if (kind().baseline) resolver.markDependency(baseline());
    }

    @Override
    public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
        var renderer = new DfcItemRenderer(kind());
        ItemModel cursed =
                new DynamicSpecialWrapper<>(
                        renderer,
                        (stack, display, owner) -> null,
                        false,
                        DynamicSpecialWrapper.properties(context, base),
                        transformation);
        if (!kind().baseline) return cursed;
        ItemModel old =
                new CuboidItemModelWrapper.Unbaked(baseline(), Optional.empty(), List.of())
                        .bake(context, transformation);
        return (output, item, resolver, display, level, owner, seed) -> {
            (DfcRuntimeData.enabled() ? cursed : old)
                    .update(output, item, resolver, display, level, owner, seed);
        };
    }

    @Override
    public MapCodec<? extends ItemModel.Unbaked> type() {
        return MAP_CODEC;
    }
}
