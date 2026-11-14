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

import com.hbm.client.ClientRegistry;
import com.leafia.entity.CursedEntities;
import net.minecraft.client.renderer.entity.NoopRenderer;

public final class EndothermicRegistration implements CursedClientRegistration {
    @Override
    public void registerBlockEntityRenderers(
            ClientRegistry.BlockEntityRendererRegistrar registrar) {}

    @Override
    public void registerEntityRenderers(ClientRegistry.EntityRendererRegistrar registrar) {
        registrar.accept(
                CursedEntities.ENTITY_ENDOTHERMIC_BLAST.get(),
                context -> new NoopRenderer<>(context));
        registrar.accept(
                CursedEntities.ENTITY_ENDOTHERMIC_FALLOUT_RAIN.get(),
                context -> new NoopRenderer<>(context));
    }

    @Override
    public void registerFlywheelVisualizers() {}
}
