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

package com.leafia.blockentity.machine.dfc;

import com.hbm.blockentity.machine.dfc.DfcReceiverBlockEntity;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;

public interface DfcCore {
    BlockPos dfc$jammer();

    boolean dfc$hasCatalysts();

    double dfc$temperature();

    void dfc$temperature(double value);

    double dfc$stabilization();

    void dfc$stabilize(double strength, double energyModifier);

    double dfc$containedEnergy();

    double dfc$expellingEnergy();

    double dfc$expelledPerTick();

    int dfc$absorberCount();

    double dfc$potentialGain();

    double dfc$gainedEnergy();

    double dfc$collapsing();

    int dfc$lastStabilizers();

    int dfc$meltingPoint();

    int dfc$catalystColor();

    int dfc$coreType();

    long dfc$renderRandom(long tick, int branch);

    double dfc$incomingSPK();

    void dfc$incomingSPK(long value);

    void dfc$absorber(DfcReceiverBlockEntity receiver);

    void dfc$pulser(CorePulserBlockEntity pulser);

    void dfc$component(long position);

    LongOpenHashSet dfc$components();

    long[] dfc$renderComponents();

    boolean dfc$detonation();

    void dfc$detonation(boolean value);

    int dfc$detonationTicks();

    int dfc$pulserCount();

    boolean dfc$finalPhase();

    boolean dfc$wasBoosted();

    void dfc$recover();

    float dfc$ringAngle();

    float dfc$ringSpinSpeed();

    float dfc$angle();

    float dfc$ringAlpha();

    double dfc$dialMaximum();
}
