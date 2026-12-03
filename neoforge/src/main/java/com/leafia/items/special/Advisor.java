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

package com.leafia.items.special;

import com.hbm.hazard.Exposure;
import com.hbm.items.CreativeContents;
import com.hbm.packet.PacketWire;
import com.hbm.platform.ServerEvents;
import com.hbm.util.ArmorRegistry;
import com.hbm.util.ChunkUtil;
import com.leafia.extprop.AdvisorPlayerState;
import com.leafia.inventory.container.AdvisorMenu;
import com.leafia.items.CursedCreativeContents;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.CursedItems;
import com.leafia.packet.AdvisorAlertPayload;
import com.leafia.packet.AdvisorDismissPayload;
import com.leafia.packet.AdvisorViewPayload;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static com.hbm.blocks.ModBlocks.*;

public final class Advisor {

    private Advisor() {}

    public static void register() {
        AdvisorViewPayload.register();
        AdvisorDismissPayload.register();
        AdvisorAlertPayload.register();
        AdvisorLoss.register();
        CursedCreativeContents.append(
                CreativeContents.Tab.CONSUMABLES, () -> new ItemStack(CursedItems.ADVISOR.get()));
        final Consumer<ServerPlayer> callback = Advisor::give;
        ServerEvents.JOIN.add(callback);
        final Consumer<MinecraftServer> callback2 =
                server -> {
                    if (server.tickRateManager().runsNormally())
                        for (var player : server.getPlayerList().getPlayers()) tick(player);
                };
        ServerEvents.TICK_POST.add(callback2);
    }

    public static void give(ServerPlayer player) {
        var state = (AdvisorPlayerState) ((java.lang.Object) (player));
        if (state.advisor$gifted()) return;
        state.advisor$gifted(true);
        player.getInventory()
                .placeItemBackInInventory(
                        new ItemStack(CursedItems.ADVISOR.get()), Prediction.SERVER_ONLY);
    }

    public static void cover(ServerPlayer player, boolean open) {
        if (open) player.getMainHandItem().set(CursedDataComponents.OPEN.get(), true);
        else {
            for (var stack : player.getInventory())
                if (stack.is(CursedItems.ADVISOR.get()))
                    stack.remove(CursedDataComponents.OPEN.get());
            for (var slot : EquipmentSlot.values()) {
                var stack = player.getItemBySlot(slot);
                if (stack.is(CursedItems.ADVISOR.get()))
                    stack.remove(CursedDataComponents.OPEN.get());
            }
        }
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
    }

    public static void tick(ServerPlayer player) {
        var state = (AdvisorPlayerState) ((java.lang.Object) (player));
        int hazards = state.advisor$takeHazards();
        boolean carried = false;
        for (var stack : player.getInventory())
            if (stack.is(CursedItems.ADVISOR.get())) {
                carried = true;
                break;
            }
        if (!carried) {
            state.advisor$advance(0, -1);
            return;
        }
        int alerts = hazards, firstGas = -1;
        var position = player.blockPosition();
        for (int offset = 0; offset < 2; offset++) {
            var block = ChunkUtil.blockStateIfLoaded(player.level(), position.above(offset));
            if (block == null) continue;
            AdvisorWarningKind kind = gas(block, player);
            if (kind != null) {
                alerts |= kind.mask();
                if (firstGas < 0) firstGas = kind.ordinal();
            }
        }
        if ((alerts & AdvisorWarningKind.TOXIC_2.mask()) != 0)
            alerts &= ~AdvisorWarningKind.TOXIC_1.mask();
        if (lavaBehind(player)) alerts |= AdvisorWarningKind.LAVA.mask();
        int logged = state.advisor$advance(alerts, firstGas);
        for (var kind : AdvisorWarningKind.values())
            if ((logged & kind.mask()) != 0) state.advisor$append(kind);
        if (alerts != 0) PacketWire.sendTo(new AdvisorAlertPayload(alerts, logged), player);
        if (player.containerMenu instanceof AdvisorMenu menu) menu.sendView(player);
    }

    public static AdvisorWarningKind gas(BlockState block, ServerPlayer player) {
        if (block.is(GAS_COAL.get())
                && !ArmorRegistry.hasProtection(
                        player, EquipmentSlot.HEAD, Exposure.PARTICLE_COARSE))
            return AdvisorWarningKind.COAL;
        if (block.is(GAS_ASBESTOS.get())
                && !ArmorRegistry.hasProtection(player, EquipmentSlot.HEAD, Exposure.PARTICLE_FINE))
            return AdvisorWarningKind.ASBESTOS;
        if ((block.is(GAS_RADON.get())
                        || block.is(GAS_RADON_DENSE.get())
                        || block.is(GAS_RADON_TOMB.get())
                        || block.is(GAS_MELTDOWN.get()))
                && !ArmorRegistry.hasProtection(player, EquipmentSlot.HEAD, Exposure.PARTICLE_FINE))
            return AdvisorWarningKind.RADON;
        return null;
    }

    public static boolean lavaBehind(ServerPlayer player) {
        Vec3 movement = player.getKnownMovement();
        double angle = Math.toRadians(-player.getYHeadRot()),
                sin = Math.sin(angle),
                cos = Math.cos(angle);
        double length = Math.sqrt(movement.horizontalDistanceSqr());
        if (length < 1.0E-4 || (sin * movement.x + cos * movement.z) / length >= -.707)
            return false;
        var level = player.level();
        for (int distance = 1; distance <= 4; distance++) {
            BlockPos position =
                    BlockPos.containing(
                            player.getX() + .5 - sin * distance,
                            player.getY() + .5,
                            player.getZ() + .5 - cos * distance);
            var state = ChunkUtil.blockStateIfLoaded(level, position);
            if (state == null || !state.getCollisionShape(level, position).isEmpty()) break;
            for (int depth = 0; depth < 10; depth++) {
                var probe = position.below(depth);
                var below = ChunkUtil.blockStateIfLoaded(level, probe);
                if (below == null) break;
                if (below.getFluidState().is(FluidTags.LAVA)) return true;
                if (!below.getCollisionShape(level, probe).isEmpty()) break;
            }
        }
        return false;
    }
}
