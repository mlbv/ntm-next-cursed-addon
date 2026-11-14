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

package com.leafia.blockentity.machine.ams;

import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.leafia.inventory.fluid.trait.FT_DFCFuel;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

final class AMSFluidInput {
    private AMSFluidInput() {}

    static boolean coolant(@Nullable Fluid fluid, boolean base) {
        fluid = NTMFluidProperties.kindOf(fluid);
        return fluid == NTMFluids.WATER
                || fluid == NTMFluids.COOLANT
                || fluid == NTMFluids.CRYOGEL
                || base && fluid == NTMFluids.OIL;
    }

    static int fuelPower(@Nullable Fluid fluid) {
        fluid = NTMFluidProperties.kindOf(fluid);
        if (fluid == NTMFluids.DEUTERIUM) return 50;
        if (fluid == NTMFluids.TRITIUM) return 75;
        var trait = NTMFluidProperties.getTrait(fluid, FT_DFCFuel.class);
        return trait == null ? 0 : (int) (trait.getModifier() * 49.6794871795);
    }

    static boolean service(
            FluidTankNTM tank,
            @Nullable FluidTankNTM paired,
            NonNullList<ItemStack> slots,
            int input,
            int output,
            boolean fuel,
            boolean base) {
        var stack = slots.get(input);
        if (!(stack.getItem() instanceof FluidIdentifierItem))
            return tank.loadTank(input, output, slots);
        var selected =
                stack.getOrDefault(
                                ModDataComponents.FLUID_IDENTIFIER.get(), FluidIdentifierData.EMPTY)
                        .primary();
        var kind = NTMFluidProperties.kindOf(selected);
        if (fuel ? fuelPower(kind) <= 0 : !coolant(kind, base)) return false;
        if (paired != null && kind == paired.getTankType()) return false;
        if (tank.getDeclaredFluid() == selected
                || tank.getFill() != 0
                || !slots.get(output).isEmpty()) return false;
        var moved = stack.copyWithCount(1);
        stack.shrink(1);
        slots.set(output, moved);
        tank.setTankTypeByIdentifier(selected);
        return true;
    }
}
