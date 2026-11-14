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

import com.hbm.entity.effect.CloudFleijaRainbowEntity;
import com.leafia.client.render.DfcClientEffects;
import com.leafia.data.CursedExplosionData;
import com.leafia.entity.effect.DfcRainbowCloud;
import com.leafia.entity.effect.FolkvangrEntity;
import com.leafia.packet.DfcCloudStatePayload;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value = CloudFleijaRainbowEntity.class, remap = false)
public abstract class MixinEntityCloudFleijaRainbow extends Entity implements DfcRainbowCloud {
    @Unique private float leafia$rate = 1;
    @Unique private boolean leafia$finished, leafia$anti;
    @Unique private int leafia$effectsTicks;
    @Unique private final RandomSource leafia$renderRandom = RandomSource.create();
    @Unique private long leafia$renderTick = Long.MIN_VALUE;
    @Unique
    private int leafia$renderColor0,
            leafia$renderColor1,
            leafia$renderColor2,
            leafia$renderColor3,
            leafia$renderColor4;
    @Shadow public float scale;

    @Shadow
    public abstract int getMaxAge();

    @Shadow
    public abstract void setMaxAge(int radius);

    @Unique private @Nullable FolkvangrEntity leafia$bound;
    @Unique private @Nullable UUID leafia$owner;
    @Unique private int leafia$finishTimer;

    protected MixinEntityCloudFleijaRainbow(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public synchronized int dfc$renderColor(long tick, int layer) {
        if (leafia$renderTick != tick) {
            var random = leafia$renderRandom;
            leafia$renderColor0 = leafia$color(random);
            leafia$renderColor1 = leafia$color(random);
            leafia$renderColor2 = leafia$color(random);
            leafia$renderColor3 = leafia$color(random);
            leafia$renderColor4 = leafia$color(random);
            leafia$renderTick = tick;
        }
        return switch (layer) {
            case 0 -> leafia$renderColor0;
            case 1 -> leafia$renderColor1;
            case 2 -> leafia$renderColor2;
            case 3 -> leafia$renderColor3;
            case 4 -> leafia$renderColor4;
            default ->
                    throw new IllegalArgumentException(
                            "Rainbow shell index outside 0..4: " + layer);
        };
    }

    @Unique
    private static int leafia$color(RandomSource random) {
        return ARGB.color(255, random.nextInt(256), random.nextInt(256), random.nextInt(256));
    }

    @Override
    public float dfc$tickrate() {
        return leafia$rate;
    }

    @Override
    public int dfc$finishTicks() {
        return leafia$finishTimer;
    }

    @Override
    public int dfc$effectsTicks() {
        return leafia$effectsTicks;
    }

    @Override
    public void dfc$effectsTicks(int value) {
        leafia$effectsTicks = value;
    }

    @Override
    public float dfc$scale() {
        return scale;
    }

    @Override
    public void dfc$scale(float value) {
        scale = value;
    }

    @Override
    public int dfc$radius() {
        return getMaxAge();
    }

    @Override
    public boolean dfc$finished() {
        return leafia$finished;
    }

    @Override
    public boolean dfc$antischrab() {
        return leafia$anti;
    }

    @Override
    public void dfc$antischrab(boolean value) {
        if (leafia$anti != value) {
            leafia$anti = value;
            if (!level().isClientSide()) DfcCloudStatePayload.update(this);
        }
    }

    @Override
    public @Nullable FolkvangrEntity dfc$bound() {
        return leafia$bound;
    }

    @Override
    public void dfc$bind(FolkvangrEntity value) {
        if (leafia$bound != null && leafia$bound != value)
            throw new IllegalStateException("Folkvangr cloud has two owners");
        leafia$bound = value;
        leafia$owner = value.getUUID();
    }

    @Override
    public void dfc$applyState(
            float nextScale, float rate, int finishTicks, boolean finished, boolean anti) {
        scale = nextScale;
        leafia$rate = rate;
        leafia$finishTimer = finishTicks;
        leafia$finished = finished;
        leafia$anti = anti;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        DfcCloudStatePayload.sendInitial(this, player);
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void leafia$tick(CallbackInfo callback) {
        callback.cancel();
        super.tick();
        if (level().isClientSide()) {
            DfcClientEffects.cloudTick(this);
            return;
        }
        if (!CursedExplosionData.allowsDestruction(level())) {
            discard();
            return;
        }
        if (leafia$bound == null && leafia$owner != null && level() instanceof ServerLevel server) {
            Entity owner = server.getEntity(leafia$owner);
            if (owner != null) ((FolkvangrEntity) owner).restoreCloud(this);
        }
        if (scale >= getMaxAge()) {
            leafia$finished = true;
            if (++leafia$finishTimer > (int) Math.ceil(10 + Math.sqrt(getMaxAge())) + 10) discard();
        } else if (level() instanceof ServerLevel server) {
            var lightning = EntityTypes.LIGHTNING_BOLT.create(server, EntitySpawnReason.TRIGGERED);
            if (lightning != null) {
                lightning.snapTo(getX(), getY() + 200, getZ());
                lightning.setVisualOnly(true);
                server.addFreshEntity(lightning);
            }
        }
        leafia$rate =
                leafia$bound == null && leafia$owner == null
                        ? 1
                        : (float) FolkvangrEntity.preferredSpeed((int) Math.ceil(scale / 16D));
        scale += leafia$rate;
        DfcCloudStatePayload.update(this);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void leafia$load(ValueInput in, CallbackInfo callback) {
        leafia$bound = null;
        leafia$owner = in.read("leafia_owner", UUIDUtil.CODEC).orElse(null);
        setMaxAge(in.getIntOr("leafia_radius", 0));
        leafia$rate = in.getFloatOr("leafia_rate", 1);
        scale = in.getFloatOr("leafia_scale", 0);
        leafia$finishTimer = in.getIntOr("leafia_finish", 0);
        leafia$finished = in.getBooleanOr("leafia_finished", false);
        leafia$anti = in.getBooleanOr("leafia_anti", false);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void leafia$save(ValueOutput out, CallbackInfo callback) {
        if (leafia$owner != null) out.store("leafia_owner", UUIDUtil.CODEC, leafia$owner);
        out.putInt("leafia_radius", getMaxAge());
        out.putFloat("leafia_rate", leafia$rate);
        out.putFloat("leafia_scale", scale);
        out.putInt("leafia_finish", leafia$finishTimer);
        out.putBoolean("leafia_finished", leafia$finished);
        out.putBoolean("leafia_anti", leafia$anti);
    }
}
