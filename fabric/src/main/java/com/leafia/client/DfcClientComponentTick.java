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

package com.leafia.client;

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcEmitterBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcInjectorBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcStabilizerBlockEntity;
import com.leafia.blockentity.machine.dfc.CoreExchangerBlockEntity;
import com.leafia.blockentity.machine.dfc.CorePulserBlockEntity;
import com.leafia.blockentity.machine.dfc.DfcAbsorber;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.blockentity.machine.dfc.DfcAudioOwner;
import com.leafia.blockentity.machine.dfc.DfcEmitter;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.machine.dfc.DfcStabilizer;
import com.leafia.blockentity.machine.dfc.DfcTarget;
import com.leafia.client.render.DfcClientEffects;
import com.leafia.client.sound.DfcLoopAudio;

public final class DfcClientComponentTick {
    private DfcClientComponentTick() {}

    public static void tick(MachineBlockEntity machine) {
        var target = (DfcTarget) machine;
        target.dfc$lastCore(
                DfcAiming.core(
                        machine.getLevel(),
                        machine.getBlockPos(),
                        target.dfc$target(),
                        DfcRuntimeData.COMPONENT_RANGE.get()));
        target.dfc$coreSample(
                DfcTarget.CoreSample.of(machine.getBlockPos(), target.dfc$lastCore()));
        boolean active = false;
        int sound = 1;
        if (machine instanceof DfcEmitterBlockEntity emitter) {
            sound = 0;
            active = emitter.isOn;
            if (active)
                ((DfcEmitter) machine)
                        .dfc$ray(
                                DfcAiming.ray(
                                        machine.getLevel(),
                                        machine.getBlockPos(),
                                        target.dfc$target(),
                                        DfcRuntimeData.COMPONENT_RANGE.get()));
        } else if (machine instanceof DfcStabilizerBlockEntity) {
            active = ((DfcStabilizer) machine).dfc$active() && target.dfc$lastCore() != null;
        } else if (machine instanceof CoreExchangerBlockEntity
                || machine instanceof DfcInjectorBlockEntity)
            active = target.dfc$lastCore() != null;
        else if (machine instanceof CorePulserBlockEntity pulser) {
            sound = 2;
            active =
                    pulser.isOn
                            && target.dfc$lastCore() != null
                            && ((com.leafia.blockentity.machine.dfc.DfcCore)
                                            (target.dfc$lastCore()))
                                    .dfc$detonation();
            if (active)
                DfcClientEffects.pulser(
                        pulser,
                        ((com.leafia.blockentity.machine.dfc.DfcCore) (target.dfc$lastCore())));
        }
        DfcLoopAudio.update(machine, (DfcAudioOwner) machine, sound, active);
        if (machine instanceof DfcAbsorber absorber) absorber.dfc$clientSample();
    }
}
