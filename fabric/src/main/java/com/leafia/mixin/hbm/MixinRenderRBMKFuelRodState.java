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

import com.hbm.client.render.RBMKFuelRodRenderer;
import com.leafia.client.RBMKFuelColorState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(RBMKFuelRodRenderer.State.class)
public abstract class MixinRenderRBMKFuelRodState implements RBMKFuelColorState {
    @Unique private int cursed$glowProfile;

    @Override
    public int cursed$glowProfile() {
        return cursed$glowProfile;
    }

    @Override
    public void cursed$glowProfile(int profile) {
        cursed$glowProfile = profile;
    }
}
