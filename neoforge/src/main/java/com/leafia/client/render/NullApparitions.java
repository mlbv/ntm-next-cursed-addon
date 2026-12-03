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
import com.leafia.client.CursedClientLevel;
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
import org.jspecify.annotations.Nullable;

public final class NullApparitions {
    public static final class LevelState {
        private final ArrayList<NullActor> actors = new ArrayList<>();
        private @Nullable VisualizationManager manager;
        private long lastTick = Long.MIN_VALUE;
    }

    private static volatile long generation;
    private static boolean screenshotPending, screenshotControl;

    private NullApparitions() {}

    public static long generation() {
        return generation;
    }

    public static List<NullActor> actors() {
        return List.copyOf(state(Minecraft.getInstance().level).actors);
    }

    public static boolean inBiome(ClientLevel world, BlockPos position) {
        return CursedWorldClientConfig.schizoMode()
                || world.getBiome(position).is(CursedBiomes.DIGAMMA_CRATER);
    }

    private static LevelState state(ClientLevel level) {
        return CursedClientLevel.of(level).leafia$apparitions();
    }

    private static void retireActors(LevelState state) {
        generation++;
        for (NullActor actor : state.actors) {
            actor.alive = false;
            if (state.manager != null) state.manager.effects().queueRemove(actor);
        }
        state.actors.clear();
    }

    public static void tick() {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null || client.player == null || client.isPaused()) return;
        var state = state(level);
        if (GameTime.ticks() == state.lastTick) return;
        state.lastTick = GameTime.ticks();
        Vec3 player = client.player.position();
        boolean playerInBiome = inBiome(level, client.player.blockPosition());
        for (var iterator = state.actors.iterator(); iterator.hasNext(); ) {
            NullActor actor = iterator.next();
            actor.tick(player, client.player.getEyeY());
            double distance = player.distanceTo(actor.position);
            if (!playerInBiome
                    || !inBiome(level, BlockPos.containing(actor.position))
                    || distance < 20
                    || distance > 200) {
                actor.alive = false;
                if (state.manager != null) state.manager.effects().queueRemove(actor);
                iterator.remove();
            }
        }
        if (state.actors.size() >= 20 || client.isPaused() || screenshotPending || !playerInBiome)
            return;
        var random = level.getRandom();
        double radius = 60D + random.nextDouble() * 80D, angle = random.nextDouble() * Math.PI * 2D;
        int x = Mth.floor(player.x + Math.cos(angle) * radius),
                z = Mth.floor(player.z + Math.sin(angle) * radius);
        if (!level.hasChunk(x >> 4, z >> 4)) return;
        BlockPos position =
                new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        if (level.getBlockState(position.below()).isSolid() && inBiome(level, position)) {
            var actor = new NullActor(level, new Vec3(x + .5D, position.getY(), z + .5D));
            state.actors.add(actor);
            if (state.manager != null) state.manager.effects().queueAdd(actor);
        }
    }

    public static NullFrame[] prepare(float partialTick) {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null || client.player == null) return new NullFrame[0];
        var state = state(level);
        VisualizationManager next = VisualizationManager.get(level);
        if (next != state.manager) {
            if (state.manager != null)
                for (var actor : state.actors) state.manager.effects().queueRemove(actor);
            state.manager = next;
            if (next != null) for (var actor : state.actors) next.effects().queueAdd(actor);
        }
        NullFrame[] frames = new NullFrame[state.actors.size()];
        for (int i = 0; i < frames.length; i++) {
            var actor = state.actors.get(i);
            frames[i] =
                    actor.frame = actor.prepare(client.player.position(), partialTick, generation);
        }
        return state.manager == null ? frames : new NullFrame[0];
    }

    public static void requestScreenshot(boolean control) {
        var level = Minecraft.getInstance().level;
        if (level != null) retireActors(state(level));
        screenshotPending = true;
        screenshotControl = control;
    }

    public static void afterFrame() {
        if (!screenshotPending) return;
        screenshotPending = false;
        Screenshot.grab(Minecraft.getInstance(), screenshotControl);
    }
}
