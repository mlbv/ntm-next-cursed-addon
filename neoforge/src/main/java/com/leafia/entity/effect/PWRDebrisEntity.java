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
import com.hbm.inventory.material.MaterialShape;
import com.hbm.inventory.material.Materials;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.items.MaterialShapeRoster;
import com.hbm.items.ModItems;
import com.leafia.blockentity.machine.pwr.PWRDebrisClassification;
import com.leafia.blockentity.machine.pwr.PWRDebrisCollapses;
import com.leafia.blockentity.machine.pwr.PWRDebrisKind;
import com.leafia.blockentity.machine.pwr.PWRDebrisRay;
import com.leafia.entity.CursedEntities;
import com.leafia.items.machine.PWRDebrisItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoveSimulationType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class PWRDebrisEntity extends Entity {
    private static final EntityDataAccessor<Integer>
            KIND = SynchedEntityData.defineId(PWRDebrisEntity.class, EntityDataSerializers.INT),
            FLAMMABILITY =
                    SynchedEntityData.defineId(PWRDebrisEntity.class, EntityDataSerializers.INT),
            COMBUSTION =
                    SynchedEntityData.defineId(PWRDebrisEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockState> ORIGINAL =
            SynchedEntityData.defineId(PWRDebrisEntity.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Boolean> EXTINGUISHED =
            SynchedEntityData.defineId(PWRDebrisEntity.class, EntityDataSerializers.BOOLEAN);

    @FunctionalInterface
    public interface ClientEffects {
        void emit(
                PWRDebrisEntity debris,
                int flammability,
                boolean burning,
                boolean justExtinguished,
                RandomSource random);
    }

    public static ClientEffects CLIENT_EFFECTS =
            (debris, flammability, burning, justExtinguished, random) -> {
                throw new IllegalStateException("PWR debris client effects not installed");
            };
    public float rot, lastRot;
    private boolean wasExtinguished = true;

    public PWRDebrisEntity(EntityType<? extends PWRDebrisEntity> type, Level level) {
        super(type, level);
        rot = lastRot = random.nextFloat() * 360;
    }

    public PWRDebrisEntity(Level level, double x, double y, double z, BlockState original) {
        this(CursedEntities.ENTITY_LWR_DEBRIS.get(), level);
        setPos(x, y, z);
        entityData.set(ORIGINAL, original);
        setKind(PWRDebrisClassification.choose(original, level.getRandom()));
        var position = BlockPos.containing(x, y, z);
        int encouragement = original.getFireSpreadSpeed(level, position, Direction.UP),
                flammability = original.getFlammability(level, position, Direction.UP);
        if (encouragement > 0)
            entityData.set(
                    FLAMMABILITY, (int) Math.max(Math.pow(300 - flammability - 190, 3), 600));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(KIND, 0);
        builder.define(ORIGINAL, Blocks.TNT.defaultBlockState());
        builder.define(FLAMMABILITY, 0);
        builder.define(COMBUSTION, 0);
        builder.define(EXTINGUISHED, false);
    }

    public PWRDebrisKind kind() {
        return PWRDebrisKind.values()[entityData.get(KIND)];
    }

    public void setKind(PWRDebrisKind kind) {
        entityData.set(KIND, kind.ordinal());
        refreshDimensions();
    }

    public BlockState original() {
        return entityData.get(ORIGINAL);
    }

    public int flammability() {
        return entityData.get(FLAMMABILITY);
    }

    public int combustion() {
        return entityData.get(COMBUSTION);
    }

    public boolean extinguished() {
        return entityData.get(EXTINGUISHED);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (accessor == KIND) refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return switch (kind()) {
            case BLANK, CONCRETE, SHRAPNEL -> EntityDimensions.scalable(.5F, .5F);
            case GRAPHITE -> EntityDimensions.scalable(.25F, .25F);
            default -> EntityDimensions.scalable(1, 1);
        };
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isOnFire() {
        return flammability() > 0 && combustion() < flammability() && !extinguished();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128 * 128;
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
        int limit = flammability(), consumed = combustion();
        boolean extinguished = extinguished();
        if (!level().isClientSide()) {
            if (limit > 0 && consumed < limit && !extinguished) {
                if (random.nextInt(10) > 0) entityData.set(COMBUSTION, consumed + 1);
                BlockState current = PWRDebrisRay.state((ServerLevel) level(), blockPosition());
                if (current != null && current.getFluidState().is(Fluids.WATER)) {
                    entityData.set(EXTINGUISHED, true);
                    level().playSound(
                                    null,
                                    blockPosition(),
                                    SoundEvents.GENERIC_EXTINGUISH_FIRE,
                                    SoundSource.BLOCKS,
                                    1,
                                    1);
                }
            }
            Vec3 velocity = getDeltaMovement();
            if (velocity.y > 0) {
                var hit =
                        PWRDebrisRay.clip(
                                (ServerLevel) level(),
                                new ClipContext(
                                        position(),
                                        position().add(velocity.scale(2)),
                                        ClipContext.Block.COLLIDER,
                                        ClipContext.Fluid.NONE,
                                        this));
                if (hit != null && hit.getType() == HitResult.Type.BLOCK) {
                    var at = hit.getBlockPos();
                    for (int x = -1; x <= 1; x++)
                        for (int y = -1; y <= 1; y++)
                            for (int z = -1; z <= 1; z++) {
                                int distance = Math.abs(x) + Math.abs(y) + Math.abs(z);
                                if (distance <= 1 || random.nextInt(distance) == 0) {
                                    var target = at.offset(x, y, z);
                                    PWRDebrisCollapses.impact(
                                            (ServerLevel) level(), target, velocity);
                                }
                            }
                    discard();
                    return;
                }
            }
            if (!MachineData.RBMK_PERMANENT_SCRAP.get() && tickCount > 12000 + getId() % 50) {
                discard();
                return;
            }
        } else {
            CLIENT_EFFECTS.emit(this, limit, isOnFire(), extinguished && !wasExtinguished, random);
            wasExtinguished = extinguished;
        }
        lastRot = rot;
        Vec3 before = getDeltaMovement().add(0, -.04, 0);
        setDeltaMovement(before);
        move(MoverType.SELF, before);
        Vec3 after = getDeltaMovement();
        double x = before.x != after.x ? -before.x * .75 : after.x,
                y = before.y != after.y ? 0 : after.y,
                z = before.z != after.z ? -before.z * .75 : after.z;
        if (onGround()) {
            x *= .85;
            z *= .85;
            y *= -.5;
        } else {
            rot += 10;
            if (rot >= 360) {
                rot -= 360;
                lastRot -= 360;
            }
        }
        setDeltaMovement(x, y, z);
    }

    public ItemStack pickup() {
        return switch (kind()) {
            case CONTROL_FRAME -> new ItemStack(ModItems.DEBRIS_METAL.get(), 3);
            case CONTROL_ROD ->
                    random.nextInt(20) == 0
                            ? new ItemStack(
                                    MaterialShapeRoster.require(
                                            MaterialShape.NUGGET, Materials.LEAD_209))
                            : new ItemStack(
                                    MaterialShapeRoster.require(
                                            MaterialShape.NUGGET, Materials.LEAD),
                                    4);
            case GRAPHITE -> new ItemStack(ModItems.DEBRIS_GRAPHITE.get());
            case CHANNEL_1X ->
                    new ItemStack(
                            MaterialShapeRoster.require(MaterialShape.PLATE, Materials.STEEL));
            case CHANNEL_3X ->
                    new ItemStack(
                            MaterialShapeRoster.require(MaterialShape.PIPE, Materials.STEEL), 2);
            default -> {
                var recipe = ShredderRecipes.getRecipe(new ItemStack(original().getBlock()));
                yield recipe == null
                        ? PWRDebrisItems.fragment(kind(), original())
                        : recipe.output().copy();
            }
        };
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (!level().isClientSide() && isAlive()) {
            ItemStack output = pickup();
            discard();
            player.getInventory().placeItemBackInInventory(output, Prediction.SERVER_ONLY);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("kind", kind().ordinal());
        output.store("original", BlockState.CODEC, original());
        output.putInt("flammability", flammability());
        output.putInt("combustion", combustion());
        output.putBoolean("extinguished", extinguished());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        setKind(PWRDebrisKind.values()[input.getIntOr("kind", 0)]);
        entityData.set(
                ORIGINAL,
                input.read("original", BlockState.CODEC).orElse(Blocks.TNT.defaultBlockState()));
        entityData.set(FLAMMABILITY, input.getIntOr("flammability", 0));
        entityData.set(COMBUSTION, input.getIntOr("combustion", 0));
        entityData.set(EXTINGUISHED, input.getBooleanOr("extinguished", false));
    }
}
