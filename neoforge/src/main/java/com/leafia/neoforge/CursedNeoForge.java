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

package com.leafia.neoforge;

import com.hbm.registration.Registrar;
import com.leafia.Cursed;
import com.leafia.blockentity.machine.pwr.PWRDebrisCollapses;
import com.leafia.blockentity.machine.pwr.PWRFuelPlatform;
import com.leafia.command.OperatorEffectCommands;
import com.leafia.control.ControlEventSystem;
import com.leafia.handler.cataclysm.Cataclysm;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import com.leafia.items.armor.RadGlassesItem;
import com.leafia.items.weapon.CursedShields;
import com.leafia.neoforge.fluid.CursedNeoForgeFluidRegistration;
import com.leafia.neoforge.fluid.CursedNeoForgePlacedFluidCreative;
import com.leafia.neoforge.fluid.CursedNeoForgeTaggedFluidFactory;
import com.leafia.neoforge.regex.RegexFilterNeoForgeTabs;
import com.leafia.saveddata.PlayerDeaths;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod(Cursed.MOD_ID)
public final class CursedNeoForge {
    public CursedNeoForge(IEventBus bus) {
        CursedNeoForgeFluidRegistration.initialize(bus);
        bus.addListener(CursedNeoForgeFluidRegistration::registerCapabilities);
        bus.addListener(PWRFuelPlatform::register);
        bus.addListener(CursedNeoForgePlacedFluidCreative::register);
        CursedTaggedFluidCapabilities.install(new CursedNeoForgeTaggedFluidFactory());
        RegexFilterNeoForgeTabs.initialize();
        Registrar.addon(Cursed.MOD_ID, bus, Cursed::register);
        NeoForge.EVENT_BUS.addListener(
                (RegisterCommandsEvent event) ->
                        OperatorEffectCommands.register(event.getDispatcher()));
        bus.addListener(
                (BuildCreativeModeTabContentsEvent event) -> {
                    if (event.getTabKey() == CreativeModeTabs.COMBAT) {
                        CursedShields.acceptCombat(event::accept);
                        RadGlassesItem.acceptCombat(event::accept);
                    }
                });
        NeoForge.EVENT_BUS.addListener(
                (LevelTickEvent.Pre event) -> {
                    if (event.getLevel() instanceof ServerLevel level) {
                        ControlEventSystem.tick(level);
                        PWRDebrisCollapses.tick(level);
                    }
                });
        NeoForge.EVENT_BUS.addListener(
                (LevelEvent.Unload event) -> {
                    if (event.getLevel() instanceof ServerLevel level)
                        ControlEventSystem.worldUnload(level);
                });
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST,
                (LivingDeathEvent event) -> {
                    Cataclysm.died(event.getEntity());
                    if (event.getEntity() instanceof Player player) PlayerDeaths.died(player);
                });
    }
}
