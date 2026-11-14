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

package com.leafia.control.ic10;

import com.leafia.control.EditError;
import com.leafia.control.EditPath;
import com.leafia.control.PanelFormatException;
import com.leafia.control.PanelLimits;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class IC10Source {
    private static final EditPath SOURCE =
            EditPath.of(EditPath.Field.PROGRAM).member(EditPath.Field.SOURCE);

    private IC10Source() {}

    public static String decode(byte[] compressed) {
        limit(compressed.length, PanelLimits.MAX_PROGRAM_LENGTH + 1024);
        try (var gzip = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
            var bytes = gzip.readNBytes(PanelLimits.MAX_PROGRAM_LENGTH + 1);
            limit(bytes.length, PanelLimits.MAX_PROGRAM_LENGTH);
            return StandardCharsets.UTF_8
                    .newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (IOException failure) {
            throw new PanelFormatException(
                    EditError.INVALID_VALUE, SOURCE, "Invalid compressed IC10 source", failure);
        }
    }

    public static byte[] encode(String source) {
        var encoded = utf8(source);
        try {
            var bytes = new ByteArrayOutputStream();
            try (var gzip = new GZIPOutputStream(bytes)) {
                gzip.write(encoded);
            }
            return bytes.toByteArray();
        } catch (IOException failure) {
            throw new PanelFormatException(
                    EditError.INVALID_VALUE, SOURCE, "Cannot encode IC10 source", failure);
        }
    }

    public static int byteLength(String source) {
        return utf8(source).length;
    }

    private static byte[] utf8(String source) {
        limit(source.length(), PanelLimits.MAX_PROGRAM_LENGTH);
        try {
            var encoded =
                    StandardCharsets.UTF_8
                            .newEncoder()
                            .onMalformedInput(CodingErrorAction.REPORT)
                            .onUnmappableCharacter(CodingErrorAction.REPORT)
                            .encode(CharBuffer.wrap(source));
            limit(encoded.remaining(), PanelLimits.MAX_PROGRAM_LENGTH);
            var bytes = new byte[encoded.remaining()];
            encoded.get(bytes);
            return bytes;
        } catch (CharacterCodingException failure) {
            throw new PanelFormatException(
                    EditError.INVALID_VALUE, SOURCE, "Invalid IC10 source text", failure);
        }
    }

    private static void limit(int size, int maximum) {
        if (size > maximum)
            throw new PanelFormatException(
                    EditError.LIMIT_EXCEEDED,
                    SOURCE,
                    "IC10 source exceeds its limit: " + size + " > " + maximum);
    }
}
