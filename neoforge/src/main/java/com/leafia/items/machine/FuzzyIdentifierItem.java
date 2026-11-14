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

import com.hbm.api.fluidmk2.FluidPipeGraph;
import com.hbm.blocks.multiblock.MultiblockSurface;
import com.hbm.blocks.network.FluidDuctBlock;
import com.hbm.blocks.network.FluidPipeBlock;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.items.ModDataComponents;
import com.hbm.items.machine.FluidIdentifierData;
import com.hbm.items.machine.FluidIdentifierItem;
import com.hbm.sound.ModSounds;
import com.hbm.uninos.graph.PhysicalGraph;
import com.hbm.util.ChunkUtil;
import com.leafia.blockentity.network.FFDuctBlockEntity;
import com.leafia.inventory.fluid.CursedTaggedFluidCapabilities;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

public final class FuzzyIdentifierItem extends FluidIdentifierItem {
    private static final Direction[] SPREAD_ORDER = {
        Direction.EAST,
        Direction.UP,
        Direction.SOUTH,
        Direction.WEST,
        Direction.DOWN,
        Direction.NORTH
    };

    public FuzzyIdentifierItem(Item.Properties properties) {
        super(properties);
    }

    public static Fluid fluid(ItemStack stack) {
        return stack.getOrDefault(
                        ModDataComponents.FLUID_IDENTIFIER.get(), FluidIdentifierData.EMPTY)
                .primary();
    }

    @Override
    protected @Nullable ItemStackTemplate remainder(ItemStack consumed) {
        return null;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return useFirst(stack, context);
    }

    public static InteractionResult useFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        var level = context.getLevel();
        var position = context.getClickedPos();
        var state = ChunkUtil.blockStateIfLoaded(level, position);
        if (state == null) return InteractionResult.PASS;
        boolean ordinary = state.getBlock() instanceof FluidDuctBlock pipe && pipe.retypable();
        var entity = ChunkUtil.blockEntityIfLoaded(level, position);
        boolean ff = entity instanceof FFDuctBlockEntity;
        if (ordinary || ff) {
            if (level.isClientSide()) return InteractionResult.SUCCESS;
            var server = (ServerLevel) level;
            Fluid
                    current =
                            ff
                                    ? ((FFDuctBlockEntity) entity).fluidType()
                                    : FluidPipeBlock.pipeFluidAt(server, position),
                    chosen = fluid(stack);
            if (current != chosen) {
                if (player.isShiftKeyDown()) learn(player, stack, current);
                else spread(server, position, chosen, current, ff);
            }
            return InteractionResult.SUCCESS;
        }
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        var owner = MultiblockSurface.coreOfAny(level, position, state);
        if (owner != null) {
            position = owner;
            state = ChunkUtil.blockStateIfLoaded(level, owner);
            if (state == null) return InteractionResult.PASS;
        }
        var special = FuzzyContracts.OUTPUT.at(level, position, state, null);
        if (special != null) {
            if (!level.isClientSide()) learn(player, stack, special.fuzzyOutput());
            return InteractionResult.SUCCESS;
        }
        var sender = FuzzyContracts.SENDING.at(level, position, state, null);
        if (sender == null) return InteractionResult.PASS;
        var tanks = sender.getSendingTanks();
        if (tanks.length == 0) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            int previous = data.getIntOr("fuzzy_index", 0),
                    index = Math.floorMod(previous, tanks.length);
            Fluid selected = tanks[index].getFluid();
            if (previous != index + 1) {
                data.putInt("fuzzy_index", index + 1);
                stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
                player.getInventory().setChanged();
            }
            learn(player, stack, selected == null ? Fluids.EMPTY : selected);
        }
        return InteractionResult.SUCCESS;
    }

    public static boolean learn(Player player, ItemStack stack, Fluid selected) {
        return learn(player, stack, selected, true);
    }

    public static boolean learnFromMenu(Player player, ItemStack stack, Fluid selected) {
        return learn(player, stack, selected, true);
    }

    private static boolean learn(Player player, ItemStack stack, Fluid selected, boolean audible) {
        if (!(stack.getItem() instanceof FuzzyIdentifierItem)) return false;
        var before =
                stack.getOrDefault(
                        ModDataComponents.FLUID_IDENTIFIER.get(), FluidIdentifierData.EMPTY);
        if (before.primary() != selected) {
            stack.set(ModDataComponents.FLUID_IDENTIFIER.get(), before.withPrimary(selected));
            player.getInventory().setChanged();
        }
        player.containerMenu.broadcastChanges();
        if (audible)
            player.level()
                    .playSound(
                            null,
                            player.blockPosition(),
                            ModSounds.TECH_BLEEP.get(),
                            SoundSource.PLAYERS,
                            1,
                            1);
        player.sendSystemMessage(
                Component.translatable("item.fuzzy_identifier.message", name(selected))
                        .withStyle(ChatFormatting.YELLOW));
        return true;
    }

    private static Component name(Fluid selected) {
        return selected == Fluids.EMPTY || NTMFluidProperties.isOwn(selected)
                ? NTMFluidProperties.getDisplayName(selected)
                : CursedTaggedFluidCapabilities.nativeName(selected);
    }

    public static int spread(
            ServerLevel level, BlockPos start, Fluid replacement, Fluid previous, boolean ff) {
        if (replacement == previous) return 0;
        var positions = new LongArrayList();
        var remaining = new IntArrayList();
        positions.add(start.asLong());
        remaining.add(256);
        int changed = 0;
        try (var batch = PhysicalGraph.begin(level)) {
            while (!positions.isEmpty()) {
                long packed = positions.removeLong(positions.size() - 1);
                int depth = remaining.removeInt(remaining.size() - 1);
                if (depth <= 0) continue;
                var position = BlockPos.of(packed);
                var state = ChunkUtil.blockStateIfLoaded(level, position);
                if (state == null) continue;
                boolean accepted;
                if (ff)
                    accepted =
                            ChunkUtil.blockEntityIfLoaded(level, position)
                                            instanceof FFDuctBlockEntity duct
                                    && duct.fluidType() == previous
                                    && duct.fluidType(replacement);
                else {
                    var data = FluidPipeGraph.dataAt(level, packed);
                    accepted =
                            state.getBlock() instanceof FluidDuctBlock pipe
                                    && pipe.retypable()
                                    && data != null
                                    && data.fluid() == previous
                                    && FluidPipeBlock.retypeNode(level, packed, replacement);
                }
                if (!accepted) continue;
                changed++;
                for (int index = SPREAD_ORDER.length - 1; index >= 0; index--) {
                    positions.add(position.relative(SPREAD_ORDER[index]).asLong());
                    remaining.add(depth - 1);
                }
            }
        }
        return changed;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> lines,
            TooltipFlag flag) {
        lines.accept(
                Component.translatable("desc.leafia.fuzzy.howto").withStyle(ChatFormatting.GREEN));
        lines.accept(Component.empty());
        var selected = fluid(stack);
        if (selected == Fluids.EMPTY)
            lines.accept(
                    Component.translatable("desc.leafia.fuzzy.unset")
                            .withStyle(ChatFormatting.RED));
        else {
            lines.accept(Component.translatable("desc.leafia.fuzzy.set"));
            lines.accept(Component.literal("   ").append(name(selected)));
        }
    }
}
