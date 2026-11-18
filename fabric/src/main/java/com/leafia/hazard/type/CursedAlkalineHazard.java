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

package com.leafia.hazard.type;

import com.hbm.config.RadiationConfig;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.type.HazardKind;
import com.leafia.particle.CursedParticleEmitters;
import java.util.List;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.IntTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public final class CursedAlkalineHazard implements HazardKind {
    @Override
    public void onUpdate(LivingEntity entity, float base, ItemStack stack) {
        double level = base;
        if (!(entity.level() instanceof ServerLevel world)) return;
        if (entity.isInWater()
                && react(world, stack, entity.getX(), entity.getY(), entity.getZ(), (int) level)
                        > 200
                && entity instanceof Player player) {
            stack.shrink(stack.getCount());
            player.containerMenu.broadcastChanges();
        }
        if (tickFlaming(world, stack, entity.getX(), entity.getY(), entity.getZ(), (int) level))
            entity.igniteForSeconds(3F);
    }

    @Override
    public void onDropped(ItemEntity item, float base) {
        double level = base;
        if (!(item.level() instanceof ServerLevel world)) return;
        ((Entity) item).setPermanentlyInvulnerable(true);
        BlockPos pos = item.blockPosition();
        var chunk = world.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        boolean wet =
                item.isInWaterOrRain()
                        || (chunk != null && chunk.getFluidState(pos).is(FluidTags.WATER));
        if (wet) {
            if (react(world, item.getItem(), item.getX(), item.getY(), item.getZ(), (int) level)
                    > 200) {
                item.discard();
                return;
            }
        } else remove(item.getItem(), "damage");
        tickFlaming(world, item.getItem(), item.getX(), item.getY(), item.getZ(), (int) level);
    }

    @Override
    public void appendTooltip(
            Player player,
            List<Component> lines,
            float base,
            ItemStack stack,
            List<HazardModifier> modifiers) {
        double level = base;
        String value =
                level == (int) level ? Integer.toString((int) level) : Double.toString(level);
        lines.add(
                Component.translatable(
                                "leafia.hazard.alkaline",
                                Component.translatable("trait._hazarditem.hydro"),
                                value)
                        .withStyle(ChatFormatting.RED));
    }

    public static int react(
            ServerLevel world, ItemStack stack, double x, double y, double z, int period) {
        var state = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).tag;
        int damage = state.getIntOr("damage", 0), flaming = state.getIntOr("flaming", 0), add = 0;
        switch (period) {
            case 1 -> {
                if (flaming > 0 || world.getRandom().nextInt(20) == 0) {
                    flaming = 240;
                    add = 1;
                }
            }
            case 2 -> {
                flaming = 240;
                add = 5;
            }
            case 3 -> {
                flaming = 240;
                add = 2;
            }
            case 4 -> {
                world.explode(null, x, y, z, 1, true, Level.ExplosionInteraction.NONE);
                add = 1000;
            }
            case 5 -> {
                world.explode(null, x, y, z, 3, true, Level.ExplosionInteraction.BLOCK);
                add = 1000;
            }
            case 6 -> {
                world.explode(null, x, y, z, 6, true, Level.ExplosionInteraction.BLOCK);
                RadiationSystemNT.incrementRad(world, BlockPos.containing(x, y, z), 40);
                add = 1000;
            }
        }
        putPositive(stack, "damage", damage + add);
        putPositive(stack, "flaming", flaming > 1 ? Math.max(flaming - 1, 0) : 0);
        return damage + add;
    }

    public static boolean tickFlaming(
            ServerLevel world, ItemStack stack, double x, double y, double z, int period) {
        int flaming =
                stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                        .tag
                        .getIntOr("flaming", 0);
        if (flaming <= 0) return false;
        CursedParticleEmitters.alkaliFire(world, x, y, z, period);
        Random offsets = new Random(Math.floorDiv((int) (x + y * 200 + z * 40000), 100000));
        for (int i = 0; i < period; i++) {
            BlockPos pos = BlockPos.containing(x, y, z);
            if (i > 0) {
                int range = (int) (i * 0.52) + 1;
                pos =
                        pos.offset(
                                offsets.nextInt(range * 2) - range,
                                offsets.nextInt(range * 2) - range,
                                offsets.nextInt(range * 2) - range);
            }
            if (!world.isInWorldBounds(pos) || !world.getRandom().nextBoolean()) continue;
            var chunk = world.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) continue;
            var state = chunk.getBlockState(pos);
            if (state.canBeReplaced() && !state.liquid())
                world.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
        }
        putPositive(
                stack,
                "flaming",
                flaming > 1 ? Math.max(flaming - RadiationConfig.hazardRate, 0) : 0);
        return true;
    }

    private static void putPositive(ItemStack stack, String key, int value) {
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).tag;
        if (value <= 0) {
            remove(stack, key);
            return;
        }
        if (IntTag.valueOf(value).equals(tag.get(key))) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, next -> next.putInt(key, value));
    }

    private static void remove(ItemStack stack, String key) {
        if (stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).tag.contains(key))
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(key));
    }
}
