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
import com.hbm.client.render.RenderTextures;
import com.hbm.inventory.fluid.NTMFluidProperties;
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.dfc.CoreExchangerBlockEntity;
import com.leafia.blockentity.machine.dfc.CorePulserBlockEntity;
import com.leafia.blockentity.machine.dfc.CreativeEmitterBlockEntity;
import com.leafia.blockentity.machine.dfc.DfcAbsorber;
import com.leafia.blockentity.machine.dfc.DfcAiming;
import com.leafia.blockentity.machine.dfc.DfcCore;
import com.leafia.blockentity.machine.dfc.DfcEmitter;
import com.leafia.blockentity.machine.dfc.DfcStabilizer;
import com.leafia.blockentity.machine.dfc.DfcTarget;
import com.leafia.blockentity.machine.dfc.ReinforcedAbsorberBlockEntity;
import com.leafia.items.machine.DfcFocusLenses;
import com.leafia.items.machine.DfcLens;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class DfcComponentSnapshot {
    public enum Material {
        SOLID,
        ADDITIVE,
        GLASS,
        LENS
    }

    public record Draw(
            String part, Matrix4f pose, Identifier texture, int color, Material material) {}

    public record Beam(
            Matrix4f pose,
            Vec3 direction,
            DfcBeamPath.Wave wave,
            int seed,
            int segments,
            float radius,
            int layers,
            float thickness,
            int outer,
            int inner) {}

    public final DfcModelParts.Kind kind;
    public final List<Draw> draws;
    public final List<Beam> beams;
    public final Vec3 flare;

    private DfcComponentSnapshot(
            DfcModelParts.Kind kind, List<Draw> draws, List<Beam> beams, Vec3 flare) {
        this.kind = kind;
        this.draws = List.copyOf(draws);
        this.beams = List.copyOf(beams);
        this.flare = flare;
    }

    public static DfcComponentSnapshot extract(MachineBlockEntity machine, float partial) {
        var kind = DfcModelParts.kind(machine);
        var target = (DfcTarget) machine;
        BlockPos origin = machine.getBlockPos();
        Matrix4f aim = DfcModelParts.aimed(origin, target.dfc$target());
        Identifier sheet = kind.textureFile();
        var draws = new ArrayList<Draw>();
        var beams = new ArrayList<Beam>();
        long time = machine.getLevel().getGameTime();
        Vec3 flare = null;
        DfcChamberBlockEntity core = target.dfc$lastCore();
        double range = core == null ? 0 : Math.sqrt(origin.distSqr(core.getBlockPos()));
        if (machine instanceof ReinforcedAbsorberBlockEntity) {
            float angle = ((DfcAbsorber) machine).dfc$fanAngle();
            draws.add(
                    new Draw(
                            "Fan",
                            new Matrix4f(aim).rotateZ(-(angle + partial * 36) * Mth.DEG_TO_RAD),
                            sheet,
                            -1,
                            Material.SOLID));
        }
        if (machine instanceof DfcStabilizerBlockEntity stabilizer) {
            var state = (DfcStabilizer) machine;
            int index = state.dfc$lensIndex();
            if (index >= 0) {
                var lens = (DfcLens) DfcFocusLenses.item(index);
                Identifier sprite = DfcFocusLenses.texture(index);
                draws.add(new Draw("Lens", new Matrix4f(aim), sprite, -1, Material.LENS));
                if (range > 0 && state.dfc$active()) {
                    int outer = lens.dfc$outerColor(), inner = lens.dfc$innerColor();
                    beam(
                            beams,
                            aim,
                            -range,
                            DfcBeamPath.Wave.STRAIGHT,
                            0,
                            1,
                            0,
                            2,
                            .125F,
                            outer,
                            inner);
                    for (int i = 0; i < 2; i++)
                        beam(
                                beams,
                                aim,
                                -range,
                                DfcBeamPath.Wave.SPIRAL,
                                (int) time * -8 % 360 + i * 180,
                                (int) Math.round(range * 3),
                                .125F,
                                2,
                                .04F,
                                outer,
                                inner);
                }
            }
            draws.add(new Draw("Glass", new Matrix4f(aim), sheet, -1, Material.GLASS));
        }
        if (machine instanceof DfcEmitterBlockEntity emitter) {
            var state = (DfcEmitter) machine;
            var hit = state.dfc$ray();
            boolean active =
                    machine instanceof CreativeEmitterBlockEntity
                            ? emitter.isOn && emitter.prev > 0
                            : state.dfc$active();
            if (hit != null && active) {
                double length = Vec3.atCenterOf(origin).distanceTo(hit.getLocation());
                float width = (float) Math.max(1, Math.log10(emitter.prev) - 6) / 8F;
                int a = machine instanceof CreativeEmitterBlockEntity ? 0x281332 : 0x401500,
                        b = machine instanceof CreativeEmitterBlockEntity ? 0x110165 : 0x5B1D00;
                beam(
                        beams,
                        aim,
                        -length,
                        DfcBeamPath.Wave.STRAIGHT,
                        0,
                        1,
                        0,
                        2,
                        width,
                        a,
                        0x7F7F7F);
                for (int i = 0; i < 2; i++)
                    beam(
                            beams,
                            aim,
                            -length,
                            DfcBeamPath.Wave.RANDOM,
                            (int) time % 1000 + i,
                            (int) (.3F * length / width),
                            width * .75F,
                            2,
                            width * .5F,
                            i == 0 ? a : b,
                            0x7F7F7F);
            }
        }
        if (machine instanceof DfcInjectorBlockEntity injector && range > 0) {
            for (int i = 0; i < 2; i++)
                if (injector.tanks[i].getFill() > 0) {
                    int color = NTMFluidProperties.get(injector.tanks[i].getFluid()).color();
                    beam(
                            beams,
                            aim,
                            -range,
                            DfcBeamPath.Wave.SPIRAL,
                            (int) time * -2 % 360 + i * 180,
                            (int) Math.round(range),
                            .09F,
                            3,
                            .0625F,
                            color,
                            0x7F7F7F);
                }
        }
        if (machine instanceof DfcReceiverBlockEntity && core != null) {
            var state = (DfcAbsorber) machine;
            var producer = (DfcCore) ((java.lang.Object) (core));
            double amount =
                    producer.dfc$absorberCount() == 0
                            ? 0
                            : producer.dfc$expelledPerTick()
                                    * 20
                                    / producer.dfc$absorberCount()
                                    * state.dfc$level();
            amount *= state.dfc$renderMultiplier(GameTime.ticks());
            amount = Math.min(100000, amount);
            int distance = (int) Math.round(range);
            if (amount > 0) {
                float offset = (float) (Math.pow(amount / 1000, .25) - 1);
                var fromCore = new Matrix4f(aim).translate(0, 0, -distance);
                for (int i = 0; i < (int) Math.sqrt(amount / 200) + 1; i++)
                    beam(
                            beams,
                            fromCore,
                            distance - .5,
                            DfcBeamPath.Wave.RANDOM,
                            (int) Math.floorMod(time * 3 + (int) (partial / 7) + i + 33, 1500),
                            distance * (i + 1),
                            .2F + offset * .025F,
                            3,
                            .1F + .0666F * offset,
                            0x5B1D00,
                            0x7F7F7F);
            }
        }
        if (machine instanceof CoreExchangerBlockEntity && range > 0) {
            for (int i = 0; i < 3; i++)
                beam(
                        beams,
                        aim,
                        -range,
                        DfcBeamPath.Wave.SPIRAL,
                        (int) time * (-25 + 10 * i) % 360 + (i == 0 ? 0 : 180),
                        (int) (range * 3),
                        .125F / 1.5F,
                        1,
                        .01F,
                        0x9B4100,
                        0x9B4100);
            beam(
                    beams,
                    aim,
                    -range,
                    DfcBeamPath.Wave.STRAIGHT,
                    0,
                    1,
                    0,
                    1,
                    .01F,
                    0xFFD000,
                    0xFFD000);
        }
        if (machine instanceof CorePulserBlockEntity pulser) {
            DfcCore producer = core == null ? null : (DfcCore) ((java.lang.Object) (core));
            int neon =
                    producer != null && producer.dfc$detonation()
                            ? producer.dfc$detonationTicks() >= 480 ? 0xFFFFFFFF : 0xFFFF0000
                            : 0xFF000000;
            draws.add(
                    new Draw(
                            "Neon", new Matrix4f(aim), RenderTextures.WHITE, neon, Material.SOLID));
            if (pulser.isOn) {
                var outer =
                        new Matrix4f(aim)
                                .rotateZ((float) ((time + partial) * 2 % 360) * Mth.DEG_TO_RAD);
                draws.add(
                        new Draw(
                                "EnergyRingOuter",
                                new Matrix4f(outer),
                                sheet,
                                -1,
                                Material.ADDITIVE));
                draws.add(
                        new Draw(
                                "EnergyRingInner",
                                outer.rotateZ(
                                        (float) ((time + partial) * 3 % 360) * Mth.DEG_TO_RAD),
                                sheet,
                                -1,
                                Material.ADDITIVE));
                if (producer != null && producer.dfc$detonationTicks() >= 599) {
                    flare = DfcAiming.direction(origin, target.dfc$target()).add(.5, .5, .5);
                    float width = .35F;
                    beam(
                            beams,
                            aim,
                            -range,
                            DfcBeamPath.Wave.STRAIGHT,
                            0,
                            1,
                            0,
                            2,
                            width / 2,
                            0xFF0000,
                            0x7F7F7F);
                    for (int i = 0; i < 2; i++)
                        beam(
                                beams,
                                aim,
                                -range,
                                DfcBeamPath.Wave.RANDOM,
                                (int) time % 1000 + i,
                                (int) (.3F * range / width),
                                width * .75F,
                                2,
                                width * .5F,
                                0xFF0000,
                                0x7F7F7F);
                }
            }
            for (var arm : DfcModelParts.staticParts(kind, origin, target.dfc$target()))
                if (arm.name().equals("Arm"))
                    draws.add(new Draw("ArmLaser", arm.pose(), sheet, -1, Material.ADDITIVE));
        }
        return new DfcComponentSnapshot(kind, draws, beams, flare);
    }

    private static void beam(
            List<Beam> beams,
            Matrix4f pose,
            double z,
            DfcBeamPath.Wave wave,
            int seed,
            int segments,
            float radius,
            int layers,
            float thickness,
            int outer,
            int inner) {
        if (z != 0 && segments > 0)
            beams.add(
                    new Beam(
                            new Matrix4f(pose),
                            new Vec3(0, 0, z),
                            wave,
                            seed,
                            segments,
                            radius,
                            layers,
                            thickness,
                            outer,
                            inner));
    }
}
