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

package com.leafia.mixin;

import com.leafia.extprop.AdvisorPlayerState;
import com.leafia.extprop.DigammaPlayerState;
import com.leafia.items.weapon.AMRifleTicks;
import com.leafia.world.CursedCraterAuraPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer implements DigammaPlayerState, CursedCraterAuraPlayer {
    @Unique private int leafia$panelSerial, leafia$acknowledgedPanel;
    @Unique private long leafia$lastBackstab = Long.MIN_VALUE;

    @Override
    public int leafia$panelGrant() {
        if (++leafia$panelSerial == 0) ++leafia$panelSerial;
        return leafia$panelSerial;
    }

    @Override
    public boolean leafia$consumePanelGrant(int token) {
        if (leafia$acknowledgedPanel == leafia$panelSerial || token == 0) return false;
        int next = leafia$acknowledgedPanel + 1;
        if (next == 0) next++;
        if (token != next) return false;
        leafia$acknowledgedPanel = token;
        return true;
    }

    @Override
    public boolean leafia$allowBackstab(long tick) {
        if (tick == leafia$lastBackstab) return false;
        leafia$lastBackstab = tick;
        return true;
    }

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void advisor$restoreHistory(ServerPlayer original, boolean all, CallbackInfo callback) {
        ((AdvisorPlayerState) this)
                .advisor$copyFrom(((com.leafia.extprop.AdvisorPlayerState) (original)));
    }

    @Inject(method = "initMenu", at = @At("HEAD"))
    private void leafia$resetMenuState(AbstractContainerMenu menu, CallbackInfo ci) {
        ((com.leafia.items.weapon.AMRifleMenuCarrier) (menu)).leafia$amMenuReset();
    }

    @Inject(method = "initMenu", at = @At("TAIL"))
    private void leafia$initialMenuState(AbstractContainerMenu menu, CallbackInfo ci) {
        AMRifleTicks.menu((ServerPlayer) (Object) this, menu);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void leafia$menuState(CallbackInfo ci) {
        var player = (ServerPlayer) (Object) this;
        AMRifleTicks.menu(player, player.containerMenu);
    }

    @Unique private @Nullable Identifier leafia$auraDimension;
    @Unique private boolean leafia$auraAllowed;
    @Unique private boolean leafia$auraClientReady;

    @Override
    public @Nullable Identifier aura$dimension() {
        return leafia$auraDimension;
    }

    @Override
    public boolean aura$allowed() {
        return leafia$auraAllowed;
    }

    @Override
    public boolean aura$clientReady() {
        return leafia$auraClientReady;
    }

    @Override
    public void aura$clientLoaded() {
        leafia$auraClientReady = true;
    }

    @Override
    public void aura$reset() {
        leafia$auraDimension = null;
        leafia$auraAllowed = false;
        leafia$auraClientReady = false;
    }

    @Override
    public void aura$published(@Nullable Identifier dimension, boolean allowed) {
        leafia$auraDimension = dimension;
        leafia$auraAllowed = allowed;
    }
}
