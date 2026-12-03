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

import com.hbm.hazard.HazardSystem;
import com.hbm.items.weapon.sedna.GunTimers;
import com.leafia.hazard.CursedHazards;
import com.leafia.hazard.CursedSharpDamage;
import com.leafia.hazard.type.CursedEndothermicHazard;
import com.leafia.items.machine.DfcCrucifixItem;
import com.leafia.items.weapon.AMRifleItem;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class MixinItemEntity {
    @Inject(
            method = "playerTouch",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
    private void cursed$pickup(Player player, CallbackInfo ci) {
        CursedSharpDamage.queue(player, 1, List.of(((ItemEntity) (Object) this).getItem()));
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void leafia$immune(CallbackInfo callback) {
        var item = (ItemEntity) (Object) this;
        if (!item.isRemoved() && item.getItem().getItem() instanceof DfcCrucifixItem)
            ((Entity) item).setPermanentlyInvulnerable(true);
    }

    @Unique private boolean leafia$endothermicDestroyed;

    @Inject(
            method = "hurtServer",
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V",
                            shift = At.Shift.AFTER))
    private void leafia$destroyed(
            ServerLevel level,
            DamageSource source,
            float damage,
            CallbackInfoReturnable<Boolean> cir) {
        if (leafia$endothermicDestroyed) return;
        leafia$endothermicDestroyed = true;
        var entity = (ItemEntity) (Object) this;
        var stack = entity.getItem();
        for (var hazard : HazardSystem.getHazardsFromStack(stack))
            if (hazard.type == CursedHazards.CONTAINER_ENDO) {
                CursedEndothermicHazard.destroyed(
                        level,
                        source,
                        entity.position().add(0, entity.getEyeHeight(), 0),
                        HazardSystem.getHazardLevelFromStack(stack, CursedHazards.CONTAINER_ENDO));
                return;
            }
    }

    @ModifyVariable(method = "setItem", at = @At("HEAD"), argsOnly = true)
    private ItemStack leafia$snapshotFan(ItemStack stack) {
        return stack.getItem() instanceof AMRifleItem
                        && !((ItemEntity) (Object) this).level().isClientSide()
                ? GunTimers.forSave(stack)
                : stack;
    }
}
