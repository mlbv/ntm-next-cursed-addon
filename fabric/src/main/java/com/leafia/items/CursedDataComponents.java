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

package com.leafia.items;

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import com.leafia.blockentity.machine.elevator.ElevatorCabinData;
import com.leafia.blockentity.machine.elevator.ElevatorRadioData;
import com.leafia.blockentity.machine.pwr.PWRDebrisOrigin;
import com.leafia.control.ControlPanelItemData;
import com.leafia.items.machine.LeafiaFuelState;
import com.leafia.items.weapon.AMRifleState;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.CustomData;

import static com.hbm.blocks.ModBlocks.*;

public final class CursedDataComponents {
    public static final RegistryHandle<DataComponentType<Double>> CATALYST_DAMAGE =
            Registrar.registerDataComponent(
                    "leafia:dfc_catalyst_damage",
                    DataComponentType.<Double>builder()
                            .persistent(Codec.doubleRange(0, 100))
                            .networkSynchronized(ByteBufCodecs.DOUBLE)
                            .build());

    public static final RegistryHandle<DataComponentType<Long>> LENS_WEAR =
            Registrar.registerDataComponent(
                    "leafia:dfc_lens_wear",
                    DataComponentType.<Long>builder()
                            .persistent(
                                    Codec.LONG.validate(
                                            value ->
                                                    value >= 0
                                                            ? DataResult.success(value)
                                                            : DataResult.error(
                                                                    () ->
                                                                            "Negative DFC lens wear")))
                            .networkSynchronized(ByteBufCodecs.VAR_LONG)
                            .build());

    public static final RegistryHandle<DataComponentType<Integer>> TARGET_Y =
            Registrar.registerDataComponent(
                    "leafia:dfc_target_y",
                    DataComponentType.<Integer>builder()
                            .persistent(Codec.INT)
                            .networkSynchronized(ByteBufCodecs.INT)
                            .build());

    public static final int MAX_FREQUENCY = 10;

    public static final RegistryHandle<DataComponentType<String>> FREQUENCY =
            Registrar.registerDataComponent(
                    "leafia:upgrade_control_frequency",
                    DataComponentType.<String>builder()
                            .persistent(Codec.string(0, MAX_FREQUENCY))
                            .networkSynchronized(ByteBufCodecs.stringUtf8(MAX_FREQUENCY))
                            .build());

    public static final RegistryHandle<DataComponentType<Boolean>> OPEN =
            Registrar.registerDataComponent(
                    "leafia:advisor_open",
                    DataComponentType.<Boolean>builder()
                            .persistent(Codec.BOOL)
                            .networkSynchronized(ByteBufCodecs.BOOL)
                            .build());

    public static final RegistryHandle<DataComponentType<CustomData>> CONTROL_PANEL =
            Registrar.registerDataComponent(
                    "leafia:control_panel",
                    DataComponentType.<CustomData>builder()
                            .persistent(ControlPanelItemData.CODEC)
                            .networkSynchronized(CustomData.STREAM_CODEC)
                            .build());

    public static final RegistryHandle<DataComponentType<CustomData>> LABELS =
            Registrar.registerDataComponent(
                    "leafia:crate_labels",
                    DataComponentType.<CustomData>builder()
                            .persistent(CustomData.CODEC)
                            .networkSynchronized(CustomData.STREAM_CODEC)
                            .build());

    public static final RegistryHandle<DataComponentType<PWRDebrisOrigin>> ORIGIN =
            Registrar.registerDataComponent(
                    "leafia:pwr_debris_origin",
                    DataComponentType.<PWRDebrisOrigin>builder()
                            .persistent(PWRDebrisOrigin.CODEC)
                            .networkSynchronized(PWRDebrisOrigin.STREAM_CODEC)
                            .build());

    public static final RegistryHandle<DataComponentType<AMRifleState>> STATE =
            Registrar.registerDataComponent(
                    "leafia:am_rifle_state",
                    DataComponentType.<AMRifleState>builder()
                            .persistent(AMRifleState.CODEC)
                            .networkSynchronized(AMRifleState.STREAM_CODEC)
                            .build());

    public static final RegistryHandle<DataComponentType<LeafiaFuelState>> THERMAL =
            Registrar.registerDataComponent(
                    "leafia:rod_thermal",
                    DataComponentType.<LeafiaFuelState>builder()
                            .persistent(LeafiaFuelState.CODEC)
                            .networkSynchronized(LeafiaFuelState.STREAM_CODEC)
                            .build());

    public static final RegistryHandle<DataComponentType<ElevatorCabinData>> CABIN =
            Registrar.registerDataComponent(
                    "leafia:elevator_cabin",
                    DataComponentType.<ElevatorCabinData>builder()
                            .persistent(ElevatorCabinData.CODEC)
                            .networkSynchronized(ElevatorCabinData.STREAM_CODEC)
                            .build());

    public static final RegistryHandle<DataComponentType<ElevatorRadioData>> RADIO =
            Registrar.registerDataComponent(
                    "leafia:elevator_radio",
                    DataComponentType.<ElevatorRadioData>builder()
                            .persistent(ElevatorRadioData.CODEC)
                            .networkSynchronized(ElevatorRadioData.STREAM_CODEC)
                            .build());

    private CursedDataComponents() {}
}
