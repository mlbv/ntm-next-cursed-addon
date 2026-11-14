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

public sealed interface IC10Token permits IC10Token.Whitespace, IC10Token.Word {
    String source();

    record Whitespace(char character, int count) implements IC10Token {
        public Whitespace(int count) {
            this(' ', count);
        }

        public Whitespace {
            if ((character != ' ' && character != '\t') || count < 1)
                throw new IllegalArgumentException("IC10 whitespace must contain spaces or tabs");
        }

        @Override
        public String source() {
            return String.valueOf(character).repeat(count);
        }
    }

    record Word(String text) implements IC10Token {
        @Override
        public String source() {
            return text;
        }
    }
}
