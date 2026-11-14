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

package com.leafia.blockentity.network;

import com.leafia.capability.CursedContract;
import net.minecraft.resources.Identifier;

public final class FFContracts {
    public static final CursedContract<FFConductor> CONDUCTOR =
            CursedContract.of(
                    Identifier.parse("leafia:ff_conductor"),
                    FFConductor.class,
                    FFConductor::canConnectFF);
    public static final CursedContract<FFConnector> CONNECTOR =
            CursedContract.of(
                    Identifier.parse("leafia:ff_connector"),
                    FFConnector.class,
                    FFConnector::canConnectFF);
    public static final CursedContract<FFReceiver> RECEIVER =
            CursedContract.of(
                    Identifier.parse("leafia:ff_receiver"),
                    FFReceiver.class,
                    FFReceiver::canConnectFF);
    public static final CursedContract<FFProvider> PROVIDER =
            CursedContract.of(
                    Identifier.parse("leafia:ff_provider"),
                    FFProvider.class,
                    FFProvider::canConnectFF);

    private FFContracts() {}

    public static void register() {}
}
