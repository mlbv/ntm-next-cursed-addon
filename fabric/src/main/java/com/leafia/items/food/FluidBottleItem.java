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

import com.hbm.client.ModifierKeys;
import com.hbm.inventory.fluid.FluidBuilder;
import com.hbm.inventory.fluid.FluidStackNTM;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.inventory.fluid.NTMFluidProperty;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.fluid.trait.FluidTraitRegistry;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Amat;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Gaseous;
import com.hbm.inventory.fluid.trait.FluidTraitSimple.FT_Viscous;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidContainerItem;
import com.hbm.util.TooltipStyle;
import com.leafia.Cursed;
import com.leafia.items.CursedItems;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

public final class FluidBottleItem extends Item implements FluidContainerItem {
    public static final int CAPACITY = 333;
    public static final String OVERLAY_PREFIX = "item/ntmfbottle/";
    public static final Identifier OVERLAY_SOURCE =
            Identifier.fromNamespaceAndPath(Cursed.MOD_ID, "fluid_bottle_overlay");

    public FluidBottleItem(Properties properties) {
        super(properties);
    }

    public static final TagKey<Fluid> BOTTLEABLE =
            TagKey.create(
                    Registries.FLUID, Identifier.fromNamespaceAndPath(Cursed.MOD_ID, "bottleable"));

    public static boolean holds(@Nullable Fluid fluid) {
        return eligible(fluid) && fluid.defaultFluidState().is(BOTTLEABLE);
    }

    public static boolean eligible(@Nullable Fluid fluid) {
        if (!NTMFluidProperties.isOwn(fluid)) return false;
        if (fluid == NTMFluids.WATER || fluid == NTMFluids.MERCURY || fluid == NTMFluids.XPJUICE)
            return false;
        return !NTMFluidProperties.hasTrait(fluid, FT_Amat.class)
                && !NTMFluidProperties.hasTrait(fluid, FT_Gaseous.class);
    }

    public static Fluid fluid(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.FLUID_CONTENT.get(), EMPTY_CONTENT).type();
    }

    public static ItemStack of(Fluid fluid) {
        ItemStack stack = new ItemStack(CursedItems.NTMFBOTTLE.get());
        stack.set(ModDataComponents.FLUID_CONTENT.get(), new FluidStackNTM(fluid, CAPACITY));
        return stack;
    }

    public static Identifier overlay(Fluid fluid) {
        Identifier sheet = NTMFluids.sprite(fluid, "", "");
        return Identifier.fromNamespaceAndPath(
                Cursed.MOD_ID, OVERLAY_PREFIX + sheet.getNamespace() + "/" + sheet.getPath());
    }

    @Override
    public int capacity(ItemStack stack) {
        return CAPACITY;
    }

    @Override
    public FluidStackNTM getContent(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.FLUID_CONTENT.get(), EMPTY_CONTENT);
    }

    @Override
    public void setContent(ItemStack stack, FluidStackNTM content) {
        if (content == null || content.type() == Fluids.EMPTY || content.amount() <= 0) {
            stack.remove(ModDataComponents.FLUID_CONTENT.get());
            return;
        }
        stack.set(
                ModDataComponents.FLUID_CONTENT.get(), new FluidStackNTM(content.type(), CAPACITY));
    }

    @Override
    public ItemStack emptyContainer(ItemStack stack) {
        return new ItemStack(Items.GLASS_BOTTLE);
    }

    @Override
    public int fill(ItemStack stack, Fluid type, int amount, int pressure) {
        return 0;
    }

    @Override
    public int drain(ItemStack stack, Fluid type, int amount, int pressure) {
        FluidStackNTM held = getContent(stack);
        return held.type() != Fluids.EMPTY
                        && held.type() == type
                        && held.amount() == CAPACITY
                        && pressure == 0
                        && amount >= CAPACITY
                ? CAPACITY
                : 0;
    }

    @Override
    public boolean canStore(Fluid type) {
        return holds(type);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return NTMFluidProperties.hasTrait(fluid(stack), FT_Viscous.class)
                ? 96
                : super.getUseDuration(stack, user);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level instanceof ServerLevel server)
            CursedFluidBottles.drink(server, user, fluid(stack));
        return super.finishUsingItem(stack, level, user);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                getDescriptionId(), NTMFluidProperties.getDisplayName(fluid(stack)));
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        NTMFluidProperty property = NTMFluidProperties.get(fluid(stack));
        if (property == null) return;
        if (!((FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT)
                && ModifierKeys.detailsHeld())) {
            lines.accept(TooltipStyle.holdDetails());
            return;
        }
        int temperature = property.temperature();
        if (temperature != FluidBuilder.ROOM_TEMPERATURE) {
            if (temperature < 0)
                lines.accept(Component.literal(temperature + "°C").withStyle(ChatFormatting.BLUE));
            if (temperature > 0)
                lines.accept(Component.literal(temperature + "°C").withStyle(ChatFormatting.RED));
        }
        List<Component> info = new ArrayList<>();
        for (Class<? extends FluidTrait> type : FluidTraitRegistry.kinds()) {
            FluidTrait trait = property.getTrait(type);
            if (trait == null) continue;
            trait.describe(info::add);
            trait.describeDetails(info::add);
        }
        info.forEach(lines);
    }
}
