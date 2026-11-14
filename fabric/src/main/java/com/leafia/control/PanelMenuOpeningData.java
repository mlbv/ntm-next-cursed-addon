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

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record PanelMenuOpeningData(BlockPos position, UUID session) {
    public static final StreamCodec<RegistryFriendlyByteBuf, PanelMenuOpeningData> STREAM_CODEC =
            StreamCodec.of(
                    (output, data) -> {
                        BlockPos.STREAM_CODEC.encode(output, data.position);
                        EditorSession.writeUuid(output, data.session);
                    },
                    input ->
                            new PanelMenuOpeningData(
                                    BlockPos.STREAM_CODEC.decode(input),
                                    EditorSession.readUuid(input)));

    public PanelMenuOpeningData {
        position = position.immutable();
    }
}
