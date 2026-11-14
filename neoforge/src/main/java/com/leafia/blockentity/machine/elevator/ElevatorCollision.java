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

package com.leafia.blockentity.machine.elevator;

import com.leafia.entity.logic.ElevatorCabinEntity;
import com.leafia.entity.logic.ElevatorWeightEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4d;
import org.joml.Vector3d;

public final class ElevatorCollision {
    private ElevatorCollision() {}

    public static List<AABB> localParts(ElevatorCabinEntity cabin) {
        long key = Integer.toUnsignedLong(Float.floatToRawIntBits(cabin.getYRot())) << 17;
        if (cabin.innerDoor() > 0) key |= 1L << 12;
        for (int side = 0; side < 4; side++) {
            var style = cabin.style(side + 2);
            key |= (long) (style == null ? 0 : style.ordinal() + 1) << (side * 3);
            if (cabin.hasExteriorDoor(side)) key |= 1L << (13 + side);
        }
        if (key != cabin.collisionKey) {
            cabin.collisionParts = build(cabin);
            cabin.collisionKey = key;
        }
        return cabin.collisionParts;
    }

    private static List<AABB> build(ElevatorCabinEntity cabin) {
        var result = new ArrayList<AABB>();
        var rotation = new Matrix4d().rotationY(Math.toRadians(-cabin.getYRot()));
        result.add(
                posed(rotation, new AABB(-15 / 16D, -3 / 16D, -15 / 16D, 15 / 16D, 0, 15 / 16D)));
        result.add(
                posed(
                        rotation,
                        new AABB(-15 / 16D, 36 / 16D, -15 / 16D, 15 / 16D, 39 / 16D, 15 / 16D)));
        for (int side = 0; side < 4; side++) {
            var style = cabin.style(side + 2);
            if (style == null) continue;
            var pose = new Matrix4d(rotation).rotateY(Math.toRadians(side * 90));
            if (!style.door())
                result.add(
                        posed(
                                pose,
                                new AABB(-15 / 16D, 0, -19 / 16D, 15 / 16D, 36 / 16D, -15 / 16D)));
            else {
                if (!cabin.hasExteriorDoor(side) || cabin.innerDoor() <= 0)
                    result.add(
                            posed(
                                    pose,
                                    new AABB(
                                            -7 / 16D, 0, -20 / 16D, 7 / 16D, 32 / 16D, -19 / 16D)));
                result.add(
                        posed(
                                pose,
                                new AABB(-15 / 16D, 0, -19 / 16D, -7 / 16D, 36 / 16D, -15 / 16D)));
                result.add(
                        posed(
                                pose,
                                new AABB(7 / 16D, 0, -19 / 16D, 15 / 16D, 36 / 16D, -15 / 16D)));
                result.add(
                        posed(
                                pose,
                                new AABB(
                                        -7 / 16D, 32 / 16D, -19 / 16D, 7 / 16D, 36 / 16D,
                                        -15 / 16D)));
            }
        }
        return List.copyOf(result);
    }

