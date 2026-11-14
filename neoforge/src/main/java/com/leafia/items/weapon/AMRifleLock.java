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

package com.leafia.items.weapon;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record AMRifleLock(int targetId, int ticks, int aimTicks) {
    public static final AMRifleLock NONE = new AMRifleLock(-1, 0, 0);
    public static final StreamCodec<ByteBuf, AMRifleLock> STREAM_CODEC =
            new StreamCodec<>() {
                public AMRifleLock decode(ByteBuf b) {
                    return new AMRifleLock(b.readInt(), b.readUnsignedByte(), b.readUnsignedByte());
                }

                public void encode(ByteBuf b, AMRifleLock s) {
                    b.writeInt(s.targetId);
                    b.writeByte(s.ticks);
                    b.writeByte(s.aimTicks);
                }
            };

    public AMRifleLock {
        if (targetId < -1 || ticks < 0 || ticks > 33 || aimTicks < 0 || aimTicks > 4)
            throw new IllegalArgumentException("Invalid AM rifle lock");
    }

    public boolean locked() {
        return targetId >= 0 && ticks >= 32;
    }

    public int beep() {
        return ticks % 2 != 0
                ? -1
                : ticks < 16 ? (ticks % 4 == 0 ? 0 : -1) : ticks < 32 ? 1 : ticks == 32 ? 2 : -1;
    }
}
