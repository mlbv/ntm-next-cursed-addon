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

import com.leafia.blockentity.machine.ControlPanelBlockEntity;
import java.util.List;
import net.minecraft.nbt.CompoundTag;

public final class PanelEditMerge {
    private PanelEditMerge() {}

    public static ControlPanel prepare(
            CompoundTag original, PanelEditTransaction.Document edited, ControlPanel live) {
        return prepare(original, edited, List.of(), live);
    }

    public static ControlPanel prepare(
            CompoundTag original,
            PanelEditTransaction.Document edited,
            List<VariableEdit> edits,
            ControlPanel live) {
        var before = PanelEditTransaction.decode(original);
        PanelEditTransaction.requireCanonicalPrototypes(before);
        PanelEditTransaction.requireCanonicalPrototypes(edited);
        var merged = PanelEditTransaction.merge(before, edited, live);
        PanelEditTransaction.applyVariableEdits(before, edited, edits, merged, live.parent);
        var replacement = new ControlPanel(live.parent, 0, 0, 0, 0, 0, 0);
        try {
            replacement.readFromNBT(merged);
            PanelEditValidation.validate(replacement);
            replacement.validateStateBudget();
            ControlPanelBlockEntity.preparePersistenceEnvelope(
                    replacement,
                    live.parent instanceof ControlPanelBlockEntity host ? host.skin() : null);
            ControlPanelBlockEntity.prepareConfiguration(
                    replacement,
                    live.parent instanceof ControlPanelBlockEntity host ? host.skin() : null);
            return replacement;
        } catch (EndpointRefusalException refusal) {
            throw PanelEditTransaction.expectedBudgetRefusal(refusal);
        }
    }
}
