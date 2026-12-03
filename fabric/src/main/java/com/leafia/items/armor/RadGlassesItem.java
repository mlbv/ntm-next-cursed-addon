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

package com.leafia.items.armor;

import com.hbm.packet.PacketWire;
import com.hbm.packet.layout.MarkerLayout;
import com.hbm.platform.ServerEvents;
import com.hbm.util.Frame;
import com.leafia.items.CursedItems;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.phys.Vec3;

public final class RadGlassesItem extends Item {
    public static final double RANGE = 256;
    public static final int COLOR = 0xAAFF11;
    public static final int LIFETIME_MILLIS = 10_000;

    @Frame
    private static final Map<ServerPlayer, Map<BlockPos, Component>> PENDING =
            new LinkedHashMap<>();

    public RadGlassesItem(Properties properties) {
        super(properties);
    }

    public static Properties properties() {
        return new Properties()
                .humanoidArmor(ArmorMaterials.IRON, ArmorType.HELMET)
                .component(
                        DataComponents.EQUIPPABLE,
                        Equippable.builder(EquipmentSlot.HEAD)
                                .setEquipSound(ArmorMaterials.IRON.equipSound())
                                .build());
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        lines.accept(Component.translatable("desc.leafia.radglasses"));
    }

    public static void locate(ServerLevel level, BlockPos pos, double amount) {
        Vec3 center = Vec3.atCenterOf(pos);
        BlockPos box = null;
        Component label = null;
        for (ServerPlayer player : level.players()) {
            if (!player.getItemBySlot(EquipmentSlot.HEAD).is(CursedItems.RADGLASSES.get()))
                continue;
            if (player.getEyePosition().distanceToSqr(center) >= RANGE * RANGE) continue;
            if (box == null) {
                box = pos.immutable();
                label =
                        Component.translatable(
                                "leafia.radglasses.increment",
                                String.format(Locale.ROOT, "%01.1f", amount));
            }
            PENDING.computeIfAbsent(player, ignored -> new LinkedHashMap<>()).put(box, label);
        }
    }

    private static void flush() {
        for (var entry : PENDING.entrySet()) {
            PacketWire.sendTo(
                    MarkerLayout.encode(COLOR, LIFETIME_MILLIS, 0, entry.getValue()),
                    entry.getKey());
        }
        PENDING.clear();
    }

    public static void acceptCombat(Consumer<ItemStack> output) {
        output.accept(new ItemStack(CursedItems.RADGLASSES.get()));
    }

    public static void register() {
        final Consumer<MinecraftServer> callback = server -> flush();
        ServerEvents.TICK_POST.add(callback);
        final Consumer<MinecraftServer> callback2 = server -> PENDING.clear();
        ServerEvents.STOPPING.add(callback2);
    }
}
