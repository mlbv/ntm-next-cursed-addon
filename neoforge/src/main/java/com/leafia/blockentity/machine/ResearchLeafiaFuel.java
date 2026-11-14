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

package com.leafia.blockentity.machine;

import com.hbm.blockentity.machine.reactor.ResearchReactorBlockEntity;
import com.leafia.blockentity.machine.pwr.LeafiaFuelNukes;
import com.leafia.items.machine.LeafiaFuelItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

public final class ResearchLeafiaFuel {
    public enum Outcome {
        CONTINUE,
        NUCLEAR,
        SPILLAGE
    }

    private ResearchLeafiaFuel() {}

    public static Outcome tick(ResearchReactorBlockEntity reactor) {
        for (int slot = 0; slot < 12; slot++) {
            var stack = reactor.getItem(slot);
            if (!(stack.getItem() instanceof LeafiaFuelItem rod)) continue;
            var before = stack.copy();
            var state =
                    rod.heat(
                            stack,
                            ResearchRodLattice.incoming(reactor, slot, rod) * reactor.rodPosition,
                            1,
                            20,
                            400,
                            0,
                            1);
            var replacement = rod.decayProduct(stack);
            if (!replacement.isEmpty()) reactor.setItem(slot, replacement);
            else if (!ItemStack.matches(before, stack)) reactor.setChanged();
            reactor.hbm$syncSet$ResearchReactorBlockEntity$heat(
                    (int) (reactor.heat + ((int) (state.cooled() * 50))));
            reactor.hbm$syncSet$ResearchReactorBlockEntity$totalFlux(
                    (int) (reactor.totalFlux + ((int) (state.incoming() / 80))));
            state = LeafiaFuelItem.data(reactor.getItem(slot));
            if (state.nuclear()) {
                var level = (ServerLevel) reactor.getLevel();
                var position = reactor.getBlockPos();
                for (int index = 0; index < reactor.getContainerSize(); index++)
                    reactor.setItem(index, ItemStack.EMPTY);
                level.removeBlock(position, false);
                LeafiaFuelNukes.detonate(level, position.above(), rod.definition);
                return Outcome.NUCLEAR;
            }
            if (state.spillage() > 100) {
                RTGHeaterFailures.removeAndDetonate(
                        reactor, RTGHeaterFailures.select(reactor), false);
                return Outcome.SPILLAGE;
            }
        }
        return Outcome.CONTINUE;
    }
}
