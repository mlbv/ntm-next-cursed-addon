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

import com.leafia.client.CursedItemVisuals;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;

public final class LeafiaFuelRenderers {
    private LeafiaFuelRenderers() {}

    public static void registerItemModel(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> registrar) {
        Identifier retained = Identifier.parse("leafia:fuel_retained");
        registrar.accept(retained, LeafiaFuelItemModel.RETAINED);
        registrar.accept(Identifier.parse("leafia:fuel_native"), LeafiaFuelItemModel.NATIVE);
        CursedItemVisuals.include(retained);
    }

    public static void forEachPipeline(Consumer<RenderPipeline> registrar) {
        LeafiaFuelRenderTypes.forEach(registrar);
    }

    public static void registerWarmupVariants() {
        LeafiaFuelRenderer.registerWarmupVariants();
    }
}
