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

import com.hbm.integration.rei.NTMReiClientPlugin;
import com.leafia.client.gui.PWRTerminalScreen;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NTMReiClientPlugin.class)
public abstract class MixinNTMReiClientPlugin {
    @Inject(method = "registerExclusionZones", at = @At("TAIL"))
    private void leafia$terminalAreas(ExclusionZones zones, CallbackInfo callback) {
        zones.register(
                PWRTerminalScreen.class,
                screen ->
                        screen.recipeViewerAreas().stream()
                                .map(
                                        area ->
                                                new Rectangle(
                                                        area.getX(),
                                                        area.getY(),
                                                        area.getWidth(),
                                                        area.getHeight()))
                                .toList());
    }
}
