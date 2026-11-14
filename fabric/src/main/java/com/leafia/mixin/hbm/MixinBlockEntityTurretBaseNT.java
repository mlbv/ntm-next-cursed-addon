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

package com.leafia.mixin.hbm;

import com.hbm.blockentity.turret.TurretBaseNTBlockEntity;
import com.leafia.control.ControlEvent;
import com.leafia.control.ControlEvents;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.endpoint.TurretMobFilter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TurretBaseNTBlockEntity.class)
public abstract class MixinBlockEntityTurretBaseNT
        implements BlockEntityControllable, TurretMobFilter {
    @Unique private boolean leafia$blacklist = true;
    @Unique private final Set<Identifier> leafia$mobFilter = new LinkedHashSet<>();

    @Override
    public List<String> getInEvents() {
        return List.of("turret_set_target", "turret_switch");
    }

    @Override
    public List<Identifier> mobFilter() {
        return List.copyOf(leafia$mobFilter);
    }

    @Override
    public boolean blacklistMobFilter() {
        return leafia$blacklist;
    }

    @Override
    public void setMobFilter(List<Identifier> types) {
        Set<Identifier> replacement = new LinkedHashSet<>(types);
        if (leafia$mobFilter.equals(replacement)) return;
        leafia$mobFilter.clear();
        leafia$mobFilter.addAll(replacement);
        ((TurretBaseNTBlockEntity) (Object) this).markChanged();
    }

    @Override
    public void receiveEvent(BlockPos from, ControlEvent event) {
        TurretBaseNTBlockEntity turret = (TurretBaseNTBlockEntity) (Object) this;
        boolean changed = false;
        if (event.name.equals("turret_set_target")) {
            boolean players = event.get(ControlEvents.PLAYERS).value();
            boolean hostile = event.get(ControlEvents.HOSTILE).value();
            boolean passive = event.get(ControlEvents.PASSIVE).value();
            boolean machines = event.get(ControlEvents.MACHINES).value();
            changed =
                    turret.targetPlayers != players
                            || turret.targetMobs != hostile
                            || turret.targetAnimals != passive
                            || turret.targetMachines != machines;
            turret.hbm$syncSet$TurretBaseNTBlockEntity$targetPlayers(players);
            turret.hbm$syncSet$TurretBaseNTBlockEntity$targetMobs(hostile);
            turret.hbm$syncSet$TurretBaseNTBlockEntity$targetAnimals(passive);
            turret.hbm$syncSet$TurretBaseNTBlockEntity$targetMachines(machines);
        } else if (event.name.equals("turret_switch")) {
            boolean active = event.get(ControlEvents.TURRET_IS_ON).value();
            boolean blacklist = event.get(ControlEvents.IS_BLACKLIST_FILTER).value();
            changed = turret.isOn != active || leafia$blacklist != blacklist;
            turret.hbm$syncSet$TurretBaseNTBlockEntity$isOn(active);
            leafia$blacklist = blacklist;
        }
        if (changed) turret.markChanged();
    }

    @Inject(method = "entityAcceptableTarget", at = @At("HEAD"), cancellable = true)
    private void leafia$filterTarget(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof Mob
                && !leafia$mobFilter.isEmpty()
                && leafia$mobFilter.contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))
                        == leafia$blacklist) cir.setReturnValue(false);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void leafia$loadFilter(ValueInput input, CallbackInfo ci) {
        leafia$blacklist = input.getBooleanOr("leafiaBlacklistFilter", true);
        leafia$mobFilter.clear();
        leafia$mobFilter.addAll(
                input.read("leafiaMobFilter", Identifier.CODEC.listOf()).orElse(List.of()));
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void leafia$saveFilter(ValueOutput output, CallbackInfo ci) {
        output.putBoolean("leafiaBlacklistFilter", leafia$blacklist);
        output.store("leafiaMobFilter", Identifier.CODEC.listOf(), List.copyOf(leafia$mobFilter));
    }
}
