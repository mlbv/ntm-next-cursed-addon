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

package com.leafia.client;

import com.hbm.config.ConfigEntry;
import com.hbm.config.ConfigSchemaExtension;
import com.hbm.config.HbmConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class CursedSplashes implements ConfigSchemaExtension {
    public static final ConfigEntry<Boolean> ENABLED =
            ConfigEntry.bool(
                    ConfigEntry.Domain.CLIENT,
                    "leafia_client",
                    "enable_wacky_splashes",
                    true,
                    "Add the Cursed title-screen splash texts.");
    private static List<Component> source;
    private static List<Component> combined;
    private static boolean afterEasterEgg;

    @Override
    public List<ConfigEntry<?>> entries() {
        return List.of(ENABLED);
    }

    public static List<Component> pool(List<Component> vanilla) {
        if (!HbmConfig.STORE.get(ENABLED)) return vanilla;
        boolean seen = CursedTitleEvents.actuallySeen();
        if (source == vanilla && combined != null && afterEasterEgg == seen) return combined;
        var result = new ArrayList<Component>(vanilla);
        for (int i = 0; i < 18; i++) {
            if (i == 6) {
                String language = System.getProperty("user.language");
                String suffix =
                        switch (language) {
                            case "es", "ja", "ru", "zh" -> language;
                            default -> "en";
                        };
                result.add(
                        Component.translatable(
                                        "splash.leafia.user." + suffix,
                                        Component.literal(System.getProperty("user.name")))
                                .withStyle(ChatFormatting.RED));
            } else
                result.add(
                        Component.translatable("splash.leafia." + i)
                                .withStyle(ChatFormatting.YELLOW));
        }
        if (seen) result.clear();
        result.add(Component.translatable("splash.leafia.remove").withStyle(ChatFormatting.YELLOW));
        source = vanilla;
        afterEasterEgg = seen;
        combined = List.copyOf(result);
        return combined;
    }
}
