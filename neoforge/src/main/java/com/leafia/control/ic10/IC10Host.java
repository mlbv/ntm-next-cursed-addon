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

import com.leafia.control.PanelStateLedger;
import com.leafia.control.types.DataValue;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public interface IC10Host {
    default @Nullable PanelStateLedger stateLedger() {
        return null;
    }

    double random();

    @Nullable ScriptValue radioListen(String frequency);

    void radioBroadcast(String frequency, ScriptValue value);

    DataValue local(String name);

    DataValue global(String name);

    void local(String name, DataValue value);

    void global(String name, DataValue value);

    @Nullable DataValue query(String link, String property);

    Iterable<Map<String, DataValue>> linkedQueryData();

    void print(String prefix, ScriptValue value);
}
