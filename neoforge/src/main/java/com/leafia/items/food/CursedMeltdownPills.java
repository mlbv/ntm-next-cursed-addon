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

package com.leafia.items.food;

import com.hbm.extprop.LivingHazards;
import com.hbm.extprop.ModEntityData;
import com.hbm.items.CreativeContents;
import com.hbm.items.weapon.sedna.factory.ConfettiUtil;
import com.hbm.platform.ServerEvents;
import com.hbm.potion.HbmPotion;
import com.leafia.entity.effect.Annihilation;
import com.leafia.items.CursedCreativeContents;
import com.leafia.items.CursedItems;
import com.leafia.lib.CursedWeaponDamageTypes;
import com.leafia.potion.CursedEffects;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;

public final class CursedMeltdownPills {
    public static final int MUTATION_TICKS = 180 * 20;
    public static final int COOLDOWN_TICKS = 60 * 60 * 20;
    public static Supplier<AttachmentType<State>> DATA;

    public record State(int remaining) {
        public static final MapCodec<State> CODEC =
                RecordCodecBuilder.mapCodec(
                        instance ->
                                instance.group(
                                                Codec.intRange(0, COOLDOWN_TICKS)
                                                        .fieldOf("remaining")
                                                        .forGetter(State::remaining))
                                        .apply(instance, State::new));
    }

    private CursedMeltdownPills() {}

    public static void register() {
        DATA =
                ModEntityData.addonKey(
                        Identifier.parse("leafia:meltdown_pill_cooldown"),
                        () -> new State(0),
                        State.CODEC,
                        true);
        final Consumer<MinecraftServer> callback =
                server -> {
                    if (!server.tickRateManager().runsNormally()) return;
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) tick(player);
                };
        ServerEvents.TICK_PRE.add(callback);
        CursedCreativeContents.append(
                CreativeContents.Tab.CONSUMABLES,
                () -> new ItemStack(CursedItems.PILL_MELTDOWN.get()));
    }

    public static void consume(ServerPlayer player) {
        State state = ModEntityData.getOrNull(player, DATA);
        if (state == null || state.remaining() == 0) {
            ModEntityData.set(player, DATA, new State(COOLDOWN_TICKS));
            player.addEffect(new MobEffectInstance(HbmPotion.mutation(), MUTATION_TICKS));
            LivingHazards.setRadiation(player, 0);
            return;
        }
        var source = CursedWeaponDamageTypes.pillMeltdown(player.level());
        player.hurtServer(player.level(), source, player.getMaxHealth());
        if (player.getHealth() > 0) Annihilation.kill(player.level(), player, source);
        ConfettiUtil.gib(player);
    }

    public static void tick(ServerPlayer player) {
        State state = ModEntityData.getOrNull(player, DATA);
        if (state == null || state.remaining() == 0) return;
        int remaining = state.remaining() - 1;
        ModEntityData.set(player, DATA, new State(remaining));
        if (remaining == 0) {
            player.removeEffect(CursedEffects.overdose());
            return;
        }
        var effect = player.getEffect(CursedEffects.overdose());
        if (effect == null || effect.getDuration() < remaining - 5)
            player.addEffect(
                    new MobEffectInstance(
                            CursedEffects.overdose(), remaining, 0, false, false, true));
    }
}