    private static AABB posed(Matrix4d matrix, AABB source) {
        double minX = Double.POSITIVE_INFINITY,
                minY = minX,
                minZ = minX,
                maxX = Double.NEGATIVE_INFINITY,
                maxY = maxX,
                maxZ = maxX;
        var point = new Vector3d();
        for (int corner = 0; corner < 8; corner++) {
            matrix.transformPosition(
                    (corner & 1) == 0 ? source.minX : source.maxX,
                    (corner & 2) == 0 ? source.minY : source.maxY,
                    (corner & 4) == 0 ? source.minZ : source.maxZ,
                    point);
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            minZ = Math.min(minZ, point.z);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
            maxZ = Math.max(maxZ, point.z);
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static List<VoxelShape> shapes(ElevatorCabinEntity cabin, AABB area) {
        var result = new ArrayList<VoxelShape>();
        for (var part : localParts(cabin)) {
            var at = part.move(cabin.position());
            if (at.intersects(area)) result.add(Shapes.create(at));
        }
        return result;
    }

    public static Vec3 sweep(ElevatorCabinEntity cabin, Vec3 movement) {
        var parts = localParts(cabin);
        var colliders =
                Entity.collectAllColliders(
                        cabin, cabin.level(), cabin.bodyBounds().expandTowards(movement));
        Vec3 resolved = Vec3.ZERO;
        for (var axis : Direction.axisStepOrder(movement)) {
            double amount = movement.get(axis);
            if (amount == 0) continue;
            for (var part : parts)
                amount =
                        Shapes.collide(
                                axis,
                                part.move(cabin.position()).move(resolved),
                                colliders,
                                amount);
            resolved = resolved.with(axis, amount);
        }
        return resolved;
    }

    public static void carry(ElevatorCabinEntity cabin, Vec3 before, Vec3 movement) {
        var area =
                new AABB(
                                before.x - 1.5,
                                before.y - .2,
                                before.z - 1.5,
                                before.x + 1.5,
                                before.y + 2.5,
                                before.z + 1.5)
                        .expandTowards(movement);
        for (var entity : cabin.level().getEntities(cabin, area))
            carryOne(cabin, entity, before, movement);
    }

    public static void carryLocal(ElevatorCabinEntity cabin, Vec3 before, Vec3 movement) {
        for (var player : cabin.level().players())
            if (player.isLocalPlayer()) carryOne(cabin, player, before, movement);
    }

    private static void carryOne(
            ElevatorCabinEntity cabin, Entity entity, Vec3 before, Vec3 movement) {
        if (entity.isSpectator()
                || entity.isPassengerOfSameVehicle(cabin)
                || entity instanceof ElevatorCabinEntity
                || entity instanceof ElevatorWeightEntity) return;
        var box = entity.getBoundingBox();
        if (box.maxY <= before.y
                || box.minY < before.y - Math.max(.01, -movement.y * 4)
                || box.minY > before.y + 2.5) return;
        if (box.maxX <= before.x - 15 / 16D
                || box.minX >= before.x + 15 / 16D
                || box.maxZ <= before.z - 15 / 16D
                || box.minZ >= before.z + 15 / 16D) return;
        entity.fallDistance = 0;
        if (movement.lengthSqr() != 0) {
            entity.move(MoverType.SHULKER, movement);
            if (entity.getY() < cabin.getY() && entity.getBoundingBox().maxY > cabin.getY())
                entity.move(MoverType.SHULKER, new Vec3(0, cabin.getY() - entity.getY(), 0));
        }
    }

    public static int buttonAt(ElevatorCabinEntity cabin, Player player) {
        Vec3 start = player.getEyePosition().subtract(cabin.position()),
                end = start.add(player.getLookAngle().scale(player.entityInteractionRange()));
        double closest = Double.POSITIVE_INFINITY;
        int chosen = -1;
        for (int side = 0; side < 4; side++) {
            var style = cabin.style(side + 2);
            if (style == null || !style.door()) continue;
            float angle = (float) Math.toRadians(cabin.getYRot() - side * 90);
            var localStart = start.yRot(angle);
            var localEnd = end.yRot(angle);
            for (int index = 0; index < cabin.buttons().size(); index++) {
                var button = cabin.buttons().get(index);
                double
                        x =
                                (-11
                                                + button.x()
                                                + (button.kind() == ElevatorButton.Kind.FIRE
                                                        ? -.5
                                                        : .5))
                                        / 16D,
                        y = button.y() / 16D,
                        z = -.9365;
                var hit =
                        new AABB(x - 1 / 32D, y, z - 1 / 32D, x + 1 / 32D, y + 1 / 16D, z + 1 / 32D)
                                .clip(localStart, localEnd);
                if (hit.isPresent()) {
                    double distance = hit.get().distanceToSqr(localStart);
                    if (distance < closest) {
                        closest = distance;
                        chosen = index;
                    }
                }
            }
        }
        return chosen;
    }
}
