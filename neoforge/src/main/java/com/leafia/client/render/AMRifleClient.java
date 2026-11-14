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

package com.leafia.client.render;

import com.hbm.client.render.BeamRenderer;
import com.hbm.client.weapon.GunClientProperties;
import com.hbm.items.weapon.sedna.factory.LegoClient;
import com.hbm.items.weapon.sedna.hud.HUDComponentDurabilityBar;
import com.hbm.render.item.weapon.sedna.WeaponItemRenderer;
import com.leafia.client.AMRifleClientState;
import com.leafia.client.CursedItemVisuals;
import com.leafia.client.sound.AMRifleAudio;
import com.leafia.items.CursedItems;
import com.leafia.packet.AMRifleFanPayload;
import com.leafia.packet.AMRifleMenuStatePayload;
import com.leafia.packet.AMRifleStatePayload;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;

public final class AMRifleClient {
    public static final AMRifleRenderer RENDERER = new AMRifleRenderer();

    private AMRifleClient() {}

    public static void initialize() {
        AMRifleFanPayload.CLIENT = AMRifleAudio::receive;
        AMRifleStatePayload.CLIENT = AMRifleClientState::receive;
        AMRifleMenuStatePayload.CLIENT = AMRifleClientState::receiveMenu;
        WeaponItemRenderer.register(CursedItems.GUN_LEAFIA_AMRIFLE::get, RENDERER);
        GunClientProperties.register(
                CursedItems.GUN_LEAFIA_AMRIFLE.get(), List.of(new HUDComponentDurabilityBar()));
        BeamRenderer.setRenderer(
                CursedItems.AM_RIFLE_BULLET,
                (state, pose, collector) -> {
                    int color =
                            color(
                                    ((com.leafia.client.AMRifleBeamColorState) (state))
                                            .leafia$beamHue());
                    LegoClient.renderStandardLaser(
                            state,
                            pose,
                            collector,
                            (color >> 16) & 255,
                            (color >> 8) & 255,
                            color & 255);
                });
    }

    public static void registerItemModel(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> register) {
        var id = Identifier.parse("leafia:am_rifle");
        register.accept(id, AMRifleItemModel.MAP_CODEC);
        CursedItemVisuals.include(id);
    }

    public static int color(double hue) {
        double h = hue % 360;
        if (h < 0) h += 360;
        double c = .5, x = c * (1 - Math.abs((h / 60) % 2 - 1)), r, g, b;
        if (h < 60) {
            r = c;
            g = x;
            b = 0;
        } else if (h < 120) {
            r = x;
            g = c;
            b = 0;
        } else if (h < 180) {
            r = 0;
            g = c;
            b = x;
        } else if (h < 240) {
            r = 0;
            g = x;
            b = c;
        } else if (h < 300) {
            r = x;
            g = 0;
            b = c;
        } else {
            r = c;
            g = 0;
            b = x;
        }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    public static void clear() {
        AMRifleAudio.clear();
    }
}
