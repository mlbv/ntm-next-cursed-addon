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

package com.leafia.particle;

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import net.minecraft.core.particles.SimpleParticleType;

public final class CursedParticles {
    public static final RegistryHandle<SimpleParticleType> ACID_CLOUD =
            Registrar.registerParticleType(
                    "leafia:acid_cloud", () -> new SimpleParticleType(false) {});
    public static final RegistryHandle<SimpleParticleType> BALEFIRE =
            Registrar.registerParticleType(
                    "leafia:balefire", () -> new SimpleParticleType(false) {});
    public static final RegistryHandle<SimpleParticleType> BALEFIRE_LAVA =
            Registrar.registerParticleType(
                    "leafia:balefire_lava", () -> new SimpleParticleType(false) {});
    public static final RegistryHandle<SimpleParticleType> FIRE_K =
            Registrar.registerParticleType("leafia:fire_k", () -> new SimpleParticleType(false) {});
    public static final RegistryHandle<SimpleParticleType> FIRE_LAVA_K =
            Registrar.registerParticleType(
                    "leafia:fire_lava_k", () -> new SimpleParticleType(false) {});

    private CursedParticles() {}

    public static void init() {}
}
