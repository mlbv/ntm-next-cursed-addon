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

import com.hbm.inventory.fluid.trait.HeatableTrait;
import com.leafia.blockentity.machine.pwr.PWRContentConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = HeatableTrait.class, remap = false)
public abstract class MixinHeating {
    private static final HeatableTrait.Mode[] CURSED_MODES = {
        HeatableTrait.Mode.BOILER,
        HeatableTrait.Mode.HEATEXCHANGER,
        HeatableTrait.Mode.ICF,
        HeatableTrait.Mode.PA
    };

    @Redirect(
            method = "describeDetails",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/hbm/inventory/fluid/trait/HeatableTrait$Mode;values()[Lcom/hbm/inventory/fluid/trait/HeatableTrait$Mode;"))
    private HeatableTrait.Mode[] leafia$pwrTooltipModes() {
        return PWRContentConfig.enabled() ? CURSED_MODES : HeatableTrait.Mode.values();
    }
}
