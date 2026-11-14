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

import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.blockentity.machine.*;
import com.hbm.blockentity.machine.dfc.*;
import com.leafia.blockentity.machine.dfc.CoreExchangerBlockEntity;
import com.leafia.blockentity.machine.dfc.CorePulserBlockEntity;
import com.leafia.blockentity.machine.dfc.CreativeEmitterBlockEntity;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.blockentity.machine.dfc.ReinforcedAbsorberBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class DfcModelParts {
    public enum Kind {
        EMITTER("booster", "core_emitter", true),
        RECEIVER("absorber", "core_receiver", true),
        INJECTOR("injector", "core_injector", true),
        STABILIZER("stabilizer", "test_texture64", true),
        REINFORCED("reinforced", "core_receiver", false),
        EXCHANGER("exchanger", "core_exchanger", false),
        CREATIVE("booster", "core_cemitter", false),
        PULSER("pulser", "core_pulser", false);
        public final Identifier mesh, texture;
        public final boolean baseline;

        Kind(String mesh, String texture, boolean baseline) {
            this.mesh = Identifier.parse("leafia:models/leafia/dfc_rotatable/" + mesh + ".obj");
            this.texture = Identifier.parse("leafia:models/leafia/dfc/" + texture);
            this.baseline = baseline;
        }

        public Identifier textureFile() {
            return Identifier.fromNamespaceAndPath(
                    texture.getNamespace(), "textures/" + texture.getPath() + ".png");
        }
    }

    public record Part(String name, Matrix4f pose) {}

    private DfcModelParts() {}

    public static Kind kind(MachineBlockEntity entity) {
        if (entity instanceof CreativeEmitterBlockEntity) return Kind.CREATIVE;
        if (entity instanceof ReinforcedAbsorberBlockEntity) return Kind.REINFORCED;
        if (entity instanceof DfcEmitterBlockEntity) return Kind.EMITTER;
        if (entity instanceof DfcReceiverBlockEntity) return Kind.RECEIVER;
        if (entity instanceof DfcInjectorBlockEntity) return Kind.INJECTOR;
        if (entity instanceof DfcStabilizerBlockEntity) return Kind.STABILIZER;
        if (entity instanceof CoreExchangerBlockEntity) return Kind.EXCHANGER;
        if (entity instanceof CorePulserBlockEntity) return Kind.PULSER;
        throw new IllegalArgumentException("Unknown DFC component " + entity.getType());
    }

    public static Matrix4f aimed(BlockPos origin, BlockPos target) {
        return new Matrix4f()
                .translation(.5F, .5F, .5F)
                .rotateY((float) (DfcAiming.yaw(origin, target) * Math.PI / 180))
                .rotateX((float) (DfcAiming.pitch(origin, target) * Math.PI / 180));
    }

    public static Matrix4f face(Direction face) {
        var pose = new Matrix4f().translation(.5F, .5F, .5F);
        if (face == Direction.UP) pose.rotateX(Mth.HALF_PI);
        else if (face == Direction.DOWN) pose.rotateX(-Mth.HALF_PI);
        else pose.rotateY(90 * (2 - face.get2DDataValue()) * Mth.DEG_TO_RAD);
        return pose;
    }

    public static List<Part> staticParts(Kind kind, BlockPos origin, BlockPos target) {
        var parts = new ArrayList<Part>();
        parts.add(new Part("Core", aimed(origin, target)));
        Vec3 unit = DfcAiming.direction(origin, target);
        double largest = Math.max(Math.abs(unit.x), Math.max(Math.abs(unit.y), Math.abs(unit.z)));
        for (Direction face : Direction.VALUES) {
            var pose = face(face);
            if (!DfcAiming.opensFace(face.getOpposite(), unit))
                parts.add(new Part("Frame", new Matrix4f(pose)));
            if (face.getAxis().choose(unit.x, unit.y, unit.z)
                    != largest * face.getAxisDirection().getStep()) continue;
            for (int i = 0; i < 4; i++) {
                Direction check =
                        face == Direction.UP
                                ? Direction.from2DDataValue(Math.floorMod(-i, 4))
                                : face == Direction.DOWN
                                        ? Direction.from2DDataValue(Math.floorMod(2 - i, 4))
                                        : switch (i) {
                                            case 0 -> Direction.UP;
                                            case 1 -> face.getClockWise().getOpposite();
                                            case 2 -> Direction.DOWN;
                                            default -> face.getClockWise();
                                        };
                if (!DfcAiming.opensFace(check, unit)
                        && kind != Kind.EMITTER
                        && kind != Kind.CREATIVE
                        && kind != Kind.EXCHANGER) parts.add(new Part("Arm", new Matrix4f(pose)));
                pose.rotateZ(Mth.HALF_PI);
            }
        }
        return parts;
    }
}
