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

import com.hbm.blockentity.machine.dfc.DfcChamberBlockEntity;
import com.hbm.util.GameTime;
import com.leafia.blockentity.machine.dfc.DfcCore;
import com.leafia.blockentity.machine.dfc.DfcFrame;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class DfcCoreSnapshot {
    public enum Material {
        OPAQUE_CULL,
        ADDITIVE_CULL,
        ADDITIVE,
        PREMULTIPLIED
    }

    public record Draw(
            String mesh,
            String part,
            Matrix4f pose,
            int color,
            Material material,
            float r,
            float g,
            float b,
            float a) {
        public Draw(String mesh, String part, Matrix4f pose, int color, Material material) {
            this(
                    mesh,
                    part,
                    pose,
                    color,
                    material,
                    ARGB.redFloat(color),
                    ARGB.greenFloat(color),
                    ARGB.blueFloat(color),
                    ARGB.alphaFloat(color));
        }

        static Draw rgba(
                String mesh,
                String part,
                Matrix4f pose,
                float r,
                float g,
                float b,
                float a,
                Material material) {
            return new Draw(
                    mesh, part, pose, ARGB.colorFromFloat(a, r, g, b), material, r, g, b, a);
        }

        Draw withAlpha(float alpha) {
            return new Draw(mesh, part, pose, color, material, r, g, b, alpha);
        }
    }

    public record Tube(
            Matrix4f pose, double distance, double startRadius, double endRadius, float scroll) {}

    public final List<Draw> draws;
    public final List<Tube> tubes;
    public final Matrix4f flare;
    public final int color;
    public final boolean sparks;
    public final long ticks;
    public final List<DfcComponentSnapshot.Beam> beams;

    private DfcCoreSnapshot(
            List<Draw> draws,
            List<Tube> tubes,
            Matrix4f flare,
            int color,
            boolean sparks,
            long ticks,
            List<DfcComponentSnapshot.Beam> beams) {
        this.draws = List.copyOf(draws);
        this.tubes = List.copyOf(tubes);
        this.flare = flare;
        this.color = color;
        this.sparks = sparks;
        this.ticks = ticks;
        this.beams = List.copyOf(beams);
    }

    private static double expo(double value) {
        return value == 0 ? 0 : Math.pow(2, 10 * value - 10);
    }

    private static double smooth(double value) {
        value = Math.clamp(value, 0, 1);
        double start = .25,
                inclination = Math.PI,
                peak = start * 2 * inclination + 1,
                height = .5 / peak;
        if (value <= .25) return (1 - Math.cos(2 * value * inclination)) * height;
        if (value >= .75) return Math.sin(2 * (value - .75) * inclination) * height + (1 - height);
        return (value - .5) * inclination / peak + .5;
    }

    public static DfcCoreSnapshot extract(DfcChamberBlockEntity entity, float partial) {
        DfcCore core = ((com.leafia.blockentity.machine.dfc.DfcCore) (entity));
        var draws = new ArrayList<Draw>();
        var tubes = new ArrayList<Tube>();
        var beams = new ArrayList<DfcComponentSnapshot.Beam>();
        var center = new Matrix4f().translation(.5F, .5F, .5F);
        int color = entity.color;
        Matrix4f flare = null;
        boolean sparks = false;
        long ticks = entity.getLevel().getGameTime();
        double temperature = core.dfc$temperature();
        int coreType = core.dfc$coreType();
        long random = core.dfc$renderRandom(GameTime.ticks(), temperature < 100 ? -2 : coreType);
        if (temperature < 100) {
            float brightness = (float) Math.pow(temperature / 100D, 1.5),
                    t = (float) temperature / 100F;
            draws.add(
                    Draw.rgba(
                            "sphere_uv",
                            null,
                            new Matrix4f(center).scale(.25F),
                            .1F + brightness * .9F,
                            .1F + brightness * .9F,
                            .1F + brightness * .9F,
                            1,
                            Material.OPAQUE_CULL));
            draws.add(
                    Draw.rgba(
                            "sphere_uv",
                            null,
                            new Matrix4f(center).scale(.25F * 1.25F),
                            .1F + brightness * .9F,
                            .2F + (t * .25F + brightness * .75F) * .8F,
                            .4F + t * .6F,
                            1,
                            Material.ADDITIVE_CULL));
            sparks = (random & 1) != 0;
        } else {
            float scale = (float) Math.log(temperature / 50 + 1) + .5F;
            double rotation = 0;
            if (core.dfc$collapsing() > .97) {
                double ratio = (core.dfc$collapsing() - .97) / .03;
                scale *= (float) (1 - expo(expo(ratio)));
                rotation = expo(ratio) * 1000;
            }
            var scaled = new Matrix4f(center).scale(scale);
            if (core.dfc$ringAlpha() > 0) {
                int tint =
                        (ARGB.as8BitChannel(core.dfc$ringAlpha()) << 24)
                                | (core.dfc$catalystColor() & 0xFFFFFF);
                float angle = core.dfc$ringAngle() + core.dfc$ringSpinSpeed() * partial;
                draws.add(
                        new Draw(
                                        "instability_ring",
                                        "InstabilityInnerRing",
                                        new Matrix4f(scaled)
                                                .scale(.025F)
                                                .rotateY((float) Math.toRadians(angle)),
                                        tint,
                                        Material.ADDITIVE)
                                .withAlpha(core.dfc$ringAlpha()));
                draws.add(
                        new Draw(
                                        "instability_ring",
                                        "InstabilityRing",
                                        new Matrix4f(scaled)
                                                .scale(.025F)
                                                .rotateY(-(float) Math.toRadians(angle)),
                                        tint,
                                        Material.ADDITIVE)
                                .withAlpha(core.dfc$ringAlpha()));
            }
            var orb =
                    new Matrix4f(scaled)
                            .rotate(
                                    (float) Math.toRadians(rotation),
                                    new Vector3f(1, 1, 1).normalize());
            draws.add(
                    new Draw(
                            "sphere_ruv",
                            null,
                            new Matrix4f(orb).scale(.5F),
                            0xFF000000 | color,
                            Material.OPAQUE_CULL));
            boolean deformed = coreType == 2 || coreType == 3;
            for (int shell = 6; shell <= 10; shell++)
                draws.add(
                        new Draw(
                                deformed
                                        ? "deform" + ((random >>> ((shell - 6) * 4)) & 15)
                                        : "sphere_ruv",
                                null,
                                new Matrix4f(orb).scale((deformed ? .5F : 1) * shell * .1F),
                                0xFF000000 | color,
                                Material.ADDITIVE_CULL));
            if (coreType == 0) {
                draws.add(
                        Draw.rgba(
                                "sphere_ruv",
                                null,
                                new Matrix4f(center).scale(-scale * 1.15F),
                                .11F,
                                .11F,
                                .11F,
                                1,
                                Material.OPAQUE_CULL));
                double clock = (GameTime.millis() / 1000D % 3000) / 2 * Math.PI;
                var base =
                        new Matrix4f(center)
                                .rotate((float) (clock / 3), new Vector3f(0, 1, 2).normalize());
                for (int i = 0; i < 16; i++) {
                    double phase = clock + .4 * i;
                    double folded = Math.abs(((phase / 3 / Math.PI) % 2 + 2) % 2 - 1);
                    draws.add(
                            Draw.rgba(
                                    "sphere_ruv",
                                    null,
                                    new Matrix4f(base)
                                            .rotateZ(
                                                    (float)
                                                            Math.toRadians(
                                                                    -smooth(folded) * 180 * 3))
                                            .rotateY(
                                                    (float)
                                                            Math.toRadians(
                                                                    Math.sin(phase / 3) * 135))
                                            .translate(0, 0, -scale * 1.4F / 2)
                                            .scale(-.25F),
                                    .529F,
                                    .722F,
                                    1,
                                    .5F,
                                    Material.PREMULTIPLIED));
                }
            } else if (coreType == 2) {
                float size = .024F + Float.intBitsToFloat((int) (random >>> 32)) * .001F;
                flare =
                        new Matrix4f(center)
                                .rotate(
                                        (float) Math.toRadians(core.dfc$angle() + partial * .75F),
                                        new Vector3f(1, 1, 1).normalize())
                                .scale(.2F * 20 * size);
            }
            if (coreType == 1) {
                BlockPos origin = entity.getBlockPos();
                for (long component : core.dfc$renderComponents()) {
                    BlockPos target = BlockPos.of(component);
                    Vec3 relative =
                            new Vec3(
                                    (double) target.getX() - origin.getX(),
                                    (double) target.getY() - origin.getY(),
                                    (double) target.getZ() - origin.getZ());
                    DfcFrame frame = DfcFrame.looking(Vec3.ZERO, relative).translate(0, 0, -2);
                    var pose =
                            new Matrix4f(center)
                                    .translate(
                                            (float) frame.x(),
                                            (float) frame.y(),
                                            (float) frame.z());
                    pose.m00((float) frame.rx())
                            .m01((float) frame.ry())
                            .m02((float) frame.rz())
                            .m10((float) frame.ux())
                            .m11((float) frame.uy())
                            .m12((float) frame.uz())
                            .m20(-(float) frame.fx())
                            .m21(-(float) frame.fy())
                            .m22(-(float) frame.fz());
                    tubes.add(
                            new Tube(
                                    pose,
                                    relative.length() - 2.5,
                                    scale * .5,
                                    .3,
                                    (ticks + partial) * .05F));
                }
            }
        }
        if (core.dfc$jammer() != null) {
            BlockPos p = core.dfc$jammer(), o = entity.getBlockPos();
            Vec3 direction =
                    new Vec3(
                            (double) p.getX() - o.getX(),
                            (double) p.getY() - o.getY(),
                            (double) p.getZ() - o.getZ());
            for (int i = 0; i < 2; i++) {
                int tint = i == 0 ? 0xFF7F00 : 0x00BFFF;
                beams.add(
                        new DfcComponentSnapshot.Beam(
                                new Matrix4f(center),
                                direction,
                                DfcBeamPath.Wave.RANDOM,
                                (int) ((ticks + i * 500) % 1000),
                                (int) direction.length(),
                                .5F,
                                1,
                                .2F,
                                tint,
                                tint));
            }
        }
        return new DfcCoreSnapshot(draws, tubes, flare, color, sparks, ticks, beams);
    }
}
