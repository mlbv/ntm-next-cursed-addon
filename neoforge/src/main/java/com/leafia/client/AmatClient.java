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

package com.leafia.client;

import com.hbm.client.ClientRegistry;
import com.hbm.client.FluidPipeBlockTintSource;
import com.leafia.blocks.CursedBlocks;
import java.util.List;
import net.minecraft.client.color.block.BlockTintSources;

public final class AmatClient {
    private AmatClient() {}

    public static void registerBlockTints(ClientRegistry.BlockTintRegistrar registrar) {
        registrar.accept(
                List.of(BlockTintSources.constant(-1), FluidPipeBlockTintSource.INSTANCE),
                CursedBlocks.AMAT_DUCT.get());
    }
}
