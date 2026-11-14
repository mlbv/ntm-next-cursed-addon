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

import com.hbm.items.CreativeContents;
import com.leafia.items.CursedCreativeContents;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CreativeContents.class, remap = false)
public abstract class MixinCreativeContents {
    @Unique
    private static final String LISTING =
            "Lcom/hbm/items/CreativeContents;listing(Lcom/hbm/items/CreativeContents$Tab;Ljava/util/function/Consumer;)V";

    @Shadow
    private static void emitInserted(
            ItemStack stack,
            Map<Identifier, List<Supplier<ItemStack>>> inserted,
            Set<Identifier> placed,
            Consumer<ItemStack> out) {
        throw new AssertionError();
    }

    @ModifyVariable(method = "accept", at = @At("HEAD"), argsOnly = true)
    private static Consumer<ItemStack> leafia$output(
            Consumer<ItemStack> out, @Local(argsOnly = true) CreativeContents.Tab tab) {
        return CursedCreativeContents.output(tab, out);
    }

    @WrapOperation(method = "accept", at = @At(value = "INVOKE", target = LISTING, ordinal = 0))
    private static void leafia$append(
            CreativeContents.Tab tab, Consumer<ItemStack> listed, Operation<Void> original) {
        original.call(tab, listed);
        leafia$appended(tab, listed);
    }

    @WrapOperation(method = "accept", at = @At(value = "INVOKE", target = LISTING, ordinal = 1))
    private static void leafia$appendInserting(
            CreativeContents.Tab tab,
            Consumer<ItemStack> listed,
            Operation<Void> original,
            @Local(argsOnly = true) Consumer<ItemStack> out,
            @Local(name = "inserted") Map<Identifier, List<Supplier<ItemStack>>> inserted,
            @Local(name = "placed") Set<Identifier> placed) {
        if (out instanceof CursedCreativeContents.Output output)
            output.insertVia(stack -> emitInserted(stack, inserted, placed, out));
        original.call(tab, listed);
        leafia$appended(tab, listed);
    }

    @Inject(method = "accept", at = @At("RETURN"))
    private static void leafia$finish(
            CreativeContents.Tab tab, Consumer<ItemStack> out, CallbackInfo callback) {
        if (out instanceof CursedCreativeContents.Output output) output.finish();
    }

    @Unique
    private static void leafia$appended(CreativeContents.Tab tab, Consumer<ItemStack> listed) {
        for (Supplier<ItemStack> entry : CursedCreativeContents.appended(tab))
            listed.accept(entry.get());
    }
}
