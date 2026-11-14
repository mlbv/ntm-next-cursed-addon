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
import java.util.ArrayList;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public final class EditOutcomeCodec {
    private static final StreamCodec<ByteBuf, String> NAME =
            ByteBufCodecs.stringUtf8(PanelLimits.MAX_KEY_LENGTH);
    public static final StreamCodec<ByteBuf, EditOutcome> STREAM_CODEC =
            StreamCodec.of(EditOutcomeCodec::encode, EditOutcomeCodec::decode);

    private EditOutcomeCodec() {}

    private static EditOutcome decode(ByteBuf input) {
        var status = input.readUnsignedByte();
        if (status == 0) return EditOutcome.SUCCESS;
        if (status != 1) throw new DecoderException("Invalid editor outcome");
        EditError error;
        try {
            error = EditError.fromId(NAME.decode(input));
        } catch (IllegalArgumentException invalid) {
            throw new DecoderException("Invalid editor error code", invalid);
        }
        var count = input.readUnsignedByte();
        if (count > EditPath.MAX_SEGMENTS)
            throw new DecoderException("Editor diagnostic path exceeds its limit");
        var segments = new ArrayList<EditPath.Segment>(count);
        for (var index = 0; index < count; index++) {
            switch (input.readUnsignedByte()) {
                case 0 -> {
                    EditPath.Field field;
                    try {
                        field = EditPath.Field.valueOf(NAME.decode(input));
                    } catch (IllegalArgumentException invalid) {
                        throw new DecoderException("Invalid editor diagnostic field", invalid);
                    }
                    segments.add(new EditPath.Member(field));
                }
                case 1 -> {
                    var element = input.readInt();
                    if (element < 0) throw new DecoderException("Negative editor diagnostic index");
                    segments.add(new EditPath.Element(element));
                }
                case 2 -> segments.add(new EditPath.Entry(NAME.decode(input)));
                default -> throw new DecoderException("Invalid editor diagnostic segment");
            }
        }
        return new EditOutcome.Failure(error, new EditPath(segments));
    }

    private static void encode(ByteBuf output, EditOutcome result) {
        switch (result) {
            case EditOutcome.Success _ -> output.writeByte(0);
            case EditOutcome.Failure failure -> {
                output.writeByte(1);
                NAME.encode(output, failure.error().id());
                output.writeByte(failure.path().segments().size());
                for (var segment : failure.path().segments()) {
                    switch (segment) {
                        case EditPath.Member member -> {
                            output.writeByte(0);
                            NAME.encode(output, member.field().name());
                        }
                        case EditPath.Element element -> {
                            output.writeByte(1);
                            output.writeInt(element.index());
                        }
                        case EditPath.Entry entry -> {
                            output.writeByte(2);
                            NAME.encode(output, entry.key());
                        }
                    }
                }
            }
        }
    }
}
