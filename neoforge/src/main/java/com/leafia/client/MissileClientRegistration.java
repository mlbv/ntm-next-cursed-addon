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
import com.hbm.client.model.Meshes;
import com.hbm.client.render.flywheel.ObjEntityVisual;
import com.hbm.platform.Platform;
import com.leafia.blocks.bomb.CustomNukeMissileContent;
import com.leafia.client.render.CustomNukeMissileRenderer;
import com.leafia.entity.CursedEntities;
import com.leafia.entity.missile.CustomNukeMissileEntity;
import net.minecraft.util.Mth;

public final class MissileClientRegistration implements CursedClientRegistration {
    @Override
    public void registerEntityRenderers(ClientRegistry.EntityRendererRegistrar registrar) {
        registrar.accept(
                CursedEntities.ENTITY_MISSILE_CUSTOMNUKE.get(), CustomNukeMissileRenderer::new);
    }

    @Override
    public void registerFlywheelVisualizers() {
        if (!Platform.isModLoaded("crankshaft")) return;
        ObjEntityVisual.register(
                CursedEntities.ENTITY_MISSILE_CUSTOMNUKE.get(),
                () ->
                        ObjEntityVisual.Spec.<CustomNukeMissileEntity>of(
                                        Meshes.load(CustomNukeMissileContent.MESH),
                                        CustomNukeMissileContent.TEXTURE,
                                        "Cylinder")
                                .unculled()
                                .pose(
                                        (pose, missile, partialTick) -> {
                                            pose.rotateY(
                                                    (missile.viewYaw(partialTick) - 90F)
                                                            * Mth.DEG_TO_RAD);
                                            pose.rotateZ(
                                                    missile.viewPitch(partialTick)
                                                            * Mth.DEG_TO_RAD);
                                        }));
    }
}
