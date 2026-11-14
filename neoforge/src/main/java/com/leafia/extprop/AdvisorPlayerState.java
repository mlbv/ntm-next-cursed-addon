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

package com.leafia.extprop;

import com.leafia.items.special.AdvisorHistoryEntry;
import com.leafia.items.special.AdvisorWarningKind;
import java.util.List;

public interface AdvisorPlayerState {
    boolean advisor$gifted();

    void advisor$gifted(boolean value);

    long advisor$revision();

    long advisor$nextId();

    List<AdvisorHistoryEntry> advisor$history();

    AdvisorHistoryEntry advisor$append(AdvisorWarningKind warning);

    boolean advisor$dismiss(long revision, long id);

    void advisor$copyFrom(AdvisorPlayerState source);

    void advisor$raise(AdvisorWarningKind warning);

    int advisor$takeHazards();

    int advisor$advance(int alerts, int firstGas);

    int advisor$gasCooldown();

    int advisor$pyroCooldown();

    int advisor$toxicCooldown();

    int advisor$lavaCooldown();
}
