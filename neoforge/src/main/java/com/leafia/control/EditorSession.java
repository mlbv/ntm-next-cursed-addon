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

import com.leafia.inventory.container.ControlPanelMenu;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.BlockPos;

public record EditorSession(int menu, UUID id, BlockPos position, long revision) {
    public static final int WIRE_BYTES = Integer.BYTES + Long.BYTES * 4;

    public EditorSession {
        position = position.immutable();
    }

    public static EditorSession of(ControlPanelMenu menu) {
        return new EditorSession(
                menu.containerId,
                menu.sessionId(),
                menu.blockEntity().getBlockPos(),
                menu.revision());
    }

    public boolean matches(ControlPanelMenu menu) {
        return matchesIdentity(menu) && revision == menu.revision();
    }

    public boolean matchesIdentity(ControlPanelMenu menu) {
        return menu.containerId == this.menu
                && id.equals(menu.sessionId())
                && position.equals(menu.blockEntity().getBlockPos());
    }

    public void write(ByteBuf output) {
        output.writeInt(menu);
        writeUuid(output, id);
        BlockPos.STREAM_CODEC.encode(output, position);
        output.writeLong(revision);
    }

    public static EditorSession read(ByteBuf input) {
        return new EditorSession(
                input.readInt(),
                readUuid(input),
                BlockPos.STREAM_CODEC.decode(input),
                input.readLong());
    }

    public static void writeUuid(ByteBuf output, UUID id) {
        output.writeLong(id.getMostSignificantBits());
        output.writeLong(id.getLeastSignificantBits());
    }

    public static UUID readUuid(ByteBuf input) {
        return new UUID(input.readLong(), input.readLong());
    }
}
