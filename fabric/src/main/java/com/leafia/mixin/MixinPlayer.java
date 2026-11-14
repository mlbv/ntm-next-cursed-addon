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
import com.leafia.hazard.CursedSharpDamage;
import com.leafia.hazard.CursedSharpImpact;
import com.leafia.items.special.AdvisorHistoryEntry;
import com.leafia.items.special.AdvisorWarningKind;
import com.leafia.items.weapon.CursedShieldItem;
import com.leafia.items.weapon.ShieldDash;
import com.leafia.items.weapon.ShieldDashPhysics;
import com.leafia.items.weapon.ShieldImpacts;
import com.leafia.lib.CursedHazardDamageTypes;
import com.leafia.potion.CursedSkinDamage;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class MixinPlayer implements ShieldDash, AdvisorPlayerState {
    @WrapMethod(method = "hurtServer")
    private boolean cursed$attack(
            ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
        boolean accepted = original.call(level, source, damage);
        if (accepted) CursedSharpDamage.attack((Player) (Object) this, source, damage);
        return accepted;
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void cursed$resetDamage(
            ServerLevel level, DamageSource source, float damage, CallbackInfo ci) {
        if (!source.is(CursedHazardDamageTypes.POINTED))
            ((CursedSharpImpact) this).cursed$recordSharpImpact(source, 0);
    }

    @ModifyArg(
            method = "actuallyHurt",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/damagesource/CombatTracker;recordDamage(Lnet/minecraft/world/damagesource/DamageSource;F)V"),
            index = 1)
    private float cursed$actualDamage(float damage, @Local(argsOnly = true) DamageSource source) {
        if (!source.is(CursedHazardDamageTypes.POINTED))
            ((CursedSharpImpact) this).cursed$recordSharpImpact(source, damage);
        if (source.is(DamageTypes.FALL)) {
            Player entity = (Player) (Object) this;
            CursedSharpDamage.queue(entity, damage, CursedSharpDamage.carried(entity));
        }
        return damage;
    }

    @Inject(method = "actuallyHurt", at = @At("TAIL"))
    private void cursed$fireSkinDamage(
            ServerLevel level, DamageSource source, float damage, CallbackInfo ci) {
        Player entity = (Player) (Object) this;
        if (!entity.isInvulnerableTo(level, source)) CursedSkinDamage.fireDamage(entity, source);
    }

    @Unique private int leafia$shieldCharge, leafia$shieldCooldown;

    @Override
    public int leafia$shieldCharge() {
        return leafia$shieldCharge;
    }

    @Override
    public int leafia$shieldCooldown() {
        return leafia$shieldCooldown;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void leafia$shieldDash(CallbackInfo callback) {
        Player player = (Player) (Object) this;
        if (!(player.level() instanceof ServerLevel server)) return;
        var active = player.getItemBlockingWith();
        if (active != null
                && active.getItem() instanceof CursedShieldItem shield
                && shield.kind().dash()
                && player.isShiftKeyDown()) {
            if (leafia$shieldCooldown == 0 && ++leafia$shieldCharge >= 20) {
                leafia$shieldCharge = 0;
                leafia$shieldCooldown = 60;
                player.getCooldowns().addCooldown(active, 60);
                player.setDeltaMovement(ShieldDashPhysics.velocity(player.getYRot()));
                if (player instanceof ServerPlayer remote)
                    remote.connection.send(new ClientboundSetEntityMotionPacket(player));
            }
        } else leafia$shieldCharge = 0;
        if (leafia$shieldCooldown > 45) {
            for (var entity : server.getEntities(player, ShieldDashPhysics.hitVolume(player)))
                if (entity instanceof LivingEntity living) {
                    living.hurtServer(server, player.damageSources().playerAttack(player), 8);
                    living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 160));
                }
        }
        if (leafia$shieldCooldown > 0) leafia$shieldCooldown--;
    }

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void leafia$shieldImpact(
            ServerLevel level,
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> callback) {
        if (ShieldImpacts.intercept(level, (Player) (Object) this, source, amount))
            callback.setReturnValue(false);
    }

    @Unique private boolean advisor$gifted;
    @Unique private long advisor$revision, advisor$nextId;
    @Unique private List<AdvisorHistoryEntry> advisor$history = new ArrayList<>();
    @Unique private int advisor$hazards;
    @Unique private int advisor$gas, advisor$pyro, advisor$toxic, advisor$lava;

    @Override
    public boolean advisor$gifted() {
        return advisor$gifted;
    }

    @Override
    public void advisor$gifted(boolean value) {
        advisor$gifted = value;
    }

    @Override
    public long advisor$revision() {
        return advisor$revision;
    }

    @Override
    public long advisor$nextId() {
        return advisor$nextId;
    }

    @Override
    public List<AdvisorHistoryEntry> advisor$history() {
        return List.copyOf(advisor$history);
    }

    @Override
    public AdvisorHistoryEntry advisor$append(AdvisorWarningKind warning) {
        var entry = new AdvisorHistoryEntry(advisor$nextId, warning);
        advisor$nextId = Math.incrementExact(advisor$nextId);
        advisor$history.add(entry);
        advisor$revision = Math.incrementExact(advisor$revision);
        return entry;
    }

    @Override
    public boolean advisor$dismiss(long revision, long id) {
        if (revision != advisor$revision) return false;
        for (int index = 0; index < advisor$history.size(); index++)
            if (advisor$history.get(index).id() == id) {
                advisor$history.remove(index);
                advisor$revision = Math.incrementExact(advisor$revision);
                return true;
            }
        return false;
    }

    @Override
    public void advisor$copyFrom(AdvisorPlayerState source) {
        advisor$gifted = source.advisor$gifted();
        advisor$revision = source.advisor$revision();
        advisor$nextId = source.advisor$nextId();
        advisor$history = new ArrayList<>(source.advisor$history());
        advisor$gas = source.advisor$gasCooldown();
        advisor$pyro = source.advisor$pyroCooldown();
        advisor$toxic = source.advisor$toxicCooldown();
        advisor$lava = source.advisor$lavaCooldown();
    }

    @Override
    public void advisor$raise(AdvisorWarningKind warning) {
        advisor$hazards |= warning.mask();
    }

    @Override
    public int advisor$takeHazards() {
        int pending = advisor$hazards;
        advisor$hazards = 0;
        return pending;
    }

    @Override
    public int advisor$gasCooldown() {
        return advisor$gas;
    }

    @Override
    public int advisor$pyroCooldown() {
        return advisor$pyro;
    }

    @Override
    public int advisor$toxicCooldown() {
        return advisor$toxic;
    }

    @Override
    public int advisor$lavaCooldown() {
        return advisor$lava;
    }

    @Override
    public int advisor$advance(int alerts, int firstGas) {
        advisor$gas = Math.max(0, advisor$gas - 1);
        advisor$pyro = Math.max(0, advisor$pyro - 1);
        advisor$toxic = Math.max(0, advisor$toxic - 1);
        advisor$lava = Math.max(0, advisor$lava - 1);
        int logged = 0;
        if (firstGas >= 0) {
            if (advisor$gas == 0) logged |= 1 << firstGas;
            advisor$gas = 1200;
        }
        if ((alerts & AdvisorWarningKind.PYRO.mask()) != 0) {
            if (advisor$pyro == 0) logged |= AdvisorWarningKind.PYRO.mask();
            advisor$pyro = 1200;
        }
        logged |=
                alerts
                        & (AdvisorWarningKind.SKIN_DAMAGE_2.mask()
                                | AdvisorWarningKind.SKIN_DAMAGE_3.mask());
        int toxic =
                alerts & (AdvisorWarningKind.TOXIC_1.mask() | AdvisorWarningKind.TOXIC_2.mask());
        if (toxic != 0) {
            if (advisor$toxic == 0) logged |= toxic;
            advisor$toxic = 1200;
        }
        if ((alerts & AdvisorWarningKind.LAVA.mask()) != 0) {
            if (advisor$lava == 0) logged |= AdvisorWarningKind.LAVA.mask();
            advisor$lava = 200;
        }
        return logged;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void advisor$save(ValueOutput output, CallbackInfo callback) {
        var data = output.child("leafia_advisor");
        data.putBoolean("received", advisor$gifted);
        data.putLong("revision", advisor$revision);
        data.putLong("next_id", advisor$nextId);
        data.store("history", AdvisorHistoryEntry.CODEC.listOf(), advisor$history);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void advisor$load(ValueInput input, CallbackInfo callback) {
        input.child("leafia_advisor")
                .ifPresent(
                        data -> {
                            boolean gifted = data.getBooleanOr("received", false);
                            long revision = data.getLong("revision").orElseThrow(),
                                    next = data.getLong("next_id").orElseThrow();
                            var history =
                                    data.read("history", AdvisorHistoryEntry.CODEC.listOf())
                                            .orElseThrow();
                            if (next < 0 || revision < next)
                                throw new IllegalArgumentException(
                                        "Invalid Advisor history counters");
                            long previous = -1;
                            for (var entry : history) {
                                if (entry.id() <= previous || entry.id() >= next)
                                    throw new IllegalArgumentException(
                                            "Invalid Advisor history sequence " + entry.id());
                                previous = entry.id();
                            }
                            advisor$gifted = gifted;
                            advisor$revision = revision;
                            advisor$nextId = next;
                            advisor$history = new ArrayList<>(history);
                        });
    }
}
