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

package com.leafia.blockentity.machine.elevator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.component.ItemContainerContents;

public record ElevatorCabinData(
        ItemContainerContents inventory,
        List<ElevatorButton> buttons,
        List<FloorDisplay> displays) {
    public record FloorDisplay(int floor, String value) {
        public static final Codec<FloorDisplay> CODEC =
                RecordCodecBuilder.create(
                        instance ->
                                instance.group(
                                                Codec.INT
                                                        .fieldOf("floor")
                                                        .forGetter(FloorDisplay::floor),
                                                Codec.STRING
                                                        .fieldOf("value")
                                                        .forGetter(FloorDisplay::value))
                                        .apply(instance, FloorDisplay::new));
    }

    public static final Codec<ElevatorButton> BUTTON_CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            Codec.STRING
                                                    .xmap(
                                                            ElevatorButton.Kind::valueOf,
                                                            ElevatorButton.Kind::name)
                                                    .fieldOf("kind")
                                                    .forGetter(ElevatorButton::kind),
                                            Codec.INT
                                                    .fieldOf("floor")
                                                    .forGetter(ElevatorButton::floor),
                                            Codec.STRING
                                                    .fieldOf("label")
                                                    .forGetter(ElevatorButton::label),
                                            Codec.intRange(Byte.MIN_VALUE, Byte.MAX_VALUE)
                                                    .fieldOf("x")
                                                    .forGetter(ElevatorButton::x),
                                            Codec.intRange(Byte.MIN_VALUE, Byte.MAX_VALUE)
                                                    .fieldOf("y")
                                                    .forGetter(ElevatorButton::y))
                                    .apply(instance, ElevatorButton::new));
    public static final Codec<ElevatorCabinData> CODEC =
            RecordCodecBuilder.create(
                    instance ->
                            instance.group(
                                            ItemContainerContents.CODEC
                                                    .fieldOf("inventory")
                                                    .forGetter(ElevatorCabinData::inventory),
                                            BUTTON_CODEC
                                                    .listOf()
                                                    .fieldOf("buttons")
                                                    .forGetter(ElevatorCabinData::buttons),
                                            FloorDisplay.CODEC
                                                    .listOf()
                                                    .fieldOf("displays")
                                                    .forGetter(ElevatorCabinData::displays))
                                    .apply(instance, ElevatorCabinData::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ElevatorCabinData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);
    public static final ElevatorCabinData EMPTY =
            new ElevatorCabinData(ItemContainerContents.EMPTY, List.of(), List.of());

    public ElevatorCabinData {
        if (inventory.items.size() > 8)
            throw new IllegalArgumentException("Elevator cabin has exactly eight item slots");
        buttons = List.copyOf(buttons);
        displays = List.copyOf(displays);
        var seen = new HashSet<Integer>();
        for (var display : displays)
            if (!seen.add(display.floor()))
                throw new IllegalArgumentException(
                        "Duplicate elevator floor display " + display.floor());
    }
}
