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

package com.leafia.inventory.fluid;

import com.hbm.blocks.fluid.ClassicFluid;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.registration.RegistryHandle;
import com.leafia.blocks.CursedBlocks;
import com.leafia.blocks.fluid.CursedFiniteFluid;
import com.leafia.items.CursedItems;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class CursedPlacedFluids {
    public static final ClassicFluid.Pair FLUORIDE_FLUID =
            CursedFiniteFluidRegistry.registerClassic(
                    "leafia:fluoride",
                    new ClassicFluid.Spec(
                            ClassicFluid.Physics.LAVA,
                            8,
                            5,
                            1000,
                            true,
                            sprite("fluoride"),
                            () -> CursedBlocks.FLUORIDE_FLUID.get(),
                            () -> new ItemStack(CursedItems.FLUORIDE_BUCKET.get()),
                            CursedFluids::fluoride),
                    1000,
                    773,
                    "hbmfluid.flibe");
    public static final RegistryHandle<? extends CursedFiniteFluid> BALECORIUM_FLUID =
            CursedFiniteFluidRegistry.register(
                    "leafia:balecorium",
                    new CursedFiniteFluid.Spec(
                            ClassicFluid.Physics.NONE,
                            31200,
                            500,
                            5273,
                            20,
                            texture("corium_bale_still"),
                            texture("corium_bale_flow"),
                            () -> CursedBlocks.BALECORIUM_FLUID.get(),
                            () -> new ItemStack(CursedItems.BALECORIUM_BUCKET.get()),
                            null,
                            "hbmfluid.balecorium"));
    public static final RegistryHandle<? extends CursedFiniteFluid> OSMIRIDIUM_FLUID =
            CursedFiniteFluidRegistry.register(
                    "leafia:corecomponent",
                    new CursedFiniteFluid.Spec(
                            ClassicFluid.Physics.LAVA,
                            31200,
                            2000,
                            3473,
                            30,
                            texture("osmiridium_still"),
                            texture("osmiridium_flow"),
                            () -> CursedBlocks.OSMIRIDIUM_FLUID.get(),
                            () -> new ItemStack(CursedItems.CORECOMPONENT_BUCKET.get()),
                            null,
                            "hbmfluid.corecomponent"));
    public static final RegistryHandle<? extends CursedFiniteFluid> CONCRETE_FLUID =
            CursedFiniteFluidRegistry.register(
                    "leafia:leafia_concrete",
                    new CursedFiniteFluid.Spec(
                            ClassicFluid.Physics.NONE,
                            31200,
                            2000,
                            295,
                            40,
                            texture("concrete_static"),
                            texture("concrete_flow"),
                            () -> CursedBlocks.LEAFIA_CONCRETE_FLUID.get(),
                            () -> new ItemStack(CursedItems.LEAFIA_CONCRETE_BUCKET.get()),
                            () -> NTMFluids.LIQUID_CONCRETE,
                            "hbmfluid.concrete"));
    public static final ClassicFluid.Pair LOX_FLUID =
            CursedFiniteFluidRegistry.registerClassic(
                    "leafia:oxygen",
                    new ClassicFluid.Spec(
                            ClassicFluid.Physics.WATER,
                            8,
                            5,
                            1000,
                            true,
                            sprite("lox"),
                            () -> CursedBlocks.OXYGEN_FLUID.get(),
                            () -> new ItemStack(CursedItems.OXYGEN_BUCKET.get()),
                            () -> NTMFluids.OXYGEN),
                    1000,
                    173,
                    "hbmfluid.oxygen");

    public static final List<RegistryHandle<? extends CursedFiniteFluid>> FINITE_FLUIDS =
            List.of(BALECORIUM_FLUID, OSMIRIDIUM_FLUID, CONCRETE_FLUID);

    private CursedPlacedFluids() {}

    public static void register() {}

    private static Identifier sprite(String stem) {
        return texture(stem);
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath("leafia", "block/forgefluid/" + name);
    }
}
