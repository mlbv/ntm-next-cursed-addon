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

import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public record NullFrame(
        NullActor actor,
        long generation,
        Vec3 position,
        Matrix4f[] parts,
        float brightness,
        float alpha,
        int light) {
    public boolean visible() {
        return actor.alive && generation == NullApparitions.generation();
    }

    public int eyeColor() {
        int channel = (int) (brightness * 255F);
        return 0xFFFF0000 | channel << 8 | channel;
    }

    public int bodyColor() {
        return (int) (alpha * 255F) << 24 | 0xFFFFFF;
    }
}
