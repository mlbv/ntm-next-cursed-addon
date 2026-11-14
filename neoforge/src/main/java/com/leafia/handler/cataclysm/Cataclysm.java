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

package com.leafia.handler.cataclysm;

import com.hbm.entity.ModEntities;
import com.hbm.entity.projectile.BurningFOEQEntity;
import com.hbm.packet.PacketWire;
import com.hbm.platform.ServerEvents;
import com.leafia.packet.CataclysmSyncPayload;
import com.leafia.world.CursedWorldServerConfig;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public final class Cataclysm {
    private static boolean published;

    private Cataclysm() {}

    public static void register() {
        CataclysmSyncPayload.register();
        final Consumer<ServerPlayer> callback =
                player ->
                        PacketWire.sendTo(
                                new CataclysmSyncPayload(CursedWorldServerConfig.cataclysm()),
                                player);
        ServerEvents.JOIN.add(callback);
        final Consumer<MinecraftServer> callback2 =
                server -> {
                    boolean enabled = CursedWorldServerConfig.cataclysm();
                    if (published == enabled) return;
                    published = enabled;
                    PacketWire.sendToAll(new CataclysmSyncPayload(enabled));
                };
        ServerEvents.TICK_POST.add(callback2);
        final Consumer<MinecraftServer> callback3 = server -> published = false;
        ServerEvents.STOPPING.add(callback3);
    }

    public static void died(LivingEntity victim) {
        if (!(victim.level() instanceof ServerLevel level)
                || victim.isSpectator()
                || !CursedWorldServerConfig.cataclysm()) return;
        var satellite = new BurningFOEQEntity(ModEntities.BURNING_FOEQ.get(), level);
        satellite.snapTo(victim.getX(), 500, victim.getZ(), 0F, 0F);
        level.addFreshEntity(satellite);
    }
}
