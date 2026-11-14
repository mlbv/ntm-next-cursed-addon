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

package com.leafia.blocks.machine.pwr;

import com.hbm.blocks.generic.BobbleBlock.BobbleType;
import com.hbm.blocks.generic.BobbleBlock;
import com.hbm.items.CreativeContents;
import com.leafia.items.CursedItems;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class PWRBobbleContent {
    public enum Kind implements BobbleBlock.Bobble {
        LEAFIA;

        @Override
        public String id() {
            return "leafia:leafia";
        }

        @Override
        public String fullName() {
            return "りー (Ri/Leafia)";
        }

        @Override
        public String label() {
            return "Leafia";
        }

        @Override
        public String contribution() {
            return "Custom Control Panel shenanigans$and porting (such as RoR panels) since 2026";
        }

        @Override
        public String inscription() {
            return "Control panel #1 sniffer$Also 1.12.2 sniffer$$This was the best I could model";
        }

        @Override
        public boolean skinLayers() {
            return false;
        }

        @Override
        public ItemStack stack() {
            return new ItemStack(CursedItems.BOBBLEHEAD_LEAFIA.get());
        }
    }

    private PWRBobbleContent() {}

    public static void register() {
        BobbleBlock.TYPES.addAfter(BobbleType.ABEL, Kind.LEAFIA);
        CreativeContents.insertAfter(
                CreativeContents.Tab.BLOCKS,
                Identifier.parse("hbm:bobblehead_abel"),
                () -> new ItemStack(CursedItems.BOBBLEHEAD_LEAFIA.get()));
    }
}
