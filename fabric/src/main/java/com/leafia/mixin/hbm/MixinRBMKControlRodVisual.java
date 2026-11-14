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

import com.hbm.blockentity.machine.rbmk.RBMKControlBlockEntity;
import com.hbm.client.render.flywheel.RBMKControlRodVisual;
import com.leafia.client.RBMKJumpReplay;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractBoundedBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.CulledDynamicVisual;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RBMKControlRodVisual.class)
public abstract class MixinRBMKControlRodVisual
        extends AbstractBoundedBlockEntityVisual<RBMKControlBlockEntity>
        implements RBMKJumpReplay, CulledDynamicVisual {
    @Shadow private @Nullable TransformedInstance lid;
    @Unique private boolean cursed$replay;

    protected MixinRBMKControlRodVisual(
            VisualizationContext context, RBMKControlBlockEntity owner, float partial) {
        super(context, owner, partial);
    }

    @Override
    public void cursed$jumpReplay(boolean replay) {
        cursed$replay = replay;
    }

    @Override
    public boolean cursed$skipJumpDraw() {
        return !cursed$replay
                && ((com.leafia.blockentity.machine.rbmk.CursedRBMKMotion) (blockEntity))
                                .cursed$jumpHeight()
                        > 0;
    }

    @Inject(method = "updateMovingParts", at = @At("RETURN"), remap = false)
    private void cursed$suppressOrdinary(float partial, CallbackInfo callback) {
        if (lid != null) lid.setVisible(!cursed$skipJumpDraw());
    }
}
