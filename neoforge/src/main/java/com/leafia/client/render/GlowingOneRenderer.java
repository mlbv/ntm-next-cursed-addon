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

import com.leafia.entity.CursedEntities;
import dev.engine_room.vanillin.VanillaVisuals;
import dev.engine_room.vanillin.visuals.LivingEntityVisual;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.zombie.BabyZombieModel;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;

public final class GlowingOneRenderer extends ZombieRenderer {
    public static final Identifier TEXTURE =
            Identifier.parse("leafia:textures/entity/glowingone.png");

    public GlowingOneRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static void registerRetained() {
        var adult =
                LivingEntityVisual.Config.builder(ModelLayers.ZOMBIE)
                        .modelFactory(root -> new ZombieModel<>(root))
                        .armor(ModelLayers.ZOMBIE_ARMOR)
                        .elytra()
                        .heldItems()
                        .shaking(
                                state ->
                                        state.isFullyFrozen
                                                || ((ZombieRenderState) state).isConverting)
                        .headItem()
                        .handlesBaby()
                        .build();
        var baby =
                LivingEntityVisual.Config.builder(ModelLayers.ZOMBIE_BABY)
                        .modelFactory(root -> new BabyZombieModel<>(root))
                        .babyArmor(ModelLayers.ZOMBIE_BABY_ARMOR)
                        .elytra(ModelLayers.ELYTRA_BABY)
                        .heldItems()
                        .shaking(
                                state ->
                                        state.isFullyFrozen
                                                || ((ZombieRenderState) state).isConverting)
                        .headItem()
                        .handlesBaby()
                        .build();
        VanillaVisuals.living(
                        CursedEntities.ENTITY_GLOWING_ONE.get(),
                        entity -> entity.isBaby() ? baby : adult)
                .apply(true);
    }

    @Override
    public Identifier getTextureLocation(ZombieRenderState state) {
        return TEXTURE;
    }
}
