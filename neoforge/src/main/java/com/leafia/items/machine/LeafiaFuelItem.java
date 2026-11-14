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

package com.leafia.items.machine;

import com.hbm.config.BalanceConfig;
import com.hbm.handler.ArmorUtil;
import com.hbm.items.ModItems;
import com.leafia.blockentity.machine.SolBlasterReprocessable;
import com.leafia.blockentity.machine.pwr.PWRTuning;
import com.leafia.client.LeafiaFuelTooltip;
import com.leafia.items.CursedDataComponents;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

public final class LeafiaFuelItem extends Item implements SolBlasterReprocessable {
    public final LeafiaFuelDefinition definition;
    private volatile LeafiaFuelPhysics.Spec thermalSpec;
    private final String[] heatGraph;
    private @Nullable LeafiaFuelItem decayProduct;

    public LeafiaFuelItem(Properties properties, LeafiaFuelDefinition definition) {
        super(properties);
        this.definition = definition;
        thermalSpec =
                new LeafiaFuelPhysics.Spec(
                        definition.function,
                        definition.life,
                        definition.meltingPoint,
                        definition.emission,
                        definition.reactivity);
        heatGraph = LeafiaFuelDisplay.graph(definition.function, definition.meltingPoint);
        PWRTuning.track(this);
    }

    public LeafiaFuelPhysics.Spec stats() {
        return thermalSpec;
    }

    public String[] heatGraph() {
        return heatGraph;
    }

    public Component decayLabel() {
        return Component.literal(decayProduct.definition.label);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        LeafiaFuelTooltip.append(this, stack, lines);
    }

    public double life() {
        return thermalSpec.life();
    }

    public void tune(double life, double emission, double reactivity) {
        if (!Double.isFinite(life)
                || !Double.isFinite(emission)
                || !Double.isFinite(reactivity)
                || life < 0
                || emission < 0
                || reactivity < 0)
            throw new IllegalArgumentException("Invalid PWR fuel tuning for " + definition.id());
        thermalSpec =
                new LeafiaFuelPhysics.Spec(
                        definition.function, life, definition.meltingPoint, emission, reactivity);
    }

    public void setDecayProduct(LeafiaFuelItem item) {
        if (decayProduct != null)
            throw new IllegalStateException("Duplicate decay product for " + definition.id());
        decayProduct = item;
    }

    public static LeafiaFuelState data(ItemStack stack) {
        return stack.getOrDefault(CursedDataComponents.THERMAL.get(), LeafiaFuelState.FRESH);
    }

    public LeafiaFuelState heat(
            ItemStack stack,
            double incoming,
            double coolant,
            double targetTemperature,
            double coolingRate,
            double minimumRequired,
            double heatMultiplier) {
        LeafiaFuelState old = data(stack);
        LeafiaFuelState next =
                LeafiaFuelPhysics.step(
                        thermalSpec,
                        old,
                        incoming,
                        coolant,
                        targetTemperature,
                        coolingRate,
                        minimumRequired,
                        heatMultiplier);
        if (!stack.has(CursedDataComponents.THERMAL.get()) || !next.equals(old))
            stack.set(CursedDataComponents.THERMAL.get(), next);
        return next;
    }

    public double flux(ItemStack emitter) {
        if (!(emitter.getItem() instanceof LeafiaFuelItem rod)
                || !emitter.has(CursedDataComponents.THERMAL.get())) return 0;
        return LeafiaFuelPhysics.neutronFlux(
                data(emitter).heat(),
                rod.thermalSpec.emission(),
                thermalSpec.reactivity(),
                rod.definition.splitIntoFast,
                definition.splitWithFast,
                definition.splitWithAny);
    }

    public double flux(ItemStack emitter, boolean moderated) {
        if (!(emitter.getItem() instanceof LeafiaFuelItem rod)
                || !emitter.has(CursedDataComponents.THERMAL.get())) return 0;
        return LeafiaFuelPhysics.moderatedFlux(
                data(emitter).heat(),
                rod.thermalSpec.emission(),
                thermalSpec.reactivity(),
                moderated,
                definition.splitWithFast,
                definition.splitWithAny);
    }

    public ItemStack decayProduct(ItemStack stack) {
        LeafiaFuelState state = data(stack);
        if (decayProduct == null || state.melting() || state.depletion() < thermalSpec.life())
            return ItemStack.EMPTY;
        return reprocessingProduct(stack);
    }

    public ItemStack reprocessingProduct(ItemStack stack) {
        if (decayProduct == null) return ItemStack.EMPTY;
        ItemStack result = stack.transmuteCopy(decayProduct, 1);
        result.set(CursedDataComponents.THERMAL.get(), data(stack).resetDepletion());
        return result;
    }

    public boolean canUnpack(ItemStack stack) {
        double life = thermalSpec.life();
        return definition.baseItem != null && !(life > 0 && data(stack).depletion() >= life * .05);
    }

    public ItemStack unpack(ItemStack stack) {
        return canUnpack(stack) ? definition.baseStack() : ItemStack.EMPTY;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.leafiarod", definition.label);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return thermalSpec.life() > 0 && data(stack).depletion() > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (int)
                Math.round(
                        13 * (1 - Math.clamp(data(stack).depletion() / thermalSpec.life(), 0, 1)));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return ((int)
                        (Math.pow(
                                                Math.clamp(
                                                        1
                                                                - data(stack).depletion()
                                                                        / thermalSpec.life(),
                                                        0,
                                                        1),
                                                1.25)
                                        * 155
                                + 100))
                << 8;
    }

    @Override
    public void inventoryTick(
            ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        LeafiaFuelState state = heat(stack, 0, 0, 0, 0, 0, 1);
        double heat = state.heat();
        if (heat >= 1500) owner.hurtServer(level, owner.damageSources().onFire(), 6);
        if (heat >= 3200) owner.hurtServer(level, owner.damageSources().onFire(), 9);
        boolean reacher =
                heat < 900
                        && !BalanceConfig.enable528
                        && owner instanceof Player player
                        && (player.getMainHandItem().is(ModItems.REACHER.get())
                                || player.getOffhandItem().is(ModItems.REACHER.get()));
        if (heat >= 80
                && !reacher
                && !(owner instanceof Player player && ArmorUtil.checkForAsbestos(player)))
            owner.igniteForSeconds(2 + (int) Math.floor(heat / 100));
        ItemStack next = decayProduct(stack);
        if (next.isEmpty()) return;
        if (owner instanceof Player player) {
            Inventory inventory = player.getInventory();
            for (int index = 0; index < Inventory.INVENTORY_SIZE; index++) {
                if (inventory.getItem(index) == stack) {
                    inventory.setItem(index, next);
                    return;
                }
            }
        }
        if (slot != null
                && owner instanceof LivingEntity living
                && living.getItemBySlot(slot) == stack) living.setItemSlot(slot, next);
    }
}
