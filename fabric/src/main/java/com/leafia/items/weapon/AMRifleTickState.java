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

package com.leafia.items.weapon;

import org.jspecify.annotations.Nullable;

public interface AMRifleTickState {
    boolean leafia$amInitialized();

    AMRifleState leafia$amState();

    void leafia$amState(AMRifleState state);

    AMRifleLock leafia$amLock();

    void leafia$amLock(AMRifleLock lock);

    boolean leafia$amDirty();

    void leafia$amClean();

    long leafia$amBinding();

    void leafia$amBinding(long binding);

    @Nullable AMRifleView leafia$amView();

    void leafia$amView(@Nullable AMRifleView view);

    void leafia$amReset();
}
