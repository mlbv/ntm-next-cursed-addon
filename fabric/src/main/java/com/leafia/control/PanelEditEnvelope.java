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

package com.leafia.control;

import java.util.List;
import net.minecraft.nbt.CompoundTag;

public final class PanelEditEnvelope {
    private PanelEditEnvelope() {}

    public static CompoundTag create(CompoundTag definition, List<VariableEdit> operations) {
        var envelope = new CompoundTag();
        envelope.put("definition", definition);
        envelope.put("variables", VariableEditsCodec.encode(operations));
        return envelope;
    }

    public static CompoundTag minimum(CompoundTag definition) {
        return create(definition, List.of());
    }

    public static ValueWireCost requireMinimum(CompoundTag definition, long prefixBytes) {
        return PanelWireBudget.requireNetworkTag(
                minimum(definition), EditPath.of(EditPath.Field.DOCUMENT), prefixBytes);
    }
}
