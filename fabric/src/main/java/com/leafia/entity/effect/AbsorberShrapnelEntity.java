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

package com.leafia.entity.effect;

import com.hbm.data.MachineData;
import com.leafia.items.CursedItems;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public final class AbsorberShrapnelEntity extends Entity {
    public enum Kind {
        CABLE,
        CORE,
        CORNER,
        FRONT,
        BEAM
    }

    private static final EntityDataAccessor<Integer> KIND =
            SynchedEntityData.defineId(AbsorberShrapnelEntity.class, EntityDataSerializers.INT);
    public float rotation, lastRotation;

    public AbsorberShrapnelEntity(EntityType<? extends AbsorberShrapnelEntity> type, Level level) {
        super(type, level);
        rotation = lastRotation = random.nextFloat() * 360;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, 0);
    }

    public Kind kind() {
        return Kind.values()[entityData.get(KIND)];
    }

    public void kind(Kind kind) {
        entityData.set(KIND, kind.ordinal());
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double squared) {
        return squared < 128 * 128;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    public MoveSimulationType getMoveSimulationType() {
        return MoveSimulationType.SERVER_AND_CLIENT;
    }

    @Override
    public void tick() {
        if (!level().isClientSide()
                && !MachineData.RBMK_PERMANENT_SCRAP.get()
                && tickCount > 24 * 3600 * 20 + getId() % 50) {
            discard();
            return;
        }
        Vec3 before = getDeltaMovement().add(0, -.04, 0);
        setDeltaMovement(before);
        move(MoverType.SELF, before);
        Vec3 moved = getDeltaMovement();
        double vx = before.x != moved.x ? -before.x * .75 : before.x,
                vy = before.y != moved.y ? 0 : before.y,
                vz = before.z != moved.z ? -before.z * .75 : before.z;
        lastRotation = rotation;
        if (onGround()) {
            vx *= .85;
            vz *= .85;
            vy *= -.5;
        } else {
            rotation += 10;
            if (rotation >= 360) {
                rotation -= 360;
                lastRotation -= 360;
            }
        }
        setDeltaMovement(vx, vy, vz);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (!level().isClientSide() && !isRemoved()) {
            ItemStack stack = new ItemStack(CursedItems.dfcShrapnelItem(kind()));
            discard();
            player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        out.putInt("kind", entityData.get(KIND));
        out.putInt("age", tickCount);
        out.putFloat("rotation", rotation);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        int kind = in.getIntOr("kind", 0);
        if (kind < 0 || kind >= Kind.values().length)
            throw new IllegalArgumentException("Invalid saved absorber shrapnel kind");
        entityData.set(KIND, kind);
        tickCount = in.getIntOr("age", 0);
        rotation = lastRotation = in.getFloatOr("rotation", 0);
    }
}
