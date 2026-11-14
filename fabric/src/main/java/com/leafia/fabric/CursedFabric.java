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

package com.leafia.fabric;

import com.hbm.registration.Addon;
import com.leafia.Cursed;
import com.leafia.blockentity.machine.pwr.PWRDebrisCollapses;
import com.leafia.blockentity.machine.pwr.PWRFuelPlatform;
import com.leafia.command.OperatorEffectCommands;
import com.leafia.control.ControlEventSystem;
import com.leafia.fabric.fluid.CursedFabricFluidRegistration;
import com.leafia.fabric.fluid.CursedFabricPlacedFluidCreative;
import com.leafia.fabric.fluid.CursedFabricTaggedFluidFactory;
import com.leafia.fabric.regex.RegexFilterFabricTabs;
import com.leafia.handler.cataclysm.Cataclysm;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.items.armor.RadGlassesItem;
import com.leafia.items.machine.FuzzyIdentifierItem;
import com.leafia.items.weapon.CursedShields;
import com.leafia.saveddata.PlayerDeaths;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.context.UseOnContext;

public final class CursedFabric implements Addon {
    @Override
    public void register() {
        CursedFabricFluidRegistration.initialize();
        CursedTaggedFluidCapabilities.install(new CursedFabricTaggedFluidFactory());
        RegexFilterFabricTabs.initialize();
        Cursed.register();
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, access, environment) -> OperatorEffectCommands.register(dispatcher));
        PWRFuelPlatform.register();
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(
                        output -> {
                            CursedShields.acceptCombat(output::accept);
                            RadGlassesItem.acceptCombat(output::accept);
                        });
        UseBlockCallback.EVENT.register(
                (player, level, hand, hit) -> {
                    var stack = player.getItemInHand(hand);
                    if (player.isSpectator() || !(stack.getItem() instanceof FuzzyIdentifierItem))
                        return InteractionResult.PASS;
                    return FuzzyIdentifierItem.useFirst(stack, new UseOnContext(player, hand, hit));
                });
        CursedFabricPlacedFluidCreative.initialize();
        ServerTickEvents.START_LEVEL_TICK.register(ControlEventSystem::tick);
        ServerTickEvents.START_LEVEL_TICK.register(PWRDebrisCollapses::tick);
        ServerLevelEvents.UNLOAD.register((server, level) -> ControlEventSystem.worldUnload(level));
        ServerLivingEntityEvents.AFTER_DEATH.register(
                (entity, source) -> {
                    Cataclysm.died(entity);
                    if (entity instanceof Player player) PlayerDeaths.died(player);
                });
    }
}
