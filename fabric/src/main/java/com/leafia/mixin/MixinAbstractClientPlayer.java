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

import com.leafia.client.CraterAuraViewer;
import com.leafia.client.DigammaClientEffects;
import com.leafia.client.SeismicPresentation;
import com.leafia.client.render.LaserItemModel;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractClientPlayer.class)
public abstract class MixinAbstractClientPlayer implements CraterAuraViewer {
    @Unique private boolean leafia$craterAura;

    @Override
    public boolean leafia$craterAura() {
        return leafia$craterAura;
    }

    @Override
    public void leafia$craterAura(boolean allowed) {
        leafia$craterAura = allowed;
    }

    @ModifyReturnValue(method = "getFieldOfViewModifier", at = @At("RETURN"))
    private float leafia$doseFov(float original) {
        var level = (ClientLevel) ((AbstractClientPlayer) (Object) this).level();
        return original * (1 - DigammaClientEffects.dose(level) * .21428571428F);
    }

    @ModifyReturnValue(method = "getFieldOfViewModifier", at = @At("RETURN"))
    private float leafia$laserSight(float original) {
        var player = (AbstractClientPlayer) (Object) this;
        return player == Minecraft.getInstance().player && LaserItemModel.aiming(player)
                ? original * .3F
                : original;
    }

    @ModifyReturnValue(method = "getFieldOfViewModifier", at = @At("RETURN"))
    private float leafia$earthquakeFov(float original) {
        var player = (AbstractClientPlayer) (Object) this;
        return player == Minecraft.getInstance().player
                ? original * SeismicPresentation.fov((ClientLevel) player.level())
                : original;
    }
}
