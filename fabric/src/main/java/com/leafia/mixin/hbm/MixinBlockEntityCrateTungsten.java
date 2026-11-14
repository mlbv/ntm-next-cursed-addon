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

import com.hbm.blockentity.machine.storage.CrateBlockEntity;
import com.hbm.blockentity.machine.storage.CrateTungstenBlockEntity;
import com.hbm.blockentity.machine.storage.CrateType;
import com.hbm.inventory.recipes.ingredient.RecipeInputState;
import com.hbm.items.ModItems;
import com.leafia.blockentity.machine.storage.CrateHeat;
import com.leafia.blockentity.network.SPKReceiver;
import com.leafia.inventory.container.TungstenCrateMenu;
import com.leafia.inventory.recipes.CursedDfcRecipes;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CrateTungstenBlockEntity.class, remap = false)
abstract class MixinBlockEntityCrateTungsten extends CrateBlockEntity
        implements SPKReceiver, CrateHeat {
    @Unique private static final int LEAFIA_ENERGY_UNIT = 11;
    @Unique private static final long LEAFIA_ENERGY_MASK = 1L << LEAFIA_ENERGY_UNIT;
    @Shadow @Final private RecipeManager.CachedCheck<SingleRecipeInput, SmeltingRecipe> quickCheck;
    @Shadow private int heatTimer;
    @Unique private long leafia$joules;

    protected MixinBlockEntityCrateTungsten(BlockPos position, BlockState state) {
        super(CrateType.TUNGSTEN, position, state);
    }

    @Overwrite
    public void receiveLaserEnergy(
            Level world, BlockPos position, long energy, Direction direction) {
        if (energy < 0) throw new IllegalArgumentException("Negative tungsten-crate energy");
        ServerLevel server = (ServerLevel) getLevel();
        if (heatTimer != 5) {
            heatTimer = 5;
            markChanged();
        }
        BlockState state = getBlockState();
        if (!state.getValue(BlockStateProperties.LIT)) {
            server.setBlock(
                    worldPosition,
                    state.setValue(BlockStateProperties.LIT, true),
                    Block.UPDATE_CLIENTS);
        }
        unpackLootTable(null);
        for (int slot = 0; slot < getContainerSize(); slot++) {
            ItemStack stack = getItem(slot);
            if (stack.isEmpty()) continue;
            SingleRecipeInput input = new SingleRecipeInput(stack);
            ItemStack result =
                    quickCheck
                            .getRecipeFor(input, server)
                            .filter(
                                    recipe ->
                                            RecipeInputState.accepts(recipe.value().input(), stack))
                            .map(recipe -> recipe.value().assemble(input))
                            .orElse(ItemStack.EMPTY);
            var dfc = CursedDfcRecipes.INSTANCE.find(stack);
            if (dfc != null) {
                long required = (long) (dfc.requiredFlux() * .9D);
                if (energy > required
                        && .001D
                                > stack.getCount()
                                        * server.getRandom().nextDouble()
                                        * ((double) required / energy)) {
                    result = dfc.result();
                }
            }
            if (stack.is(ModItems.CRUCIBLE.get())
                    && stack.getDamageValue() > 0
                    && energy > 10_000_000L) {
                stack.setDamageValue(stack.getDamageValue() - 1);
                setChanged();
            }
            if (!result.isEmpty()
                    && result.getCount() <= result.getMaxStackSize() / stack.getCount()) {
                setItem(slot, result.copyWithCount(result.getCount() * stack.getCount()));
            }
        }
        setSPK(energy);
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        if (getLootTable() != null && player.isSpectator()) return null;
        unpackLootTable(player);
        return new TungstenCrateMenu(id, inventory, (CrateTungstenBlockEntity) (Object) this);
    }

    @Override
    public long transferSPK(long power, boolean simulate) {
        if (power < 0) throw new IllegalArgumentException("Negative SPK transfer");
        if (!simulate) receiveLaserEnergy(getLevel(), worldPosition, power, null);
        return 0;
    }

    @Override
    public long getSPK() {
        return leafia$joules;
    }

    @Override
    public long lastSPK() {
        return leafia$joules;
    }

    @Override
    public long getMaxSPK() {
        return Long.MAX_VALUE;
    }

    @Override
    public void setSPK(long power) {
        if (power < 0) throw new IllegalArgumentException("Negative tungsten-crate telemetry");
        if (leafia$joules == power) return;
        leafia$joules = power;
        markChanged();
        syncUnitsChanged(-1, LEAFIA_ENERGY_MASK);
        networkPackNTTracking();
    }

    @Inject(method = "tickServer", at = @At("HEAD"))
    private void leafia$persistCooling(CallbackInfo callback) {
        if (heatTimer > 0) markChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("leafia_heat", heatTimer);
        output.putLong("leafia_joules", leafia$joules);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        heatTimer = input.getIntOr("leafia_heat", 0);
        leafia$joules = input.getLongOr("leafia_joules", 0);
    }

    @Override
    public long syncUnitMask() {
        return super.syncUnitMask() | LEAFIA_ENERGY_MASK;
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        if (unit == LEAFIA_ENERGY_UNIT) output.writeLong(leafia$joules);
        else super.writeSyncUnit(unit, output);
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == LEAFIA_ENERGY_UNIT) leafia$joules = input.readLong();
        else super.readSyncUnit(unit, input);
    }
}
