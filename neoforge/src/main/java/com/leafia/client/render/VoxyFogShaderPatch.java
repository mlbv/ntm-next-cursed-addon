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

package com.leafia.client.render;

public final class VoxyFogShaderPatch {
    private static final String LINEAR =
            "float fogLerp = clamp(fma(length(point.xyz),endParams.x,endParams.y),0,endParams.z);";

    private VoxyFogShaderPatch() {}

    public static String patch(String source) {
        int start = source.indexOf(LINEAR);
        if (start < 0 || start != source.lastIndexOf(LINEAR)) {
            throw new IllegalStateException(
                    "Voxy's fog compositor must contain exactly one linear fog expression");
        }
        return source.replace(
                LINEAR,
                LINEAR
                        + """

                    if (endParams.w != 0.0) {
                        float leafiaFog = 1.0 - exp(-abs(endParams.w) * length(point.xyz));
                        fogLerp = endParams.w < 0.0 ? max(fogLerp, leafiaFog) : leafiaFog;
                    }
                """);
    }
}
