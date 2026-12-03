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

package com.leafia.client.particle;

import com.hbm.blockentity.machine.rbmk.RBMKBaseBlockEntity;
import com.hbm.capability.Binding;
import com.hbm.capability.ForeignBridges;
import com.hbm.client.particle.VisualParticle;
import com.hbm.util.GameTime;
import com.leafia.client.RBMKJumpEffects;
import com.leafia.client.render.RBMKJumpBlockMeshes;
import dev.engine_room.flywheel.api.visual.EffectVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public final class RBMKJumpBodyParticle extends Particle implements VisualParticle, Binding {
    public static final ParticleRenderType GROUP =
            new ParticleRenderType("leafia:rbmk_jump_body", "LRB");

    public record Geometry(
            RBMKJumpBlockMeshes.Geometry core,
            RBMKJumpBlockMeshes.Geometry top,
            long[] dependencies) {}

    public final RBMKBaseBlockEntity owner;
    public final BlockPos core, top, above;
    private final BlockState coreState, topState;
    private final long born;
    private long sampled;
    private double previous, current;
    private boolean jumped;
    private volatile Geometry geometry;
    private @Nullable VisualizationManager manager;

    public RBMKJumpBodyParticle(ClientLevel level, RBMKBaseBlockEntity owner) {
        super(
                level,
                owner.getBlockPos().getX(),
                owner.getBlockPos().getY(),
                owner.getBlockPos().getZ());
        this.owner = owner;
        core = owner.getBlockPos();
        var cursor = core;
        coreState = owner.getBlockState();
        while (level.getBlockState(cursor.above()).getBlock() == coreState.getBlock())
            cursor = cursor.above();
        top = cursor;
        above = top.above();
        topState = level.getBlockState(top);
        born = sampled = GameTime.ticks();
        current = previous = rawHeight();
        hasPhysics = false;
        rebuild();
        ForeignBridges.of(owner).bind(this);
    }

    public Geometry geometry() {
        return geometry;
    }

    public double rawHeight() {
        return ((com.leafia.blockentity.machine.rbmk.CursedRBMKMotion) (owner)).cursed$jumpHeight();
    }

    public double height(float partial) {
        return Mth.lerp(partial, previous, rawHeight());
    }

    public void rebuild() {
        var dependencies = new LongOpenHashSet();
        dependencies.add(core.asLong());
        dependencies.add(top.asLong());
        var a = RBMKJumpBlockMeshes.bake(level, above, coreState, dependencies);
        var b = RBMKJumpBlockMeshes.bake(level, above, topState, dependencies);
        var sorted = dependencies.toLongArray();
        Arrays.sort(sorted);
        geometry = new Geometry(a, b, sorted);
    }

    public boolean depends(BlockPos position) {
        return Arrays.binarySearch(geometry.dependencies(), position.asLong()) >= 0;
    }

    @Override
    public void tick() {
        long now = GameTime.ticks();
        if (now == sampled) return;
        sampled = now;
        previous = current;
        current = rawHeight();
        if (current > 0) jumped = true;
        if (current == 0 && previous == 0 && (jumped || now - born >= 60)) remove();
    }

    @Override
    public void remove() {
        super.remove();
        removeVisual();
        RBMKJumpEffects.retire(this);
        ForeignBridges.of(owner).unbind(this);
    }

    @Override
    public void sever() {
        remove();
    }

    @Override
    public void rearm(BlockEntity be) {}

    @Override
    public ParticleRenderType getGroup() {
        return GROUP;
    }

    @Override
    public ClientLevel level() {
        return level;
    }

    @Override
    public @Nullable VisualizationManager visualManager() {
        return manager;
    }

    @Override
    public void visualManager(@Nullable VisualizationManager value) {
        manager = value;
    }

    @Override
    public EffectVisual<?> visualize(VisualizationContext context, float partial) {
        return new RBMKJumpBodyVisual(context, this, partial);
    }
}
