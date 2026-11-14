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

package com.leafia.mixin.hbm;

import com.hbm.blockentity.processing.ChemicalPlantBlockEntity;
import com.hbm.client.render.flywheel.ChemicalPlantVisual;
import com.leafia.blockentity.machine.Firestorm;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.instance.UvTransformedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChemicalPlantVisual.class, remap = false)
public abstract class MixinChemicalPlantVisual
        extends AbstractBoundedBlockEntityVisual<ChemicalPlantBlockEntity>
        implements CulledDynamicVisual {
    @Shadow @Final private TransformedInstance[] instances;
    @Shadow @Final private UvTransformedInstance fluid;

    protected MixinChemicalPlantVisual(
            VisualizationContext context, ChemicalPlantBlockEntity entity, float partial) {
        super(context, entity, partial);
    }

    @Inject(method = "updateMovingParts", at = @At("HEAD"), cancellable = true)
    private void leafia$wreck(float partial, CallbackInfo callback) {
        if (!blockEntity.getBlockState().getValue(Firestorm.DESTROYED)) return;
        for (var instance : instances) instance.setVisible(false);
        fluid.setVisible(false);
        callback.cancel();
    }

    @Inject(method = "collectCrumblingInstances", at = @At("HEAD"), cancellable = true)
    private void leafia$hiddenParts(Consumer<Instance> collector, CallbackInfo callback) {
        if (blockEntity.getBlockState().getValue(Firestorm.DESTROYED)) callback.cancel();
    }
}
