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

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import java.util.UUID;

public sealed interface RuntimeViewTarget
        permits RuntimeViewTarget.Variables, RuntimeViewTarget.Debugger {
    enum Variables implements RuntimeViewTarget {
        INSTANCE
    }

    record Debugger(UUID nodeId) implements RuntimeViewTarget {}

    default EditPath path() {
        return switch (this) {
            case Variables _ -> EditPath.of(EditPath.Field.VARIABLES);
            case Debugger debugger ->
                    EditPath.of(EditPath.Field.PROGRAM)
                            .member(EditPath.Field.IDENTITY)
                            .entry(debugger.nodeId.toString());
        };
    }

    default int wireBytes() {
        return this instanceof Debugger ? 1 + Long.BYTES * 2 : 1;
    }

    default void write(ByteBuf output) {
        switch (this) {
            case Variables _ -> output.writeByte(0);
            case Debugger debugger -> {
                output.writeByte(1);
                EditorSession.writeUuid(output, debugger.nodeId);
            }
        }
    }

    static RuntimeViewTarget read(ByteBuf input) {
        return switch (input.readUnsignedByte()) {
            case 0 -> Variables.INSTANCE;
            case 1 -> new Debugger(EditorSession.readUuid(input));
            default -> throw new DecoderException("Unsupported panel runtime view");
        };
    }
}
