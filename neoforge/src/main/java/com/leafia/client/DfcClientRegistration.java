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

import com.hbm.blocks.ModBlockEntities;
import com.hbm.client.ClientRegistry;
import com.hbm.entity.ModEntities;
import com.hbm.platform.Platform;
import com.leafia.blocks.CursedBlockEntities;
import com.leafia.client.render.DfcCloudRenderer;
import com.leafia.client.render.DfcRenderers;
import com.leafia.client.render.DfcShrapnelRenderer;
import com.leafia.entity.CursedEntities;
import net.minecraft.client.renderer.entity.NoopRenderer;

public final class DfcClientRegistration implements CursedClientRegistration {
    @Override
    public void registerBlockEntityRenderers(
            ClientRegistry.BlockEntityRendererRegistrar registrar) {
        registrar.accept(ModBlockEntities.CORE_CORE.get(), DfcRenderers.coreRenderer());
        registrar.accept(ModBlockEntities.CORE_EMITTER.get(), DfcRenderers.componentRenderer());
        registrar.accept(ModBlockEntities.CORE_RECEIVER.get(), DfcRenderers.componentRenderer());
        registrar.accept(ModBlockEntities.CORE_INJECTOR.get(), DfcRenderers.componentRenderer());
        registrar.accept(ModBlockEntities.CORE_STABILIZER.get(), DfcRenderers.componentRenderer());
        registrar.accept(
                CursedBlockEntities.DFC_REINFORCED.get(), DfcRenderers.componentRenderer());
        registrar.accept(CursedBlockEntities.DFC_EXCHANGER.get(), DfcRenderers.componentRenderer());
        registrar.accept(CursedBlockEntities.DFC_CEMITTER.get(), DfcRenderers.componentRenderer());
        registrar.accept(CursedBlockEntities.DFC_PULSER.get(), DfcRenderers.componentRenderer());
    }

    @Override
    public void registerEntityRenderers(ClientRegistry.EntityRendererRegistrar registrar) {
        registrar.accept(ModEntities.CLOUD_FLEIJA.get(), DfcCloudRenderer::new);
        registrar.accept(ModEntities.CLOUD_RAINBOW.get(), DfcCloudRenderer::new);
        registrar.accept(
                CursedEntities.ENTITY_DFC_ABSORBER_SHRAPNEL.get(), DfcShrapnelRenderer::new);
        registrar.accept(
                CursedEntities.ENTITY_NUKE_FOLKVANGR.get(), context -> new NoopRenderer<>(context));
    }

    @Override
    public void registerFlywheelVisualizers() {
        if (Platform.isModLoaded("crankshaft")) DfcRenderers.registerRetained();
    }
}
