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

package com.leafia.blocks.machine.dfc;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.CreativeContents;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blocks.CursedBlocks;
import com.leafia.client.ForeignBakedBy;
import com.leafia.client.model.DfcConditionalModel;
import com.leafia.client.render.DfcModelParts;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class DfcContent {

    private DfcContent() {}

    public static void register() {
        ForeignBakedBy.declare(
                ModBlocks.DFC_EMITTER,
                () -> new DfcConditionalModel.Declaration(DfcModelParts.Kind.EMITTER));
        ForeignBakedBy.declare(
                ModBlocks.DFC_RECEIVER,
                () -> new DfcConditionalModel.Declaration(DfcModelParts.Kind.RECEIVER));
        ForeignBakedBy.declare(
                ModBlocks.DFC_INJECTOR,
                () -> new DfcConditionalModel.Declaration(DfcModelParts.Kind.INJECTOR));
        ForeignBakedBy.declare(
                ModBlocks.DFC_STABILIZER,
                () -> new DfcConditionalModel.Declaration(DfcModelParts.Kind.STABILIZER));
        for (var handle :
                List.of(
                        CursedBlocks.DFC_REINFORCED,
                        CursedBlocks.DFC_EXCHANGER,
                        CursedBlocks.DFC_CEMITTER,
                        CursedBlocks.DFC_PULSER))
            CreativeContents.insertAfter(
                    CreativeContents.Tab.MACHINES,
                    Identifier.parse("hbm:dfc_stabilizer"),
                    () -> DfcRuntimeData.enabled() ? new ItemStack(handle.get()) : ItemStack.EMPTY);
    }
}
