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

package com.leafia.items.weapon;

import com.hbm.handler.threading.TargetPoint;
import com.hbm.items.weapon.sedna.AkimboGhost;
import com.hbm.items.weapon.sedna.GunBaseNTItem;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.packet.PacketWire;
import com.hbm.render.anim.AnimationEnums.GunAnimation;
import com.hbm.sound.EntitySounds;
import com.hbm.util.GameTime;
import com.leafia.entity.projectile.AMRifleBeam;
import com.leafia.items.CursedItems;
import com.leafia.packet.AMRifleFanPayload;
import com.leafia.sound.CursedSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class AMRifleItem extends GunBaseNTItem {
    public AMRifleItem(Properties properties, GunConfig.Builder config) {
        super(WeaponQuality.SECRET, properties, config);
    }

    public static boolean hasScope(ItemStack stack) {
        return XWeaponModManager.hasUpgrade(stack, 0, XWeaponModManager.ID_SCOPE);
    }

    public static boolean hasRefractor(ItemStack stack) {
        return XWeaponModManager.hasUpgrade(stack, 0, XWeaponModManager.ID_LAS_SHOTGUN);
    }

    public static void primary(ItemStack stack, LambdaContext ctx) {
        if (!(ctx.entity() instanceof ServerPlayer player)
                || getState(stack, ctx.configIndex()) != GunState.IDLE) return;
        AMRifleTicks.enter(stack, player.level());
        if (AMRifleContent.state(stack).phase() != 0) return;
        playAnimation(player, stack, GunAnimation.CYCLE, ctx.configIndex());
        setState(stack, ctx.configIndex(), GunState.COOLDOWN);
        setTimer(stack, ctx.configIndex(), 11);
        AMRifleTicks.state(stack, AMRifleContent.state(stack).charging());
    }

    public static void orchestra(ItemStack stack, LambdaContext ctx) {
        var animation = getLastAnim(stack, ctx.configIndex());
        int timer = getAnimTimer(stack, ctx.configIndex());
        if (animation == GunAnimation.EQUIP) {
            var state = AMRifleContent.state(stack);
            if (state.phase() == 1) AMRifleTicks.state(stack, state.cancelCharge());
        }
        if (animation != GunAnimation.CYCLE || AMRifleContent.state(stack).phase() != 1) return;
        if (timer == 0)
            EntitySounds.play(
                    ctx.entity(),
                    ctx.entity().blockPosition(),
                    CursedSounds.CHARGE.get(),
                    SoundSource.PLAYERS,
                    10,
                    1);
        if (timer == 11) {
            EntitySounds.play(
                    ctx.entity(),
                    ctx.entity().blockPosition(),
                    CursedSounds.FIRE.get(),
                    SoundSource.PLAYERS,
                    10,
                    1);
            ctx.config().getReceivers(stack).get(0).getOnFire(stack).accept(stack, ctx);
        }
    }

    public static void fire(ItemStack stack, LambdaContext ctx) {
        var shooter = ctx.entity();
        var receiver = ctx.config().getReceivers(stack).get(0);
        var offset =
                getIsAiming(stack)
                        ? receiver.getProjectileOffsetScoped(stack)
                        : receiver.getProjectileOffset(stack);
        Entity target =
                shooter instanceof ServerPlayer player
                        ? AMRifleTargeting.committed(player, stack)
                        : null;
        var beam =
                new AMRifleBeam(
                        shooter,
                        target,
                        hasRefractor(stack) ? 100 : 200,
                        offset.z,
                        offset.y,
                        offset.x);
        if (!shooter.level().addFreshEntity(beam))
            throw new IllegalStateException("AM rifle beam admission refused");
        AMRifleTicks.state(
                stack, AMRifleContent.state(stack).fired(GameTime.millis(shooter.level())));
        setWear(
                stack,
                ctx.configIndex(),
                Math.min(
                        getWear(stack, ctx.configIndex()) + CursedItems.AM_RIFLE_BULLET.wear,
                        ctx.config().getDurability(stack)));
    }

    @Override
    public void inventoryTick(
            ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (!(entity instanceof LivingEntity living) || AkimboGhost.isGhost(stack)) {
            super.inventoryTick(stack, level, entity, slot);
            return;
        }
        AMRifleTicks.enter(stack, level);
        super.inventoryTick(stack, level, entity, slot);
        var old = AMRifleContent.state(stack);
        var next = old.tick();
        if (!next.equals(old)) AMRifleTicks.state(stack, next);
        if (old.fan() > 10 && next.fan() == 10)
            PacketWire.sendToDimension(
                    new AMRifleFanPayload(entity.getId(), next.soundId(), 0, 0), level);
        if (next.fan() > 10)
            PacketWire.sendToAllAround(
                    new AMRifleFanPayload(
                            entity.getId(), next.soundId(), next.volume(), next.pitch()),
                    new TargetPoint(level, entity.getX(), entity.getY(), entity.getZ(), 128));
        if (entity instanceof ServerPlayer player && slot == EquipmentSlot.MAINHAND)
            AMRifleTargeting.tick(player, stack);
        else AMRifleTicks.lock(stack, AMRifleLock.NONE);
        AMRifleTicks.publish(stack, living, slot);
    }
}
