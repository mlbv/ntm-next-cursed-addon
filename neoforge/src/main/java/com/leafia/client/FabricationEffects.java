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
import com.hbm.blockentity.processing.ArcWelderBlockEntity;
import com.hbm.blockentity.processing.SolderingBenchBlockEntity;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.leafia.blockentity.machine.FabricationMachine;
import com.leafia.client.particle.ArcSmokeParticle;
import com.leafia.client.particle.FabricationSpark;
import com.leafia.client.render.DfcClientEffects;
import com.leafia.client.sound.FabricationAudio;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public final class FabricationEffects {
    private FabricationEffects() {}

    public static Vec3 origin(MachineBlockEntity machine, boolean arc) {
        Direction facing = MultiblockCoreBlock.coreFacing(machine.getBlockState()),
                rot = facing.getCounterClockWise();
        return Vec3.atCenterOf(machine.getBlockPos())
                .add(
                        -facing.getStepX() * .5 + (arc ? 0 : rot.getStepX() * .5),
                        arc ? .75 : .625,
                        -facing.getStepZ() * .5 + (arc ? 0 : rot.getStepZ() * .5));
    }

    public static void tick(MachineBlockEntity machine, boolean arc) {
        var state = (FabricationMachine) machine;
        int progress =
                arc
                        ? ((ArcWelderBlockEntity) machine).progress
                        : ((SolderingBenchBlockEntity) machine).progress;
        if (progress > 0 || state.leafia$fabricationTail()) {
            if (state.leafia$fabricationAudio() == null) {
                var sound = new FabricationAudio(machine, arc);
                state.leafia$fabricationAudio(sound);
                sound.start();
            }
            emit((ClientLevel) machine.getLevel(), origin(machine, arc), arc);
        } else if (state.leafia$fabricationAudio() != null) {
            state.leafia$fabricationAudio().stop();
            state.leafia$fabricationAudio(null);
        }
        state.leafia$fabricationTail(progress > 0);
    }

    public static void emit(ClientLevel level, Vec3 position, boolean arc) {
        var random = level.getRandom();
        var particles = Minecraft.getInstance().particleEngine;
        int period = arc ? 2 : 4;
        if (level.getGameTime() % period == random.nextInt(period)) {
            int count = random.nextInt(3) + 1;
            for (int i = 0; i < count; i++)
                particles.add(
                        new FabricationSpark(
                                level,
                                position,
                                (arc ? .25 : .15) + (arc ? .25 : .2) * random.nextDouble()));
        }
        if (arc) {
            if (level.getGameTime() % 2 == 0 || random.nextInt(3) == 0)
                DfcClientEffects.flashParticle(
                        level,
                        position,
                        random.nextFloat() * .015F + .15F,
                        2,
                        random.nextInt(2) + 2);
            int count = random.nextInt(2) + 1;
            for (int i = 0; i < count; i++) particles.add(new ArcSmokeParticle(level, position));
        }
    }
}
