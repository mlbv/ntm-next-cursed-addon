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

package com.leafia.neoforge.client;

import com.leafia.Cursed;
import com.leafia.client.model.NullModel;
import com.leafia.client.render.NullRenderTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

@Mod(value = Cursed.MOD_ID, dist = Dist.CLIENT)
public final class NullNeoForgeClient {
    public NullNeoForgeClient(IEventBus bus) {
        bus.addListener(
                (EntityRenderersEvent.RegisterLayerDefinitions event) ->
                        event.registerLayerDefinition(NullModel.LAYER, NullModel::layer));
        bus.addListener(
                (RegisterRenderPipelinesEvent event) ->
                        NullRenderTypes.pipelines(event::registerPipeline));
    }
}
