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

import com.hbm.client.InfoSystem;
import com.leafia.client.CursedItemVisuals;
import com.leafia.items.special.AdvisorWarningKind;
import com.leafia.packet.AdvisorAlertPayload;
import com.leafia.sound.CursedSounds;
import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class AdvisorClient {
    private AdvisorClient() {}

    public static void initialize() {
        SourceFloatTintInstance.initTypes();
        AdvisorAlertPayload.CLIENT = AdvisorClient::show;
    }

    public static void registerItemModel(
            BiConsumer<Identifier, MapCodec<? extends ItemModel.Unbaked>> register) {
        var id = Identifier.parse("leafia:advisor");
        register.accept(id, AdvisorItemModel.MAP_CODEC);
        CursedItemVisuals.include(id);
    }

    private static void show(int alerts, int logged) {
        for (var kind : AdvisorWarningKind.values()) {
            if ((logged & kind.mask()) != 0)
                Minecraft.getInstance()
                        .getSoundManager()
                        .play(SimpleSoundInstance.forUI(CursedSounds.WARNING.get(), 1));
            if ((alerts & kind.mask()) != 0) {
                String[] lines = kind.message().getString().split("\n");
                for (int index = 0; index < lines.length; index++)
                    InfoSystem.push(
                            new InfoSystem.InfoEntry(
                                    Component.literal(lines[index]).withStyle(ChatFormatting.GOLD),
                                    kind.durationMillis),
                            1121 + kind.hudId * 10 + index);
            }
        }
    }
}
