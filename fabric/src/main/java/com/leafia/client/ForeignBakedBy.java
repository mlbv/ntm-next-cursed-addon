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

import com.hbm.client.model.BlockModel;
import com.hbm.registration.Reg;
import com.hbm.registration.RegistryHandle;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

public final class ForeignBakedBy {
    private static final Map<Identifier, Supplier<BlockModel<?>>> MODELS = new LinkedHashMap<>();

    private ForeignBakedBy() {}

    public static void declare(
            RegistryHandle<? extends Block> block, Supplier<BlockModel<?>> model) {
        if (Reg.bakedBy(block.id()) != null)
            throw new IllegalStateException(block.id() + " states bakedBy twice");
        MODELS.put(block.id(), model);
    }

    public static Supplier<BlockModel<?>> get(Identifier block) {
        return MODELS.get(block);
    }

    public static Map<Identifier, Supplier<BlockModel<?>>> merge(
            Map<Identifier, Supplier<BlockModel<?>>> declared) {
        if (MODELS.isEmpty()) return declared;
        var merged = new LinkedHashMap<>(declared);
        merged.putAll(MODELS);
        return Collections.unmodifiableMap(merged);
    }
}
