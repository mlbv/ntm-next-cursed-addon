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

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.dfc.DfcInjectorBlockEntity;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.blockentity.machine.dfc.DfcRuntimeData;
import com.leafia.blockentity.machine.dfc.DfcTarget;
import com.leafia.control.endpoint.BlockEntityControllable;
import com.leafia.control.types.DataValue;
import com.leafia.control.types.DataValueFloat;
import com.leafia.inventory.container.DfcInjectorMenu;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DfcInjectorBlockEntity.class, remap = false)
abstract class MixinBlockEntityCoreInjector extends MachineBlockEntity
        implements BlockEntityControllable, DfcTarget {
    @Override
    public Map<String, DataValue> getQueryData() {
        if (!DfcRuntimeData.enabled()) return Map.of();
        DfcInjectorBlockEntity injector = (DfcInjectorBlockEntity) (Object) this;
        return Map.of(
                "tankA",
                new DataValueFloat(injector.tanks[0].getFill()),
                "tankB",
                new DataValueFloat(injector.tanks[1].getFill()));
    }

    @Shadow @Final public FluidTankNTM[] tanks;
    @Shadow public int beam;

    protected MixinBlockEntityCoreInjector(
            BlockEntityType<?> type, BlockPos position, BlockState state, int slots) {
        super(type, position, state, slots);
    }

    @Inject(method = "tickServer", at = @At("HEAD"), cancellable = true)
    private void leafia$tick(CallbackInfo callback) {
        if (!DfcRuntimeData.enabled()) return;
        callback.cancel();
        int oldBeam = beam;
        boolean changed = false;
        Fluid first = leafia$selected(inventory.get(0)), second = leafia$selected(inventory.get(2));
        if (first == null || NTMFluidProperties.kindOf(first) != tanks[1].getTankType())
            changed = tanks[0].setType(0, 1, inventory);
        if (second == null || NTMFluidProperties.kindOf(second) != tanks[0].getTankType())
            changed |= tanks[1].setType(2, 3, inventory);
        dfc$lastCore(
                DfcAiming.core(
                        level, worldPosition, dfc$target(), DfcRuntimeData.COMPONENT_RANGE.get()));
        beam = 0;
        if (dfc$lastCore() != null) {
            ((com.leafia.blockentity.machine.dfc.DfcCore) (dfc$lastCore()))
                    .dfc$component(worldPosition.asLong());
            for (int index = 0; index < 2; index++) {
                FluidTankNTM from = tanks[index], to = dfc$lastCore().tanks[index];
                if (to.getTankType() != from.getTankType()) {
                    if (to.getFill() != 0) continue;
                    to.setTankType(from.getTankType());
                    dfc$lastCore().markChanged();
                }
                if (to.accepts(from.getFluid())) {
                    int moved = to.receive(from.getFluid(), from.getFill());
                    if (moved > 0) {
                        from.setFill(from.getFill() - moved);
                        dfc$lastCore().markChanged();
                        changed = true;
                    }
                }
            }
            beam = (int) Math.round(Math.sqrt(worldPosition.distSqr(dfc$lastCore().getBlockPos())));
        }
        if (changed) markChanged();
        if (oldBeam != beam) syncUnitsChanged(1, 1);
        networkPackNT(250);
    }

    @Unique
    private static @Nullable Fluid leafia$selected(ItemStack stack) {
        if (!(stack.getItem() instanceof FluidIdentifierItem)) return null;
        Fluid fluid =
                stack.getOrDefault(
                                ModDataComponents.FLUID_IDENTIFIER.get(), FluidIdentifierData.EMPTY)
                        .primary();
        return fluid == Fluids.EMPTY ? null : fluid;
    }

    @Inject(method = "createMenu", at = @At("HEAD"), cancellable = true)
    private void leafia$menu(
            int id,
            Inventory inventory,
            Player player,
            CallbackInfoReturnable<AbstractContainerMenu> callback) {
        if (DfcRuntimeData.enabled())
            callback.setReturnValue(
                    new DfcInjectorMenu(id, inventory, (DfcInjectorBlockEntity) (Object) this));
    }
}
