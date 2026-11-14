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

package com.leafia.potion;

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class CursedEffects {
    public static final RegistryHandle<MobEffect> FRIGID =
            Registrar.registerMobEffect("leafia:frigid", Frigid::new);
    public static final RegistryHandle<MobEffect> OVERDOSE =
            Registrar.registerMobEffect("leafia:overdose", Overdose::new);
    private static Holder<MobEffect> frigid;
    private static Holder<MobEffect> overdose;

    private CursedEffects() {}

    public static void register() {}

    public static Holder<MobEffect> frigid() {
        if (frigid == null) frigid = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(FRIGID.get());
        return frigid;
    }

    public static Holder<MobEffect> overdose() {
        if (overdose == null) overdose = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(OVERDOSE.get());
        return overdose;
    }

    private static final class Overdose extends MobEffect {
        private Overdose() {
            super(MobEffectCategory.HARMFUL, 0x692681);
        }

        @Override
        public String getDescriptionId() {
            return "potion.overdose";
        }
    }

    private static final class Frigid extends MobEffect {
        private Frigid() {
            super(MobEffectCategory.HARMFUL, 0xFFFFFF);
            addAttributeModifier(
                    Attributes.MOVEMENT_SPEED,
                    Identifier.parse("leafia:frigid_movement"),
                    -0.15,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            addAttributeModifier(
                    Attributes.ATTACK_SPEED,
                    Identifier.parse("leafia:frigid_attack"),
                    -0.15,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }

        @Override
        public String getDescriptionId() {
            return MobEffects.SLOWNESS.value().getDescriptionId();
        }
    }
}
