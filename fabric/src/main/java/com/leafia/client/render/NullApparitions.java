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

package com.leafia.client.render;

import com.hbm.util.GameTime;
import com.leafia.world.CursedWorldClientConfig;
import com.leafia.world.biome.CursedBiomes;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class NullApparitions {
    private static final List<NullActor> ACTORS = new ArrayList<>();
    private static ClientLevel level;
    private static VisualizationManager manager;
    private static volatile long generation;
    private static boolean screenshotPending, screenshotControl;
    private static long lastTick = Long.MIN_VALUE;

    private NullApparitions() {}

    public static long generation() {
        return generation;
    }

    public static List<NullActor> actors() {
        return List.copyOf(ACTORS);
    }

    public static boolean inBiome(ClientLevel world, BlockPos position) {
        return CursedWorldClientConfig.schizoMode()
                || world.getBiome(position).is(CursedBiomes.DIGAMMA_CRATER);
    }

    private static void retireActors() {
        generation++;
        for (NullActor actor : ACTORS) {
            actor.alive = false;
            if (manager != null) manager.effects().queueRemove(actor);
        }
        ACTORS.clear();
    }

    public static void clear() {
        retireActors();
        manager = null;
        level = null;
        lastTick = Long.MIN_VALUE;
    }

    public static void tick() {
        var client = Minecraft.getInstance();
        if (client.level != level) {
            clear();
            level = client.level;
        }
        if (level == null
                || client.player == null
                || client.isPaused()
                || GameTime.ticks() == lastTick) return;
        lastTick = GameTime.ticks();
        Vec3 player = client.player.position();
        boolean playerInBiome = inBiome(level, client.player.blockPosition());
        for (var iterator = ACTORS.iterator(); iterator.hasNext(); ) {
            NullActor actor = iterator.next();
            actor.tick(player, client.player.getEyeY());
            double distance = player.distanceTo(actor.position);
            if (!playerInBiome
                    || !inBiome(level, BlockPos.containing(actor.position))
                    || distance < 20
                    || distance > 200) {
                actor.alive = false;
                if (manager != null) manager.effects().queueRemove(actor);
                iterator.remove();
            }
        }
        if (ACTORS.size() >= 20 || client.isPaused() || screenshotPending || !playerInBiome) return;
        var random = level.getRandom();
        double radius = 60D + random.nextDouble() * 80D, angle = random.nextDouble() * Math.PI * 2D;
        int x = Mth.floor(player.x + Math.cos(angle) * radius),
                z = Mth.floor(player.z + Math.sin(angle) * radius);
        if (!level.hasChunk(x >> 4, z >> 4)) return;
        BlockPos position =
                new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        if (level.getBlockState(position.below()).isSolid() && inBiome(level, position)) {
            var actor = new NullActor(level, new Vec3(x + .5D, position.getY(), z + .5D));
            ACTORS.add(actor);
            if (manager != null) manager.effects().queueAdd(actor);
        }
    }

    public static NullFrame[] prepare(float partialTick) {
        var client = Minecraft.getInstance();
        if (client.level != level) {
            clear();
            level = client.level;
        }
        if (level == null || client.player == null) return new NullFrame[0];
        VisualizationManager next = VisualizationManager.get(level);
        if (next != manager) {
            if (manager != null) for (var actor : ACTORS) manager.effects().queueRemove(actor);
            manager = next;
            if (manager != null) for (var actor : ACTORS) manager.effects().queueAdd(actor);
        }
        NullFrame[] frames = new NullFrame[ACTORS.size()];
        for (int i = 0; i < frames.length; i++) {
            var actor = ACTORS.get(i);
            frames[i] =
                    actor.frame = actor.prepare(client.player.position(), partialTick, generation);
        }
        return manager == null ? frames : new NullFrame[0];
    }

    public static void requestScreenshot(boolean control) {
        retireActors();
        screenshotPending = true;
        screenshotControl = control;
    }

    public static void afterFrame() {
        if (!screenshotPending) return;
        screenshotPending = false;
        Screenshot.grab(Minecraft.getInstance(), screenshotControl);
    }
}
