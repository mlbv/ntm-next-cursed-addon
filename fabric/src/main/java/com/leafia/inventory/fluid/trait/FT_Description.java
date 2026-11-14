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

package com.leafia.inventory.fluid.trait;

import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.util.TooltipStyle;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

public final class FT_Description implements FluidTrait {
    public final String description;
    public final boolean hidden;

    public FT_Description(String translationKey, boolean hidden) {
        this.description = translationKey;
        this.hidden = hidden;
    }

    @Override
    public void describe(Consumer<Component> info) {
        if (!hidden) TooltipStyle.lines(Component.translatable(description)).forEach(info);
    }

    @Override
    public void describeDetails(Consumer<Component> info) {
        if (hidden) TooltipStyle.lines(Component.translatable(description)).forEach(info);
    }
}
