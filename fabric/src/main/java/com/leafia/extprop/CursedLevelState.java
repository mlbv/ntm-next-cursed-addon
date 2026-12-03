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

import com.leafia.blockentity.machine.MeteorDiverterBlockEntity;
import com.leafia.blockentity.machine.SlopAssembly;
import com.leafia.blockentity.machine.WelderWetness;
import com.leafia.blockentity.machine.WindChunkClaims;
import com.leafia.blockentity.machine.apr.APRAssembly;
import com.leafia.blockentity.machine.elevator.ElevatorPulleyIndex;
import com.leafia.blockentity.network.OrdinaryAntimatter;
import com.leafia.capability.CellFaces;
import com.leafia.control.ControlEventSystem;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import java.util.ArrayList;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

public interface CursedLevelState {
    @Nullable ControlEventSystem leafia$controlEvents();

    void leafia$controlEvents(ControlEventSystem system);

    LongLinkedOpenHashSet leafia$seismicQueue();

    LongOpenHashSet leafia$seismicChecked();

    @Nullable WindChunkClaims leafia$windClaims();

    void leafia$windClaims(WindChunkClaims claims);

    @Nullable WelderWetness leafia$welderWetness();

    void leafia$welderWetness(WelderWetness wetness);

    @Nullable SlopAssembly leafia$slopAssembly();

    void leafia$slopAssembly(SlopAssembly index);

    @Nullable APRAssembly leafia$aprAssembly();

    void leafia$aprAssembly(APRAssembly index);

    LongOpenHashSet leafia$amsOwners();

    Long2ObjectOpenHashMap<MeteorDiverterBlockEntity> leafia$meteorDiverters();

    Long2ObjectOpenHashMap<LongOpenHashSet> leafia$turbineShafts();

    @Nullable ElevatorPulleyIndex leafia$elevatorPulleys();

    void leafia$elevatorPulleys(ElevatorPulleyIndex index);

    Long2ObjectOpenHashMap<LongOpenHashSet> leafia$lightColumns();

    ArrayList<OrdinaryAntimatter.Failure> leafia$amatFailures();

    ReferenceLinkedOpenHashSet<LivingEntity> leafia$sharpTargets();

    ReferenceLinkedOpenHashSet<LivingEntity> leafia$skinRecoveries();

    ReferenceLinkedOpenHashSet<LivingEntity> leafia$retching();

    CellFaces leafia$cellFaces();

    @Nullable CellFaces leafia$cellFacesIfPresent();
}
