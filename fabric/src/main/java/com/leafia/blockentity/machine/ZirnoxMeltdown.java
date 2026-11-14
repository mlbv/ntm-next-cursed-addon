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

package com.leafia.blockentity.machine;

import com.hbm.advancement.AwardRegions;
import com.hbm.advancement.DetonationTrigger;
import com.hbm.advancement.HbmCriteria;
import com.hbm.blockentity.machine.ReactorZirnoxBlockEntity;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.data.MobData;
import com.hbm.entity.effect.NukeTorexEntity;
import com.hbm.entity.projectile.ZirnoxDebrisEntity.DebrisType;
import com.hbm.entity.projectile.ZirnoxDebrisEntity;
import com.hbm.explosion.BlockConversionTable;
import com.hbm.extprop.PlayerState;
import com.hbm.handler.radiation.RadiationSystemNT;
import com.hbm.particle.helper.ExplosionCreator;
import com.hbm.sound.ModSounds;
import com.leafia.items.machine.LeafiaFuelItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

public final class ZirnoxMeltdown {
    private ZirnoxMeltdown() {}

    public static void explode(ReactorZirnoxBlockEntity owner) {
        var level = (ServerLevel) owner.getLevel();
        var core = owner.getBlockPos();
        var facing = owner.getBlockState().getValue(MultiblockCoreBlock.FACING);
        LeafiaFuelItem selected = null;
        for (int slot = 0; slot < owner.getContainerSize(); slot++) {
            if (owner.getItem(slot).getItem() instanceof LeafiaFuelItem fuel
                    && (selected == null || priority(fuel) > priority(selected))) selected = fuel;
            owner.setItem(slot, ItemStack.EMPTY);
        }
        ExplosionCreator.composeEffectRBMKMush(
                level, core.getX() + .5, core.getY() + .5, core.getZ() + .5, 4);
        MultiblockCoreBlock.withoutTeardown(
                () -> {
                    for (int x = -2; x <= 2; x++)
                        for (int z = -2; z <= 2; z++)
                            for (int y = 2; y <= 5; y++)
                                level.setBlock(
                                        core.offset(x, y, z),
                                        Blocks.AIR.defaultBlockState(),
                                        Block.UPDATE_ALL);
                });
        level.playSound(
                null,
                core.getX() + .5,
                core.getY() + 2.5,
                core.getZ() + .5,
                ModSounds.RBMK_EXPLOSION.get(),
                SoundSource.BLOCKS,
                50,
                1);
        if (selected == null) {
            BlockConversionTable.FALLOUT.sphere(level, core, 35, level.getRandom());
            RadiationSystemNT.incrementRad(level, core, 3000, 4000);
        } else if (priority(selected) > 0) {
            float radius = priority(selected) == 20 ? 45 : 27;
            if (priority(selected) == 20)
                NukeTorexEntity.statFacBale(
                        level, core.getX() + .5, core.getY() + .5, core.getZ() + .5, radius);
            else
                NukeTorexEntity.statFac(
                        level, core.getX() + .5, core.getY() + .5, core.getZ() + .5, radius);
        }
        MultiblockCoreBlock.withoutTeardown(
                () -> {
                    var shell = ModBlocks.ZIRNOX_DESTROYED.get();
                    level.setBlock(
                            core,
                            shell.defaultBlockState().setValue(MultiblockCoreBlock.FACING, facing),
                            Block.UPDATE_ALL);
                    shell.fillSpace(level, core, facing);
                });
        level.explode(
                null,
                core.getX() + .5,
                core.getY() + 2.5,
                core.getZ() + .5,
                24,
                false,
                Level.ExplosionInteraction.BLOCK);
        for (int i = 0; i < 2; i++) debris(level, core, DebrisType.EXCHANGER);
        for (int i = 0; i < 50; i++) {
            debris(level, core, DebrisType.CONCRETE);
            debris(level, core, DebrisType.BLANK);
        }
        for (int i = 0; i < 30; i++) debris(level, core, DebrisType.SHRAPNEL);
        for (int i = 0; i < 10; i++) {
            debris(level, core, DebrisType.ELEMENT);
            debris(level, core, DebrisType.GRAPHITE);
        }
        AwardRegions.nearby(
                level,
                new AABB(core).inflate(100),
                player -> {
                    HbmCriteria.detonation(player, DetonationTrigger.Kind.ZIRNOX);
                    if (MobData.ENABLE_ELEMENTALS.get())
                        PlayerState.getOrCreate(player).radMark = true;
                });
    }

    public static int priority(LeafiaFuelItem fuel) {
        return switch (fuel.definition.function) {
            case "flashgold", "flashlead" -> 10;
            case "balefire", "blazingbalefire" -> 20;
            default -> 0;
        };
    }

    private static void debris(ServerLevel level, BlockPos core, DebrisType type) {
        var entity =
                new ZirnoxDebrisEntity(
                        level, core.getX() + .5, core.getY() + 4, core.getZ() + .5, type);
        var random = level.getRandom();
        double x = random.nextGaussian() * .75,
                z = random.nextGaussian() * .75,
                y = .01 + random.nextDouble() * 1.25;
        if (type == DebrisType.CONCRETE) {
            x *= .25;
            y += random.nextDouble();
            z *= .25;
        }
        if (type == DebrisType.EXCHANGER) {
            x += .5;
            y *= .1;
            z += .5;
        }
        entity.setDeltaMovement(x, y, z);
        level.addFreshEntity(entity);
    }
}
