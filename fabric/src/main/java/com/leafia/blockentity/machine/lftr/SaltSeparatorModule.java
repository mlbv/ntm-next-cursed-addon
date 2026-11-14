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

package com.leafia.blockentity.machine.lftr;

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.modules.machine.ModuleMachineBase;
import com.leafia.inventory.fluid.LftrFluidData;
import com.leafia.inventory.fluid.TaggedFluidTank;
import com.leafia.inventory.recipes.SaltSeparatorRecipe;
import com.leafia.inventory.recipes.SaltSeparatorRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

public final class SaltSeparatorModule extends ModuleMachineBase {
    private final TaggedFluidTank salt;
    private long work;
    private int workDuration;
    private String workRecipe = "";
    private int tickThirds;

    public void update(int speed, int overdrive, double power, boolean ready, ItemStack blueprint) {
        var selected = getRecipe();
        if (selected != null
                && (workDuration != selected.duration || !workRecipe.equals(getRecipeName()))) {
            work = 0;
            hbm$syncSet$ModuleMachineBase$progress(0);
            workDuration = selected.duration;
            workRecipe = getRecipeName();
        }
        tickThirds = 3 + speed + overdrive * 3;
        super.update(tickThirds / 3D, power, ready, blueprint);
        if (progress == 0) {
            work = 0;
            workDuration = 0;
            workRecipe = "";
        }
    }

    @Override
    public void process(Match match, double speed, double power) {
        var recipe = match.recipe;
        long required = recipe.duration * 12L;
        battery().setPower(battery().getPower() - consumption(recipe, power));
        work += Math.min(required, (long) tickThirds * (restrictedMode ? 1 : 4));
        hbm$syncSet$ModuleMachineBase$progress(work / (double) required);
        if (work >= required) {
            craft(match);
            work = canProcess(recipe, power) != null ? work - required : 0;
            hbm$syncSet$ModuleMachineBase$progress(work / (double) required);
        }
    }

    @Override
    public void save(ValueOutput out) {
        super.save(out);
        out.putLong("saltWork", work);
        out.putInt("saltWorkDuration", workDuration);
        out.putString("saltWorkRecipe", workRecipe);
    }

    @Override
    public void load(ValueInput in) {
        super.load(in);
        work = in.getLongOr("saltWork", 0);
        workDuration = in.getIntOr("saltWorkDuration", 0);
        workRecipe = in.getStringOr("saltWorkRecipe", "");
        if (!Double.isFinite(progress)
                || progress < 0
                || progress >= 1
                || work < 0
                || workDuration < 0
                || (workDuration == 0
                        ? work != 0 || progress != 0 || !workRecipe.isEmpty()
                        : work >= workDuration * 12L
                                || workRecipe.isEmpty()
                                || progress != work / (double) (workDuration * 12L)))
            throw new IllegalArgumentException("Invalid salt separator work state");
    }

    public SaltSeparatorModule(
            EnergyHandler battery,
            Container inventory,
            FluidTankNTM[] input,
            FluidTankNTM[] output,
            TaggedFluidTank salt) {
        super(
                0,
                battery,
                SaltSeparatorRecipes.INSTANCE,
                inventory,
                new int[0],
                new int[0],
                input,
                output);
        this.salt = salt;
    }

    @Override
    public @Nullable SaltSeparatorRecipe getRecipe() {
        return (SaltSeparatorRecipe) super.getRecipe();
    }

    @Override
    public @Nullable Match canProcess(@Nullable GenericRecipe recipe, double power) {
        if (!(recipe instanceof SaltSeparatorRecipe selected)
                || salt.contents().isEmpty()
                || NTMFluidProperties.kindOf(salt.contents().fluid())
                        != NTMFluidProperties.kindOf(selected.salt())
                || salt.contents().amount() < selected.saltAmount()
                || !LftrFluidData.mixture(salt.contents().data()).equals(selected.mixture())
                || !claimedSaltComponents()) return null;
        return super.canProcess(recipe, power);
    }

    private boolean claimedSaltComponents() {
        var stack = salt.contents();
        if (!stack.components().forget(type -> type == DataComponents.CUSTOM_DATA).isEmpty())
            return false;
        var data = stack.data();
        if (LftrFluidData.heat(data) != 0) return false;
        data.remove("heat");
        var mixture = data.getList("itemMixture").orElseThrow();
        data.remove("itemMixture");
        if (!data.isEmpty()) return false;
        for (var tag : mixture) {
            var entry = ((CompoundTag) tag).copy();
            entry.remove("type");
            entry.remove("amount");
            if (!entry.isEmpty()) return false;
        }
        return true;
    }

    @Override
    protected void consumeInput(Match match) {
        super.consumeInput(match);
        int amount = ((SaltSeparatorRecipe) match.recipe).saltAmount();
        if (salt.drain(amount, true).amount() != amount)
            throw new IllegalStateException(
                    "Salt separator lost its accepted batch before settlement");
    }
}
