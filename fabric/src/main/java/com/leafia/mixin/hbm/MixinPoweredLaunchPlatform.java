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

import com.hbm.blockentity.ordnance.launch.LaunchPlatformBlockEntity;
import com.hbm.entity.missile.Missile;
import com.hbm.explosion.assembly.ChargeYield;
import com.hbm.interfaces.TriggerResult;
import com.leafia.entity.missile.CustomNukeMissileEntity;
import com.leafia.items.CursedItems;
import com.leafia.items.weapon.CustomNukeMissileItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LaunchPlatformBlockEntity.class, remap = false)
public abstract class MixinPoweredLaunchPlatform {
    @Unique
    private static final String LAUNCH =
            "launchTransaction(IILnet/minecraft/world/entity/Entity;)Lcom/hbm/interfaces/TriggerResult;";

    @Unique
    private static final String CREATE =
            "Lcom/hbm/blockentity/ordnance/launch/LaunchPlatformBlockEntity$ProjectileFactory;"
                    + "create(Lnet/minecraft/world/level/Level;)Lcom/hbm/entity/missile/Missile;";

    @Inject(method = "defineProjectiles", at = @At("RETURN"))
    private static void leafia$customNuke(
            Map<Item, LaunchPlatformBlockEntity.ProjectileFactory> bindings,
            CallbackInfo callback) {
        bindings.put(CursedItems.MISSILE_CUSTOMNUKE.get(), CustomNukeMissileEntity.LAUNCHER);
    }

    @Inject(method = LAUNCH, at = @At(value = "INVOKE", target = CREATE), cancellable = true)
    private void leafia$refuseUnarmed(
            int targetX,
            int targetZ,
            @Nullable Entity tracking,
            CallbackInfoReturnable<TriggerResult> callback,
            @Share("warhead") LocalRef<ChargeYield> warhead) {
        ItemStack stack =
                ((LaunchPlatformBlockEntity) (Object) this)
                        .getItem(LaunchPlatformBlockEntity.SLOT_MISSILE);
        if (!(stack.getItem() instanceof CustomNukeMissileItem)) return;
        warhead.set(CustomNukeMissileItem.warhead(stack));
        if (warhead.get().conventional() <= 0)
            callback.setReturnValue(TriggerResult.MISSING_COMPONENT);
    }

    @ModifyExpressionValue(method = LAUNCH, at = @At(value = "INVOKE", target = CREATE))
    private Missile leafia$arm(Missile missile, @Share("warhead") LocalRef<ChargeYield> warhead) {
        if (missile instanceof CustomNukeMissileEntity custom) custom.arm(warhead.get());
        return missile;
    }
}
