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

import com.leafia.items.weapon.AMRifleLock;
import com.leafia.items.weapon.AMRifleState;
import com.leafia.items.weapon.AMRifleTickState;
import com.leafia.items.weapon.AMRifleView;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class MixinItemStack implements AMRifleTickState {
    @Unique private boolean leafia$initialized, leafia$dirty, leafia$hasSoundId;
    @Unique private int leafia$phase, leafia$timer, leafia$fan;
    @Unique private double leafia$previousRotation, leafia$rotation;
    @Unique private long leafia$soundId, leafia$firedAt, leafia$binding;
    @Unique private int leafia$target = -1, leafia$lockTicks, leafia$aimTicks;
    @Unique private volatile @Nullable AMRifleView leafia$view;

    @Override
    public boolean leafia$amInitialized() {
        return leafia$initialized;
    }

    @Override
    public AMRifleState leafia$amState() {
        return new AMRifleState(
                leafia$phase,
                leafia$timer,
                leafia$fan,
                leafia$previousRotation,
                leafia$rotation,
                leafia$hasSoundId,
                leafia$soundId,
                leafia$firedAt);
    }

    @Override
    public void leafia$amState(AMRifleState state) {
        leafia$initialized = true;
        leafia$phase = state.phase();
        leafia$timer = state.timer();
        leafia$fan = state.fan();
        leafia$previousRotation = state.previousRotation();
        leafia$rotation = state.rotation();
        leafia$hasSoundId = state.hasSoundId();
        leafia$soundId = state.soundId();
        leafia$firedAt = state.firedAt();
        leafia$dirty = true;
    }

    @Override
    public AMRifleLock leafia$amLock() {
        return new AMRifleLock(leafia$target, leafia$lockTicks, leafia$aimTicks);
    }

    @Override
    public void leafia$amLock(AMRifleLock lock) {
        if (leafia$target == lock.targetId()
                && leafia$lockTicks == lock.ticks()
                && leafia$aimTicks == lock.aimTicks()) return;
        leafia$target = lock.targetId();
        leafia$lockTicks = lock.ticks();
        leafia$aimTicks = lock.aimTicks();
        leafia$dirty = true;
    }

    @Override
    public boolean leafia$amDirty() {
        return leafia$dirty;
    }

    @Override
    public void leafia$amClean() {
        leafia$dirty = false;
    }

    @Override
    public long leafia$amBinding() {
        return leafia$binding;
    }

    @Override
    public void leafia$amBinding(long binding) {
        leafia$binding = binding;
    }

    @Override
    public @Nullable AMRifleView leafia$amView() {
        return leafia$view;
    }

    @Override
    public void leafia$amView(@Nullable AMRifleView view) {
        leafia$view = view;
    }

    @Override
    public void leafia$amReset() {
        leafia$initialized = false;
        leafia$dirty = false;
        leafia$binding = 0;
        leafia$target = -1;
        leafia$lockTicks = leafia$aimTicks = 0;
        leafia$view = null;
    }

    @Inject(method = "copy", at = @At("RETURN"))
    private void leafia$copyCounters(CallbackInfoReturnable<ItemStack> result) {
        if (result.getReturnValue().isEmpty()) return;
        var copy = (AMRifleTickState) (Object) result.getReturnValue();
        if (leafia$initialized) {
            copy.leafia$amState(leafia$amState());
            copy.leafia$amLock(leafia$amLock());
        }
        copy.leafia$amView(leafia$view);
    }
}
