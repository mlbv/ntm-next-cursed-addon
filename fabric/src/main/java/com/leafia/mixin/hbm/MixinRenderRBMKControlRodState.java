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

import com.hbm.client.render.RBMKControlRodRenderer;
import com.leafia.client.RBMKJumpState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(RBMKControlRodRenderer.State.class)
public abstract class MixinRenderRBMKControlRodState implements RBMKJumpState {
    @Unique private boolean cursed$replay;
    @Unique private double cursed$jump;

    @Override
    public void cursed$jumpHeight(double height) {
        cursed$jump = height;
    }

    @Override
    public void cursed$jumpReplay(boolean replay) {
        cursed$replay = replay;
    }

    @Override
    public boolean cursed$skipJumpDraw() {
        return !cursed$replay && cursed$jump > 0;
    }
}
