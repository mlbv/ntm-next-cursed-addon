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

package com.leafia.items.weapon;

import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.factory.XFactoryEnergy;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.registration.Registrar;
import com.leafia.inventory.recipes.AMRifleRecipe;
import com.leafia.items.CursedDataComponents;
import com.leafia.items.CursedItems;
import com.leafia.packet.AMRifleFanPayload;
import com.leafia.packet.AMRifleMenuStatePayload;
import com.leafia.packet.AMRifleStatePayload;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class AMRifleContent {

    private AMRifleContent() {}

    public static AMRifleState persisted(ItemStack stack) {
        return stack.getOrDefault(CursedDataComponents.STATE.get(), AMRifleState.IDLE);
    }

    public static AMRifleState state(ItemStack stack) {
        return AMRifleTicks.state(stack);
    }

    public static void register() {
        AMRifleFanPayload.register();
        AMRifleStatePayload.register();
        AMRifleMenuStatePayload.register();
        final BiConsumer<Entity, ServerPlayer> callback = AMRifleTicks::startTracking;
        NeoForge.EVENT_BUS.addListener(
                (PlayerEvent.StartTracking event) ->
                        callback.accept(event.getTarget(), (ServerPlayer) event.getEntity()));
        Registrar.registerRecipeSerializer("leafia:am_rifle", AMRifleRecipe.SERIALIZER);
        XWeaponModManager.variant(
                XWeaponModManager.ID_SCOPE,
                CursedItems.GUN_LEAFIA_AMRIFLE,
                ops -> ops.set(GunConfig.SCOPE_TEXTURE, XFactoryEnergy.scope_luna));
        XWeaponModManager.variant(
                XWeaponModManager.ID_LAS_SHOTGUN,
                CursedItems.GUN_LEAFIA_AMRIFLE,
                ops ->
                        ops.scale(Receiver.BASE_DAMAGE, 0.5F)
                                .clear(Receiver.SPLIT_PROJECTILES)
                                .clear(GunConfig.CROSSHAIR));
    }
}
